package com.atguigu.utils;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class GHandEnviDTO {
    private String name;
    private String address;
    private BigDecimal area;
    private String status;
    private BigDecimal temp;
    private BigDecimal hum;
    private BigDecimal co2;
    private BigDecimal light;
}
