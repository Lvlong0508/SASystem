package com.atguigu.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Data
public class GreenHouse {
    private Integer id;
    private String name;
    private String address; // 地址
    private BigDecimal area; // 面积
    private Status status; // 状态
    private Timestamp create_at;
    private Timestamp update_at;

    public enum Status {OPEN, CLOSED}; // 状态
}
