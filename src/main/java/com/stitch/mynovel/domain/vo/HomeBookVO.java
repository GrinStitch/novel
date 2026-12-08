package com.stitch.mynovel.domain.vo;

import com.stitch.mynovel.domain.enums.HomeBookTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class HomeBookVO {
    @Schema(description = "推荐类型")
    private HomeBookTypeEnum type;

    @Schema(description = "小说ID")
    private Long bookId;

    @Schema(description = "封面地址")
    private String picUrl;

    @Schema(description = "小说名")
    private String bookName;

    @Schema(description = "作家名")
    private String authorName;

    @Schema(description = "小说简介")
    private String bookDesc;
}
