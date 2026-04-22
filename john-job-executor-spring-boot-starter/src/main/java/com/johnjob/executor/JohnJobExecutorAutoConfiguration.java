package com.johnjob.executor;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.task.TaskExecutionAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestClient;

import java.util.List;

@AutoConfiguration(after = TaskExecutionAutoConfiguration.class)
@ConditionalOnClass(RestClient.class)
@EnableConfigurationProperties(JohnJobExecutorProperties.class)
public class JohnJobExecutorAutoConfiguration {

    @Bean
    public JobHandlerRegistry jobHandlerRegistry(List<JobHandler> handlers) {
        return new JobHandlerRegistry(handlers);
    }

    @Bean(name = "johnJobTaskExecutor")
    @ConditionalOnMissingBean(name = "johnJobTaskExecutor")
    public AsyncTaskExecutor johnJobTaskExecutor() {
        ThreadPoolTaskExecutor ex = new ThreadPoolTaskExecutor();
        ex.setThreadNamePrefix("john-job-exec-");
        ex.setCorePoolSize(4);
        ex.setMaxPoolSize(32);
        ex.setQueueCapacity(500);
        ex.initialize();
        return ex;
    }

    @Bean
    public JobCallbackClient jobCallbackClient(JohnJobExecutorProperties properties) {
        return new JobCallbackClient(RestClient.builder(), properties);
    }

    @Bean
    public JohnJobExecutorController johnJobExecutorController(
            JobHandlerRegistry registry,
            @Qualifier("johnJobTaskExecutor") AsyncTaskExecutor johnJobTaskExecutor,
            JobCallbackClient callbackClient,
            JohnJobExecutorProperties executorProperties
    ) {
        return new JohnJobExecutorController(registry, johnJobTaskExecutor, callbackClient, executorProperties);
    }
}
