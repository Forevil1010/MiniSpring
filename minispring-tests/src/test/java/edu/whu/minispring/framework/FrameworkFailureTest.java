package edu.whu.minispring.framework;

import edu.whu.minispring.MiniApplicationContext;
import edu.whu.minispring.ScopeType;
import edu.whu.minispring.annotation.Monitored;
import edu.whu.minispring.exception.AopConfigurationException;
import edu.whu.minispring.exception.BeanCreationException;
import edu.whu.minispring.exception.BeanRegistrationException;
import edu.whu.minispring.exception.ContainerClosedException;
import edu.whu.minispring.exception.NoSuchBeanException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;

class FrameworkFailureTest {
    @Test
    void failure_duplicateRegister() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("box", Plain.class, ScopeType.SINGLETON);
            assertThrows(BeanRegistrationException.class, () -> ctx.register("box", Plain.class, ScopeType.SINGLETON));
        }
    }

    @Test
    void failure_missingBean() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.start();
            assertThrows(NoSuchBeanException.class, () -> ctx.getBean("missing"));
        }
    }

    @Test
    void failure_twoPublicConstructors() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("two", TwoConstructors.class, ScopeType.SINGLETON);
            ctx.start();
            assertThrows(BeanCreationException.class, () -> ctx.getBean("two"));
        }
    }

    @Test
    void failure_getAfterClose() {
        MiniApplicationContext ctx = new MiniApplicationContext();
        ctx.register("box", Plain.class, ScopeType.SINGLETON);
        ctx.start();
        ctx.close();
        assertThrows(ContainerClosedException.class, () -> ctx.getBean("box"));
        ctx.close();
    }

    @Test
    void failure_monitoredWithoutInterface() {
        try (MiniApplicationContext ctx = new MiniApplicationContext()) {
            ctx.register("bare", NoInterfaceMonitored.class, ScopeType.SINGLETON);
            ctx.start();
            assertThrows(AopConfigurationException.class, () -> ctx.getBean("bare"));
            assertThrows(AopConfigurationException.class, () -> ctx.getBean("bare"));
        }
    }

    public static class Plain {
    }

    public static class TwoConstructors {
        public TwoConstructors() {
        }

        public TwoConstructors(String ignored) {
        }
    }

    public static class NoInterfaceMonitored {
        @Monitored
        public void work() {
        }
    }
}
