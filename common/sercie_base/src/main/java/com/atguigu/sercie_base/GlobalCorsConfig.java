package com.atguigu.sercie_base;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/**
 * 全局跨域配置（所有服务统一复用）。
 *
 * 设计说明：
 * 1) 使用 Filter 级别方案，而不是仅依赖控制器上的 @CrossOrigin。
 *    这样可以覆盖预检请求（OPTIONS）和异常响应场景，避免“接口未命中时无 CORS 响应头”问题。
 * 2) 该类位于公共基础模块，所有依赖 service_base 的服务都会自动生效，避免重复配置。
 */
@Configuration
public class GlobalCorsConfig {

    @Bean
    public CorsFilter corsFilter() {
        CorsConfiguration config = new CorsConfiguration();

        // 允许所有来源访问。当前前端主要通过 token/header 认证，不依赖浏览器跨域携带 cookie。
        config.addAllowedOrigin("*");
        // 放行所有请求头（如 token、x-token、content-type 等）。
        config.addAllowedHeader("*");
        // 放行常见 HTTP 方法与预检请求。
        config.addAllowedMethod("*");
        // 预检结果缓存时间（秒），减少浏览器重复 OPTIONS 请求。
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 对全路径生效，确保所有业务接口统一跨域策略。
        source.registerCorsConfiguration("/**", config);
        return new CorsFilter(source);
    }

    @Bean
    public FilterRegistrationBean<CorsFilter> corsFilterRegistration(CorsFilter corsFilter) {
        FilterRegistrationBean<CorsFilter> registrationBean = new FilterRegistrationBean<>();
        registrationBean.setFilter(corsFilter);
        // 提前执行，尽量在业务过滤器前完成跨域响应头注入。
        registrationBean.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registrationBean;
    }
}
