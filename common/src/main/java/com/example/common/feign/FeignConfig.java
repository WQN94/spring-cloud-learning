package com.example.common.feign;

import feign.Logger;
import feign.Request;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;


@Configuration
public class FeignConfig {

    /**
     * 配置 feign 日志级别
     * @return
     */
    @Bean
    Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }

    /**
     * 配置超时时间
     * @return
     */
    @Bean
    public Request.Options options() {
        return new Request.Options(
                10, TimeUnit.SECONDS,   // 连接超时时间
                60, TimeUnit.SECONDS,   // 读取超时时间
                true    // 跟随重定向
        );
    }

    /**
     * 配置重试机制
     * @return
     */
    @Bean
    public Retryer retryer() {
        return new Retryer.Default(
                100L,   // 初始间隔
                TimeUnit.SECONDS.toMillis(1L),  // 最大间隔
                3   // 最大尝试次数
        );
    }

    /**
     * 自定义错误解码器
     * @return
     */
    @Bean
    public ErrorDecoder errorDecoder() {
        return new FeignErrorDecoder();
    }

}
