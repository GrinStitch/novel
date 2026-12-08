package com.stitch.mynovel.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.http.HtmlUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.stitch.mynovel.domain.enums.BookStatus;
import com.stitch.mynovel.core.common.enums.ErrorCodeEnum;
import com.stitch.mynovel.core.common.exception.BusinessException;
import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.po.*;
import com.stitch.mynovel.domain.vo.*;
import com.stitch.mynovel.mapper.*;
import com.stitch.mynovel.service.IBookService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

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
    private final BookCommentMapper bookCommentMapper;
    private final UserInfoMapper userInfoMapper;

    @Override
    public RestResp<BookCommentVO> getNewestCommentList(Long bookId) {
        // 1.1.查询评论总数
        Long commentTotal = bookCommentMapper.selectCount(new LambdaQueryWrapper<BookComment>()
                .eq(BookComment::getBookId, bookId));
        // 1.2.根据bookId查询评论
        List<BookComment> bookComments = bookCommentMapper.selectList(new LambdaQueryWrapper<BookComment>()
                .eq(BookComment::getBookId, bookId)
                .orderByDesc(BookComment::getCreateTime)
                .last("limit 5"));
        if(CollectionUtil.isEmpty(bookComments)) {
            return RestResp.ok(new BookCommentVO(0, Collections.emptyList()));
        }
        HashSet<Long> userIds = new HashSet<>();
        bookComments.forEach(bookComment -> userIds.add(bookComment.getUserId()));
        // 2.根据userIds查询用户详细信息
        List<UserInfo> userInfos = userInfoMapper.selectBatchIds(userIds);
        if(CollectionUtil.isEmpty(userInfos)) {
            return RestResp.ok(new BookCommentVO(0, Collections.emptyList()));
        }
        // 3.数据处理
        Map<Long, UserInfo> userMap = userInfos.stream().collect(Collectors.toMap(c -> c.getId(), c -> c));
        BookCommentVO vo = new BookCommentVO();
        vo.setCommentTotal(commentTotal.intValue());
        vo.setComments(bookComments
                .stream()
                .map(bookComment -> {
            UserInfo userInfo = userMap.get(bookComment.getUserId());
            if(Objects.isNull(userInfo)) {
                return null;
            }
            return BookCommentVO.CommentInfo.builder()
                    .id(bookComment.getId())
                    .commentContent(bookComment.getCommentContent())
                    .commentUser(userInfo.getNickName() == null ? userInfo.getUsername() : userInfo.getNickName())
                    .commentUserId(bookComment.getUserId())
                    .commentUserPhoto(userInfo.getUserPhoto())
                    .commentTime(bookComment.getCreateTime())
                    .build();
        })
                .filter(Objects::nonNull)
                .collect(Collectors.toList()));
        return RestResp.ok(vo);
    }

    @Override
    public RestResp<List<BookInfoVO>> getBookRecList(Long bookId) {
        // 1.查询当前小说
        BookInfo book = lambdaQuery()
                .eq(BookInfo::getId, bookId)
                .one();
        if(Objects.isNull(book)) {
            throw new BusinessException(ErrorCodeEnum.BOOK_NOT_FOUND);
        }
        // 2.查找同类型小说
        List<BookInfo> pos = lambdaQuery()
                .ne(BookInfo::getId, bookId)
                .eq(BookInfo::getCategoryId, book.getCategoryId())
                .orderByDesc(BookInfo::getVisitCount)
                .orderByDesc(BookInfo::getLastChapterUpdateTime)
                .last("limit 5")
                .list();
        if(CollectionUtil.isEmpty(pos)) {
            return RestResp.ok(Collections.emptyList());
        }
        // 3.查询首章Id
        ArrayList<BookChapter> chapterPOS = new ArrayList<>();
        HashSet<Long> bookIds = new HashSet<>();
        pos.forEach(bookIdSet -> bookIds.add(bookIdSet.getId()));
        for (Long id : bookIds) {
            LambdaQueryWrapper<BookChapter> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BookChapter::getBookId, id)
                            .orderByAsc(BookChapter::getChapterNum)
                                    .last("limit 1");
            BookChapter chapter = bookChapterMapper.selectOne(wrapper);
            if(Objects.nonNull(chapter)) {
                chapterPOS.add(chapter);
            }
        }
        if(CollectionUtil.isEmpty(chapterPOS)) {
            List<BookInfoVO> vos = BeanUtil.copyToList(pos, BookInfoVO.class);
            return RestResp.ok(vos);
        }
        // 4.数据处理
        Map<Long, Long> firstChapterIds = chapterPOS.stream().collect(Collectors.toMap(c -> c.getBookId(), c -> c.getId()));
        List<BookInfoVO> vos = new ArrayList<>(pos.size());
        for (BookInfo po : pos) {
            BookInfoVO vo = BeanUtil.copyProperties(po, BookInfoVO.class);
            vo.setFirstChapterId(firstChapterIds.get(po.getId()));
            vos.add(vo);
        }
        return RestResp.ok(vos);
    }

    @Override
    public RestResp<List<BookRankVO>> getBookUpdateRank() {
        // 1.查询数据库 （更新榜要求：最近7天有章节发布 ）
        List<BookInfo> pos = lambdaQuery()
                .gt(BookInfo::getWordCount, 0)
                .gt(BookInfo::getLastChapterUpdateTime, LocalDateTime.now().minusDays(7L))
                .orderByDesc(BookInfo::getLastChapterUpdateTime)
                .last("limit 30")
                .list();
        if(CollectionUtil.isEmpty(pos)) {
            // 兜底方案
            List<BookInfo> lists = lambdaQuery()
                    .gt(BookInfo::getWordCount, 0)
                    .eq(BookInfo::getBookStatus, BookStatus.ONGOING.getCode())
                    .orderByDesc(BookInfo::getLastChapterUpdateTime)
                    .last("limit 30")
                    .list();
            return RestResp.ok(BeanUtil.copyToList(lists, BookRankVO.class));
        }
        // 2.数据处理
        List<BookRankVO> vos = BeanUtil.copyToList(pos, BookRankVO.class);
        return RestResp.ok(vos);
    }

    @Override
    public RestResp<List<BookRankVO>> getBookNewestRank() {
        // 1.查询数据库（新书的条件：1.字数小于20万 2.最近一周有章节发布）
        List<BookInfo> pos = lambdaQuery()
                .lt(BookInfo::getWordCount, 200000)
                .gt(BookInfo::getWordCount, 10000)
                .gt(BookInfo::getCreateTime, LocalDateTime.now().minusDays(90L))
                .gt(BookInfo::getLastChapterUpdateTime, LocalDateTime.now().minusDays(7L))
                .eq(BookInfo::getBookStatus, BookStatus.ONGOING.getCode())
                .orderByDesc(BookInfo::getCreateTime)
                .last("limit 30")
                .list();
        if(CollectionUtil.isEmpty(pos)) {
            // 兜底方案
            List<BookInfo> lists = lambdaQuery()
                    .gt(BookInfo::getWordCount, 0)
                    .eq(BookInfo::getBookStatus, BookStatus.ONGOING.getCode())
                    .orderByDesc(BookInfo::getCreateTime)
                    .last("limit 30")
                    .list();
            return RestResp.ok(BeanUtil.copyToList(lists, BookRankVO.class));
        }
        // 2.数据处理
        List<BookRankVO> vos = BeanUtil.copyToList(pos, BookRankVO.class);
        return RestResp.ok(vos);
    }

    @Override
    public RestResp<List<BookRankVO>> getBookVisitRank() {
        // 1.查询数据库
        List<BookInfo> list = lambdaQuery()
                .gt(BookInfo::getWordCount, 0)
                .ge(BookInfo::getVisitCount, 0)
                .orderByDesc(BookInfo::getVisitCount)
                .last("limit 30")
                .list();
        if(CollectionUtil.isEmpty(list)) {
            return RestResp.ok(Collections.emptyList());
        }
        // 2.数据处理
        List<BookRankVO> vos = BeanUtil.copyToList(list, BookRankVO.class);
        return RestResp.ok(vos);
    }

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
