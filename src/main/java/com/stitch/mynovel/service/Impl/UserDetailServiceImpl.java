/*
package com.stitch.mynovel.service.Impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.stitch.mynovel.core.common.constant.ErrorCodeEnum;
import com.stitch.mynovel.core.common.exception.BusinessException;
import com.stitch.mynovel.domain.po.UserInfo;
import com.stitch.mynovel.domain.vo.LoginUser;
import com.stitch.mynovel.mapper.UserInfoMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class UserDetailServiceImpl implements UserDetailsService {

    @Autowired
    private UserInfoMapper userInfoMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 1.根据用户名查询用户信息
        LambdaQueryWrapper<UserInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserInfo::getUsername, username);
        UserInfo user = userInfoMapper.selectOne(wrapper);
        // 2.判断用户是否存在
        if(Objects.isNull(user)) {
            throw new BusinessException(ErrorCodeEnum.USER_ACCOUNT_NOT_EXIST);
        }
        // 3.TODO：根据用户信息查询用户权限

        // 4.封装userDetail然后返回
        return new LoginUser(user);
    }
}
*/
