package edu.whu.minispring.framework;

import edu.whu.minispring.MiniApplicationContext;
import edu.whu.minispring.ScopeType;
import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Init;
import edu.whu.minispring.annotation.Qualifier;
import edu.whu.minispring.exception.AmbiguousBeanException;
import edu.whu.minispring.exception.BeanCreationException;
import edu.whu.minispring.exception.BeanTypeMismatchException;
import edu.whu.minispring.exception.MiniSpringException;
import edu.whu.minispring.exception.NoSuchBeanException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FrameworkContainerTest {
    @BeforeEach
    void resetCounters() {
        CountedBean.constructed = 0;
        CountedBean.inits = 0;
        PrototypeBean.constructed = 0;
        PrototypeBean.inits = 0;
        SingletonDep.constructed = 0;
        LifecycleLog.events.clear();
        Explosive.destroyed = 0;
        Quiet.destroyed = 0;
        ProtoLife.destroys = 0;
        OkBean.constructed = 0;
    }

    @Test
    void t01_registerAndGetByNameAndType() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("box", BoxImpl.class, ScopeType.SINGLETON);
            ctx.start();
            Object byName = ctx.getBean("box");
            Box byType = ctx.getBean(Box.class);
            assertSame(byName, byType);
        }
    }

    @Test
    void t02_singletonIsSameInstanceAndInitializesOnce() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("counted", CountedBean.class, ScopeType.SINGLETON);
            ctx.start();
            Object first = ctx.getBean("counted");
            Object second = ctx.getBean("counted");
            assertSame(first, second);
            assertEquals(1, CountedBean.constructed);
            assertEquals(1, CountedBean.inits);
        }
    }

    @Test
    void t03_prototypeCreatesAndInitializesEachTime() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("proto", PrototypeBean.class, ScopeType.PROTOTYPE);
            ctx.start();
            Object first = ctx.getBean("proto");
            Object second = ctx.getBean("proto");
            assertTrue(first != second);
            assertEquals(2, PrototypeBean.constructed);
            assertEquals(2, PrototypeBean.inits);
        }
    }

    @Test
    void t04_constructorInjectionReusesSingletonDependency() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("dep", SingletonDep.class, ScopeType.SINGLETON);
            ctx.register("consumer", Consumer.class, ScopeType.PROTOTYPE);
            ctx.start();
            Consumer first = ctx.getBean(Consumer.class);
            Consumer second = ctx.getBean(Consumer.class);
            assertSame(first.dep, second.dep);
            assertEquals(1, SingletonDep.constructed);
        }
    }

    @Test
    void t05_ambiguousCandidatesWithoutQualifier() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("email", EmailNotice.class, ScopeType.SINGLETON);
            ctx.register("campus", CampusNotice.class, ScopeType.SINGLETON);
            ctx.register("ambiguous", AmbiguousConsumer.class, ScopeType.SINGLETON);
            ctx.start();
            assertThrows(AmbiguousBeanException.class, () -> ctx.getBean(Notice.class));
            assertThrows(AmbiguousBeanException.class, () -> ctx.getBean(AmbiguousConsumer.class));
        }
    }

    @Test
    void t06_qualifierSelectsNameAndRejectsMissingOrIncompatible() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("email", EmailNotice.class, ScopeType.SINGLETON);
            ctx.register("campus", CampusNotice.class, ScopeType.SINGLETON);
            ctx.register("service", QualifiedConsumer.class, ScopeType.SINGLETON);
            ctx.start();
            QualifiedConsumer service = ctx.getBean(QualifiedConsumer.class);
            assertSame(ctx.getBean("email"), service.notice);
        }

        try (MiniApplicationContext missing = new MiniApplicationContext()) {
            missing.register("missingDep", MissingQualifier.class, ScopeType.SINGLETON);
            missing.start();
            assertThrows(NoSuchBeanException.class, () -> missing.getBean(MissingQualifier.class));
        }

        try (MiniApplicationContext incompatible = new MiniApplicationContext()) {
            incompatible.register("other", OtherBean.class, ScopeType.SINGLETON);
            incompatible.register("bad", IncompatibleQualifier.class, ScopeType.SINGLETON);
            incompatible.start();
            assertThrows(BeanTypeMismatchException.class, () -> incompatible.getBean(IncompatibleQualifier.class));
        }
    }

    @Test
    void t07_cycleReportsPathAndCreationMarkResets() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("left", Left.class, ScopeType.SINGLETON);
            ctx.register("right", Right.class, ScopeType.SINGLETON);
            ctx.register("ok", OkBean.class, ScopeType.SINGLETON);
            ctx.start();
            BeanCreationException failure = assertThrows(BeanCreationException.class, () -> ctx.getBean("left"));
            assertTrue(failure.getMessage().contains("cycle[left -> right -> left]"), failure.getMessage());
            ctx.getBean("ok");
            assertEquals(1, OkBean.constructed);
        }
    }

    @Test
    void t08_initDestroyOrderRepeatCloseAndPrototypeNotDestroyed() {
        MiniApplicationContext ctx = new MiniApplicationContext();
        ctx.register("first", FirstBean.class, ScopeType.SINGLETON);
        ctx.register("second", SecondBean.class, ScopeType.SINGLETON);
        ctx.register("proto", ProtoLife.class, ScopeType.PROTOTYPE);
        ctx.start();
        ctx.getBean("first");
        ctx.getBean("second");
        ctx.getBean("proto");
        assertEquals(List.of("init:first", "init:second", "init:proto"), LifecycleLog.events);
        ctx.close();
        assertEquals(List.of("init:first", "init:second", "init:proto", "destroy:second", "destroy:first"), LifecycleLog.events);
        assertEquals(0, ProtoLife.destroys);
        int sizeAfterFirstClose = LifecycleLog.events.size();
        ctx.close();
        assertEquals(sizeAfterFirstClose, LifecycleLog.events.size());
    }

    @Test
    void t08_destroyContinuesWhenOneCallbackThrows() {
        MiniApplicationContext ctx = new MiniApplicationContext();
        ctx.register("quiet", Quiet.class, ScopeType.SINGLETON);
        ctx.register("explosive", Explosive.class, ScopeType.SINGLETON);
        ctx.start();
        ctx.getBean("quiet");
        ctx.getBean("explosive");
        MiniSpringException failure = assertThrows(MiniSpringException.class, ctx::close);
        assertEquals(1, failure.getSuppressed().length);
        assertEquals(1, Quiet.destroyed);
        assertEquals(1, Explosive.destroyed);
    }

    public interface Box {
    }

    public static class BoxImpl implements Box {
    }

    public static class CountedBean {
        static int constructed;
        static int inits;

        public CountedBean() {
            constructed++;
        }

        @Init
        public void init() {
            inits++;
        }
    }

    public static class PrototypeBean {
        static int constructed;
        static int inits;

        public PrototypeBean() {
            constructed++;
        }

        @Init
        public void init() {
            inits++;
        }
    }

    public static class SingletonDep {
        static int constructed;

        public SingletonDep() {
            constructed++;
        }
    }

    public static class Consumer {
        final SingletonDep dep;

        public Consumer(SingletonDep dep) {
            this.dep = dep;
        }
    }

    public interface Notice {
    }

    public static class EmailNotice implements Notice {
    }

    public static class CampusNotice implements Notice {
    }

    public static class AmbiguousConsumer {
        public AmbiguousConsumer(Notice notice) {
        }
    }

    public static class QualifiedConsumer {
        final Notice notice;

        public QualifiedConsumer(@Qualifier("email") Notice notice) {
            this.notice = notice;
        }
    }

    public static class MissingQualifier {
        public MissingQualifier(@Qualifier("missing") Notice notice) {
        }
    }

    public static class OtherBean {
    }

    public static class IncompatibleQualifier {
        public IncompatibleQualifier(@Qualifier("other") Notice notice) {
        }
    }

    public static class Left {
        public Left(Right right) {
        }
    }

    public static class Right {
        public Right(Left left) {
        }
    }

    public static class OkBean {
        static int constructed;

        public OkBean() {
            constructed++;
        }
    }

    public static final class LifecycleLog {
        static final List<String> events = new ArrayList<>();
    }

    public static class FirstBean {
        @Init
        public void init() {
            LifecycleLog.events.add("init:first");
        }

        @Destroy
        public void destroy() {
            LifecycleLog.events.add("destroy:first");
        }
    }

    public static class SecondBean {
        @Init
        public void init() {
            LifecycleLog.events.add("init:second");
        }

        @Destroy
        public void destroy() {
            LifecycleLog.events.add("destroy:second");
        }
    }

    public static class ProtoLife {
        static int destroys;

        @Init
        public void init() {
            LifecycleLog.events.add("init:proto");
        }

        @Destroy
        public void destroy() {
            destroys++;
            LifecycleLog.events.add("destroy:proto");
        }
    }

    public static class Quiet {
        static int destroyed;

        @Destroy
        public void shutdown() {
            destroyed++;
        }
    }

    public static class Explosive {
        static int destroyed;

        @Destroy
        public void shutdown() {
            destroyed++;
            throw new IllegalStateException("destroy failed");
        }
    }
}
