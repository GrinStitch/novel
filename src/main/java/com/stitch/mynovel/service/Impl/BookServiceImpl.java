package com.stitch.mynovel.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.po.BookCategory;
import com.stitch.mynovel.domain.po.BookChapter;
import com.stitch.mynovel.domain.po.BookContent;
import com.stitch.mynovel.domain.po.BookInfo;
import com.stitch.mynovel.domain.vo.BookCategoryVO;
import com.stitch.mynovel.domain.vo.BookChapterVO;
import com.stitch.mynovel.domain.vo.BookContentAboutVO;
import com.stitch.mynovel.domain.vo.BookInfoVO;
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
        BookChapter chapter = bookChapterMapper.selectOne(new LambdaQueryWrapper<BookChapter>().eq(BookChapter::getId, chapterId));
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
        return RestResp.ok(
                BookContentAboutVO.builder()
                        .bookInfo(BeanUtil.copyProperties(bookInfo, BookInfoVO.class))
                        .chapterInfo(BeanUtil.copyProperties(chapter, BookChapterVO.class))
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
