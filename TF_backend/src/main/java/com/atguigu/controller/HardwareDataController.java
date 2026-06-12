package com.atguigu.controller;

import com.atguigu.pojo.Environment;
import com.atguigu.service.GreHouWithEnviService;
import com.atguigu.utils.HardwareDataRequest;
import com.atguigu.utils.ResponseMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 硬件数据接收控制器
 * 专门处理来自硬件设备的环境数据
 */
@Slf4j
@RestController
@RequestMapping("../hardware")
public class HardwareDataController {
    
    @Autowired
    private GreHouWithEnviService greHouWithEnvi;

    /**
     * 接收硬件设备发送的环境数据
     * 
     * @param request 硬件发送的环境数据
     * @return ResponseMessage 响应结果
     */
    @PostMapping("/receiveData")
    public ResponseMessage receiveHardwareData(@RequestBody HardwareDataRequest request) {
        try {
            // 数据验证
            if (request == null) {
                return new ResponseMessage(false, "请求数据为空", null);
            }
            
            if (request.getGreenhouseId() == null) {
                return new ResponseMessage(false, "大棚ID不能为空", null);
            }
            
            // 验证环境数据的有效性
            if (!isValidEnvironmentData(request)) {
                return new ResponseMessage(false, "环境数据格式不正确或超出合理范围", null);
            }
            
            // 将硬件数据转换为Environment对象
            Environment environment = new Environment();
            environment.setGreenhouseId(request.getGreenhouseId());
            
            if (request.getTemp() != null) {
                environment.setTemp(new BigDecimal(request.getTemp().toString()));
            }
            if (request.getHum() != null) {
                environment.setHum(new BigDecimal(request.getHum().toString()));
            }
            if (request.getCo2() != null) {
                environment.setCo2(new BigDecimal(request.getCo2().toString()));
            }
            if (request.getLight() != null) {
                environment.setLight(new BigDecimal(request.getLight().toString()));
            }
            
            // 保存到数据库
            greHouWithEnvi.addEnvi(environment);
            
            log.info("硬件数据接收成功，大棚ID: {}, 温度: {}, 湿度: {}, CO2: {}, 光照: {}", 
                    request.getGreenhouseId(), request.getTemp(), request.getHum(), 
                    request.getCo2(), request.getLight());
            
            return new ResponseMessage(true, "环境数据接收成功", null);
            
        } catch (Exception e) {
            log.error("接收硬件数据失败: {}", e.getMessage(), e);
            return new ResponseMessage(false, "接收硬件数据失败: " + e.getMessage(), null);
        }
    }
    
    /**
     * 验证环境数据的有效性
     * 
     * @param request 硬件数据请求
     * @return boolean 是否有效
     */
    private boolean isValidEnvironmentData(HardwareDataRequest request) {
        // 温度验证 (-50°C 到 80°C)
        if (request.getTemp() != null && (request.getTemp() < -50 || request.getTemp() > 80)) {
            log.warn("温度数据超出合理范围: {}", request.getTemp());
            return false;
        }
        
        // 湿度验证 (0% 到 100%)
        if (request.getHum() != null && (request.getHum() < 0 || request.getHum() > 100)) {
            log.warn("湿度数据超出合理范围: {}", request.getHum());
            return false;
        }
        
        // CO2浓度验证 (0 到 5000 ppm)
        if (request.getCo2() != null && (request.getCo2() < 0 || request.getCo2() > 5000)) {
            log.warn("CO2浓度数据超出合理范围: {}", request.getCo2());
            return false;
        }
        
        // 光照强度验证 (0 到 200000 lux)
        if (request.getLight() != null && (request.getLight() < 0 || request.getLight() > 200000)) {
            log.warn("光照强度数据超出合理范围: {}", request.getLight());
            return false;
        }
        
        return true;
    }
    
    /**
     * 批量接收硬件数据
     * 
     * @param requests 硬件数据请求列表
     * @return ResponseMessage 响应结果
     */
    @PostMapping("/batchReceiveData")
    public ResponseMessage batchReceiveHardwareData(@RequestBody java.util.List<HardwareDataRequest> requests) {
        Map<String, Object> result = new HashMap<>();
        int successCount = 0;
        int failCount = 0;
        java.util.List<String> errors = new java.util.ArrayList<>();
        
        try {
            for (int i = 0; i < requests.size(); i++) {
                HardwareDataRequest request = requests.get(i);
                try {
                    // 数据验证
                    if (request == null) {
                        errors.add("第" + (i + 1) + "条数据为空");
                        failCount++;
                        continue;
                    }
                    
                    if (request.getGreenhouseId() == null) {
                        errors.add("第" + (i + 1) + "条数据大棚ID为空");
                        failCount++;
                        continue;
                    }
                    
                    // 验证环境数据的有效性
                    if (!isValidEnvironmentData(request)) {
                        errors.add("第" + (i + 1) + "条环境数据格式不正确或超出合理范围");
                        failCount++;
                        continue;
                    }
                    
                    // 将硬件数据转换为Environment对象
                    Environment environment = new Environment();
                    environment.setGreenhouseId(request.getGreenhouseId());
                    
                    if (request.getTemp() != null) {
                        environment.setTemp(new BigDecimal(request.getTemp().toString()));
                    }
                    if (request.getHum() != null) {
                        environment.setHum(new BigDecimal(request.getHum().toString()));
                    }
                    if (request.getCo2() != null) {
                        environment.setCo2(new BigDecimal(request.getCo2().toString()));
                    }
                    if (request.getLight() != null) {
                        environment.setLight(new BigDecimal(request.getLight().toString()));
                    }
                    
                    // 保存到数据库
                    greHouWithEnvi.addEnvi(environment);
                    successCount++;
                    
                } catch (Exception e) {
                    log.error("处理第" + (i + 1) + "条硬件数据失败: {}", e.getMessage(), e);
                    errors.add("第" + (i + 1) + "条数据处理失败: " + e.getMessage());
                    failCount++;
                }
            }
            
            result.put("successCount", successCount);
            result.put("failCount", failCount);
            result.put("errors", errors);
            
            if (failCount == 0) {
                System.out.println("接收到的数据：" + result);
                return new ResponseMessage(true, "批量接收硬件数据成功", null);
            } else if (successCount == 0) {
                return new ResponseMessage(false, "批量接收硬件数据全部失败", null);
            } else {
                System.out.println("接收到的部分数据：" + result);
                return new ResponseMessage(true, "批量接收硬件数据部分成功", null);
            }
            
        } catch (Exception e) {
            log.error("批量接收硬件数据失败: {}", e.getMessage(), e);
            return new ResponseMessage(false, "批量接收硬件数据失败: " + e.getMessage(), null);
        }
    }
}