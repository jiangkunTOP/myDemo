package com.project.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 幂等校验上下文
 * <p>
 * 在幂等校验的前置和后置处理之间传递状态。
 * 包含traceId、requestId、payloadHash、是否命中幂等、缓存结果等信息。
 *
 * @param <T> 业务返回数据类型
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
@Schema(description = "幂等校验上下文")
public class IdempotentContext<T> {

    /** 链路追踪ID */
    @Schema(description = "链路追踪ID")
    private String traceId;

    /** 请求唯一ID */
    @Schema(description = "请求唯一ID")
    private String requestId;

    /** 请求体SHA-256哈希 */
    @Schema(description = "请求体哈希")
    private String payloadHash;

    /** 是否命中幂等（true=已处理过此请求，直接返回缓存结果） */
    @Schema(description = "是否命中幂等")
    private boolean hit;

    /** 缓存的结果（命中幂等时返回此值） */
    @Schema(description = "缓存结果")
    private Result<T> result;
}
