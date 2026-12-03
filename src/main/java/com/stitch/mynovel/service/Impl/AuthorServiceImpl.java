package com.stitch.mynovel.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.stitch.mynovel.core.auth.UserHolder;
import com.stitch.mynovel.core.common.enums.AuthorStatusEnum;
import com.stitch.mynovel.core.common.enums.ErrorCodeEnum;
import com.stitch.mynovel.core.common.exception.BusinessException;
import com.stitch.mynovel.core.common.query.PageDTO;
import com.stitch.mynovel.core.common.query.PageQuery;
import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.dto.require.AuthorRegisterReqDTO;
import com.stitch.mynovel.domain.dto.require.BookAddReqDTO;
import com.stitch.mynovel.domain.dto.require.ChapterAddReqDTO;
import com.stitch.mynovel.domain.dto.require.ChapterContentDTO;
import com.stitch.mynovel.domain.po.AuthorInfo;
import com.stitch.mynovel.domain.po.BookChapter;
import com.stitch.mynovel.domain.po.BookContent;
import com.stitch.mynovel.domain.po.BookInfo;
import com.stitch.mynovel.domain.vo.BookChapterVO;
import com.stitch.mynovel.domain.vo.BookInfoVO;
import com.stitch.mynovel.domain.vo.ChapterContentVO;
import com.stitch.mynovel.mapper.AuthorInfoMapper;
import com.stitch.mynovel.mapper.BookChapterMapper;
import com.stitch.mynovel.mapper.BookContentMapper;
import com.stitch.mynovel.mapper.BookInfoMapper;
import com.stitch.mynovel.service.IAuthorService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 作者信息 服务实现类
 * </p>
 *
 * @author Stitch
 * @since 2026-11-24
 */
@Service
@RequiredArgsConstructor
public class AuthorServiceImpl extends ServiceImpl<AuthorInfoMapper, AuthorInfo> implements IAuthorService {

