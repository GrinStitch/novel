package com.stitch.mynovel.controller.front;


import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.dto.require.UserLoginReqDTO;
import com.stitch.mynovel.domain.dto.require.UserRegisterReqDTO;
import com.stitch.mynovel.domain.po.UserInfo;
import com.stitch.mynovel.domain.vo.UserInfoVO;
import com.stitch.mynovel.domain.vo.UserRegisterVO;
import com.stitch.mynovel.service.IUserInfoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 * 用户信息 前端控制器
 * </p>
 *
 * @author Stitch
 * @since 2026-11-19
 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/front/user")
@Tag(name = "用户相关接口")
public class UserController {

    private final IUserInfoService userInfoService;

    @PostMapping("/register")
    @Operation(summary = "用户注册")
    public RestResp<UserRegisterVO> register(@Valid  @RequestBody UserRegisterReqDTO dto) {
        return userInfoService.register(dto);
    }

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public RestResp<UserRegisterVO> login(@Valid @RequestBody UserLoginReqDTO dto) {
        return userInfoService.login(dto);
    }
}
