package edu.whu.minispring.internal;

public final class LoggingInterceptor implements MethodInterceptor {
    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        invocation.trace().mark("log-enter");
        try {
            return invocation.proceed();
        } finally {
            invocation.trace().mark("log-exit");
        }
    }
}
