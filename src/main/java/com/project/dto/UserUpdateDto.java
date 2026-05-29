package com.project.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 修改用户请求参数
 * <p>
 * 前端只需传入要修改的字段，无id则无法更新，后端自行生成updateDate。
 * 不传passWord则不修改密码。
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
@Schema(description = "修改用户请求参数")
public class UserUpdateDto {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

    @Schema(description = "用户名（登录账号）", example = "zhangsan")
    private String userName;

    @Schema(description = "姓名（显示名称）", example = "张三")
    private String name;

    @Schema(description = "角色", example = "操作员")
    private String role;

    @Schema(description = "部门", example = "技术部")
    private String dept;

    @Schema(description = "邮箱", example = "zhangsan@example.com")
    private String email;

    @Schema(description = "状态（启用/禁用）", example = "启用")
    private String status;

    @Schema(description = "密码（明文，不传则不修改密码）", example = "123456")
    private String passWord;
}
