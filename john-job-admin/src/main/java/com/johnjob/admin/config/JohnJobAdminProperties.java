package com.johnjob.admin.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@ConfigurationProperties(prefix = "john.job")
public class JohnJobAdminProperties {

    private final Admin admin = new Admin();
    private final Executor executor = new Executor();

    public Admin getAdmin() {
        return admin;
    }

    public Executor getExecutor() {
        return executor;
    }

    public static class Admin {
        /**
         * 异步回调鉴权，与执行器 john.job.executor.callback-token 一致。
         */
        private String callbackToken = "change-me";
        private long cronScanIntervalMs = 10_000L;
        private Duration asyncDeadline = Duration.ofMinutes(30);

        public String getCallbackToken() {
            return callbackToken;
        }

        public void setCallbackToken(String callbackToken) {
            this.callbackToken = callbackToken;
        }

        public long getCronScanIntervalMs() {
            return cronScanIntervalMs;
        }

        public void setCronScanIntervalMs(long cronScanIntervalMs) {
            this.cronScanIntervalMs = cronScanIntervalMs;
        }

        public Duration getAsyncDeadline() {
            return asyncDeadline;
        }

        public void setAsyncDeadline(Duration asyncDeadline) {
            this.asyncDeadline = asyncDeadline;
        }
    }

    public static class Executor {
        private int connectTimeoutMs = 3_000;
        private int readTimeoutMs = 120_000;
        private List<URI> staticUris = new ArrayList<>();

        public int getConnectTimeoutMs() {
            return connectTimeoutMs;
        }

        public void setConnectTimeoutMs(int connectTimeoutMs) {
            this.connectTimeoutMs = connectTimeoutMs;
        }

        public int getReadTimeoutMs() {
            return readTimeoutMs;
        }

        public void setReadTimeoutMs(int readTimeoutMs) {
            this.readTimeoutMs = readTimeoutMs;
        }

        public List<URI> getStaticUris() {
            return staticUris;
        }

        public void setStaticUris(List<URI> staticUris) {
            this.staticUris = staticUris;
        }
    }
}
