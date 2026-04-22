package com.johnjob.api.spi;

import java.net.URI;
import java.util.List;

/**
 * 按逻辑服务名解析可调用实例；默认由 Spring Cloud DiscoveryClient 实现。
 */
public interface ServiceInstanceLocator {

    List<ExecutorEndpoint> listInstances(String serviceId);

    record ExecutorEndpoint(URI baseUri, String instanceId) {
    }
}
