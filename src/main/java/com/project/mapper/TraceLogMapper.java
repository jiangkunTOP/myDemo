package com.project.mapper;

import com.project.entity.TraceLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;

/**
 * 链路追踪记录 Mapper
 * <p>
 * 提供链路追踪记录的持久化操作。
 * 由TraceIdInterceptor在请求完成后异步写入。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Mapper
public interface TraceLogMapper {

    /**
     * 插入链路追踪记录
     *
     * @param traceLog 链路追踪记录对象
     */
    @Insert("INSERT INTO trace_log(trace_id, request_uri, http_method, ip, user_id, " +
            "request_params, response_body, http_status, cost_time_ms, " +
            "request_time, response_time, user_agent) " +
            "VALUES(#{traceId}, #{requestUri}, #{httpMethod}, #{ip}, #{userId}, " +
            "#{requestParams}, #{responseBody}, #{httpStatus}, #{costTimeMs}, " +
            "#{requestTime}, #{responseTime}, #{userAgent})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(TraceLog traceLog);
}
