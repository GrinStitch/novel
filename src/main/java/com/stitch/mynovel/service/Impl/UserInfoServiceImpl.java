package com.stitch.mynovel.service.Impl;

import cn.hutool.core.util.StrUtil;
import com.stitch.mynovel.core.common.constant.ErrorCodeEnum;
import com.stitch.mynovel.core.common.exception.BusinessException;
import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.domain.dto.require.UserLoginReqDTO;
import com.stitch.mynovel.domain.dto.require.UserRegisterReqDTO;
import com.stitch.mynovel.domain.po.UserInfo;
import com.stitch.mynovel.domain.vo.UserInfoVO;
import com.stitch.mynovel.domain.vo.UserRegisterVO;
import com.stitch.mynovel.manager.redis.VerifyCodeManager;
import com.stitch.mynovel.mapper.UserInfoMapper;
import com.stitch.mynovel.service.IUserInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.stitch.mynovel.core.util.JwtUtils;


import java.time.LocalDateTime;
import java.util.Objects;

/**
 * <p>
 * 用户信息 服务实现类
 * </p>
 *
 * @author Stitch
 * @since 2026-11-19
 */
@Service
@RequiredArgsConstructor
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements IUserInfoService {

    private final VerifyCodeManager verifyCodeManager;
    //private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public RestResp<UserRegisterVO> register(UserRegisterReqDTO dto) {
        // 1.校验验证码
        if(!verifyCodeManager.checkVerifyCode(dto.getSessionId(), dto.getVelCode())) {
            throw new BusinessException(ErrorCodeEnum.USER_VERIFY_CODE_ERROR);
        }
        // 2.判断用户是否已存在
        UserInfo one = lambdaQuery().eq(UserInfo::getUsername, dto.getUsername()).one();
        if(one != null) {
            throw new BusinessException(ErrorCodeEnum.USER_NAME_EXIST);
        }
        // 3.保存用户信息
        UserInfo userInfo = new UserInfo();
        // TODO
        //userInfo.setPassword(passwordEncoder.encode(dto.getPassword()));
        userInfo.setPassword(dto.getPassword());
        userInfo.setUsername(dto.getUsername());
        userInfo.setNickName(dto.getUsername());
        userInfo.setCreateTime(LocalDateTime.now());
        userInfo.setUpdateTime(LocalDateTime.now());
        userInfo.setSalt("0");
        save(userInfo);

        // 删除验证码
        verifyCodeManager.deleteVerifyCode(dto.getSessionId());
        // 4.返回jwt
        return RestResp.ok(
                UserRegisterVO.builder()
                        .userId(userInfo.getId())
                        .token(jwtUtils.generateToken(userInfo.getId()))
                        .build()
        );
    }

    @Override
    public RestResp<UserRegisterVO> login(UserLoginReqDTO dto) {
        // 1.查询数据库
        UserInfo user = lambdaQuery()
                .eq(UserInfo::getUsername, dto.getUsername())
                .one();
        // 2.判断是否已经注册
        if (Objects.isNull(user)) {
            throw new BusinessException(ErrorCodeEnum.USER_ACCOUNT_NOT_EXIST);
        }
        // 3.校验密码
        if (!dto.getPassword().equals(user.getPassword())) {
            throw new BusinessException(ErrorCodeEnum.USER_PASSWORD_ERROR);
        }
        // 4.返回jwt
        return RestResp.ok(
                UserRegisterVO.builder()
                        .userId(user.getId())
                        .token(jwtUtils.generateToken(user.getId()))
                        .build()
        );
    }

}
