package com.stitch.mynovel.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户基本信息")
public class UserInfoVO {

    @Schema(description = "昵称")
    private String nickName;

    @Schema(description = "头像")
    private String userPhoto;

    @Schema(description = "性别")
    private Integer userSex;
}
