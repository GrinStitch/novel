package com.stitch.mynovel.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;
import com.stitch.mynovel.domain.enums.SexEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 用户信息
 * </p>
 *
 * @author Stitch
 * @since 2026-11-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("user_info")
@Schema(name = "UserInfo", description = "用户信息")
public class UserInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "主键", accessMode = Schema.AccessMode.READ_ONLY)
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 登录名
     */
    @Schema(description = "登录名", example = "13800000000")
    private String username;

    /**
     * 登录密码-加密
     */
    @Schema(description = "登录密码-加密", hidden = true)
    private String password;

    /**
     * 加密盐值
     */
    @Schema(description = "加密盐值", hidden = true)
    private String salt;

    /**
     * 昵称
     */
    @Schema(description = "昵称", example = "张三")
    private String nickName;

    /**
     * 用户头像
     */
    @Schema(description = "用户头像", example = "/image/2026/11/24/avatar.jpg")
    private String userPhoto;

    /**
     * 用户性别;0-男 1-女
     */
    @Schema(description = "用户性别;0-男 1-女", example = "0",
        allowableValues = {"0", "1"})
    private SexEnum userSex;

    /**
     * 账户余额
     */
    @Schema(description = "账户余额", example = "0")
    private Long accountBalance;

    /**
     * 用户状态;0-正常
     */
    @Schema(description = "用户状态;0-正常", example = "0",
        accessMode = Schema.AccessMode.READ_ONLY)
    private Integer status;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间", accessMode = Schema.AccessMode.READ_ONLY)
    private LocalDateTime updateTime;

}
