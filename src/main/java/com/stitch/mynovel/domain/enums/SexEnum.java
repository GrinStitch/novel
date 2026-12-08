package com.stitch.mynovel.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum SexEnum {
    MAN(0, "男"),
    WOMAN(1, "女");

    @EnumValue
    @JsonValue
    private Integer sex;
    private String desc;
}
