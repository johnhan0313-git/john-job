package com.johnjob.executor;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "john.job.executor")
public class JohnJobExecutorProperties {

    /**
     * 调度中心根地址，用于异步回调，例如 http://john-job-admin:8080
     */
    private String adminBaseUrl = "";

    /**
     * 与调度中心约定的回调密钥，对应 john.job.admin.callback-token
     */
    private String callbackToken = "";

    public String getAdminBaseUrl() {
        return adminBaseUrl;
    }

    public void setAdminBaseUrl(String adminBaseUrl) {
        this.adminBaseUrl = adminBaseUrl;
    }

    public String getCallbackToken() {
        return callbackToken;
    }

    public void setCallbackToken(String callbackToken) {
        this.callbackToken = callbackToken;
    }
}
