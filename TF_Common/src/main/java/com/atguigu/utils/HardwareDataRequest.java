package com.atguigu.utils;

import lombok.Data;

/**
 * 硬件数据请求类
 * 用于接收硬件设备发送的环境数据
 */
@Data
public class HardwareDataRequest {
    /**
     * 大棚ID
     */
    private Integer greenhouseId;
    
    /**
     * 温度 (°C)
     */
    private Double temp;
    
    /**
     * 湿度 (%)
     */
    private Double hum;
    
    /**
     * CO2浓度 (ppm)
     */
    private Double co2;
    
    /**
     * 光照强度 (lux)
     */
    private Double light;
    
    /**
     * 数据时间戳 (可选，硬件设备采集时间)
     */
    private Long timestamp;
    
    /**
     * 设备ID (可选，用于识别具体硬件设备)
     */
    private String deviceId;
}