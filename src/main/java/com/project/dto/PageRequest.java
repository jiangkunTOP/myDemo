package com.project.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 分页请求参数（遵循规范：page/pageSize）
 *
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
@Schema(description = "分页请求参数")
public class PageRequest {

    @Schema(description = "当前页码", example = "1", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "当前页码不能为空")
    private int pageNum = 1;

    @Schema(description = "每页条数", example = "10", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "每页条数不能为空")
    private int pageSize = 10;

    @Schema(description = "关键字搜索")
    private String keyword;

    @Schema(description = "逻辑删除标记（null=全部，0=未删除，1=已删除）")
    private String scbj;

    /**
     * 获取分页偏移量（MySQL OFFSET用）
     * <p>
     * MyBatis XML中直接使用 #{offset} 传参，避免SQL语法不支持表达式运算的问题。
     *
     * @return 偏移量 (pageNum - 1) * pageSize
     */
    @Schema(hidden = true)
    public int getOffset() {
        return (pageNum - 1) * pageSize;
    }
}
