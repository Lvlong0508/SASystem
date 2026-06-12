// src/main/java/com/example/controller/ChatController.java
package com.atguigu.controller;

import com.alibaba.dashscope.aigc.generation.Generation;
import com.alibaba.dashscope.aigc.generation.GenerationParam;
import com.alibaba.dashscope.aigc.generation.GenerationResult;
import com.alibaba.dashscope.common.Message;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.InputRequiredException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.*;

import java.util.HashMap;
import java.util.Map;

import static com.atguigu.utils.API_KEY.API_KEY_11;

@RestController
@RequestMapping("/chat")
public class ChatController {

    // 从环境变量获取API Key（生产环境推荐方式）
    private static final String API_KEY = API_KEY_11.getKeyValue();

    // 模型名称（推荐使用qwen-max，性能最强）
    private static final String MODEL = "qwen-turbo";

    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody String message) {
        try {
            // 调用AI服务
            String response = callWithMessage(message);
            // 返回纯文本响应
            Map<String, String> responseMap = new HashMap<>();
            responseMap.put("content", response);
            return responseMap;
        } catch (ApiException | NoApiKeyException | InputRequiredException e) {
            // 生产环境建议记录日志
            System.err.println("AI Service Error: " + e.getMessage());
            Map<String, String> errorMap = new HashMap<>();
            errorMap.put("error", "AI service unavailable: " + e.getMessage());
            return errorMap;
        }
    }

    private String callWithMessage(String message) throws ApiException, NoApiKeyException, InputRequiredException {
        if (API_KEY == null || API_KEY.isEmpty()) {
            throw new NoApiKeyException();
        }

        Generation gen = new Generation();
        Message systemMsg = Message.builder()
                .role(Role.SYSTEM.getValue())
                .content("You are a helpful assistant that speaks Chinese.")
                .build();
        Message userMsg = Message.builder()
                .role(Role.USER.getValue())
                .content(message)
                .build();

        GenerationParam param = GenerationParam.builder()
                .apiKey(API_KEY)
                .model(MODEL)
                .messages(java.util.Arrays.asList(systemMsg, userMsg))
                .resultFormat(GenerationParam.ResultFormat.MESSAGE)
                .build();

        GenerationResult result = gen.call(param);
        return result.getOutput().getChoices().get(0).getMessage().getContent();
    }
}