package com.project.service;

import com.project.entity.TraceLog;

/**
 * 链路追踪服务接口
 * <p>
 * 异步保存请求链路信息到 trace_log 表。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
public interface TraceLogService {

    /**
     * 异步保存链路追踪记录
     *
     * @param traceLog 链路追踪记录
     */
    void saveAsync(TraceLog traceLog);
}
