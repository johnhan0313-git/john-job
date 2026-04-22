package com.johnjob.admin.support;

import com.johnjob.admin.config.JohnJobAdminProperties;
import com.johnjob.api.spi.ServiceInstanceLocator;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

@Component
public class SpringCloudServiceInstanceLocator implements ServiceInstanceLocator {

    private final DiscoveryClient discoveryClient;
    private final JohnJobAdminProperties properties;

    public SpringCloudServiceInstanceLocator(DiscoveryClient discoveryClient, JohnJobAdminProperties properties) {
        this.discoveryClient = discoveryClient;
        this.properties = properties;
    }

    @Override
    public List<ExecutorEndpoint> listInstances(String serviceId) {
        List<ExecutorEndpoint> out = new ArrayList<>();
        List<ServiceInstance> instances = discoveryClient.getInstances(serviceId);
        for (ServiceInstance si : instances) {
            URI uri = si.getUri();
            if (uri == null) {
                continue;
            }
            String instanceId = si.getInstanceId() != null ? si.getInstanceId() : uri.toString();
            out.add(new ExecutorEndpoint(uri, instanceId));
        }
        if (out.isEmpty() && properties.getExecutor().getStaticUris() != null) {
            int i = 0;
            for (URI u : properties.getExecutor().getStaticUris()) {
                out.add(new ExecutorEndpoint(u, "static-" + (i++)));
            }
        }
        return out;
    }
}
