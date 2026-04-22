package com.johnjob.executor;

import com.johnjob.api.JobExecuteRequest;
import com.johnjob.api.JobExecuteResponse;

/**
 * 业务侧实现：按名称与任务定义中的 handlerName 匹配。
 */
public interface JobHandler {

    String name();

    JobExecuteResponse execute(JobExecuteRequest request);
}
