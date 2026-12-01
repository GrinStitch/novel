package com.stitch.mynovel.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 小说类别
 * </p>
 *
 * @author Stitch
 * @since 2026-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("book_category")
@Schema(name = "BookCategory", description = "小说类别")
public class BookCategory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键", accessMode = Schema.AccessMode.READ_ONLY)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "作品方向;0-男频 1-女频", example = "0",
        allowableValues = {"0", "1"})
    private Integer workDirection;

    @Schema(description = "类别名", example = "玄幻")
    private String name;

    @Schema(description = "排序", example = "0", defaultValue = "0")
    private Integer sort;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateTime;


}
