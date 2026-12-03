package com.stitch.mynovel.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HtmlUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.stitch.mynovel.core.common.enums.ErrorCodeEnum;
import com.stitch.mynovel.core.common.exception.BusinessException;
import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.po.BookCategory;
import com.stitch.mynovel.domain.po.BookChapter;
import com.stitch.mynovel.domain.po.BookContent;
import com.stitch.mynovel.domain.po.BookInfo;
import com.stitch.mynovel.domain.vo.*;
import com.stitch.mynovel.mapper.BookCategoryMapper;
import com.stitch.mynovel.mapper.BookChapterMapper;
import com.stitch.mynovel.mapper.BookContentMapper;
import com.stitch.mynovel.mapper.BookInfoMapper;
import com.stitch.mynovel.service.IBookService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 小说信息 服务实现类
 * </p>
 *
 * @author Stitch
 * @since 2026-11-24
 */
@Service
@RequiredArgsConstructor
public class BookServiceImpl extends ServiceImpl<BookInfoMapper, BookInfo> implements IBookService {

    private final BookCategoryMapper bookCategoryMapper;
    private final BookChapterMapper bookChapterMapper;
    private final BookContentMapper bookContentMapper;

    @Override
    public RestResp<LastChapterAboutVO> getLastChapterAbout(Long bookId) {
        // 1.查询最新章节信息
        LambdaQueryWrapper<BookChapter> wrapper = new LambdaQueryWrapper<BookChapter>()
                .eq(BookChapter::getBookId, bookId)
                .orderByDesc(BookChapter::getChapterNum)
                .last("limit 1");
        BookChapter chapter = bookChapterMapper.selectOne(wrapper);
        if(Objects.isNull(chapter)) {
            return RestResp.ok(LastChapterAboutVO.builder().chapterTotal(0).contentSummary("").build());
        }
        // 2.查询章节内容
        BookContent content = bookContentMapper.selectOne(new LambdaQueryWrapper<BookContent>()
                .eq(BookContent::getChapterId, chapter.getId()));
        // 3.查询章节总数
        Long chapterTotal = bookChapterMapper.selectCount(new LambdaQueryWrapper<BookChapter>()
                .eq(BookChapter::getBookId, bookId));
        BookChapterVO chapterVO = BeanUtil.copyProperties(chapter, BookChapterVO.class);
        chapterVO.setChapterWordCount(chapter.getWordCount());
        chapterVO.setChapterUpdateTime(chapter.getUpdateTime());
        // 4.处理章节内容概要 要求：不超过30个字符, 并且洗去HTML标签
        String text = HtmlUtil.cleanHtmlTag(content.getContent())
                .replaceAll("\\s+", " ").trim();// cn.hutool.http.HtmlUtil
        String summary = text.length() > 30 ? text.substring(0, 30) : text;
        return RestResp.ok(
                LastChapterAboutVO.builder()
                        .chapterInfo(chapterVO)
                        .chapterTotal(chapterTotal.intValue())
                        .contentSummary(summary)
                        .build()
        );
    }

    @Override
    public RestResp<Void> addBookVisit(Long bookId) {
        lambdaUpdate().eq(BookInfo::getId, bookId)
                .setSql("visit_count = visit_count + 1")
                .update();
        return RestResp.ok();
    }

    @Override
    public RestResp<BookInfoVO> getBookInfo(Long id) {
        // 1.查询书本信息
        BookInfo book = lambdaQuery()
                .eq(BookInfo::getId, id)
                .one();
        if(Objects.isNull(book)) {
            throw new BusinessException(ErrorCodeEnum.BOOK_NOT_FOUND);
        }
        // 2.查询首章信息
        LambdaQueryWrapper<BookChapter> wrapper = new LambdaQueryWrapper<BookChapter>()
                .eq(BookChapter::getBookId, id)
                .orderByAsc(BookChapter::getChapterNum)
                .last("limit 1");
        BookChapter chapter = bookChapterMapper.selectOne(wrapper);
        // 3.数据处理
        BookInfoVO vo = BeanUtil.copyProperties(book, BookInfoVO.class);
        if(Objects.nonNull(chapter)) {
            vo.setFirstChapterId(chapter.getId());
        }
        return RestResp.ok(vo);
    }

