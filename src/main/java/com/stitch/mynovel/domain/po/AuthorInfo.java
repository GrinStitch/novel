package com.stitch.mynovel.domain.po;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 作者信息
 * </p>
 *
 * @author Stitch
 * @since 2026-11-24
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("author_info")
@Schema(name = "AuthorInfo", description = "作者信息")
public class AuthorInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @Schema(description = "主键", accessMode = Schema.AccessMode.READ_ONLY)
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 用户ID
     */
    @Schema(description = "用户ID", example = "1234567890",
        accessMode = Schema.AccessMode.READ_ONLY)
    private Long userId;

    /**
     * 邀请码
     */
    @Schema(description = "邀请码", example = "0")
    private String inviteCode;

    /**
     * 笔名
     */
    @Schema(description = "笔名", example = "天蚕土豆")
    private String penName;

    /**
     * 手机号码
     */
    @Schema(description = "手机号码", example = "13800000000")
    private String telPhone;

    /**
     * QQ或微信账号
     */
    @Schema(description = "QQ或微信账号", example = "12345678")
    private String chatAccount;

    /**
     * 电子邮箱
     */
    @Schema(description = "电子邮箱", example = "author@example.com")
    private String email;

    /**
     * 作品方向;0-男频 1-女频
     */
    @Schema(description = "作品方向;0-男频 1-女频", example = "0",
        allowableValues = {"0", "1"})
    private Integer workDirection;

    /**
     * 0：正常;1-封禁
     */
    @Schema(description = "作家状态;0-正常 1-封禁", example = "0",
        allowableValues = {"0", "1"}, accessMode = Schema.AccessMode.READ_ONLY)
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
