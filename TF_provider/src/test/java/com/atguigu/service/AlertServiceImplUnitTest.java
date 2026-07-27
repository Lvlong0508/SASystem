package com.atguigu.service;

import com.atguigu.mapper.AlertMapper;
import com.atguigu.mapper.GreenHouseMapper;
import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import com.atguigu.pojo.Environment;
import com.atguigu.pojo.GreenHouse;
import com.atguigu.service.impl.AlertServiceImpl;
import com.atguigu.service.impl.WebSocketService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AlertServiceImplUnitTest {

    @Mock
    GreenHouseMapper greenHouseMapper;

    @Mock
    AlertMapper alertMapper;

    @InjectMocks
    AlertServiceImpl alertService;

    // ===================== Helper methods =====================

    private AlertRule createRule(Integer id, Integer greenhouseId, String metric,
                                 double min, double max, String level, int enabled) {
        AlertRule rule = new AlertRule();
        rule.setId(id);
        rule.setGreenhouseId(greenhouseId);
        rule.setMetric(metric);
        rule.setMin(BigDecimal.valueOf(min));
        rule.setMax(BigDecimal.valueOf(max));
        rule.setLevel(level);
        rule.setEnabled(enabled);
        return rule;
    }

    private Environment createEnv(Integer id, Integer greenhouseId,
                                   Double temp, Double hum, Double co2, Double light) {
        Environment env = new Environment();
        env.setId(id);
        env.setGreenhouseId(greenhouseId);
        if (temp != null) env.setTemp(BigDecimal.valueOf(temp));
        if (hum != null) env.setHum(BigDecimal.valueOf(hum));
        if (co2 != null) env.setCo2(BigDecimal.valueOf(co2));
        if (light != null) env.setLight(BigDecimal.valueOf(light));
        return env;
    }

    private GreenHouse createGreenHouse(String address) {
        GreenHouse gh = new GreenHouse();
        gh.setAddress(address);
        return gh;
    }

    private void mockAlertFlow(List<AlertRule> rules, Environment env) {
        when(alertMapper.getAllEnabledRules()).thenReturn(rules);
        if (env != null) {
            when(greenHouseMapper.getNewEnviByGreHouId(anyInt())).thenReturn(env);
            lenient().when(greenHouseMapper.getGreHouById(anyInt())).thenReturn(createGreenHouse("测试地址"));
        }
        lenient().when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(Collections.emptyList());
    }

    // ================================================================
    // 1. Boundary value tests — temp
    // ================================================================

    @Nested
    class TempBoundary {

        @Test
        void tempInRangeShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 25.0, 50.0, 400.0, 2000.0);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void tempAtMinShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 20.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void tempAtMaxShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 30.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void tempBelowMinShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 19.9, null, null, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void tempAboveMaxShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 30.1, null, null, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void tempExtremeLowShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, -50.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void tempExtremeHighShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 999.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void tempSinglePointShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "temp", 25, 25, "ORANGE", 1);
            Environment env = createEnv(1, 1, 25.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }
    }

    // ================================================================
    // 2. Boundary value tests — hum
    // ================================================================

    @Nested
    class HumBoundary {

        @Test
        void humInRangeShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "hum", 40, 80, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, 60.0, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void humAtMinShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "hum", 40, 80, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, 40.0, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void humAtMaxShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "hum", 40, 80, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, 80.0, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void humBelowMinShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "hum", 40, 80, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, 39.9, null, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void humAboveMaxShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "hum", 40, 80, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, 80.1, null, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void humExtremeLowShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "hum", 40, 80, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, 0.0, null, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void humExtremeHighShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "hum", 40, 80, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, 100.0, null, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void humSinglePointShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "hum", 60, 60, "RED", 1);
            Environment env = createEnv(1, 1, null, 60.0, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }
    }

    // ================================================================
    // 3. Boundary value tests — co2
    // ================================================================

    @Nested
    class Co2Boundary {

        @Test
        void co2InRangeShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "co2", 300, 800, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, 500.0, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void co2AtMinShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "co2", 300, 800, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, 300.0, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void co2AtMaxShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "co2", 300, 800, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, 800.0, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void co2BelowMinShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "co2", 300, 800, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, 299.9, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void co2AboveMaxShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "co2", 300, 800, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, 800.1, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void co2ExtremeLowShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "co2", 300, 800, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, 0.0, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void co2ExtremeHighShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "co2", 300, 800, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, 9999.0, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void co2SinglePointShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "co2", 500, 500, "ORANGE", 1);
            Environment env = createEnv(1, 1, null, null, 500.0, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }
    }

    // ================================================================
    // 4. Boundary value tests — light
    // ================================================================

    @Nested
    class LightBoundary {

        @Test
        void lightInRangeShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "light", 1000, 5000, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, null, 3000.0);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void lightAtMinShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "light", 1000, 5000, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, null, 1000.0);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void lightAtMaxShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "light", 1000, 5000, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, null, 5000.0);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }

        @Test
        void lightBelowMinShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "light", 1000, 5000, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, null, 999.9);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void lightAboveMaxShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "light", 1000, 5000, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, null, 5001.0);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void lightExtremeLowShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "light", 1000, 5000, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, null, 0.0);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void lightExtremeHighShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "light", 1000, 5000, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, null, 99999.0);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void lightSinglePointShouldTriggerAlert() {
            AlertRule rule = createRule(1, 1, "light", 3000, 3000, "RED", 1);
            Environment env = createEnv(1, 1, null, null, null, 3000.0);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).addLog(any());
        }
    }

    // ================================================================
    // 5. Exception scenarios
    // ================================================================

    @Nested
    class ExceptionScenarios {

        @Test
        void envIsNullShouldSkipAndNotAddLog() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
            when(greenHouseMapper.getNewEnviByGreHouId(anyInt())).thenReturn(null);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
            verify(greenHouseMapper, never()).getGreHouById(anyInt());
        }

        @Test
        void noRulesShouldNotInteractWithGreenHouseMapper() {
            when(alertMapper.getAllEnabledRules()).thenReturn(Collections.emptyList());
            alertService.checkEnviAlerts();
            verify(greenHouseMapper, never()).getNewEnviByGreHouId(anyInt());
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void duplicateAlertShouldNotAddLog() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 25.0, null, null, null);
            when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
            when(greenHouseMapper.getNewEnviByGreHouId(anyInt())).thenReturn(env);
            when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(List.of(new AlertLog()));
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test void disabledRuleShouldNotBeRetrieved() {
            when(alertMapper.getAllEnabledRules()).thenReturn(List.of());
            alertService.checkEnviAlerts();
            verify(greenHouseMapper, never()).getNewEnviByGreHouId(anyInt());
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void multipleRulesShouldTriggerMultipleLogs() {
            AlertRule rule1 = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            AlertRule rule2 = createRule(2, 2, "hum", 40, 80, "ORANGE", 1);
            Environment env1 = createEnv(1, 1, 25.0, null, null, null);
            Environment env2 = createEnv(2, 2, null, 60.0, null, null);
            when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule1, rule2));
            when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env1);
            when(greenHouseMapper.getNewEnviByGreHouId(2)).thenReturn(env2);
            when(greenHouseMapper.getGreHouById(1)).thenReturn(createGreenHouse("地址1"));
            when(greenHouseMapper.getGreHouById(2)).thenReturn(createGreenHouse("地址2"));
            when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(Collections.emptyList());
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper, times(2)).addLog(any());
        }

        @Test
        void unknownMetricShouldNotTriggerAlert() {
            AlertRule rule = createRule(1, 1, "unknown_type", 20, 30, "YELLOW", 1);
            rule.setMetric("Unknown");
            Environment env = createEnv(1, 1, 25.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            alertService.checkEnviAlerts();
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void oneOfMultipleRulesTriggersOnlyOneLog() {
            AlertRule rule1 = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            AlertRule rule2 = createRule(2, 1, "hum", 40, 80, "ORANGE", 1);
            Environment env = createEnv(1, 1, 25.0, 90.0, null, null);
            when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule1, rule2));
            when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
            when(greenHouseMapper.getGreHouById(1)).thenReturn(createGreenHouse("地址"));
            when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(Collections.emptyList());
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper, times(1)).addLog(any());
        }

        @Test
        void envIsNullForOneRuleSkipsButOtherRuleTriggers() {
            AlertRule rule1 = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            AlertRule rule2 = createRule(2, 2, "hum", 40, 80, "ORANGE", 1);
            Environment env2 = createEnv(2, 2, null, 60.0, null, null);
            when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule1, rule2));
            when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(null);
            when(greenHouseMapper.getNewEnviByGreHouId(2)).thenReturn(env2);
            when(greenHouseMapper.getGreHouById(2)).thenReturn(createGreenHouse("地址2"));
            when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(Collections.emptyList());
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper, times(1)).addLog(any());
        }

        @Test
        void allMultipleRulesWithDifferentLevelsTriggerMultipleLogs() {
            AlertRule rule1 = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            AlertRule rule2 = createRule(2, 1, "hum", 40, 80, "ORANGE", 1);
            AlertRule rule3 = createRule(3, 1, "co2", 300, 800, "RED", 1);
            Environment env = createEnv(1, 1, 25.0, 60.0, 500.0, null);
            when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule1, rule2, rule3));
            when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
            when(greenHouseMapper.getGreHouById(1)).thenReturn(createGreenHouse("地址"));
            when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(Collections.emptyList());
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper, times(3)).addLog(any());
        }

        @Test
        void existsLogCalledWithCorrectParameters() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(10, 1, 25.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            verify(alertMapper).existsLog(10, 1);
        }

        @Test
        void alertLogShouldHaveCorrectFieldsSet() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "RED", 1);
            Environment env = createEnv(10, 1, 25.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
            }
            ArgumentCaptor<AlertLog> captor = ArgumentCaptor.forClass(AlertLog.class);
            verify(alertMapper).addLog(captor.capture());
            AlertLog log = captor.getValue();
            assertThat(log.getEnvironmentId()).isEqualTo(10);
            assertThat(log.getRuleId()).isEqualTo(1);
            assertThat(log.getAlertLevel()).isEqualTo("RED");
        }
    }

    // ================================================================
    // 6. WebSocket notification tests
    // ================================================================

    @Nested
    class WebSocketNotification {

        @Test
        void broadcastShouldBeCalledWhenAlertTriggers() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 25.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ws.verify(() -> WebSocketService.broadcast(any()), times(1));
            }
        }

        @Test
        void broadcastNotCalledWhenNoAlert() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 35.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ws.verify(() -> WebSocketService.broadcast(anyString()), never());
            }
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void broadcastNotCalledWhenDuplicateAlert() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 25.0, null, null, null);
            when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
            when(greenHouseMapper.getNewEnviByGreHouId(anyInt())).thenReturn(env);
            when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(List.of(new AlertLog()));
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ws.verify(() -> WebSocketService.broadcast(anyString()), never());
            }
            verify(alertMapper, never()).addLog(any());
        }

        @Test
        void multipleAlertsShouldBroadcastMultipleTimes() {
            AlertRule rule1 = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            AlertRule rule2 = createRule(2, 2, "hum", 40, 80, "ORANGE", 1);
            Environment env1 = createEnv(1, 1, 25.0, null, null, null);
            Environment env2 = createEnv(2, 2, null, 60.0, null, null);
            when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule1, rule2));
            when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env1);
            when(greenHouseMapper.getNewEnviByGreHouId(2)).thenReturn(env2);
            when(greenHouseMapper.getGreHouById(1)).thenReturn(createGreenHouse("地址1"));
            when(greenHouseMapper.getGreHouById(2)).thenReturn(createGreenHouse("地址2"));
            when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(Collections.emptyList());
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ws.verify(() -> WebSocketService.broadcast(any()), times(2));
            }
        }

        @Test
        void broadcastMessageShouldContainMetricNameAndAddress() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "YELLOW", 1);
            Environment env = createEnv(1, 1, 25.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
                ws.verify(() -> WebSocketService.broadcast(captor.capture()));
                String msg = captor.getValue();
                assertThat(msg).contains("测试地址");
                assertThat(msg).contains("温度");
            }
        }

        @Test
        void broadcastMessageShouldContainMinMaxAndCurrentValue() {
            AlertRule rule = createRule(1, 1, "temp", 20.0, 30.0, "YELLOW", 1);
            Environment env = createEnv(1, 1, 25.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
                ws.verify(() -> WebSocketService.broadcast(captor.capture()));
                String msg = captor.getValue();
                assertThat(msg).contains("20.00");
                assertThat(msg).contains("30.00");
                assertThat(msg).contains("25.00");
            }
        }

        @Test
        void broadcastMessageShouldContainLevel() {
            AlertRule rule = createRule(1, 1, "temp", 20, 30, "RED", 1);
            Environment env = createEnv(1, 1, 25.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
                ws.verify(() -> WebSocketService.broadcast(captor.capture()));
                assertThat(captor.getValue()).contains("RED");
            }
        }

        @Test
        void broadcastWithHumMetricShouldShowChineseName() {
            AlertRule rule = createRule(1, 1, "hum", 40, 80, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, 60.0, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
                ws.verify(() -> WebSocketService.broadcast(captor.capture()));
                assertThat(captor.getValue()).contains("湿度");
            }
        }

        @Test
        void broadcastWithCo2MetricShouldShowChineseName() {
            AlertRule rule = createRule(1, 1, "co2", 300, 800, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, 500.0, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
                ws.verify(() -> WebSocketService.broadcast(captor.capture()));
                assertThat(captor.getValue()).contains("二氧化碳");
            }
        }

        @Test
        void broadcastWithLightMetricShouldShowChineseName() {
            AlertRule rule = createRule(1, 1, "light", 1000, 5000, "YELLOW", 1);
            Environment env = createEnv(1, 1, null, null, null, 3000.0);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
                ws.verify(() -> WebSocketService.broadcast(captor.capture()));
                assertThat(captor.getValue()).contains("光照");
            }
        }

        @Test
        void broadcastMessageFormatShouldMatchExpectedPattern() {
            AlertRule rule = createRule(1, 1, "temp", 20.0, 30.0, "YELLOW", 1);
            Environment env = createEnv(1, 1, 25.0, null, null, null);
            mockAlertFlow(List.of(rule), env);
            try (var ws = mockStatic(WebSocketService.class)) {
                alertService.checkEnviAlerts();
                ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
                ws.verify(() -> WebSocketService.broadcast(captor.capture()));
                String msg = captor.getValue();
                assertThat(msg).matches(".+ --  .+超出范围\\[\\d+\\.\\d{2}, \\d+\\.\\d{2}\\], 当前值\\d+\\.\\d{2}, 级别:.+");
            }
        }
    }
}
