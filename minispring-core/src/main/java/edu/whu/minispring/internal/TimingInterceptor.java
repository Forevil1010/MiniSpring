package edu.whu.minispring.internal;

public final class TimingInterceptor implements MethodInterceptor {
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        invocation.trace().mark("timer-start");
        try {
            return invocation.proceed();
        } finally {
            invocation.trace().mark("timer-end");
        }
    }
}
