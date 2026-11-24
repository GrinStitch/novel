package com.stitch.mynovel.core.interceptor;

import cn.hutool.core.util.StrUtil;
import com.stitch.mynovel.core.auth.UserHolder;
import com.stitch.mynovel.core.constant.SystemConfigConsts;
import com.stitch.mynovel.core.util.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtUtils jwtUtils;
    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        // 1. 获取请求头中的token
        String token = req.getHeader(SystemConfigConsts.HTTP_AUTH_HEADER_NAME);
        // 2.判断token是否为空
        if(StrUtil.isBlank(token)) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        // 3.解析token
        Long userId = jwtUtils.parseToken(token);
        if(userId == null) {
            res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return false;
        }
        // 4.将用户Id放入线程
        UserHolder.setUserId(userId);
        return HandlerInterceptor.super.preHandle(req, res, handler);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        UserHolder.clear();
    }

}
