package edu.whu.minispring.internal;

import edu.whu.minispring.BeanAccessStats;

import java.util.function.Supplier;

public final class MetricsBeanFactory implements BeanFactory {
    private final BeanFactory delegate;
    private long totalRequests;
    private long successfulRequests;
    private long failedRequests;

    public MetricsBeanFactory(BeanFactory delegate) {
        this.delegate = delegate;
    }

    @Override
    public Object getBean(String name) {
        return count(() -> delegate.getBean(name));
    }

    @Override
    public <T> T getBean(Class<T> requiredType) {
        return count(() -> delegate.getBean(requiredType));
    }

    public BeanAccessStats stats() {
        return new BeanAccessStats(totalRequests, successfulRequests, failedRequests);
    }

    private <T> T count(Supplier<T> call) {
        totalRequests++;
        try {
            T value = call.get();
            successfulRequests++;
            return value;
        } catch (RuntimeException ex) {
            failedRequests++;
            throw ex;
        }
    }
}
