package com.bf.config;

import com.bf.interceptor.JwtTokenAdminInterceptor;
import com.bf.interceptor.JwtTokenUserInterceptor;
import com.bf.interceptor.LoginInterceptor;
import com.bf.interceptor.RefreshTokenInterceptor;
import com.bf.json.JacksonObjectMapper;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@Slf4j
public class WebMvcConfiguration implements WebMvcConfigurer {

    @Resource
    private JwtTokenAdminInterceptor jwtTokenAdminInterceptor;

    @Resource
    private JwtTokenUserInterceptor jwtTokenUserInterceptor;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Value("${hmdp.image-upload-dir}")
    private String imageUploadDir;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        log.info("register interceptors");

        registry.addInterceptor(jwtTokenAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/employee/login");

        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns(
                        "/user/user/**",
                        "/user/addressBook/**",
                        "/user/category/**",
                        "/user/dish/**",
                        "/user/order/**",
                        "/user/setmeal/**",
                        "/user/shop/**",
                        "/user/shoppingCart/**"
                )
                .excludePathPatterns(
                        "/user/user/login",
                        "/user/shop/status",
                        "/user/category/list",
                        "/user/dish/list",
                        "/user/setmeal/list",
                        "/user/setmeal/dish/**"
                );

        registry.addInterceptor(new RefreshTokenInterceptor(stringRedisTemplate))
                .addPathPatterns("/**")
                .order(0);

        registry.addInterceptor(new LoginInterceptor())
                .excludePathPatterns(
                        "/doc.html",
                        "/doc.html/**",
                        "/webjars/**",
                        "/v3/api-docs",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/favicon.ico",
                        "/error",
                        "/user/login",
                        "/user/code",
                        "/blog/hot",
                        "/shop/**",
                        "/shop-type/**",
                        "/upload/**",
                        "/voucher/**",
                        "/ai/**",
                        "/imgs/**",
                        "/blogs/**",
                        "/admin/**",
                        "/user/user/**",
                        "/user/addressBook/**",
                        "/user/category/**",
                        "/user/dish/**",
                        "/user/order/**",
                        "/user/setmeal/**",
                        "/user/shop/**",
                        "/user/shoppingCart/**",
                        "/notify/**"
                )
                .order(1);
    }

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Blog Food API Docs")
                        .version("2.0")
                        .description("Blog Food API Docs"));
    }

    @Bean
    public GroupedOpenApi defaultGroupedOpenApi() {
        return GroupedOpenApi.builder()
                .group("default")
                .pathsToMatch("/**")
                .build();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/imgs/**")
                .addResourceLocations("file:" + imageUploadDir);
        registry.addResourceHandler("/blogs/**")
                .addResourceLocations("file:" + imageUploadDir + "blogs/");
    }

    @Override
    public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
        // Keep Spring Boot's default converter order.
        // Otherwise byte[] responses (e.g. springdoc /v3/api-docs) may be serialized
        // by Jackson as Base64 text instead of raw JSON bytes.
        for (HttpMessageConverter<?> converter : converters) {
            if (converter instanceof MappingJackson2HttpMessageConverter jacksonConverter) {
                jacksonConverter.setObjectMapper(new JacksonObjectMapper());
            }
        }
    }
}
