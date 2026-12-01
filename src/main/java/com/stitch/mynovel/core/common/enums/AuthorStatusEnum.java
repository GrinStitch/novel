package com.stitch.mynovel.core.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AuthorStatusEnum {

    AUTHOR_STATUS_NORMAL(0, "正常"),
    AUTHOR_STATUS_FORBIDDEN(1, "禁用");

    private int status;
    private String statusDesc;
}
