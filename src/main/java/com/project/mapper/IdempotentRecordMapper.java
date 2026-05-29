package com.project.mapper;

import com.project.entity.IdempotentRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * 幂等记录 Mapper
 * <p>
 * 提供幂等记录的查询和存储操作。
 * 支持按 traceId、requestId、payloadHash 三种方式判幂等。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Mapper
public interface IdempotentRecordMapper {

    /**
     * 根据 traceId（链路追踪ID）查询幂等记录
     * <p>
     * 幂等校验的核心策略：相同traceId的请求视为重复请求。
     *
     * @param traceId 链路追踪ID
     * @return 幂等记录，不存在返回null
     */
    @Select("SELECT * FROM idempotent_record WHERE trace_id = #{traceId} LIMIT 1")
    IdempotentRecord findByTraceId(@Param("traceId") String traceId);

    /**
     * 根据 requestId 查询幂等记录
     *
     * @param requestId 请求唯一ID
     * @return 幂等记录，不存在返回null
     */
    @Select("SELECT * FROM idempotent_record WHERE request_id = #{requestId}")
    IdempotentRecord findByRequestId(@Param("requestId") String requestId);

    /**
     * 根据 payloadHash 查询幂等记录
     *
     * @param payloadHash 请求体SHA-256哈希
     * @return 幂等记录，不存在返回null
     */
    @Select("SELECT * FROM idempotent_record WHERE payload_hash = #{payloadHash} LIMIT 1")
    IdempotentRecord findByPayloadHash(@Param("payloadHash") String payloadHash);

    /**
     * 插入幂等记录
     *
     * @param record 幂等记录对象
     */
    @Insert("INSERT INTO idempotent_record(trace_id, request_id, payload_hash, result_json, created_time, expire_time) " +
            "VALUES(#{traceId}, #{requestId}, #{payloadHash}, #{resultJson}, #{createdTime}, #{expireTime})")
    void insert(IdempotentRecord record);
}
