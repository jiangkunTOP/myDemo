package com.project.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户登录响应VO
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
@Schema(description = "用户登录响应")
public class LoginVO {

    @Schema(description = "JWT Token，后续请求需在Authorization头中携带，格式：Bearer {token}")
    private String token;

    @Schema(description = "用户ID")
    private String userId;

    @Schema(description = "用户名")
    private String userName;

    @Schema(description = "姓名")
    private String name;

    @Schema(description = "角色")
    private String role;
}
