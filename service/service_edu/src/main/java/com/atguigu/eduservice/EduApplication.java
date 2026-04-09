package com.atguigu.eduservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import springfox.documentation.swagger2.annotations.EnableSwagger2;
import com.atguigu.sercie_base.RedisConfig;

@SpringBootApplication
@EnableSwagger2
@ComponentScan(
        basePackages = {"com.atguigu"},
        excludeFilters = {
                // 本地轻量启动时排除 Redis 配置，避免要求必须存在 RedisConnectionFactory / Redis 服务。
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = RedisConfig.class)
        }
)
@EnableFeignClients
public class EduApplication {

    public static void main(String[] args) {
        SpringApplication.run(EduApplication.class, args);
    }
}
