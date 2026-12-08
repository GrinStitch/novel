package com.stitch.mynovel.service;

import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.po.BookInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.stitch.mynovel.domain.vo.*;

import java.util.List;

/**
 * <p>
 * 小说信息 服务类
 * </p>
 *
 * @author Stitch
 * @since 2026-11-24
 */
public interface IBookService extends IService<BookInfo> {

    RestResp<List<BookCategoryVO>> getCategoryList(Integer workDirection);

    RestResp<List<BookChapterVO>> getChapterList(Long bookId);

    RestResp<BookContentAboutVO> getChapterContent(Long chapterId);

    RestResp<Long> getPreChapterId(Long chapterId);

    RestResp<Long> getNextChapterId(Long chapterId);


    RestResp<BookInfoVO> getBookInfo(Long id);

    RestResp<Void> addBookVisit(Long bookId);

    RestResp<LastChapterAboutVO> getLastChapterAbout(Long bookId);

    RestResp<List<BookRankVO>> getBookVisitRank();

    RestResp<List<BookRankVO>> getBookNewestRank();


    RestResp<List<BookRankVO>> getBookUpdateRank();

    RestResp<List<BookInfoVO>> getBookRecList(Long bookId);

    RestResp<BookCommentVO> getNewestCommentList(Long bookId);
}
