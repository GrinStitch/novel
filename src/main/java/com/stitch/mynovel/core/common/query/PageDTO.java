package com.stitch.mynovel.core.common.query;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.validation.constraints.NegativeOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.util.CollectionUtils;

import java.util.Collections;
import java.util.List;

/**
 * 分页响应数据格式封装
 *
 * @author xiongxiaoyang
 * @date 2022/5/11
 */
@Getter
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageDTO<T> {

    /**
     * 页码
     */
    private long pageNum;

    /**
     * 每页大小
     */
    private long pageSize;

    /**
     * 总记录数
     */
    private long total;

    /**
     * 分页数据集
     */
    private List<? extends T> list;

    public static <T> PageDTO<T> of(long pageNum, long pageSize, long total, List<T> list) {
        return new PageDTO<>(pageNum, pageSize, total, list);
    }


    public static <T> PageDTO<T> of(Page<T> page) {
        if(page == null){
            return new PageDTO<>(0L, 0L, 0L, Collections.emptyList());
        }
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return empty(page);
        }
        return new PageDTO<>(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords());
    }

    public static <T> PageDTO<T> of(Page<?> page, List<T> list) {
        if(page == null){
            return new PageDTO<>(0L, 0L, 0L, Collections.emptyList());
        }
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return empty(page);
        }
        return new PageDTO<>(page.getCurrent(), page.getSize(), page.getTotal(), list);
    }

    public static <T, R> PageDTO<T> of(Page<R> page, Class<T> clazz) {
        return new PageDTO<>(page.getCurrent(), page.getSize(), page.getTotal(), BeanUtil.copyToList(page.getRecords(), clazz));
    }

    /**
     * 获取分页数
     */
    public long getPages() {
        if (this.pageSize == 0L) {
            return 0L;
        } else {
            long pages = this.total / this.pageSize;
            if (this.total % this.pageSize != 0L) {
                ++pages;
            }
            return pages;
        }
    }

    public static <T> PageDTO<T> empty(long pageNum, long pageSize, long total) {
        return new PageDTO<>(pageNum, pageSize, total, Collections.emptyList());
    }
    public static <T> PageDTO<T> empty(Page<?> page) {
        return new PageDTO<>(page.getCurrent(), page.getSize(), page.getTotal(), Collections.emptyList());
    }

}