    private final BookInfoMapper bookInfoMapper;
    private final BookChapterMapper bookChapterMapper;
    private final BookContentMapper bookContentMapper;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public RestResp<Void> deleteChapter(Long chapterId) {
        // 1.校验权限
        AuthorInfo author = authorAccess();
        // 2.根据章节id查询章节信息
        BookChapter chapter = bookChapterMapper.selectById(chapterId);
        if (Objects.isNull(chapter)) {
            return RestResp.ok();
        }
        // 3.判断章节信息中的作者id是否与当前作家的id一致
        BookInfo bookInfo = bookInfoMapper.selectById(chapter.getBookId());
        if (Objects.isNull(bookInfo)) {
            throw new BusinessException(ErrorCodeEnum.BOOK_NOT_FOUND);
        }
        if (!Objects.equals(bookInfo.getAuthorId(), author.getId())) {
            throw new BusinessException(ErrorCodeEnum.USER_UN_AUTH);
        }
        // 4.删除章节信息
        bookChapterMapper.deleteById(chapterId);
        // 5.删除章节内容
        bookContentMapper.delete(new LambdaQueryWrapper<BookContent>().eq(BookContent::getChapterId, chapterId));
        // 6.查看book_info表中最近更新章节是否需要删除
        if (Objects.equals(bookInfo.getLastChapterId(), chapterId)) {
            // 6.1.查询上一个更新的章节
            LambdaQueryWrapper<BookChapter> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(BookChapter::getBookId, chapter.getBookId())
                    .orderByDesc(BookChapter::getChapterNum)
                    .last("limit 1");
            BookChapter preChapter = bookChapterMapper.selectOne(wrapper);
            bookInfo.setLastChapterId(preChapter == null ? 0L : preChapter.getId());
            bookInfo.setLastChapterName(preChapter == null ? "" : preChapter.getChapterName());
            bookInfo.setLastChapterUpdateTime(preChapter == null ? null : preChapter.getUpdateTime());
        }
        // 7.修改小说信息
        bookInfoMapper.update(new LambdaUpdateWrapper<BookInfo>()
                .eq(BookInfo::getId, bookInfo.getId())
                .setSql("word_count = GREATEST(CAST(word_count AS SIGNED) - " + chapter.getWordCount() + ", 0)")
                .set(BookInfo::getLastChapterId, bookInfo.getLastChapterId())
                .set(BookInfo::getLastChapterName, bookInfo.getLastChapterName())
                .set(BookInfo::getLastChapterUpdateTime, bookInfo.getLastChapterUpdateTime())
        );
        return RestResp.ok();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public RestResp<Void> updateChapterContent(Long chapterId, ChapterContentDTO dto) {
        // 1.根据用户id查询作家信息
        authorAccess();
        // 4.修改章节信息
        BookChapter chapter = bookChapterMapper.selectById(chapterId);
        if (Objects.isNull(chapter)) {
            throw new BusinessException(ErrorCodeEnum.BOOK_NOT_FOUND);
        }
        bookChapterMapper.update(new LambdaUpdateWrapper<BookChapter>()
                .eq(BookChapter::getId, chapterId)
                .set(BookChapter::getChapterName, dto.getChapterName())
                .set(BookChapter::getIsVip, dto.getIsVip())
                .set(BookChapter::getUpdateTime, LocalDateTime.now())
                .set(BookChapter::getWordCount, dto.getChapterContent().length())
        );
        // 5.修改章节内容
        BookContent bookContent = new BookContent();
        bookContent.setChapterId(chapterId);
        bookContent.setContent(dto.getChapterContent());
        bookContent.setUpdateTime(LocalDateTime.now());
        bookContentMapper.update(bookContent, new LambdaQueryWrapper<BookContent>().eq(BookContent::getChapterId, chapterId));
        // 6.修改书本字数
        int diff = dto.getChapterContent().length() - chapter.getWordCount();
        if (diff != 0) {
            bookInfoMapper.update(new LambdaUpdateWrapper<BookInfo>()
                    .eq(BookInfo::getId, chapter.getBookId())
                    .setSql("word_count = GREATEST(CAST(word_count AS SIGNED) + " + diff + ", 0)")
            );
        }
        // 7.修改小说最后更新章节信息，如果修改的章节是最新章节
        if (Objects.equals(chapterId, bookInfoMapper.selectById(chapter.getBookId()).getLastChapterId())) {
            bookInfoMapper.update(null, new LambdaUpdateWrapper<BookInfo>()
                    .eq(BookInfo::getId, chapter.getBookId())
                    .set(BookInfo::getLastChapterName, dto.getChapterName())
                    .set(BookInfo::getLastChapterUpdateTime, LocalDateTime.now()));
        }

        return RestResp.ok();
    }

    @Override
    public RestResp<ChapterContentVO> getChapterInfo(Long chapterId) {
        authorAccess();
        // 4.根据章节id查询章节信息
        BookChapter chapter = bookChapterMapper.selectById(chapterId);
        if (Objects.isNull(chapter)) {
            return RestResp.ok(null);
        }
        // 5.根据章节id查询章节内容
        BookContent bookContent = bookContentMapper.selectOne(new LambdaQueryWrapper<BookContent>()
                .eq(BookContent::getChapterId, chapterId));
        if (Objects.isNull(bookContent)) {
            return RestResp.ok(null);
        }
        // 6.返回章节信息
        return RestResp.ok(ChapterContentVO.builder()
                .isVip(chapter.getIsVip())
                .chapterName(chapter.getChapterName())
                .chapterContent(bookContent.getContent())
                .build());
    }

    private AuthorInfo authorAccess() {
        // 1.根据用户id查询作家信息
        Long userId = UserHolder.getUserId();
        AuthorInfo author = lambdaQuery()
                .eq(AuthorInfo::getUserId, userId)
                .one();
        // 2.先判断当前用户是否注册为作家
        if (Objects.isNull(author)) {
            throw new BusinessException(ErrorCodeEnum.USER_UN_AUTH);
        }
        // 3.判断该作家账号状态是否正常
        if (!Objects.equals(author.getStatus(), AuthorStatusEnum.AUTHOR_STATUS_NORMAL.getStatus())) {
            throw new BusinessException(ErrorCodeEnum.AUTHOR_PUBLISH);
        }
        return author;
    }

    @Override
    public RestResp<PageDTO<BookChapterVO>> pageQueryChapter(Long bookId, PageQuery query) {
        // 1.根据用户id查询作家信息
        Long userId = UserHolder.getUserId();
        AuthorInfo author = lambdaQuery()
                .eq(AuthorInfo::getUserId, userId)
                .one();
        // 2.先判断当前用户是否注册为作家
        if (Objects.isNull(author)) {
            throw new BusinessException(ErrorCodeEnum.USER_UN_AUTH);
        }
        // 3.分页查询数据
        Page<BookChapter> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<BookChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookChapter::getBookId, bookId)
                .orderByAsc(BookChapter::getChapterNum);
        Page<BookChapter> pageRes = bookChapterMapper.selectPage(page, wrapper);
        List<BookChapter> pos = pageRes.getRecords();
        if (CollectionUtil.isEmpty(pos)) {
            return RestResp.ok(PageDTO.empty(page));
        }
        // 4.处理返回结果
        List<BookChapterVO> bookChapterVOS = new ArrayList<>(pos.size());
        for (BookChapter po : pos) {
            BookChapterVO vo = BeanUtil.copyProperties(po, BookChapterVO.class);
            vo.setChapterUpdateTime(po.getUpdateTime());
            vo.setChapterWordCount(po.getWordCount());
            bookChapterVOS.add(vo);
        }
        return RestResp.ok(PageDTO.of(pageRes, bookChapterVOS));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RestResp<Void> addChapter(Long bookId, ChapterAddReqDTO dto) {
        // 1.根据用户id查询作家信息
        AuthorInfo author = authorAccess();
        BookInfo book = bookInfoMapper.selectById(bookId);
        if (Objects.isNull(book)) {
            throw new BusinessException(ErrorCodeEnum.BOOK_NOT_FOUND);   // 或 A3001
        }
        if (!Objects.equals(book.getAuthorId(), author.getId())) {
            throw new BusinessException(ErrorCodeEnum.USER_UN_AUTH);     // A0301
        }
        // 4.查询章节号
        LambdaQueryWrapper<BookChapter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookChapter::getBookId, bookId)
                .orderByDesc(BookChapter::getChapterNum)
                .last("LIMIT 1");
        BookChapter po = bookChapterMapper.selectOne(wrapper);
        Integer chapterNum = po == null ? 1 : po.getChapterNum() + 1;
        // 5.保存章节信息到数据库
        BookChapter chapter = BeanUtil.copyProperties(dto, BookChapter.class);
        chapter.setBookId(bookId);
        chapter.setChapterNum(chapterNum);
        chapter.setWordCount(dto.getChapterContent().length());
        bookChapterMapper.insert(chapter);
        // 6.保存章节内容
        BookContent bookContent = new BookContent();
        bookContent.setChapterId(chapter.getId());
        bookContent.setContent(dto.getChapterContent());
        bookContentMapper.insert(bookContent);
        // 7.修改作品最新章节信息
/*        bookInfoMapper.updateById(BookInfo.builder()
                .id(bookId)
                .wordCount(book.getWordCount() + chapter.getWordCount())
                .lastChapterId(chapter.getId())
                .lastChapterUpdateTime(LocalDateTime.now())
                .lastChapterName(chapter.getChapterName())
                .build());*/
        bookInfoMapper.update(new LambdaUpdateWrapper<BookInfo>()
                .eq(BookInfo::getId, bookId)
                .setSql("word_count = word_count + " + chapter.getWordCount())
                .set(BookInfo::getLastChapterId, chapter.getId())
                .set(BookInfo::getLastChapterUpdateTime, LocalDateTime.now())
                .set(BookInfo::getLastChapterName, chapter.getChapterName())
        );
        return RestResp.ok();
    }

