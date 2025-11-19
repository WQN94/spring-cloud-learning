package com.example.cloudgateway.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;

@RestController
public class ServiceDiscoveryController {
    @Autowired
    private DiscoveryClient discoveryClient;

    @Autowired(required = false)
    private LoadBalancerClient loadBalancerClient;

    @GetMapping("/discovery/services")
    public List<String> getServices() {
        return discoveryClient.getServices();
    }

    @GetMapping("/discovery/instances/user-service")
    public Object getUserServiceInstances() {
        return discoveryClient.getInstances("user-service");
    }

    @GetMapping("/discovery/loadbalancer")
    public String checkLoadBalancer() {
        /*if (loadBalancerClient == null) {
            return "LoadBalancerClient is NULL - LoadBalancer not working!";
        }
        try {
            var instance = loadBalancerClient.choose("user-service");
            return "LoadBalancer available. Instance: " + (instance != null ? instance.getUri() : "null");
        } catch (Exception e) {
            return "LoadBalancer error: " + e.getMessage();
        }*/

        if (loadBalancerClient == null) {
            return Mono.just("LoadBalancerClient is NULL - LoadBalancer not working!").toString();
        }

        // 在响应式环境中安全地使用 LoadBalancer
        return Mono.fromCallable(() -> {
            try {
                ServiceInstance instance = loadBalancerClient.choose("user-service");
                return "LoadBalancer available. Instance: " + (instance != null ? instance.getUri() : "null");
            } catch (Exception e) {
                return "LoadBalancer error: " + e.getMessage();
            }
        }).toString();
    }
}
