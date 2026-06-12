package com.atguigu.utils;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class EnviDTO {
    private Integer greenhouseId; // 所属温室
    private BigDecimal temp; // 温度
    private BigDecimal hum; // 湿度
    private BigDecimal co2; // 二氧化碳浓度
    private BigDecimal light; // 光照强度
}