    @Override
    public RestResp register(AuthorRegisterReqDTO dto) {
        // 校验该用户是否已注册为作家
        // 1.根据用户id查询作家信息
        Long userId = UserHolder.getUserId();
        AuthorInfo author = lambdaQuery()
                .eq(AuthorInfo::getUserId, userId)
                .one();
        // 2.先判断当前用户是否注册为作家
        if (!Objects.isNull(author)) {
            throw new BusinessException(ErrorCodeEnum.USER_REGISTER_ERROR);
        }
        // 保存作家注册信息
        AuthorInfo authorInfo = new AuthorInfo();
        authorInfo.setUserId(UserHolder.getUserId());
        authorInfo.setChatAccount(dto.getChatAccount());
        authorInfo.setEmail(dto.getEmail());
        authorInfo.setInviteCode("0");
        authorInfo.setTelPhone(dto.getTelPhone());
        authorInfo.setPenName(dto.getPenName());
        authorInfo.setWorkDirection(dto.getWorkDirection());
        authorInfo.setCreateTime(LocalDateTime.now());
        authorInfo.setUpdateTime(LocalDateTime.now());
        save(authorInfo);
        return RestResp.ok();
    }

    @Override
    public RestResp getAuthorStatus() {
        // 1.获取当前用户id
        Long userId = UserHolder.getUserId();
        // 2.判断当前用户是否注册为作家
        AuthorInfo author = lambdaQuery()
                .eq(AuthorInfo::getUserId, userId)
                .one();
        // 3.返回状态信息 null：未注册，0: 正常 1：禁用
        return RestResp.ok(Objects.isNull(author) ? null : author.getStatus());
    }

