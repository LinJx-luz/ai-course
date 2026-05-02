package com.aicourse.config;

import com.aicourse.interceptor.AdminInterceptor;
import com.aicourse.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Autowired
    private AdminInterceptor adminInterceptor;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/**",
                        "/kg/roots",
                        "/kg/big-modules",
                        "/kg/small-modules",
                        "/kg/knowledge-points",
                        "/kg/knowledge-point/**",
                        "/kg/small-module/**",
                        "/kg/graph-data",
                        "/announcement/**",
                        "/resource/list",
                        "/resource/download/**",
                        "/quiz/public/**",
                        "/code/run",
                        "/chat/public/**",
                        "/wechat/list",
                        "/wechat/categories",
                        "/wechat/{id}",
                        "/wechat/{id}/like",
                        "/test/questions/count",
                        "/tech/list",
                        "/tech/categories",
                        "/tech/{id}",
                        "/competition/list",
                        "/competition/page",
                        "/competition/{id}",
                        "/competition/stats",
                        "/error",
                        "/doc.html",
                        "/swagger-resources/**",
                        "/webjars/**",
                        "/v2/**"
                );

        registry.addInterceptor(adminInterceptor)
                .addPathPatterns("/admin/**");
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:./uploads/");
    }
}
