package com.stitch.mynovel.service.Impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.po.BookInfo;
import com.stitch.mynovel.domain.po.HomeBook;
import com.stitch.mynovel.domain.vo.HomeBookVO;
import com.stitch.mynovel.mapper.BookInfoMapper;
import com.stitch.mynovel.mapper.HomeBookMapper;
import com.stitch.mynovel.service.IHomeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 小说推荐 服务实现类
 * </p>
 *
 * @author Stitch
 * @since 2026-12-07
 */
@Service
@RequiredArgsConstructor
public class HomeServiceImpl extends ServiceImpl<HomeBookMapper, HomeBook> implements IHomeService {

    private final HomeBookMapper homeBookMapper;
    private final BookInfoMapper bookInfoMapper;

    @Override
    public RestResp<List<HomeBookVO>> getHomeBooks() {
        // 1.查询home_book数据
        List<HomeBook> homeBooks = homeBookMapper
                .selectList(new LambdaQueryWrapper<HomeBook>().orderByAsc(HomeBook::getSort));
        if(CollectionUtil.isEmpty(homeBooks)) {
            return RestResp.ok(Collections.emptyList());
        }
        // 2.查询小说相关信息
        HashSet<Long> bookIds = new HashSet<>();
        homeBooks.forEach(homeBook -> bookIds.add(homeBook.getBookId()));
        List<BookInfo> bookInfos = bookInfoMapper.selectBatchIds(bookIds);
        if(CollectionUtil.isEmpty(bookInfos)) {
            return RestResp.ok(Collections.emptyList());
        }
        // 3.数据处理：将po转vo，并且补充book_info相关数据
        Map<Long, BookInfo> bookInfoMap = bookInfos
                .stream()
                .collect(Collectors.toMap(c -> c.getId(), c -> c));
        List<HomeBookVO> vos = new ArrayList<HomeBookVO>();
        for (HomeBook homeBook : homeBooks) {
            // 3.1 创建vo
            BookInfo bookInfo = bookInfoMap.get(homeBook.getBookId());
            if(Objects.isNull(bookInfo)) {
                continue;
            }
            HomeBookVO vo = BeanUtil.copyProperties(homeBook, HomeBookVO.class);
            // 3.2 补充book_info相关数据
            vo.setBookName(bookInfo.getBookName());
            vo.setAuthorName(bookInfo.getAuthorName());
            vo.setBookDesc(bookInfo.getBookDesc());
            vo.setPicUrl(bookInfo.getPicUrl());
            vos.add(vo);
        }
        return RestResp.ok(vos);
    }
}
