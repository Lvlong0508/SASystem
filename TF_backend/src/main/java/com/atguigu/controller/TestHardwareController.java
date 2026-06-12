package com.atguigu.controller;

import com.atguigu.utils.HardwareDataRequest;
import com.atguigu.utils.ResponseMessage;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 硬件数据接收测试控制器
 * 用于测试硬件接口功能
 */
@RestController
@RequestMapping("../test")
public class TestHardwareController {

    /**
     * 测试硬件数据接收接口
     */
    @PostMapping("/testHardwareData")
    public ResponseMessage testHardwareData(@RequestBody HardwareDataRequest request) {
        Map<String, Object> result = new HashMap<>();
        result.put("receivedData", request);
        result.put("timestamp", System.currentTimeMillis());

        System.out.println("接收到的数据：" + result);
        return new ResponseMessage(true, "测试数据接收成功", null);
    }
    
    /**
     * 测试批量硬件数据接收接口
     */
    @PostMapping("/testBatchHardwareData")
    public ResponseMessage testBatchHardwareData(@RequestBody List<HardwareDataRequest> requests) {
        Map<String, Object> result = new HashMap<>();
        result.put("receivedCount", requests.size());
        result.put("timestamp", System.currentTimeMillis());
        result.put("receivedData", requests);

        System.out.println("接收到的数据：" + result);
        return new ResponseMessage(true, "批量测试数据接收成功", null);
    }
}