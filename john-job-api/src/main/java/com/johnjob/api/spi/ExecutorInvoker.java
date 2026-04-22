package com.johnjob.api.spi;

import com.johnjob.api.JobAsyncAcceptResponse;
import com.johnjob.api.JobExecuteRequest;
import com.johnjob.api.JobExecuteResponse;
/**
 * 向执行器实例发起调用；与注册中心解耦，仅依赖 URI。
 */
public interface ExecutorInvoker {

    JobExecuteResponse invokeSync(ServiceInstanceLocator.ExecutorEndpoint endpoint, JobExecuteRequest request);

    JobAsyncAcceptResponse invokeAsyncAccepted(ServiceInstanceLocator.ExecutorEndpoint endpoint, JobExecuteRequest request);
}
