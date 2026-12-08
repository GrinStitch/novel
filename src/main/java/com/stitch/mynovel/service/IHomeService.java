package com.stitch.mynovel.service;

import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.po.HomeBook;
import com.baomidou.mybatisplus.extension.service.IService;
import com.stitch.mynovel.domain.vo.HomeBookVO;

import java.util.List;

/**
 * <p>
 * 小说推荐 服务类
 * </p>
 *
 * @author Stitch
 * @since 2026-12-07
 */
public interface IHomeService extends IService<HomeBook> {

    RestResp<List<HomeBookVO>> getHomeBooks();

}
