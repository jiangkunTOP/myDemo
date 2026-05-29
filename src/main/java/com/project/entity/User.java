package com.project.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户实体
 * <p>
 * 对应数据库表 user，存储系统用户信息。
 * 用于登录认证、权限管理等。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
@TableName("user")
@Schema(description = "系统用户")
public class User implements Serializable {

    @Schema(description = "主键ID")
    private String id;

    @Schema(description = "创建时间")
    private LocalDateTime createdDate;

    @Schema(description = "修改时间")
    private LocalDateTime updateDate;

    @Schema(description = "状态：启用/禁用")
    private String status;

    @Schema(description = "用户名（登录账号）")
    private String userName;

    @Schema(description = "姓名（显示名称）")
    private String name;

    @Schema(description = "角色（系统管理员/操作员/审计员）")
    private String role;

    @Schema(description = "部门")
    private String dept;

    @Schema(description = "邮箱")
    private String email;

    @Schema(description = "最后登录时间")
    private LocalDateTime lastTime;

    @Schema(description = "密码（BCrypt加密存储）")
    private String passWord;
}
