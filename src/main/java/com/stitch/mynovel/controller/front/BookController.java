package com.stitch.mynovel.controller.front;


import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.vo.*;
import com.stitch.mynovel.service.IBookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 * 小说信息 前端控制器
 * </p>
 *
 * @author Stitch
 * @since 2026-11-24
 */
@RestController
@RequestMapping("/api/front/book")
@RequiredArgsConstructor
@Tag(name = "小说相关接口")
public class BookController {

    private final IBookService bookService;

    @GetMapping("/category/list")
    @Operation(summary = "获取小说分类列表")
    public RestResp<List<BookCategoryVO>> getCategoryList(@RequestParam Integer workDirection) {
        return bookService.getCategoryList(workDirection);
    }

    @GetMapping("/chapter/list")
    @Operation(summary = "获取小说章节列表")
    public RestResp<List<BookChapterVO>> getChapterList(@RequestParam Long bookId) {
        return bookService.getChapterList(bookId);
    }

    @GetMapping("/content/{chapterId}")
    @Operation(summary = "获取小说章节内容")
    public RestResp<BookContentAboutVO> getChapterContent(@PathVariable("chapterId") Long chapterId) {
        return bookService.getChapterContent(chapterId);
    }

    @GetMapping("/pre_chapter_id/{chapterId}")
    @Operation(summary = "获取上一章的章节ID")
    public RestResp<Long> getPreChapterId(@PathVariable("chapterId") Long chapterId) {
        return bookService.getPreChapterId(chapterId);
    }

    @GetMapping("/next_chapter_id/{chapterId}")
    @Operation(summary = "获取下一章的章节ID")
    public RestResp<Long> getNextChapterId(@PathVariable("chapterId") Long chapterId) {
        return bookService.getNextChapterId(chapterId);
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取小说详情")
    public RestResp<BookInfoVO> getBookInfo(@PathVariable("id") Long id) {
        return bookService.getBookInfo(id);
    }

    @PostMapping("/visit")
    @Operation(summary = "增加小说点击量")
    public RestResp<Void> addBookVisit(@RequestParam Long bookId) {
        return bookService.addBookVisit(bookId);
    }

    @GetMapping("/last_chapter/about")
    @Operation(summary = "获取最新章节摘要")
    public RestResp<LastChapterAboutVO> getLastChapterAbout(Long bookId) {
        return bookService.getLastChapterAbout(bookId);
    }

    @GetMapping("/visit_rank")
    @Operation(summary = "获取小说点击量排名")
    public RestResp<List<BookRankVO>> getBookVisitRank() {
        return bookService.getBookVisitRank();
    }

    @GetMapping("/newest_rank")
    @Operation(summary = "获取新书榜排名")
    public RestResp<List<BookRankVO>> getBookNewestRank() {
        return bookService.getBookNewestRank();
    }

    @GetMapping("/update_rank")
    @Operation(summary = "获取更新榜排名")
    public RestResp<List<BookRankVO>> getBookUpdateRank() {
        return bookService.getBookUpdateRank();
    }

    @GetMapping("/rec_list")
    @Operation(summary = "获取同类型推荐小说列表")
    public RestResp<List<BookInfoVO>> getBookRecList(@RequestParam Long bookId) {
        return bookService.getBookRecList(bookId);
    }

    @GetMapping("/comment/newest_list")
    @Operation(summary = "获取最新评论列表")
    public RestResp<BookCommentVO> getNewestCommentList(@RequestParam Long bookId) {
        return bookService.getNewestCommentList(bookId);
    }
}
