package com.johnjob.admin.web;

import com.johnjob.admin.config.JohnJobAdminProperties;
import com.johnjob.admin.service.JobExecutionResultService;
import com.johnjob.api.ApiConstants;
import com.johnjob.api.JobCallbackRequest;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping
public class JobCallbackController {

    private final JobExecutionResultService jobExecutionResultService;
    private final JohnJobAdminProperties properties;

    public JobCallbackController(JobExecutionResultService jobExecutionResultService, JohnJobAdminProperties properties) {
        this.jobExecutionResultService = jobExecutionResultService;
        this.properties = properties;
    }

    @PostMapping(ApiConstants.ADMIN_CALLBACK_PATH)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void callback(
            @RequestHeader("X-John-Job-Token") String token,
            @RequestBody JobCallbackRequest request
    ) {
        if (!StringUtils.hasText(token) || !token.equals(properties.getAdmin().getCallbackToken())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Invalid token");
        }
        try {
            jobExecutionResultService.completeAsyncCallback(request);
        } catch (SecurityException ex) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, ex.getMessage());
        }
    }
}
