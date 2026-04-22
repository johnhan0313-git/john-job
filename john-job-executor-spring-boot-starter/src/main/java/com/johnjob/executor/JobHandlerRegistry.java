package com.johnjob.executor;

import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Component
public class JobHandlerRegistry {

    private final Map<String, JobHandler> handlers = new HashMap<>();

    public JobHandlerRegistry(List<JobHandler> handlerList) {
        for (JobHandler h : handlerList) {
            JobHandler prev = handlers.put(h.name(), h);
            if (prev != null) {
                throw new IllegalStateException("Duplicate JobHandler name: " + h.name());
            }
        }
    }

    public Optional<JobHandler> get(String name) {
        return Optional.ofNullable(handlers.get(name));
    }

    public Collection<String> names() {
        return handlers.keySet();
    }
}
