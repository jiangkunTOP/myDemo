package com.project.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 统一请求体包装（幂等 + 链路追踪）
 * <p>
 * 所有POST类的写操作接口，建议使用此包装作为请求体。
 * 前端可填充 traceId 和 requestId：
 * <ul>
 *   <li>traceId：链路追踪ID，建议前端生成UUID传入，便于前后端联合排查</li>
 *   <li>requestId：请求唯一ID，用于幂等校验，相同requestId的重复请求不会重复处理</li>
 *   <li>timestamp：请求时间戳（毫秒），用于服务端做超时判断</li>
 *   <li>data：具体业务请求体</li>
 * </ul>
 *
 * @param <T> 业务请求体类型
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Schema(description = "统一请求体包装，data为具体业务参数，详见各接口说明")
@Data
public class RequestWrapper<T> {

    /** 链路追踪ID，选填，用于日志排查 */
    @Schema(description = "链路追踪ID，选填")
    private String traceId;

    /** 请求唯一ID，选填，用于幂等去重 */
    @Schema(description = "请求唯一ID，选填，用于幂等去重")
    private String requestId;

    /** 请求时间戳（毫秒），选填 */
    @Schema(description = "请求时间戳（毫秒），选填")
    private long timestamp;

    /** 具体业务请求体 */
    @Schema(description = "业务请求体")
    private T data;
}
