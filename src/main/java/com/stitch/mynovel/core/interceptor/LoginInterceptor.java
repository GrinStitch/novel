package com.stitch.mynovel.core.interceptor;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.stitch.mynovel.core.auth.UserHolder;
import com.stitch.mynovel.core.common.enums.ErrorCodeEnum;
import com.stitch.mynovel.core.common.resp.RestResp;
import com.stitch.mynovel.core.constant.SystemConfigConsts;
import com.stitch.mynovel.core.util.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        // 1. 获取请求头中的 token
        String token = req.getHeader(SystemConfigConsts.HTTP_AUTH_HEADER_NAME);
        // 2. token 为空或解析失败，统一按“登录已过期”处理
        if (StrUtil.isBlank(token)) {
            writeJson(res, RestResp.fail(ErrorCodeEnum.USER_LOGIN_EXPIRED));
            return false;
        }
        Long userId = jwtUtils.parseToken(token);
        if (userId == null) {
            writeJson(res, RestResp.fail(ErrorCodeEnum.USER_LOGIN_EXPIRED));
            return false;
        }
        // 3. 放入 ThreadLocal，供 UserHolder.getUserId() 使用
        UserHolder.setUserId(userId);
        return true;
    }

    /**
     * 写出 JSON 响应。状态码必须是 200，前端才会读 code 并跳登录页
     */
    private void writeJson(HttpServletResponse response, RestResp<?> body) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);                    // ← 关键
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());     // 中文不乱码
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);        // 前端才当成对象
        response.getWriter().write(objectMapper.writeValueAsString(body));
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) throws Exception {
        UserHolder.clear();
    }
}
