package com.stitch.mynovel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LastChapterAboutVO {

    @Schema(description = "章节信息")
    private BookChapterVO chapterInfo;

    @Schema(description = "章节总数")
    private Integer chapterTotal;

    @Schema(description = "最新章节内容概要")
    private String contentSummary;
}
