package com.project.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.project.dto.IdempotentContext;
import com.project.dto.Result;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 幂等服务接口
 * <p>
 * 提供幂等校验的前置处理和后置处理能力。
 * <ol>
 *   <li>preHandle：在执行写操作前检查是否已处理过此请求</li>
 *   <li>postHandle：在写操作完成后保存幂等记录</li>
 * </ol>
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
public interface IdempotentService {

    /**
     * 幂等校验前置处理（使用Class类型反序列化缓存结果）
     *
     * @param request    统一请求包装
     * @param response   HTTP响应（用于回写traceId）
     * @param resultType 返回结果类型
     * @return 幂等上下文，包含是否命中及缓存结果
     */
    <T> IdempotentContext<T> preHandle(
            com.project.dto.RequestWrapper<?> request,
            HttpServletResponse response,
            Class<T> resultType
    );

    /**
     * 幂等校验前置处理（使用TypeReference反序列化，支持泛型）
     *
     * @param request       统一请求包装
     * @param response      HTTP响应（用于回写traceId）
     * @param typeReference 返回结果类型引用（支持泛型）
     * @return 幂等上下文
     */
    <T> IdempotentContext<T> preHandle(
            com.project.dto.RequestWrapper<?> request,
            HttpServletResponse response,
            TypeReference<T> typeReference
    );

    /**
     * 幂等校验前置处理（简易版，直接传入payload，无需RequestWrapper包装）
     * <p>
     * 适用于add/update/delete等入参不是RequestWrapper结构的接口。
     *
     * @param payload  请求体对象（用于计算payloadHash）
     * @param response HTTP响应（用于回写traceId）
     * @return 幂等上下文
     */
    IdempotentContext<Object> preHandleSimple(
            Object payload,
            HttpServletResponse response
    );

    /**
     * 幂等校验后置处理
     * <p>
     * 将业务处理结果保存到幂等记录表，并构建统一返回。
     *
     * @param ctx     幂等上下文
     * @param result  业务处理结果
     * @param message 成功提示消息
     * @return 统一响应结果
     */
    <T> Result<T> postHandle(IdempotentContext<T> ctx, T result, String message);
}
