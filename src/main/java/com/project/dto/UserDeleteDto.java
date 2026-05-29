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
public class UserDeleteDto {

    @NotNull(message = "用户ID不能为空")
    @Schema(description = "用户ID", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    private String id;

}
