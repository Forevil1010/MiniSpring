package edu.whu.minispring.framework;

import edu.whu.minispring.MiniApplicationContext;
import edu.whu.minispring.ScopeType;
import edu.whu.minispring.annotation.Destroy;
import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.exception.BeanTypeMismatchException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AopAndMetricsTest {
    private static final List<String> TRACE = List.of(
            "log-enter", "timer-start", "target", "timer-end", "log-exit");

    @BeforeEach
    void resetCounters() {
        WorkImpl.runs = 0;
        BoomImpl.runs = 0;
        Client.calls = 0;
        Destroyable.destroyed = 0;
    }

    @Test
    void t09_monitoredMethodRunsInterceptorsOnce() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("work", WorkImpl.class, ScopeType.SINGLETON);
            ctx.start();
            Work work = ctx.getBean(Work.class);
            assertTrue(Proxy.isProxyClass(work.getClass()));
            work.skip();
            assertEquals(List.of(), ctx.lastMonitorTrace());
            work.run();
            assertEquals(TRACE, ctx.lastMonitorTrace());
            assertEquals(1, WorkImpl.runs);
        }
    }

    @Test
    void t10_runtimeExceptionPropagatesAndFinallyRuns() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("boom", BoomImpl.class, ScopeType.SINGLETON);
            ctx.start();
            Work work = ctx.getBean(Work.class);
            IllegalStateException failure = assertThrows(IllegalStateException.class, work::run);
            assertEquals("boom", failure.getMessage());
            assertEquals(TRACE, ctx.lastMonitorTrace());
            assertEquals(1, BoomImpl.runs);
        }
    }

    @Test
    void t11_injectedInterfaceStaysProxiedAndConcreteLookupFails() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("svc", SvcImpl.class, ScopeType.SINGLETON);
            ctx.register("client", Client.class, ScopeType.SINGLETON);
            ctx.start();
            Client client = ctx.getBean(Client.class);
            assertTrue(Proxy.isProxyClass(client.svc.getClass()));
            client.go();
            assertEquals(TRACE, ctx.lastMonitorTrace());
            assertEquals(1, Client.calls);
            assertThrows(BeanTypeMismatchException.class, () -> ctx.getBean(SvcImpl.class));
        }
    }

    @Test
    void t12_externalSuccessAndFailureAreCounted() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("box", Plain.class, ScopeType.SINGLETON);
            ctx.start();
            ctx.getBean("box");
            ctx.getBean(Plain.class);
            assertThrows(edu.whu.minispring.exception.NoSuchBeanException.class, () -> ctx.getBean("missing"));
            var stats = ctx.getBeanAccessStats();
            assertEquals(3, stats.totalRequests());
            assertEquals(2, stats.successfulRequests());
            assertEquals(1, stats.failedRequests());
        }
    }

    @Test
    void t13_internalDependencyIsNotCountedAndProxyIdentityStays() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("dep", HiddenDep.class, ScopeType.SINGLETON);
            ctx.register("facade", FacadeImpl.class, ScopeType.SINGLETON);
            ctx.start();
            Facade first = ctx.getBean(Facade.class);
            var afterFirst = ctx.getBeanAccessStats();
            assertEquals(1, afterFirst.totalRequests());
            assertEquals(1, afterFirst.successfulRequests());
            assertEquals(0, afterFirst.failedRequests());
            Facade second = ctx.getBean(Facade.class);
            assertSame(first, second);
            assertTrue(Proxy.isProxyClass(first.getClass()));
            assertEquals(1, HiddenDep.constructed);
        }
    }

    @Test
    void destroyCallbackRunsOnTargetRatherThanProxy() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("svc", Destroyable.class, ScopeType.SINGLETON);
            ctx.start();
            assertTrue(Proxy.isProxyClass(ctx.getBean(Ping.class).getClass()));
            ctx.close();
            assertEquals(1, Destroyable.destroyed);
        }
    }

    public interface Work {
        void run();

        void skip();
    }

    public static class WorkImpl implements Work {
        static int runs;

        @Override
        @Monitored
        public void run() {
            runs++;
        }

        @Override
        public void skip() {
        }
    }

    public static class BoomImpl implements Work {
        static int runs;

        @Override
        @Monitored
        public void run() {
            runs++;
            throw new IllegalStateException("boom");
        }

        @Override
        public void skip() {
        }
    }

    public interface Svc {
        void ping();
    }

    public static class SvcImpl implements Svc {
        @Override
        @Monitored
        public void ping() {
        }
    }

    public static class Client {
        static int calls;
        final Svc svc;

        public Client(Svc svc) {
            this.svc = svc;
        }

        void go() {
            calls++;
            svc.ping();
        }
    }

    public static class Plain {
    }

    public static class HiddenDep {
        static int constructed;

        public HiddenDep() {
            constructed++;
        }
    }

    public interface Facade {
        void ping();
    }

    public static class FacadeImpl implements Facade {
        public FacadeImpl(HiddenDep dep) {
        }

        @Override
        @Monitored
        public void ping() {
        }
    }

    public interface Ping {
        void ping();
    }

    public static class Destroyable implements Ping {
        static int destroyed;

        @Override
        @Monitored
        public void ping() {
        }

        @Destroy
        public void shutdown() {
            destroyed++;
        }
    }
}
