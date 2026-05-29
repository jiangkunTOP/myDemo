package com.project.exception;

import com.project.enums.BizCodeEnum;
import lombok.Getter;

/**
 * 业务异常类
 * <p>
 * 当业务逻辑校验失败时抛出此异常，由 {@link com.project.handler.GlobalExceptionHandler} 统一处理。
 * 使用时传入 {@link BizCodeEnum} 枚举，自动携带标准错误码和提示信息。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Getter
public class BizException extends RuntimeException {

    /** 业务错误码枚举 */
    private final BizCodeEnum bizCodeEnum;

    /**
     * 自定义错误消息
     *
     * @param bizCodeEnum 错误码枚举
     * @param message     自定义错误消息（覆盖枚举默认消息）
     */
    public BizException(BizCodeEnum bizCodeEnum, String message) {
        super(message);
        this.bizCodeEnum = bizCodeEnum;
    }

    /**
     * 使用枚举默认错误消息
     *
     * @param bizCodeEnum 错误码枚举
     */
    public BizException(BizCodeEnum bizCodeEnum) {
        super(bizCodeEnum.getMessage());
        this.bizCodeEnum = bizCodeEnum;
    }
}
