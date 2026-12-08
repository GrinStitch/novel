package com.stitch.mynovel.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum BookStatus {
    ONGOING(0, "连载中"),
    COMPLETED(1, "已完结");

    @EnumValue
    @JsonValue
    private Integer code;
    private String msg;
}