    @Override
    public RestResp<Long> getPreChapterId(Long chapterId) {
        // 1.查询当前章节信息
        BookChapter chapter = bookChapterMapper.selectOne(new LambdaQueryWrapper<BookChapter>().eq(BookChapter::getId, chapterId));
        // 2.查询上一章信息
        BookChapter preChapter = bookChapterMapper.selectOne(new LambdaQueryWrapper<BookChapter>()
                .eq(BookChapter::getBookId, chapter.getBookId())
                .lt(BookChapter::getChapterNum, chapter.getChapterNum())
                .orderByDesc(BookChapter::getChapterNum)
                .last("limit 1"));
        return RestResp.ok(preChapter == null ? null : preChapter.getId());
    }

    @Override
    public RestResp<Long> getNextChapterId(Long chapterId) {
        // 1.查询当前章节信息
        BookChapter chapter = bookChapterMapper.selectOne(new LambdaQueryWrapper<BookChapter>().eq(BookChapter::getId, chapterId));
        // 2.查询下一章信息
        BookChapter nextChapter = bookChapterMapper.selectOne(new LambdaQueryWrapper<BookChapter>()
                .eq(BookChapter::getBookId, chapter.getBookId())
                .gt(BookChapter::getChapterNum, chapter.getChapterNum())
                .orderByAsc(BookChapter::getChapterNum)
                .last("limit 1"));
        return RestResp.ok(nextChapter == null ? null : nextChapter.getId());
    }

    @Override
    public RestResp<BookContentAboutVO> getChapterContent(Long chapterId) {
        // 1.查询章节信息
        BookChapter chapter = bookChapterMapper.selectOne(new LambdaQueryWrapper<BookChapter>()
                .eq(BookChapter::getId, chapterId));
        if(Objects.isNull(chapter)) {
            return RestResp.ok(null);
        }
        // 2.查询小说信息
        BookInfo bookInfo = baseMapper.selectOne(new LambdaQueryWrapper<BookInfo>().eq(BookInfo::getId, chapter.getBookId()));
        // 3.查询章节信息
        BookContent bookContent = bookContentMapper.selectOne(new LambdaQueryWrapper<BookContent>()
                .eq(BookContent::getChapterId, chapterId));
        if(Objects.isNull(bookContent)) {
            return RestResp.ok(null);
        }
        // 4.数据处理
        BookChapterVO chapterVO = BeanUtil.copyProperties(chapter, BookChapterVO.class);
        chapterVO.setChapterWordCount(chapter.getWordCount());
        chapterVO.setChapterUpdateTime(chapter.getUpdateTime());
        return RestResp.ok(
                BookContentAboutVO.builder()
                        .bookInfo(BeanUtil.copyProperties(bookInfo, BookInfoVO.class))
                        .chapterInfo(chapterVO)
                        .bookContent(bookContent.getContent())
                        .build()
        );
    }

    @Override
    public RestResp<List<BookChapterVO>> getChapterList(Long bookId) {
        // 1.查询数据
        LambdaQueryWrapper<BookChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookChapter::getBookId, bookId)
                .orderByAsc(BookChapter::getChapterNum);
        List<BookChapter> chapters = bookChapterMapper.selectList(wrapper);
        // 2.数据处理
        if(CollectionUtil.isEmpty(chapters)) {
            return RestResp.ok(Collections.emptyList());
        }
        List<BookChapterVO> list = new ArrayList<>(chapters.size());
        for (BookChapter chapter : chapters) {
            BookChapterVO vo = BeanUtil.copyProperties(chapter, BookChapterVO.class);
            vo.setChapterWordCount(chapter.getWordCount());
            vo.setChapterUpdateTime(chapter.getUpdateTime());
            list.add(vo);
        }
        return RestResp.ok(list);
    }

    @Override
    public RestResp<List<BookCategoryVO>> getCategoryList(Integer workDirection) {
        // 1.查询数据
        LambdaQueryWrapper<BookCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookCategory::getWorkDirection, workDirection);
        List<BookCategory> list = bookCategoryMapper.selectList(wrapper);
        if(CollectionUtil.isEmpty(list)) {
            return RestResp.ok(Collections.emptyList());
        }
        // 2.数据处理
        List<BookCategoryVO> vos = BeanUtil.copyToList(list, BookCategoryVO.class);
        return RestResp.ok(vos);
    }
}
