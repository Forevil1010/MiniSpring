package edu.whu.minispring.internal;

public interface MethodInterceptor {
    Object invoke(MethodInvocation invocation) throws Throwable;
}
