package com.stitch.mynovel.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 小说信息
 * </p>
 *
 * @author Stitch
 * @since 2026-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("book_info")
@Builder
@Schema(name = "BookInfo", description = "小说信息")
public class BookInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键", accessMode = Schema.AccessMode.READ_ONLY)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "作品方向;0-男频 1-女频", example = "0",
        allowableValues = {"0", "1"})
    private Integer workDirection;

    @Schema(description = "类别ID", example = "1")
    private Long categoryId;

    @Schema(description = "类别名", example = "玄幻")
    private String categoryName;

    @Schema(description = "小说封面地址", example = "/image/2026/11/24/cover.jpg")
    private String picUrl;

    @Schema(description = "小说名", example = "斗破苍穹")
    private String bookName;

    @Schema(description = "作家id", example = "1234567890")
    private Long authorId;

    @Schema(description = "作家名", example = "天蚕土豆")
    private String authorName;

    @Schema(description = "书籍描述")
    private String bookDesc;

    @Schema(description = "评分;总分:10 ，真实评分 = score/10", example = "85")
    private Integer score;

    @Schema(description = "书籍状态;0-连载中 1-已完结", example = "0",
        allowableValues = {"0", "1"})
    private Integer bookStatus;

    @Schema(description = "点击量", example = "0")
    private Long visitCount;

    @Schema(description = "总字数", example = "0")
    private Integer wordCount;

    @Schema(description = "评论数", example = "0")
    private Integer commentCount;

    @Schema(description = "最新章节ID", example = "0")
    private Long lastChapterId;

    @Schema(description = "最新章节名")
    private String lastChapterName;

    @Schema(description = "最新章节更新时间")
    private LocalDateTime lastChapterUpdateTime;

    @Schema(description = "是否收费;1-收费 0-免费", example = "0",
        allowableValues = {"0", "1"})
    private Integer isVip;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateTime;

}
