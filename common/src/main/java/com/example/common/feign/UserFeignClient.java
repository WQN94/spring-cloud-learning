package com.example.common.feign;

import com.example.common.model.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

/**
 * 用户服务 Feign 客户端
 */
@FeignClient(name = "user-service", path = "/user", configuration = FeignConfig.class)
public interface UserFeignClient {

    /**
     * 获取用户详情
     * @param id
     * @return
     */
    @GetMapping("/detail/{id}")
    Result<Map<String, Object>> getUserDetail(@PathVariable("id") Long id);

    /**
     * 获取用户基本信息
     */
    @GetMapping("/{id}")
    Result<Map<String, Object>> getUser(@PathVariable("id") Long id);

    /**
     * 更新用户信息
     */
    @PostMapping("/update/{id}")
    Result<Map<String, Object>> updateUser(@PathVariable("id") Long id,
                                           @RequestBody Map<String, Object> userInfo);

    /**
     * 获取所有用户
     */
    @GetMapping("/all")
    Result<Map<String, Object>> getAllUsers();

    /**
     * 健康检查
     */
    @GetMapping("/health")
    String health();

}
