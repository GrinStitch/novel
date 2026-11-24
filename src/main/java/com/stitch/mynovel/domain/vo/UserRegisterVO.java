package com.stitch.mynovel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "用户注册信息")
public class UserRegisterVO {
    @Schema(description = "用户Id")
    private Long userId;

    @Schema(description = "用户token")
    private String token;
}
