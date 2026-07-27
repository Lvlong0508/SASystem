package com.atguigu.pojo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class AlertRule {
    private Integer id;
    private String ruleName; // 预警规则名称
    private Integer greenhouseId; // 生效的温室ID
    private String metric; // 监测类型
    private BigDecimal min; // 最小值
    private BigDecimal max; // 最大值
    private String level; // 预警等级
    private int enabled; // 是否启用

    public void setMetric(String metric) {
        if (metric == null) {
            System.out.println("无效监测类型输入");
            this.metric = "Unknown";
            return;
        }
        switch (metric) {
            case "temp":
                this.metric = "temp";
                break;
            case "hum":
                this.metric = "hum";
                break;
            case "co2":
                this.metric = "co2";
                break;
            case "light":
                this.metric = "light";
                break;
            default:
                System.out.println("无效监测类型输入");
                this.metric = "Unknown";
        }
    }

    public void setLevel(String level) {
        if (level == null) {
            System.out.println("AlertRule default alertLevel input");
            this.level = "Unknown";
            return;
        }
        String levelUpper = level.toUpperCase();
        switch (levelUpper) {
            case "YELLOW":
                this.level = "YELLOW";
                break;
            case "ORANGE":
                this.level = "ORANGE";
                break;
            case "RED":
                this.level = "RED";
                break;
            default:
                System.out.println("AlertRule default alertLevel input");
                this.level = "Unknown";
        }
    }

    public void setEnabled(int enabled) {
        if (enabled == 1) {
            this.enabled = 1;
        }else if(enabled == 0){
            this.enabled = 0;
        }else {
            System.out.println("无效启用状态输入");
            this.enabled = -1;
        }
    }
}
