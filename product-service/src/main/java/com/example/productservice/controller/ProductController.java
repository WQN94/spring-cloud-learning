package com.example.productservice.controller;

import com.example.productservice.entity.Product;
import com.example.productservice.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/product")
public class ProductController {
    @Autowired
    private ProductService productService;

    /**
     * 获取产品详情 - 包含创建人信息（演示Feign调用）
     */
    @GetMapping("/detail/{id}")
    public Map<String, Object> getProductDetail(@PathVariable Long id) {
        Map<String, Object> productDetail = productService.getProductDetail(id);

        Map<String, Object> result = new HashMap<>();
        if (productDetail != null) {
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", productDetail);
        } else {
            result.put("code", 404);
            result.put("message", "产品不存在");
        }
        result.put("service", "product-service");
        return result;
    }

    /**
     * 创建产品 - 验证用户存在（演示Feign调用）
     */
    @PostMapping("/create")
    public Map<String, Object> createProduct(@RequestBody Product product) {
        Map<String, Object> createResult = productService.createProduct(product);

        Map<String, Object> result = new HashMap<>();
        result.putAll(createResult);
        result.put("service", "product-service");
        return result;
    }

    /**
     * 获取所有产品及其创建人信息
     */
    @GetMapping("/all-with-creator")
    public Map<String, Object> getAllProductsWithCreator() {
        Map<String, Object> products = productService.getAllProductsWithCreator();

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", products);
        result.put("service", "product-service");
        return result;
    }

    /**
     * 获取产品基本信息
     */
    @GetMapping("/{id}")
    public Map<String, Object> getProduct(@PathVariable Long id) {
        Product product = productService.getProductById(id);

        Map<String, Object> result = new HashMap<>();
        if (product != null) {
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", product);
        } else {
            result.put("code", 404);
            result.put("message", "产品不存在");
        }
        result.put("service", "product-service");
        return result;
    }

    /**
     * 获取所有产品
     */
    @GetMapping("/all")
    public Map<String, Object> getAllProducts() {
        Map<Long, Product> products = productService.getAllProducts();

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", products.values());
        result.put("service", "product-service");
        return result;
    }

    /**
     * 健康检查
     */
    @GetMapping("/health")
    public String health() {
        return "product-service is healthy!";
    }
}
