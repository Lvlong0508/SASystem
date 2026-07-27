package com.atguigu.pojo;

import lombok.Data;

import java.util.Date;


@Data
public class AlertLog {
    private Integer id;
    private Integer environmentId; // 环境id
    private Integer ruleId; // 预警规则id
    private String alertLevel; // 预警级别
    private Date alertTime; // 预警时间
    private int isResolved; // 是否解决

    public void setAlertLevel(String alertLevel) {
        if (alertLevel == null) {
            System.out.println("AlertLog default alertLevel input");
            this.alertLevel = "Unknown";
            return;
        }
        String levelUpper = alertLevel.toUpperCase();
        switch (levelUpper) {
            case "YELLOW":
                this.alertLevel = "YELLOW";
                break;
            case "ORANGE":
                this.alertLevel = "ORANGE";
                break;
            case "RED":
                this.alertLevel = "RED";
                break;
            default:
                System.out.println("AlertLog default alertLevel input");
                this.alertLevel = "Unknown";
        }
    }

    public void setIsResolved(int isResolved) {
        if (isResolved == 1) {
            this.isResolved = 1;
        }else if(isResolved == 0){
            this.isResolved = 0;
        }else {
            System.out.println("无效解决状态输入");
            this.isResolved = -1;
        }
    }
}
