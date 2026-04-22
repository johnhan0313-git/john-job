package com.johnjob.admin.support;

import com.johnjob.api.ApiConstants;
import com.johnjob.api.JobAsyncAcceptResponse;
import com.johnjob.api.JobExecuteRequest;
import com.johnjob.api.JobExecuteResponse;
import com.johnjob.api.spi.ExecutorInvoker;
import com.johnjob.api.spi.ServiceInstanceLocator;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@Component
public class RestExecutorInvoker implements ExecutorInvoker {

    private final RestClient restClient;

    public RestExecutorInvoker(RestClient executorRestClient) {
        this.restClient = executorRestClient;
    }

    @Override
    public JobExecuteResponse invokeSync(ServiceInstanceLocator.ExecutorEndpoint endpoint, JobExecuteRequest request) {
        URI uri = UriComponentsBuilder.fromUri(endpoint.baseUri())
                .path(ApiConstants.EXECUTOR_EXECUTE_PATH)
                .build()
                .toUri();
        return restClient.post()
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(JobExecuteResponse.class);
    }

    @Override
    public JobAsyncAcceptResponse invokeAsyncAccepted(ServiceInstanceLocator.ExecutorEndpoint endpoint, JobExecuteRequest request) {
        URI uri = UriComponentsBuilder.fromUri(endpoint.baseUri())
                .path(ApiConstants.EXECUTOR_EXECUTE_PATH)
                .build()
                .toUri();
        ResponseEntity<JobAsyncAcceptResponse> entity = restClient.post()
                .uri(uri)
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .toEntity(JobAsyncAcceptResponse.class);
        HttpStatusCode status = entity.getStatusCode();
        if (!status.isSameCodeAs(org.springframework.http.HttpStatus.ACCEPTED)) {
            throw new IllegalStateException("Expected 202 ACCEPTED for ASYNC, got " + status);
        }
        JobAsyncAcceptResponse body = entity.getBody();
        if (body == null) {
            throw new IllegalStateException("Empty body for ASYNC accept");
        }
        return body;
    }
}
