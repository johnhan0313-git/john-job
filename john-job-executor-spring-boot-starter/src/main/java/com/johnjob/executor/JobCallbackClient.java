package com.johnjob.executor;

import com.johnjob.api.ApiConstants;
import com.johnjob.api.JobCallbackRequest;
import com.johnjob.api.JobExecuteResponse;
import org.springframework.http.MediaType;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.net.URI;

public class JobCallbackClient {

    private final RestClient restClient;
    private final JohnJobExecutorProperties properties;

    public JobCallbackClient(RestClient.Builder builder, JohnJobExecutorProperties properties) {
        this.properties = properties;
        if (StringUtils.hasText(properties.getAdminBaseUrl())) {
            String base = properties.getAdminBaseUrl().trim();
            if (base.endsWith("/")) {
                base = base.substring(0, base.length() - 1);
            }
            URI root = URI.create(base);
            this.restClient = builder.baseUrl(root.toString()).build();
        } else {
            this.restClient = null;
        }
    }

    public void report(String triggerId, String runToken, JobExecuteResponse response) {
        if (restClient == null) {
            throw new IllegalStateException("john.job.executor.admin-base-url is required for ASYNC jobs");
        }
        JobCallbackRequest body = new JobCallbackRequest(
                triggerId,
                runToken,
                response.success(),
                response.message(),
                response.payload()
        );
        restClient.post()
                .uri(ApiConstants.ADMIN_CALLBACK_PATH)
                .header("X-John-Job-Token", properties.getCallbackToken())
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .toBodilessEntity();
    }
}
