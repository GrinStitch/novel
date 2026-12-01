package com.stitch.mynovel.core.common.query;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分页请求数据格式封装，所有分页请求的Dto类都应继承该类
 *
 * @author xiongxiaoyang
 * @date 2022/5/11
 */
@Data
@Schema(name = "PageQuery", description = "分页请求参数")
public class PageQuery {

    /**
     * 请求页码，默认第 1 页
     */
    @Schema(description = "请求页码，从 1 开始，默认 1", example = "1",
        defaultValue = "1", minimum = "1")
    private int pageNum = 1;

    /**
     * 每页大小，默认每页 10 条
     */
    @Schema(description = "每页大小，默认 10，建议不超过 100", example = "10",
        defaultValue = "10", minimum = "1", maximum = "100")
    private int pageSize = 10;

    /**
     * 是否查询所有，默认不查所有 为 true 时，pageNum 和 pageSize 无效
     */
    @Schema(description = "是否查询所有；为 true 时 pageNum 和 pageSize 无效", hidden = true)
    private boolean fetchAll = false;

    /**
     * 排序字段
     */
    @Schema(description = "排序字段（须在允许的白名单内），如 createTime", example = "createTime")
    private String sort;

    /**
     * 排序方式
     */
    @Schema(description = "排序方式：asc-升序，desc-降序，默认 desc", example = "desc",
        defaultValue = "desc", allowableValues = {"asc", "desc"})
    private String order;

}
