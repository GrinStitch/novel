package com.stitch.mynovel.domain.dto.require;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

/**
 * 章节发布 请求DTO
 *
 * @author xiongxiaoyang
 * @date 2022/5/23
 */
@Data
@Schema(description = "章节发布请求参数")
public class ChapterAddReqDTO {

    /**
     * 小说ID
     * <p>来自路径参数 {@code /author/book/chapter/{bookId}}，由 Controller 写入 DTO，请求体里不用传。</p>
     */
    @Schema(description = "小说ID。由路径参数 bookId 提供，Controller 会覆盖请求体里的值，请求体不需要传", hidden = true)
    private Long bookId;

    /**
     * 章节名
     */
    @NotBlank
    @Schema(description = "章节名，不能为空", required = true, maxLength = 100,
        example = "第一章 天降异火")
    private String chapterName;

    /**
     * 章节内容
     */
    @Schema(description = "章节正文，纯文本，至少 10 字", required = true, minLength = 10,
        example = "夜色如墨，山风卷着碎雪扑在脸上，他握紧了手里那柄断刀……")
    @NotBlank
    @Length(min = 10)
    private String chapterContent;

    /**
     * 是否收费;1-收费 0-免费
     */
    @Schema(description = "是否收费：0-免费，1-收费（本期未做购买校验，统一传 0）", required = true,
        allowableValues = {"0", "1"}, defaultValue = "0", example = "0")
    @NotNull
    private Integer isVip;

}
