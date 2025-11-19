package com.example.userservice.entity;

import lombok.Data;

import java.io.Serializable;

@Data
public class TestUser implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Integer age;
    private String email;

    public TestUser() {}

    public TestUser(Long id, String name, Integer age, String email) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.email = email;
    }
}
