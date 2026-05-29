package com.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志记录实体
 * <p>
 * 对应数据库表 log_aspect，记录每个接口的访问日志。
 * 通过 {@link com.project.dto.LogOperation} 注解配合 {@link com.project.aspect.LogAspect} 自动记录。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
@TableName("log_aspect")
@Schema(description = "操作日志记录")
public class Log implements Serializable {

    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "操作人（用户ID）")
    private String operator;

    @Schema(description = "操作时间")
    private LocalDateTime createDate;

    @Schema(description = "操作描述（如：设备登录、设备重启）")
    private String description;

    @Schema(description = "详细行为描述（可自定义，如：系统管理员admin执行了设备重启操作）")
    private String content;

    @Schema(description = "请求接口路径（如：POST /api/dahua/reboot）")
    private String methodName;

    @Schema(description = "请求IP")
    private String ip;

    @Schema(description = "请求参数（JSON格式）")
    private String params;

    @Schema(description = "返回值（JSON格式，截取前2000字符）")
    private String result;

    @Schema(description = "接口耗时（毫秒）")
    private String costTime;
}
