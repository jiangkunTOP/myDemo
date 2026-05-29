package com.project.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 新增用户请求参数
 * <p>
 * 前端只需传入用户基本信息，id、createdDate等由后端自动生成。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
@Schema(description = "新增用户请求参数")
public class UserAddDto {

    @NotBlank(message = "用户名不能为空")
    @Schema(description = "用户名（登录账号）", example = "zhangsan", requiredMode = Schema.RequiredMode.REQUIRED)
    private String userName;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码（明文，后端自动BCrypt加密）", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
    private String passWord;

    @Schema(description = "姓名（显示名称）", example = "张三")
    private String name;

    @Schema(description = "角色", example = "操作员")
    private String role;

    @Schema(description = "部门", example = "技术部")
    private String dept;

    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;
}
