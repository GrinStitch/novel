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
 * 小说内容
 * </p>
 *
 * @author Stitch
 * @since 2026-11-29
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("book_content")
@Schema(name = "BookContent", description = "小说正文")
public class BookContent implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键", accessMode = Schema.AccessMode.READ_ONLY)
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @Schema(description = "章节ID，对应 book_chapter.id", example = "1445988184596992000")
    private Long chapterId;

    @Schema(description = "章节正文，纯文本；与 book_chapter 是一对一关系",
        example = "夜色如墨，山风卷着碎雪扑在脸上……")
    private String content;

    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createTime;

    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateTime;


}
