package com.stitch.mynovel.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Objects;

/**
 * 首页小说推荐类型枚举
 */
@Getter
@AllArgsConstructor
public enum HomeBookTypeEnum {

    /**
     * 轮播图
     */
    CAROUSEL(0, "轮播图"),

    /**
     * 顶部栏
     */
    TOP_BAR(1, "顶部栏"),

    /**
     * 本周强推
     */
    WEEKLY_RECOMMEND(2, "本周强推"),

    /**
     * 热门推荐
     */
    HOT_RECOMMEND(3, "热门推荐"),

    /**
     * 精品推荐
     */
    QUALITY_RECOMMEND(4, "精品推荐");

    @EnumValue
    @JsonValue
    private final Integer code;

    private final String desc;

    /**
     * 根据编码获取对应的推荐类型枚举
     */
    public static HomeBookTypeEnum fromCode(Integer code) {
        for (HomeBookTypeEnum value : values()) {
            if (Objects.equals(value.code, code)) {
                return value;
            }
        }
        return null;
    }
}
