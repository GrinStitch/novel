package com.stitch.mynovel.controller.author;


import com.stitch.mynovel.core.common.query.PageDTO;
import com.stitch.mynovel.core.common.query.PageQuery;
import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.dto.require.AuthorRegisterReqDTO;
import com.stitch.mynovel.domain.dto.require.BookAddReqDTO;
import com.stitch.mynovel.domain.dto.require.ChapterAddReqDTO;
import com.stitch.mynovel.domain.dto.require.ChapterContentDTO;
import com.stitch.mynovel.domain.vo.BookChapterVO;
import com.stitch.mynovel.domain.vo.BookInfoVO;
import com.stitch.mynovel.domain.vo.ChapterContentVO;
import com.stitch.mynovel.service.IAuthorService;
import com.stitch.mynovel.service.IBookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 * 作者信息 前端控制器
 * </p>
 *
 * @author Stitch
 * @since 2026-11-24
 */
@RestController
@RequestMapping("/api/author")
@Tag(name = "作家相关接口")
@RequiredArgsConstructor
public class AuthorController {

    private final IAuthorService authorInfoService;
    private final IBookService bookService;


    @PostMapping("/register")
    @Operation(summary = "作家注册")
    public RestResp register(@Valid @RequestBody AuthorRegisterReqDTO dto) {
        return authorInfoService.register(dto);
    }

    @GetMapping("/status")
    @Operation(summary = "获取作家状态")
    public RestResp getAuthorStatus() {
        return authorInfoService.getAuthorStatus();
    }

    @PostMapping("/book")
    @Operation(summary = "添加作品")
    public RestResp addBook(@Valid @RequestBody BookAddReqDTO dto) {
        return authorInfoService.addBook(dto);
    }

    @GetMapping("/books")
    @Operation(summary = "获取作家作品列表")
    public RestResp<PageDTO<BookInfoVO>> pageQueryBooks(@ParameterObject PageQuery query) {
        return authorInfoService.pageQueryBooks(query);
    }

    @PostMapping("/book/chapter/{bookId}")
    @Operation(summary = "添加章节")
    public RestResp<Void> addChapter(@PathVariable Long bookId,
                                     @Valid @RequestBody ChapterAddReqDTO dto) {
        return authorInfoService.addChapter(bookId, dto);
    }

    @GetMapping("/book/chapters/{bookId}")
    @Operation(summary = "分页查询自己的章节列表")
    public RestResp<PageDTO<BookChapterVO>> pageQueryChapter(@PathVariable Long bookId,
                                                             @ParameterObject PageQuery query) {
        return authorInfoService.pageQueryChapter(bookId, query);
    }

    @GetMapping("/book/chapter/{chapterId}")
    @Operation(summary = "查询章节详情")
    public RestResp<ChapterContentVO> getChapterInfo(@PathVariable Long chapterId) {
        return authorInfoService.getChapterInfo(chapterId);
    }

    @PutMapping("/book/chapter/{chapterId}")
    @Operation(summary = "修改章节内容")
    public RestResp<Void> updateChapterContent(@PathVariable Long chapterId,
                                               @Valid @RequestBody ChapterContentDTO dto) {
        return authorInfoService.updateChapterContent(chapterId, dto);
    }

    @DeleteMapping("/book/chapter/{chapterId}")
    @Operation(summary = "删除章节")
    public RestResp<Void> deleteChapter(@PathVariable Long chapterId) {
        return authorInfoService.deleteChapter(chapterId);
    }
}
