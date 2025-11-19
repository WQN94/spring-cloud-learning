package com.example.userservice.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.userservice.entity.TestUser;
import com.example.userservice.entity.User;
import com.example.userservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    // 模拟用户数据
    private Map<Long, Map<String, Object>> userMap = new HashMap<>();

    public UserController() {
        // 初始化测试数据
        userMap.put(1L, Map.of("id", 1, "name", "张三", "age", 25));
        userMap.put(2L, Map.of("id", 2, "name", "李四", "age", 30));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getUser(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", userMap.get(id));
        result.put("service", "user-service");
        return result;
    }

    @GetMapping("/list")
    public Map<String, Object> getUserList() {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", userMap.values());
        result.put("service", "user-service");
        return result;
    }

    /*@PostMapping("/create")
    public Map<String, Object> createUser(@RequestBody Map<String, Object> user) {
        Long id = System.currentTimeMillis();
        user.put("id", id);
        userMap.put(id, user);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "用户创建成功");
        result.put("data", user);
        result.put("service", "user-service");
        return result;
    }*/

    /**
     * 创建用户
     */
    @PostMapping("/create")
    public Map<String, Object> createUser(@RequestBody User user) {
        boolean success = userService.createUser(user);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("message", success ? "用户创建成功" : "用户名已存在");
        result.put("data", success ? user : null);
        result.put("service", "user-service");
        return result;
    }

    @GetMapping("/health")
    public String health() {
        return "user-service is healthy!";
    }

    /**
     * 获取用户详情 - 演示缓存
     */
    /*@GetMapping("/detail/{id}")
    public Map<String, Object> getUserDetail(@PathVariable Long id) {
//        TestUser user = userService.getUserById(id);
        User user = userService.getUserById(id);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", user);
        result.put("service", "user-service");
        return result;
    }*/

    /**
     * 获取用户详情 - 演示MyBatis-Plus查询 + 缓存
     */
    @GetMapping("/detail/{id}")
    public Map<String, Object> getUserDetail(@PathVariable Long id) {
        User user = userService.getUserById(id);

        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", user);
        } else {
            result.put("code", 404);
            result.put("message", "用户不存在");
        }
        result.put("service", "user-service");
        return result;
    }

    /**
     * 更新用户 - 演示分布式锁和缓存更新 & MyBatis-Plus
     */
    @PostMapping("/update/{id}")
    public Map<String, Object> updateUser(@PathVariable Long id, @RequestBody User user) {
        boolean success = userService.updateUser(id, user);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("message", success ? "用户更新成功" : "用户更新失败");
        result.put("service", "user-service");
        return result;
    }

    /**
     * 删除用户 - 演示缓存清除 & MyBatis-Plus
     */
    @GetMapping("/delete/{id}")
    public Map<String, Object> deleteUser(@PathVariable Long id) {
        boolean success = userService.deleteUser(id);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 404);
        result.put("message", success ? "用户删除成功" : "用户不存在");
        result.put("service", "user-service");
        return result;
    }

    /**
     * 分布式锁测试 - 秒杀场景
     */
    @PostMapping("/seckill/{productId}")
    public Map<String, Object> seckill(@PathVariable Long productId,
                                       @RequestParam(defaultValue = "1") Integer quantity) {
        String result = userService.secKillProduct(productId, quantity);

        Map<String, Object> response = new HashMap<>();
        response.put("code", result.contains("成功") ? 200 : 400);
        response.put("message", result);
        response.put("service", "user-service");
        return response;
    }

    /**
     * 获取所有用户 - 演示列表缓存
     */
    @GetMapping("/all")
    public Map<String, Object> getAllUsers() {
        Map<Long, TestUser> users = userService.getAllUsers();

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", users.values());
        result.put("service", "user-service");
        return result;
    }

    /**
     * 清除缓存 - 包含 MyBatis-Plus
     */
    @PostMapping("/cache/clear/{id}")
    public Map<String, Object> clearCache(@PathVariable Long id) {
        userService.clearUserCache(id);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "缓存清除成功");
        result.put("service", "user-service");
        return result;
    }

    // ---------------------------------------- MyBatis-Plus 分割线 ------------------------------------

    /**
     * 根据用户名查询用户
     */
    @GetMapping("/username/{username}")
    public Map<String, Object> getUserByUsername(@PathVariable String username) {
        User user = userService.getUserByUserName(username);

        Map<String, Object> result = new HashMap<>();
        if (user != null) {
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", user);
        } else {
            result.put("code", 404);
            result.put("message", "用户不存在");
        }
        result.put("service", "user-service");
        return result;
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping("/page")
    public Map<String, Object> getUserPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) Integer status) {

        Map<String, Object> params = new HashMap<>();
        params.put("username", username);
        params.put("email", email);
        params.put("minAge", minAge);
        params.put("maxAge", maxAge);
        params.put("status", status);

        IPage<User> userPage = userService.getUserPage(pageNum, pageSize, params);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", userPage.getRecords());
        result.put("total", userPage.getTotal());
        result.put("pages", userPage.getPages());
        result.put("service", "user-service");
        return result;
    }

    /**
     * 条件查询用户
     */
    @PostMapping("/query")
    public Map<String, Object> queryUsers(@RequestBody User query) {
        List<User> users = userService.queryUsers(query);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", users);
        result.put("service", "user-service");
        return result;
    }

    /**
     * 根据年龄范围查询用户
     */
    @GetMapping("/age-range")
    public Map<String, Object> getUsersByAgeRange(
            @RequestParam Integer minAge,
            @RequestParam Integer maxAge) {
        List<User> users = userService.getUsersByAgeRange(minAge, maxAge);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", users);
        result.put("service", "user-service");
        return result;
    }

    /**
     * 更新用户状态
     */
    @PostMapping("/status/{id}")
    public Map<String, Object> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        boolean success = userService.updateUserStatus(id, status);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("message", success ? "状态更新成功" : "状态更新失败");
        result.put("service", "user-service");
        return result;
    }

    /**
     * 获取用户年龄分布
     */
    @GetMapping("/age-distribution")
    public Map<String, Object> getAgeDistribution() {
        List<Map<String, Object>> distribution = userService.getAgeDistribution();

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", distribution);
        result.put("service", "user-service");
        return result;
    }

}
