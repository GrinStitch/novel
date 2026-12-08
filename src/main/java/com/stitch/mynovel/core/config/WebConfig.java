package com.stitch.mynovel.core.config;

import com.stitch.mynovel.core.interceptor.LoginInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {
    private final LoginInterceptor loginInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns(
                        "/api/front/user/**",
                        "/api/author/**",
                        "/api/admin/**",
                        "/api/front/resource/**"
                )
                .excludePathPatterns(
                        "/api/front/user/login",
                        "/api/front/user/register",
                        "/api/admin/login",
                        "/api/front/resource/img_verify_code"
                )
                .order(2);
    }
}
