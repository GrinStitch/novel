package com.stitch.mynovel;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.stitch.mynovel.domain.po.BookContent;
import com.stitch.mynovel.mapper.BookContentMapper;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@SpringBootTest
public class ShardingSphereTset {

    @Autowired
    private BookContentMapper contentMapper;

    @Test
    void bookContentTest() {
        BookContent bookContent = new BookContent();
        bookContent.setChapterId(2127322759947218987L);
        bookContent.setContent("This is a test content...............");
        contentMapper.insert(bookContent);
    }

    @Test
    void queryBookContentTest() {
        BookContent bookContent = contentMapper.selectOne(new LambdaQueryWrapper<BookContent>()
                .eq(BookContent::getChapterId, 2127322759947218987L));
        System.out.println(bookContent);
        log.info("bookContent: {}", bookContent);
        contentMapper.deleteById(bookContent.getId());
    }

    @Test
    void shardingTest() {
        List<BookContent> bookContents = contentMapper.selectList(new LambdaQueryWrapper<BookContent>()
                .orderByDesc(BookContent::getId));
        bookContents.forEach(bookContent -> log.info("bookContent: {}", bookContent));
        log.info("bookContents的大小: {}", bookContents.size());
    }

    @Test
    void shardingPageTest() {
        ArrayList<BookContent> list = new ArrayList<>();
        for(int i = 0; i < 100; i++) {
            log.info("当前页码: {}", i);
            Page<BookContent> page = new Page<>(i, 10);
            Page<BookContent> selectPage = contentMapper.selectPage(page, new LambdaQueryWrapper<BookContent>());
            List<BookContent> bookContents = selectPage.getRecords();
            bookContents.forEach(bookContent -> log.info("bookContent: {}", bookContent));
            list.addAll(bookContents);
        }
        log.info("list的大小: {}", list.size());
    }
}
