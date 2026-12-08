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
 * 小说评论
 * </p>
 *
 * @author Stitch
 * @since 2026-12-07
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("book_comment")
@Schema(name = "BookComment", description = "小说评论")
public class BookComment implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键", accessMode = Schema.AccessMode.READ_ONLY)
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @Schema(description = "评论小说ID", example = "1234567890")
    private Long bookId;

    @Schema(description = "评论用户ID", example = "1234567890")
    private Long userId;

    @Schema(description = "评价内容")
    private String commentContent;

    @Schema(description = "回复数量;默认值:0", example = "0")
    private Integer replyCount;

    @Schema(description = "审核状态;0-待审核 1-审核通过 2-审核不通过;默认值:0", example = "0",
        allowableValues = {"0", "1", "2"})
    private Integer auditStatus;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateTime;


}
