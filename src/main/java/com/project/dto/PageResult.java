package com.project.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 分页返回对象（遵循规范：list/page/pageSize/total）
 *
 * @param <T> 列表数据类型
 * @author 酸奶队长
 * @date 2026/5/28
 */
@Data
@Schema(description = "分页返回对象")
public class PageResult<T> implements Serializable {

    @Schema(description = "总记录数")
    private long total;

    @Schema(description = "当前页数据列表（允许为空数组，不允许为null）")
    private List<T> records;

    @Schema(description = "当前页码，从1开始")
    private int page;

    @Schema(description = "每页条数")
    private int pageSize;

    public PageResult() {}

    /**
     * 构造分页结果
     *
     * @param total    总记录数
     * @param records  当前页数据
     * @param page     当前页码
     * @param pageSize 每页条数
     */
    public PageResult(long total, List<T> records, int page, int pageSize) {
        this.total = total;
        this.records = records;
        this.page = page;
        this.pageSize = pageSize;
    }
}
