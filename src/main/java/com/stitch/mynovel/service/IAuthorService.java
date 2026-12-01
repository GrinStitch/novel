package com.stitch.mynovel.service;

import com.stitch.mynovel.core.common.query.PageDTO;
import com.stitch.mynovel.core.common.query.PageQuery;
import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.dto.require.AuthorRegisterReqDTO;
import com.stitch.mynovel.domain.dto.require.BookAddReqDTO;
import com.stitch.mynovel.domain.dto.require.ChapterAddReqDTO;
import com.stitch.mynovel.domain.dto.require.ChapterContentDTO;
import com.stitch.mynovel.domain.po.AuthorInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.stitch.mynovel.domain.vo.BookChapterVO;
import com.stitch.mynovel.domain.vo.BookInfoVO;
import com.stitch.mynovel.domain.vo.ChapterContentVO;
import jakarta.validation.Valid;

/**
 * <p>
 * 作者信息 服务类
 * </p>
 *
 * @author Stitch
 * @since 2026-11-24
 */
public interface IAuthorService extends IService<AuthorInfo> {

    RestResp register(@Valid AuthorRegisterReqDTO dto);

    RestResp getAuthorStatus();

    RestResp addBook(@Valid BookAddReqDTO dto);

    RestResp<PageDTO<BookInfoVO>> pageQueryBooks(PageQuery query);

    RestResp<Void> addChapter(Long bookId, @Valid ChapterAddReqDTO dto);

    RestResp<PageDTO<BookChapterVO>> pageQueryChapter(Long bookId, PageQuery query);

    RestResp<ChapterContentVO> getChapterInfo(Long chapterId);

    RestResp<Void> updateChapterContent(Long chapterId, @Valid ChapterContentDTO dto);

    RestResp<Void> deleteChapter(Long chapterId);
}
