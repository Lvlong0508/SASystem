package com.atguigu.controller;

import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import com.atguigu.service.AlertService;
import com.atguigu.utils.ResponseMessage;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = AlertControllerTestConfig.class)
@WebAppConfiguration
class AlertControllerTest {

    @Autowired
    private WebApplicationContext wac;

    @Autowired
    private AlertService alertService;

    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
        Mockito.reset(alertService);
    }

    @Test
    void getRules_shouldReturnJsonArray() throws Exception {
        AlertRule rule = new AlertRule();
        rule.setId(1);
        rule.setRuleName("高温预警");
        rule.setMetric("temp");
        when(alertService.getAllRules()).thenReturn(Collections.singletonList(rule));

        byte[] contentBytes = mockMvc.perform(get("/alert/getRules"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        List<AlertRule> rules = objectMapper.readValue(contentBytes, new TypeReference<List<AlertRule>>() {});
        assertEquals(1, rules.size());
        assertEquals(1, rules.get(0).getId());
        assertEquals("高温预警", rules.get(0).getRuleName());
    }

    @Test
    void getRules_shouldReturnEmptyBodyWhenServiceReturnsNull() throws Exception {
        when(alertService.getAllRules()).thenReturn(null);

        mockMvc.perform(get("/alert/getRules"))
                .andExpect(status().isOk());
    }

    @Test
    void addRule_shouldReturnSuccess() throws Exception {
        AlertRule rule = new AlertRule();
        rule.setRuleName("低温预警");
        rule.setMetric("temp");

        byte[] contentBytes = mockMvc.perform(post("/alert/addRule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rule)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        ResponseMessage response = objectMapper.readValue(contentBytes, ResponseMessage.class);
        assertTrue(response.success);
        assertEquals("添加预警规则成功", response.message);
    }

    @Test
    void addRule_shouldFailWhenServiceThrows() throws Exception {
        AlertRule rule = new AlertRule();
        rule.setRuleName("低温预警");
        rule.setMetric("temp");
        doThrow(new RuntimeException("数据库异常")).when(alertService).addRule(any(AlertRule.class));

        byte[] contentBytes = mockMvc.perform(post("/alert/addRule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rule)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        ResponseMessage response = objectMapper.readValue(contentBytes, ResponseMessage.class);
        assertFalse(response.success);
        assertEquals("添加预警规则失败: 数据库异常", response.message);
    }

    @Test
    void updateRule_shouldReturnSuccess() throws Exception {
        AlertRule rule = new AlertRule();
        rule.setId(1);
        rule.setRuleName("更新规则");
        rule.setMetric("temp");

        byte[] contentBytes = mockMvc.perform(post("/alert/updateRule")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rule)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        ResponseMessage response = objectMapper.readValue(contentBytes, ResponseMessage.class);
        assertTrue(response.success);
        assertEquals("更新预警规则成功", response.message);
    }

    @Test
    void deleteRule_shouldReturnSuccess() throws Exception {
        byte[] contentBytes = mockMvc.perform(post("/alert/deleteRule/1"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        ResponseMessage response = objectMapper.readValue(contentBytes, ResponseMessage.class);
        assertTrue(response.success);
        assertEquals("删除预警规则成功", response.message);
    }

    @Test
    void deleteRule_shouldReturnFailureWhenServiceThrows() throws Exception {
        doThrow(new RuntimeException("规则不存在")).when(alertService).deleteRule(99);

        byte[] contentBytes = mockMvc.perform(post("/alert/deleteRule/99"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        ResponseMessage response = objectMapper.readValue(contentBytes, ResponseMessage.class);
        assertFalse(response.success);
        assertEquals("删除预警规则失败：规则不存在", response.message);
    }

    @Test
    void getLogs_shouldReturnJsonArray() throws Exception {
        AlertLog log = new AlertLog();
        log.setId(1);
        log.setAlertLevel("YELLOW");
        when(alertService.getAlertLogs()).thenReturn(Collections.singletonList(log));

        byte[] contentBytes = mockMvc.perform(get("/alert/getLogs"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        List<AlertLog> logs = objectMapper.readValue(contentBytes, new TypeReference<List<AlertLog>>() {});
        assertEquals(1, logs.size());
        assertEquals(1, logs.get(0).getId());
        assertEquals("YELLOW", logs.get(0).getAlertLevel());
    }

    @Test
    void updateLogStatus_shouldReturnSuccess() throws Exception {
        byte[] contentBytes = mockMvc.perform(post("/alert/updateLogStatus/1/1"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        ResponseMessage response = objectMapper.readValue(contentBytes, ResponseMessage.class);
        assertTrue(response.success);
        assertEquals("更新预警状态成功", response.message);
    }

    @Test
    void updateLogStatus_shouldReturnFailureWhenServiceThrows() throws Exception {
        doThrow(new RuntimeException("状态无效")).when(alertService).updateAlertStatus(1, 99);

        byte[] contentBytes = mockMvc.perform(post("/alert/updateLogStatus/1/99"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsByteArray();

        ResponseMessage response = objectMapper.readValue(contentBytes, ResponseMessage.class);
        assertFalse(response.success);
        assertEquals("更新预警状态失败: 状态无效", response.message);
    }
}
