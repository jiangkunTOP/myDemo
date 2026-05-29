package com.project.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 幂等记录实体
 * <p>
 * 对应数据库表 idempotent_record，用于接口幂等校验。
 * 每个写接口的请求都会记录一条记录，相同的 requestId 或 payloadHash 命中后直接返回缓存结果。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
public class IdempotentRecord {

    /** 链路追踪ID */
    private String traceId;

    /** 请求唯一ID */
    private String requestId;

    /** 请求体SHA-256哈希值 */
    private String payloadHash;

    /** 序列化后的返回结果（JSON格式） */
    private String resultJson;

    /** 创建时间 */
    private LocalDateTime createdTime;

    /** 过期时间（7天） */
    private LocalDateTime expireTime;
}
