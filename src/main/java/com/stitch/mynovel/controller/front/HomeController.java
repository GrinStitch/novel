package com.stitch.mynovel.controller.front;


import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.vo.HomeBookVO;
import com.stitch.mynovel.service.IHomeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * 小说推荐 前端控制器
 * </p>
 *
 * @author Stitch
 * @since 2026-12-07
 */
@RestController
@RequestMapping("/api/front/home")
@RequiredArgsConstructor
@Tag(name = "推荐相关接口")
public class HomeController {

    private final IHomeService homeBookService;

    @GetMapping("/books")
    @Operation(summary = "获取首页书籍列表")
    public RestResp<List<HomeBookVO>> getHomeBooks() {
        return homeBookService.getHomeBooks();
    }

}
