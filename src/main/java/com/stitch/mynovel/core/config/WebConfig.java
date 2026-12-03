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
                .addPathPatterns("/api/front/user/**", "/api/author/**", "/api/admin/**")
                .excludePathPatterns(
                        "/api/front/user/login",
                        "/api/front/user/register",
                        "/api/admin/login",
                        "/api/book/category/list",
                        "/api/front/resource/img_verify_code",
                        "/api/front/book/visit",
                        "/api/front/book/last_chapter/about"
                        )
                .order(2);
    }
}
