package com.example.productservice.service;

import com.example.common.feign.UserFeignClient;
import com.example.common.model.Result;
import com.example.productservice.entity.Product;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ProductService {
    // 模拟产品数据库
    private Map<Long, Product> productDatabase = new ConcurrentHashMap<>();

    @Autowired
    private UserFeignClient userFeignClient;

    public ProductService() {
        // 初始化测试数据
        Product product1 = new Product();
        product1.setId(1L);
        product1.setName("iPhone 14");
        product1.setDescription("最新款iPhone手机");
        product1.setPrice(new BigDecimal("5999.00"));
        product1.setStock(100);
        product1.setCreateUserId(1L);

        Product product2 = new Product();
        product2.setId(2L);
        product2.setName("MacBook Pro");
        product2.setDescription("苹果笔记本电脑");
        product2.setPrice(new BigDecimal("12999.00"));
        product2.setStock(50);
        product2.setCreateUserId(2L);

        productDatabase.put(1L, product1);
        productDatabase.put(2L, product2);
    }

    /**
     * TODO 重点：通过Feign调用
     * 获取产品详情 - 包含创建人信息（通过Feign调用用户服务）
     */
    public Map<String, Object> getProductDetail(Long productId) {
        Product product = productDatabase.get(productId);
        if (product == null) {
            return null;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("product", product);

        try {
            // 通过 Feign 调用 用户服务 获取创建人信息
            Result<Map<String, Object>> userResult = userFeignClient.getUserDetail(product.getCreateUserId());
            if (userResult != null && userResult.isSuccess()) {
                result.put("createUser", userResult.getData());
            } else {
                // 如果用户服务调用失败，设置默认信息
                result.put("createUser", Map.of("name", "未知用户", "error", "用户服务不可用"));
            }
        } catch (Exception e) {
            // Feign 调用异常处理
            result.put("createUser", Map.of("name", "未知用户", "error", e.getMessage()));
        }

        return result;
    }

    /**
     * TODO 重点：通过Feign调用
     * 创建产品 - 验证用户是否存在（通过Feign调用）
     */
    public Map<String, Object> createProduct(Product product) {
        // 验证创建用户是否存在
        try {
            Result<Map<String, Object>> userResult = userFeignClient.getUser(product.getCreateUserId());
            if (userResult == null || !userResult.isSuccess()) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "创建用户不存在");
                return errorResult;
            }

            // 设置创建人姓名
            Map<String, Object> userData = userResult.getData();
            if (userData != null && userData.get("name") != null) {
                product.setCreateUserName(userData.get("name").toString());
            }

        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "用户服务调用失败: " + e.getMessage());
            return errorResult;
        }

        // 保存产品
        Long productId = System.currentTimeMillis();
        product.setId(productId);
        productDatabase.put(productId, product);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "产品创建成功");
        result.put("data", product);
        return result;
    }

    /**
     * TODO 重点：通过Feign调用
     * 获取产品列表 - 包含创建人信息
     */
    public Map<String, Object> getAllProductsWithCreator() {
        Map<String, Object> result = new HashMap<>();

        for (Product product : productDatabase.values()) {
            Map<String, Object> productDetail = new HashMap<>();
            productDetail.put("product", product);

            try {
                // 获取创建人信息
                Result<Map<String, Object>> userResult = userFeignClient.getUser(product.getCreateUserId());
                if (userResult != null && userResult.isSuccess()) {
                    productDetail.put("createUser", userResult.getData());
                }
            } catch (Exception e) {
                productDetail.put("createUser", Map.of("name", "未知用户", "error", e.getMessage()));
            }

            result.put(product.getId().toString(), productDetail);
        }

        return result;
    }

    /**
     * 获取产品基本信息（不调用用户服务）
     */
    public Product getProductById(Long productId) {
        return productDatabase.get(productId);
    }

    /**
     * 获取所有产品
     */
    public Map<Long, Product> getAllProducts() {
        return new HashMap<>(productDatabase);
    }


}
