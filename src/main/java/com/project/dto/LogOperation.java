package com.project.dto;

import java.lang.annotation.*;

/**
 * 操作日志注解
 * <p>
 * 在Controller方法上添加此注解，结合 {@link com.project.aspect.LogAspect} 自动记录操作日志到数据库。
 *
 * <pre>
 * 示例：
 * &#64;LogOperation(value = "用户登录", isSave = true)
 * &#64;PostMapping("/login")
 * public Result&lt;LoginVO&gt; login(...) { ... }
 * </pre>
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Target(ElementType.METHOD) // 作用于方法上
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface LogOperation {

    /**
     * 操作描述（必填），例如："用户登录"、"设备抓拍"、"设备重启"等
     */
    String value() default "";

    /**
     * 是否由切面自动保存到数据库
     * <p>
     * true：由LogAspect自动插入log_aspect表
     * false：不自动保存，由业务层手动处理（如登录接口需要手动记录）
     */
    boolean isSave() default true;
}
