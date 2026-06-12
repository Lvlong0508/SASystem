package com.atguigu.pojo;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class User {
    private Integer id;
    private String username;
    private String password;
    private String role;
    private String salt;
    private String phone;
    private String address;
    private Timestamp createdAt;
    private Timestamp updatedAt;
}