    @Override
    public RestResp addBook(BookAddReqDTO dto) {
        // 1.根据用户id查询作家信息
        AuthorInfo author = authorAccess();
        // 4.判断小说名是否已存在
        LambdaQueryWrapper<BookInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookInfo::getBookName, dto.getBookName());
        BookInfo book = bookInfoMapper.selectOne(wrapper);
        if (Objects.nonNull(book)) {
            throw new BusinessException(ErrorCodeEnum.AUTHOR_BOOK_NAME_EXIST);
        }
        // 5.添加作品
        BookInfo bookInfo = BeanUtil.copyProperties(dto, BookInfo.class);
        bookInfo.setAuthorId(author.getId());
        bookInfo.setAuthorName(author.getPenName());
        bookInfoMapper.insert(bookInfo);
        return RestResp.ok();
    }

    @Override
    public RestResp<PageDTO<BookInfoVO>> pageQueryBooks(PageQuery query) {
        // 1.获取当前用户id
        Long userId = UserHolder.getUserId();
        // 2.根据用户id查询作家信息
        AuthorInfo author = lambdaQuery()
                .eq(AuthorInfo::getUserId, userId)
                .one();
        if (Objects.isNull(author)) {
            throw new BusinessException(ErrorCodeEnum.AUTHOR_PUBLISH);
        }
        // 3.根据作家id查询其作品列表
        LambdaQueryWrapper<BookInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(BookInfo::getAuthorId, author.getId());
        Page<BookInfo> page = new Page<>(query.getPageNum(), query.getPageSize());
        IPage<BookInfo> res = bookInfoMapper.selectPage(page, wrapper);
        List<BookInfo> books = res.getRecords();
        if (books.isEmpty()) {
            return RestResp.ok(PageDTO.empty(page));
        }
        // 4.处理返回结果
        List<BookInfoVO> bookInfoVOS = BeanUtil.copyToList(books, BookInfoVO.class);
        // 4.1.获取所有书本的id
        Set<Long> bookIds = new HashSet<>(books.size());
        books.forEach(book -> bookIds.add(book.getId()));
        // 4.2.查询首章节id
        QueryWrapper<BookChapter> chapterWrapper = new QueryWrapper<>();
        chapterWrapper
                .select("book_id", "MIN(id) AS id")
                .in("book_id", bookIds)
                .groupBy("book_id");
        List<BookChapter> chapters = bookChapterMapper.selectList(chapterWrapper);
        if (CollectionUtil.isEmpty(chapters)) {
            return RestResp.ok(PageDTO.of(page, bookInfoVOS));
        }
        // 4.3.将首章节id设置到书本信息中
        Map<Long, Long> c = chapters.stream().collect(Collectors.toMap(BookChapter::getBookId, BookChapter::getId));
        for (BookInfoVO vo : bookInfoVOS) {
            vo.setFirstChapterId(c.get(vo.getId()));
        }
        return RestResp.ok(PageDTO.of(page, bookInfoVOS));
    }
}
