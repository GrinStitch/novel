package com.stitch.mynovel.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import com.stitch.mynovel.domain.enums.HomeBookTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 小说推荐
 * </p>
 *
 * @author Stitch
 * @since 2026-12-07
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("home_book")
@Schema(name = "HomeBook", description = "小说推荐")
public class HomeBook implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键", accessMode = Schema.AccessMode.READ_ONLY)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "推荐类型;0-轮播图 1-顶部栏 2-本周强推 3-热门推荐 4-精品推荐", example = "0",
        allowableValues = {"0", "1", "2", "3", "4"})
    private HomeBookTypeEnum type;

    @Schema(description = "推荐排序;默认值:0", example = "0")
    private Integer sort;

    @Schema(description = "推荐小说ID", example = "1234567890")
    private Long bookId;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateTime;


}
