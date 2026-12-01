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
 * 小说章节
 * </p>
 *
 * @author Stitch
 * @since 2026-11-27
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("book_chapter")
@Schema(name = "BookChapter", description = "小说章节")
public class BookChapter implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键", accessMode = Schema.AccessMode.READ_ONLY)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "小说ID", example = "1431630596354977793")
    private Long bookId;

    @Schema(description = "章节号，同一本书内从 1 开始递增", example = "1")
    private Integer chapterNum;

    @Schema(description = "章节名", example = "第一章 天降异火")
    private String chapterName;

    @Schema(description = "章节字数，由服务端统计后写入", example = "0",
        accessMode = Schema.AccessMode.READ_ONLY)
    private Integer wordCount;

    @Schema(description = "是否收费;1-收费 0-免费", example = "0",
        allowableValues = {"0", "1"})
    private Integer isVip;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateTime;


}
