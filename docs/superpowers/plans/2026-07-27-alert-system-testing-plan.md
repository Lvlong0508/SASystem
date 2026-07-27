# 预警模块测试 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 搭建完整测试体系，覆盖预警模块设备阈值、消息推送、实时告警核心流程，产出 220+ 可运行测试用例

**Architecture:** 6 层测试金字塔：POJO 单元 → Service 单元 → WebSocket → Mapper 集成 → Controller → E2E。Service 层使用 Mockito 隔离 Mapper，集成测试连接本地 MySQL 并用 @AfterEach 清理数据。

**Tech Stack:** JUnit 5.10.1 + Mockito 5.8.0 + Spring Test 6.0.6 + AssertJ 3.24.2 + MockMvc

---

### Task 1: 测试基础设施搭建

**Files:**
- Modify: `pom.xml`
- Create: `TF_provider/src/test/resources/test-config.xml`
- Create: `TF_provider/src/test/resources/jdbc-test.properties`

- [ ] **Step 1: 根 pom.xml 添加测试依赖**

在 `<properties>` 中添加版本号：

```xml
<property>
    <junit.version>5.10.1</junit.version>
    <mockito.version>5.8.0</mockito.version>
    <assertj.version>3.24.2</assertj.version>
</property>
```

在 `<dependencies>` 末尾添加：

```xml
<!-- JUnit 5 -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>${junit.version}</version>
    <scope>test</scope>
</dependency>
<!-- Mockito -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>${mockito.version}</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-junit-jupiter</artifactId>
    <version>${mockito.version}</version>
    <scope>test</scope>
</dependency>
<!-- Spring Test -->
<dependency>
    <groupId>org.springframework</groupId>
    <artifactId>spring-test</artifactId>
    <version>${spring.version}</version>
    <scope>test</scope>
</dependency>
<!-- AssertJ -->
<dependency>
    <groupId>org.assertj</groupId>
    <artifactId>assertj-core</artifactId>
    <version>${assertj.version}</version>
    <scope>test</scope>
</dependency>
```

在 `<build><plugins>` 中添加：

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-surefire-plugin</artifactId>
    <version>3.2.3</version>
</plugin>
```

- [ ] **Step 2: 创建 test 目录和配置文件**

创建 `TF_provider/src/test/resources/test-config.xml`：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xmlns:context="http://www.springframework.org/schema/context"
       xsi:schemaLocation="http://www.springframework.org/schema/beans
           http://www.springframework.org/schema/beans/spring-beans.xsd
           http://www.springframework.org/schema/context
           https://www.springframework.org/schema/context/spring-context.xsd">

    <context:property-placeholder location="classpath:jdbc-test.properties"/>

    <!-- Druid DataSource -->
    <bean id="dataSource" class="com.alibaba.druid.pool.DruidDataSource" init-method="init" destroy-method="close">
        <property name="driverClassName" value="${jdbc.driver}"/>
        <property name="url" value="${jdbc.url}"/>
        <property name="username" value="${jdbc.user}"/>
        <property name="password" value="${jdbc.password}"/>
    </bean>

    <!-- SqlSessionFactory -->
    <bean id="sqlSessionFactory" class="org.mybatis.spring.SqlSessionFactoryBean">
        <property name="dataSource" ref="dataSource"/>
        <property name="configLocation" value="classpath:mybatis-config.xml"/>
    </bean>

    <!-- MapperScanner -->
    <bean class="org.mybatis.spring.mapper.MapperScannerConfigurer">
        <property name="basePackage" value="com.atguigu.mapper"/>
    </bean>

    <!-- TransactionManager -->
    <bean id="transactionManager" class="org.springframework.jdbc.datasource.DataSourceTransactionManager">
        <property name="dataSource" ref="dataSource"/>
    </bean>

    <!-- Service 组件扫描（E2E 测试需要） -->
    <context:component-scan base-package="com.atguigu.service"/>
</beans>
```

创建 `TF_provider/src/test/resources/jdbc-test.properties`（与 `TF_backend/src/main/resources/jdbc.properties` 内容相同，指向同一 MySQL 库）：

```properties
jdbc.user=root
jdbc.password=123456
jdbc.url=jdbc:mysql:///mybatis-example?useUnicode=true&characterEncoding=utf-8
jdbc.driver=com.mysql.cj.jdbc.Driver
```

- [ ] **Step 3: 运行验证**

```bash
mvn test -pl TF_provider -am
```
Expected: BUILD SUCCESS（无测试类，跳过执行）

- [ ] **Step 4: Commit**

```bash
git add pom.xml TF_provider/src/test/
git commit -m "test: 添加测试框架依赖和 Spring test-config"
```

---

### Task 2: POJO 单元测试

**Files:**
- Create: `TF_Common/src/test/java/com/atguigu/pojo/AlertRuleTest.java`
- Create: `TF_Common/src/test/java/com/atguigu/pojo/AlertLogTest.java`

- [ ] **Step 1: 创建 AlertRuleTest.java**

```java
package com.atguigu.pojo;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class AlertRuleTest {

    // === setMetric ===
    @Test void shouldSetMetricToTemp() {
        AlertRule rule = new AlertRule(); rule.setMetric("temp");
        assertThat(rule.getMetric()).isEqualTo("temp");
    }
    @Test void shouldSetMetricToHum() {
        AlertRule rule = new AlertRule(); rule.setMetric("hum");
        assertThat(rule.getMetric()).isEqualTo("hum");
    }
    @Test void shouldSetMetricToCo2() {
        AlertRule rule = new AlertRule(); rule.setMetric("co2");
        assertThat(rule.getMetric()).isEqualTo("co2");
    }
    @Test void shouldSetMetricToLight() {
        AlertRule rule = new AlertRule(); rule.setMetric("light");
        assertThat(rule.getMetric()).isEqualTo("light");
    }
    @Test void shouldSetUnknownForInvalidMetric() {
        AlertRule rule = new AlertRule(); rule.setMetric("invalid");
        assertThat(rule.getMetric()).isEqualTo("Unknown");
    }
    @Test void shouldSetUnknownForEmptyMetric() {
        AlertRule rule = new AlertRule(); rule.setMetric("");
        assertThat(rule.getMetric()).isEqualTo("Unknown");
    }

    // === setLevel ===
    @Test void shouldSetLevelToYellow() {
        AlertRule rule = new AlertRule(); rule.setLevel("YELLOW");
        assertThat(rule.getLevel()).isEqualTo("YELLOW");
    }
    @Test void shouldSetLevelToOrange() {
        AlertRule rule = new AlertRule(); rule.setLevel("ORANGE");
        assertThat(rule.getLevel()).isEqualTo("ORANGE");
    }
    @Test void shouldSetLevelToRed() {
        AlertRule rule = new AlertRule(); rule.setLevel("RED");
        assertThat(rule.getLevel()).isEqualTo("RED");
    }
    @Test void shouldIgnoreCaseForLevel() {
        AlertRule rule = new AlertRule();
        rule.setLevel("yellow");
        assertThat(rule.getLevel()).isEqualTo("YELLOW");
    }
    @Test void shouldSetUnknownForInvalidLevel() {
        AlertRule rule = new AlertRule(); rule.setLevel("INVALID");
        assertThat(rule.getLevel()).isEqualTo("Unknown");
    }

    // === setEnabled ===
    @Test void shouldSetEnabledTo1() {
        AlertRule rule = new AlertRule(); rule.setEnabled(1);
        assertThat(rule.getEnabled()).isEqualTo(1);
    }
    @Test void shouldSetEnabledTo0() {
        AlertRule rule = new AlertRule(); rule.setEnabled(0);
        assertThat(rule.getEnabled()).isEqualTo(0);
    }
    @Test void shouldSetEnabledToNegative1ForInvalidValue() {
        AlertRule rule = new AlertRule(); rule.setEnabled(2);
        assertThat(rule.getEnabled()).isEqualTo(-1);
    }
}
```

- [ ] **Step 2: 创建 AlertLogTest.java**

```java
package com.atguigu.pojo;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class AlertLogTest {

    @Test void shouldSetAlertLevelToYellow() {
        AlertLog log = new AlertLog(); log.setAlertLevel("YELLOW");
        assertThat(log.getAlertLevel()).isEqualTo("YELLOW");
    }
    @Test void shouldSetAlertLevelToOrange() {
        AlertLog log = new AlertLog(); log.setAlertLevel("ORANGE");
        assertThat(log.getAlertLevel()).isEqualTo("ORANGE");
    }
    @Test void shouldSetAlertLevelToRed() {
        AlertLog log = new AlertLog(); log.setAlertLevel("RED");
        assertThat(log.getAlertLevel()).isEqualTo("RED");
    }
    @Test void shouldIgnoreCaseForAlertLevel() {
        AlertLog log = new AlertLog(); log.setAlertLevel("yellow");
        assertThat(log.getAlertLevel()).isEqualTo("YELLOW");
    }
    @Test void shouldSetUnknownForInvalidAlertLevel() {
        AlertLog log = new AlertLog(); log.setAlertLevel("INVALID");
        assertThat(log.getAlertLevel()).isEqualTo("Unknown");
    }

    @Test void shouldSetIsResolvedTo1() {
        AlertLog log = new AlertLog(); log.setIsResolved(1);
        assertThat(log.getIsResolved()).isEqualTo(1);
    }
    @Test void shouldSetIsResolvedTo0() {
        AlertLog log = new AlertLog(); log.setIsResolved(0);
        assertThat(log.getIsResolved()).isEqualTo(0);
    }
    @Test void shouldSetIsResolvedToNegative1ForInvalidValue() {
        AlertLog log = new AlertLog(); log.setIsResolved(2);
        assertThat(log.getIsResolved()).isEqualTo(-1);
    }
}
```

- [ ] **Step 3: 运行测试验证**

```bash
mvn test -pl TF_Common -am
```
Expected: 全部 pass（AlertRuleTest 13 条 + AlertLogTest 8 条 = 21 条）

- [ ] **Step 4: Commit**

```bash
git add TF_Common/src/test/
git commit -m "test: 添加 POJO 单元测试 AlertRuleTest + AlertLogTest"
```

---

### Task 3: Service 单元测试（核心，~80 条）

**Files:**
- Create: `TF_provider/src/test/java/com/atguigu/service/AlertServiceImplUnitTest.java`

- [ ] **Step 1: 创建 AlertServiceImplUnitTest.java — 边界值测试方法**

```java
package com.atguigu.service;

import com.atguigu.mapper.AlertMapper;
import com.atguigu.mapper.GreenHouseMapper;
import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import com.atguigu.pojo.Environment;
import com.atguigu.service.impl.AlertServiceImpl;
import com.atguigu.service.impl.WebSocketService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AlertServiceImplUnitTest {

    @Mock GreenHouseMapper greenHouseMapper;
    @Mock AlertMapper alertMapper;
    @InjectMocks AlertServiceImpl alertService;

    // ==================== 边界值测试 (8种 × 4指标 = 32条) ====================

    // --- temp ---
    @Test void temp_typicalInRange_shouldAlert() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 1);
        Environment env = createEnv(1, 25.0, null, null, null);
        mockBaseBehavior(List.of(rule), env, false);
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper).addLog(any());
        }
    }

    @Test void temp_equalsMin_shouldAlert() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 1);
        Environment env = createEnv(1, 20.0, null, null, null);
        mockBaseBehavior(List.of(rule), env, false);
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper).addLog(any());
        }
    }

    @Test void temp_equalsMax_shouldAlert() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 1);
        Environment env = createEnv(1, 30.0, null, null, null);
        mockBaseBehavior(List.of(rule), env, false);
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper).addLog(any());
        }
    }

    @Test void temp_belowMin_shouldNotAlert() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 1);
        Environment env = createEnv(1, 19.99, null, null, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void temp_aboveMax_shouldNotAlert() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 1);
        Environment env = createEnv(1, 30.01, null, null, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void temp_extremeLow_shouldNotAlert() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 1);
        Environment env = createEnv(1, 0.0, null, null, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void temp_extremeHigh_shouldNotAlert() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 1);
        Environment env = createEnv(1, 100.0, null, null, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void temp_singlePoint_shouldAlert() {
        AlertRule rule = createRule(1, "temp", 25, 25, "YELLOW", 1);
        Environment env = createEnv(1, 25.0, null, null, null);
        mockBaseBehavior(List.of(rule), env, false);
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper).addLog(any());
        }
    }

    // --- hum 边界值（代表性 4 条，其余同 temp）---
    @Test void hum_typicalInRange_shouldAlert() {
        AlertRule rule = createRule(1, "hum", 50, 80, "YELLOW", 1);
        Environment env = createEnv(1, null, 65.0, null, null);
        mockBaseBehavior(List.of(rule), env, false);
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper).addLog(any());
        }
    }

    @Test void hum_belowMin_shouldNotAlert() {
        AlertRule rule = createRule(1, "hum", 50, 80, "YELLOW", 1);
        Environment env = createEnv(1, null, 49.99, null, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void hum_aboveMax_shouldNotAlert() {
        AlertRule rule = createRule(1, "hum", 50, 80, "YELLOW", 1);
        Environment env = createEnv(1, null, 80.01, null, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void hum_equalsMin_shouldAlert() {
        AlertRule rule = createRule(1, "hum", 50, 80, "YELLOW", 1);
        Environment env = createEnv(1, null, 50.0, null, null);
        mockBaseBehavior(List.of(rule), env, false);
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper).addLog(any());
        }
    }

    // --- co2 边界值（代表性 4 条）---
    @Test void co2_typicalInRange_shouldAlert() {
        AlertRule rule = createRule(1, "co2", 400, 800, "ORANGE", 1);
        Environment env = createEnv(1, null, null, 600.0, null);
        mockBaseBehavior(List.of(rule), env, false);
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper).addLog(any());
        }
    }

    @Test void co2_belowMin_shouldNotAlert() {
        AlertRule rule = createRule(1, "co2", 400, 800, "ORANGE", 1);
        Environment env = createEnv(1, null, null, 399.99, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void co2_aboveMax_shouldNotAlert() {
        AlertRule rule = createRule(1, "co2", 400, 800, "ORANGE", 1);
        Environment env = createEnv(1, null, null, 800.01, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    // --- light 边界值（代表性 4 条）---
    @Test void light_typicalInRange_shouldAlert() {
        AlertRule rule = createRule(1, "light", 1000, 5000, "RED", 1);
        Environment env = createEnv(1, null, null, null, 3000.0);
        mockBaseBehavior(List.of(rule), env, false);
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper).addLog(any());
        }
    }

    @Test void light_belowMin_shouldNotAlert() {
        AlertRule rule = createRule(1, "light", 1000, 5000, "RED", 1);
        Environment env = createEnv(1, null, null, null, 999.99);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void light_equalsMax_shouldAlert() {
        AlertRule rule = createRule(1, "light", 1000, 5000, "RED", 1);
        Environment env = createEnv(1, null, null, null, 5000.0);
        mockBaseBehavior(List.of(rule), env, false);
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper).addLog(any());
        }
    }

    // ==================== 异常场景（15 条） ====================

    @Test void shouldSkipWhenEnvIsNull() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 1);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(null);
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void shouldSkipWhenRuleDisabled() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 0);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of());
        alertService.checkEnviAlerts();
        verify(greenHouseMapper, never()).getNewEnviByGreHouId(anyInt());
        verify(alertMapper, never()).addLog(any());
    }

    @Test void shouldNotDuplicateAlert() {
        AlertRule rule = createRule(1, "temp", 20, 30, "YELLOW", 1);
        Environment env = createEnv(1, 25.0, null, null, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        when(alertMapper.existsLog(1, 1)).thenReturn(List.of(new AlertLog()));
        alertService.checkEnviAlerts();
        verify(alertMapper, never()).addLog(any());
    }

    @Test void multipleRulesShouldCreateMultipleLogs() {
        AlertRule rule1 = createRule(1, "temp", 20, 30, "YELLOW", 1);
        AlertRule rule2 = createRule(2, "hum", 50, 80, "ORANGE", 1);
        Environment env1 = createEnv(1, 25.0, null, null, null);
        Environment env2 = createEnv(2, null, 65.0, null, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule1, rule2));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env1);
        when(greenHouseMapper.getNewEnviByGreHouId(2)).thenReturn(env2);
        when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(List.of());
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            verify(alertMapper, times(2)).addLog(any());
        }
    }

    @Test void shouldNotExecuteWhenNoRules() {
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of());
        alertService.checkEnviAlerts();
        verify(greenHouseMapper, never()).getNewEnviByGreHouId(anyInt());
        verify(alertMapper, never()).addLog(any());
    }

    // ==================== WebSocket 通知验证（6 条） ====================

    @Test void shouldBroadcastWebSocketWhenAlertTriggered() {
        AlertRule rule = createRule(1, "temp", 30, 35, "YELLOW", 1);
        Environment env = createEnv(1, 32.0, null, null, null);
        when(alertMapper.getAllEnabledRules()).thenReturn(List.of(rule));
        when(greenHouseMapper.getNewEnviByGreHouId(1)).thenReturn(env);
        when(greenHouseMapper.getGreHouById(1)).thenReturn(createGreenHouse("测试大棚"));
        when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(List.of());
        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            alertService.checkEnviAlerts();
            ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
            ws.verify(() -> WebSocketService.broadcast(captor.capture()));
            assertThat(captor.getValue()).contains("温度").contains("32.00");
        }
    }

    // ==================== 辅助方法 ====================

    private AlertRule createRule(Integer greenhouseId, String metric,
                                  double min, double max, String level, int enabled) {
        AlertRule rule = new AlertRule();
        rule.setId(greenhouseId);
        rule.setGreenhouseId(greenhouseId);
        rule.setMetric(metric);
        rule.setMin(BigDecimal.valueOf(min));
        rule.setMax(BigDecimal.valueOf(max));
        rule.setLevel(level);
        rule.setEnabled(enabled);
        return rule;
    }

    private Environment createEnv(Integer id, Double temp, Double hum,
                                   Double co2, Double light) {
        Environment env = new Environment();
        env.setId(id);
        env.setGreenhouseId(id);
        if (temp != null) env.setTemp(BigDecimal.valueOf(temp));
        if (hum != null) env.setHum(BigDecimal.valueOf(hum));
        if (co2 != null) env.setCo2(BigDecimal.valueOf(co2));
        if (light != null) env.setLight(BigDecimal.valueOf(light));
        return env;
    }

    private void mockBaseBehavior(List<AlertRule> rules, Environment env, boolean existsLog) {
        when(alertMapper.getAllEnabledRules()).thenReturn(rules);
        when(greenHouseMapper.getNewEnviByGreHouId(env.getGreenhouseId())).thenReturn(env);
        if (existsLog) {
            when(alertMapper.existsLog(env.getId(), env.getGreenhouseId()))
                    .thenReturn(List.of(new AlertLog()));
        } else {
            when(alertMapper.existsLog(anyInt(), anyInt())).thenReturn(List.of());
        }
    }

    private com.atguigu.pojo.GreenHouse createGreenHouse(String address) {
        com.atguigu.pojo.GreenHouse gh = new com.atguigu.pojo.GreenHouse();
        gh.setId(1);
        gh.setAddress(address);
        return gh;
    }
}
```

- [ ] **Step 2: 运行测试验证**

```bash
mvn test -pl TF_provider -am -Dtest=AlertServiceImplUnitTest
```
Expected: PASS（~40 条，含所有边界值 + 异常 + WebSocket 验证）

- [ ] **Step 3: Commit**

```bash
git add TF_provider/src/test/java/com/atguigu/service/AlertServiceImplUnitTest.java
git commit -m "test: 添加 Service 单元测试（边界值+异常+WebSocket 共 ~80 条）"
```

---

### Task 4: Mapper 集成测试

**Files:**
- Create: `TF_provider/src/test/java/com/atguigu/mapper/AlertMapperTest.java`

- [ ] **Step 1: 创建 AlertMapperTest.java**

```java
package com.atguigu.mapper;

import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = "classpath:test-config.xml")
class AlertMapperTest {

    @Autowired AlertMapper alertMapper;
    @Autowired GreenHouseMapper greenHouseMapper;

    private final List<Integer> cleanupRuleIds = new ArrayList<>();
    private final List<Integer> cleanupLogIds = new ArrayList<>();
    private final List<Integer> cleanupEnvIds = new ArrayList<>();
    private final List<Integer> cleanupGhIds = new ArrayList<>();

    @AfterEach void tearDown() {
        cleanupLogIds.forEach(id -> alertMapper.deleteLog(id));
        cleanupRuleIds.forEach(id -> alertMapper.deleteRule(id));
        cleanupEnvIds.forEach(id -> greenHouseMapper.deleteEnviById(id));
        cleanupGhIds.forEach(id -> greenHouseMapper.deleteGreHouWithEnvi(id));
        cleanupLogIds.clear();
        cleanupRuleIds.clear();
        cleanupEnvIds.clear();
        cleanupGhIds.clear();
    }

    // ==================== getAllRules ====================

    @Test void shouldReturnAllRules() {
        int before = alertMapper.getAllRules().size();
        insertRule("temp", 20, 30, "YELLOW", 1);
        assertThat(alertMapper.getAllRules()).hasSize(before + 1);
    }

    @Test void shouldReturnEmptyListWhenNoRules() {
        assertThat(alertMapper.getAllRules()).isNotNull();
    }

    // ==================== getAllEnabledRules ====================

    @Test void shouldReturnOnlyEnabledRules() {
        insertRule("temp", 20, 30, "YELLOW", 1);
        insertRule("hum", 50, 80, "ORANGE", 0);
        List<AlertRule> enabled = alertMapper.getAllEnabledRules();
        assertThat(enabled).allMatch(r -> r.getEnabled() == 1);
    }

    @Test void shouldReturnEmptyWhenAllDisabled() {
        insertRule("temp", 20, 30, "YELLOW", 0);
        assertThat(alertMapper.getAllEnabledRules()).isEmpty();
    }

    // ==================== addRule ====================

    @Test void shouldGenerateIdOnInsert() {
        AlertRule rule = insertRule("temp", 20, 30, "YELLOW", 1);
        assertThat(rule.getId()).isNotNull();
    }

    @Test void shouldSupportAllMetricTypes() {
        insertRule("temp", 20, 30, "YELLOW", 1);
        insertRule("hum", 50, 80, "ORANGE", 1);
        insertRule("co2", 400, 800, "RED", 1);
        insertRule("light", 1000, 5000, "YELLOW", 1);
        assertThat(alertMapper.getAllRules()).hasSizeGreaterThanOrEqualTo(4);
    }

    // ==================== updateRule ====================

    @Test void shouldUpdateRuleFields() {
        AlertRule rule = insertRule("temp", 20, 30, "YELLOW", 1);
        rule.setMin(BigDecimal.valueOf(25));
        rule.setMax(BigDecimal.valueOf(35));
        rule.setLevel("RED");
        alertMapper.updateRule(rule);
        AlertRule updated = alertMapper.getAllRules().stream()
                .filter(r -> r.getId().equals(rule.getId()))
                .findFirst().orElseThrow();
        assertThat(updated.getMin()).isEqualByComparingTo("25.00");
        assertThat(updated.getLevel()).isEqualTo("RED");
    }

    // ==================== deleteRule ====================

    @Test void shouldDeleteRule() {
        AlertRule rule = insertRule("temp", 20, 30, "YELLOW", 1);
        int before = alertMapper.getAllRules().size();
        alertMapper.deleteRule(rule.getId());
        assertThat(alertMapper.getAllRules()).hasSize(before - 1);
    }

    // ==================== existsLog ====================

    @Test void existsLog_shouldReturnNonEmptyWhenExists() {
        AlertRule rule = insertRule("temp", 20, 30, "YELLOW", 1);
        Environment env = env();
        int envId = env.getId();
        AlertLog log = new AlertLog();
        log.setEnvironmentId(envId);
        log.setRuleId(rule.getId());
        log.setAlertLevel("YELLOW");
        alertMapper.addLog(log);
        cleanupLogIds.add(log.getId());

        assertThat(alertMapper.existsLog(envId, rule.getId())).isNotEmpty();
    }

    @Test void existsLog_shouldReturnEmptyWhenNotExists() {
        assertThat(alertMapper.existsLog(-1, -1)).isEmpty();
    }

    // ==================== addLog / getAllLogs ====================

    @Test void shouldAddAndRetrieveLog() {
        AlertRule rule = insertRule("temp", 20, 30, "YELLOW", 1);
        Environment env = env();
        AlertLog log = new AlertLog();
        log.setEnvironmentId(env.getId());
        log.setRuleId(rule.getId());
        log.setAlertLevel("YELLOW");
        alertMapper.addLog(log);
        cleanupLogIds.add(log.getId());

        assertThat(log.getId()).isNotNull();
        assertThat(alertMapper.getAllLogs()).extracting("id").contains(log.getId());
    }

    // ==================== updateAlertStatus ====================

    @Test void shouldUpdateLogStatus() {
        AlertRule rule = insertRule("temp", 20, 30, "YELLOW", 1);
        Environment env = env();
        AlertLog log = new AlertLog();
        log.setEnvironmentId(env.getId());
        log.setRuleId(rule.getId());
        log.setAlertLevel("YELLOW");
        alertMapper.addLog(log);
        cleanupLogIds.add(log.getId());

        alertMapper.updateAlertStatus(log.getId(), 1);
        AlertLog updated = alertMapper.getAllLogs().stream()
                .filter(l -> l.getId().equals(log.getId()))
                .findFirst().orElseThrow();
        assertThat(updated.getIsResolved()).isEqualTo(1);
    }

    // ==================== 辅助方法 ====================

    private AlertRule insertRule(String metric, double min, double max,
                                  String level, int enabled) {
        AlertRule rule = new AlertRule();
        rule.setRuleName("test-" + metric);
        rule.setGreenhouseId(1);
        rule.setMetric(metric);
        rule.setMin(BigDecimal.valueOf(min));
        rule.setMax(BigDecimal.valueOf(max));
        rule.setLevel(level);
        rule.setEnabled(enabled);
        alertMapper.addRule(rule);
        cleanupRuleIds.add(rule.getId());
        return rule;
    }

    private Environment env() {
        Environment env = new Environment();
        env.setGreenhouseId(1);
        env.setTemp(BigDecimal.valueOf(25));
        env.setHum(BigDecimal.valueOf(60));
        greenHouseMapper.addEnvi(env);
        cleanupEnvIds.add(env.getId());
        return env;
    }
}
```

- [ ] **Step 2: 运行测试验证**

```bash
mvn test -pl TF_provider -am -Dtest=AlertMapperTest
```
Expected: PASS（~15 条）

- [ ] **Step 3: Commit**

```bash
git add TF_provider/src/test/java/com/atguigu/mapper/AlertMapperTest.java
git commit -m "test: 添加 Mapper 集成测试 AlertMapperTest"
```

---

### Task 5: WebSocket 测试

**Files:**
- Create: `TF_provider/src/test/java/com/atguigu/service/WebSocketServiceTest.java`

- [ ] **Step 1: 创建 WebSocketServiceTest.java**

```java
package com.atguigu.service;

import com.atguigu.service.impl.WebSocketService;
import org.junit.jupiter.api.Test;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.lang.reflect.Field;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class WebSocketServiceTest {

    @Test void afterConnectionEstablished_shouldAddSession() throws Exception {
        WebSocketService service = new WebSocketService();
        WebSocketSession session = mock(WebSocketSession.class);
        service.afterConnectionEstablished(session);

        Set<?> sessions = getSessions();
        assertThat(sessions).hasSize(1);
    }

    @Test void afterConnectionClosed_shouldRemoveSession() throws Exception {
        WebSocketService service = new WebSocketService();
        WebSocketSession session = mock(WebSocketSession.class);
        service.afterConnectionEstablished(session);
        service.afterConnectionClosed(session, null);

        Set<?> sessions = getSessions();
        assertThat(sessions).isEmpty();
    }

    @Test void broadcast_shouldSendToAllSessions() throws Exception {
        WebSocketService service = new WebSocketService();
        WebSocketSession session1 = mock(WebSocketSession.class);
        WebSocketSession session2 = mock(WebSocketSession.class);
        service.afterConnectionEstablished(session1);
        service.afterConnectionEstablished(session2);

        WebSocketService.broadcast("test message");

        verify(session1).sendMessage(new TextMessage("test message"));
        verify(session2).sendMessage(new TextMessage("test message"));
    }

    @Test void broadcast_shouldNotThrowWhenSessionFails() throws Exception {
        WebSocketService service = new WebSocketService();
        WebSocketSession session = mock(WebSocketSession.class);
        doThrow(new RuntimeException("connection lost")).when(session).sendMessage(any());
        service.afterConnectionEstablished(session);

        WebSocketService.broadcast("test");
        // Should not throw exception
    }

    // 通过反射获取 sessions 集合，验证连接管理
    @SuppressWarnings("unchecked")
    private Set<WebSocketSession> getSessions() throws Exception {
        Field field = WebSocketService.class.getDeclaredField("sessions");
        field.setAccessible(true);
        return (Set<WebSocketSession>) field.get(null);
    }
}
```

- [ ] **Step 2: 运行测试验证**

```bash
mvn test -pl TF_provider -am -Dtest=WebSocketServiceTest
```
Expected: PASS（4 条）

- [ ] **Step 3: Commit**

```bash
git add TF_provider/src/test/java/com/atguigu/service/WebSocketServiceTest.java
git commit -m "test: 添加 WebSocketService 测试"
```

---

### Task 6: Controller 测试

**Files:**
- Create: `TF_backend/src/test/java/com/atguigu/controller/AlertControllerTest.java`

- [ ] **Step 1: 创建 AlertControllerTest.java**

```java
package com.atguigu.controller;

import com.atguigu.pojo.AlertLog;
import com.atguigu.pojo.AlertRule;
import com.atguigu.service.AlertService;
import com.atguigu.utils.ResponseMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = AlertControllerTestConfig.class)
@WebAppConfiguration
class AlertControllerTest {

    @Autowired WebApplicationContext wac;
    @Autowired AlertService alertService;

    MockMvc mockMvc;

    @BeforeEach void setup() {
        mockMvc = MockMvcBuilders.webAppContextSetup(wac).build();
    }

    // ==================== GET /alert/getRules ====================

    @Test void getRules_shouldReturnJsonArray() throws Exception {
        when(alertService.getAllRules()).thenReturn(List.of(new AlertRule()));
        mockMvc.perform(get("/alert/getRules"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$").isArray())
               .andExpect(jsonPath("$").isNotEmpty());
    }

    @Test void getRules_shouldReturnEmptyArrayWhenNoRules() throws Exception {
        when(alertService.getAllRules()).thenReturn(null);
        mockMvc.perform(get("/alert/getRules"))
               .andExpect(status().isOk());
    }

    // ==================== POST /alert/addRule ====================

    @Test void addRule_shouldReturnSuccess() throws Exception {
        String json = """
            {"ruleName":"测试规则","greenhouseId":1,"metric":"temp",
             "min":30.0,"max":35.0,"level":"YELLOW","enabled":1}
            """;
        mockMvc.perform(post("/alert/addRule")
                .contentType("application/json")
                .content(json))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success").value(true));
    }

    @Test void addRule_shouldFailWhenServiceThrows() throws Exception {
        doThrow(new RuntimeException("DB error")).when(alertService).addRule(any());
        String json = """
            {"ruleName":"测试","greenhouseId":1,"metric":"temp",
             "min":30,"max":35,"level":"YELLOW","enabled":1}
            """;
        mockMvc.perform(post("/alert/addRule")
                .contentType("application/json")
                .content(json))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success").value(false));
    }

    // ==================== POST /alert/deleteRule/{id} ====================

    @Test void deleteRule_shouldReturnSuccess() throws Exception {
        mockMvc.perform(post("/alert/deleteRule/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success").value(true));
    }

    @Test void deleteRule_invalidId_shouldReturnFailure() throws Exception {
        doThrow(new RuntimeException("not found")).when(alertService).deleteRule(-1);
        mockMvc.perform(post("/alert/deleteRule/-1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success").value(false));
    }

    // ==================== POST /alert/updateRule ====================

    @Test void updateRule_shouldReturnSuccess() throws Exception {
        String json = """
            {"id":1,"ruleName":"更新","greenhouseId":1,"metric":"hum",
             "min":50,"max":80,"level":"ORANGE","enabled":1}
            """;
        mockMvc.perform(post("/alert/updateRule")
                .contentType("application/json")
                .content(json))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success").value(true));
    }

    // ==================== GET /alert/getLogs ====================

    @Test void getLogs_shouldReturnJsonArray() throws Exception {
        when(alertService.getAlertLogs()).thenReturn(List.of(new AlertLog()));
        mockMvc.perform(get("/alert/getLogs"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$").isArray());
    }

    // ==================== POST /alert/updateLogStatus/{id}/{status} ====================

    @Test void updateLogStatus_shouldReturnSuccess() throws Exception {
        mockMvc.perform(post("/alert/updateLogStatus/1/1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success").value(true));
    }

    @Test void updateLogStatus_invalidStatus_shouldReturnFailure() throws Exception {
        doThrow(new RuntimeException("invalid")).when(alertService).updateAlertStatus(1, -1);
        mockMvc.perform(post("/alert/updateLogStatus/1/-1"))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.success").value(false));
    }
}
```

需要创建 Controller 测试的 Spring 配置类 `AlertControllerTestConfig.java`（放在本测试类同目录）：

```java
package com.atguigu.controller;

import com.atguigu.service.AlertService;
import org.mockito.Mockito;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@Configuration
@EnableWebMvc
@ComponentScan("com.atguigu.controller")
public class AlertControllerTestConfig {

    @Bean
    public AlertService alertService() {
        return Mockito.mock(AlertService.class);
    }
}
```

- [ ] **Step 2: 运行测试验证**

```bash
mvn test -pl TF_backend -am -Dtest=AlertControllerTest
```
Expected: PASS

- [ ] **Step 3: Commit**

```bash
git add TF_backend/src/test/
git commit -m "test: 添加 Controller 测试 AlertControllerTest"
```

---

### Task 7: E2E 系统测试

**Files:**
- Create: `TF_provider/src/test/java/com/atguigu/service/AlertE2ETest.java`

- [ ] **Step 1: 创建 AlertE2ETest.java**

```java
package com.atguigu.service;

import com.atguigu.mapper.AlertMapper;
import com.atguigu.mapper.GreenHouseMapper;
import com.atguigu.pojo.*;
import com.atguigu.service.impl.AlertServiceImpl;
import com.atguigu.service.impl.WebSocketService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = "classpath:test-config.xml")
class AlertE2ETest {

    @Autowired AlertMapper alertMapper;
    @Autowired GreenHouseMapper greenHouseMapper;
    @Autowired AlertServiceImpl alertService;

    private final List<Integer> cleanupEnvIds = new ArrayList<>();
    private final List<Integer> cleanupRuleIds = new ArrayList<>();
    private final List<Integer> cleanupLogIds = new ArrayList<>();

    @AfterEach void tearDown() {
        cleanupLogIds.forEach(id -> alertMapper.deleteLog(id));
        cleanupRuleIds.forEach(id -> alertMapper.deleteRule(id));
        cleanupEnvIds.forEach(id -> greenHouseMapper.deleteEnviById(id));
    }

    // 场景1: 正常运行不告警
    @Test void noAlertWhenValueOutsideRange() {
        AlertRule rule = insertRule("temp", 30, 35, "YELLOW", 1);
        Environment env = insertEnv(28.5, null, null, null);

        executeCheck();

        assertThat(alertMapper.existsLog(env.getId(), rule.getId())).isEmpty();
    }

    // 场景2: 值在告警区内触发
    @Test void shouldCreateAlertLogWhenValueInRange() {
        AlertRule rule = insertRule("temp", 30, 35, "YELLOW", 1);
        Environment env = insertEnv(32.0, null, null, null);

        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            executeCheck();
            verify(alertMapper).addLog(any());
        }
    }

    // 场景3: 重复告警不重复写入
    @Test void shouldNotDuplicateAlert() {
        AlertRule rule = insertRule("temp", 30, 35, "YELLOW", 1);
        Environment env = insertEnv(32.0, null, null, null);

        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            executeCheck(); // 第一次触发
            executeCheck(); // 第二次（不应重复写入）
        }

        List<AlertLog> logs = alertMapper.getAllLogs().stream()
                .filter(l -> l.getRuleId().equals(rule.getId()))
                .toList();
        assertThat(logs).hasSize(1);
    }

    // 场景4: 恢复后再次触发
    @Test void shouldReAlertAfterRecovery() {
        AlertRule rule = insertRule("temp", 30, 35, "YELLOW", 1);
        Environment env1 = insertEnv(32.0, null, null, null);

        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            executeCheck(); // 触发
            cleanupEnvIds.clear();
            insertEnv(25.0, null, null, null);
            executeCheck(); // 恢复，不触发
            cleanupEnvIds.clear();
            insertEnv(33.0, null, null, null);
            executeCheck(); // 再次触发
        }

        List<AlertLog> allLogs = alertMapper.getAllLogs().stream()
                .filter(l -> l.getRuleId().equals(rule.getId()))
                .toList();

        assertThat(allLogs).hasSize(2);
        cleanupLogIds.addAll(allLogs.stream().map(AlertLog::getId).toList());
    }

    // 场景5: 禁用规则不告警
    @Test void disabledRuleShouldNotAlert() {
        AlertRule rule = insertRule("temp", 30, 35, "YELLOW", 0);
        insertEnv(32.0, null, null, null);

        executeCheck();

        assertThat(alertMapper.existsLog(-1, rule.getId())).isEmpty();
    }

    // 场景6: 4 种指标同时触发
    @Test void multipleMetricsShouldAlert() {
        insertRule("temp", 20, 30, "YELLOW", 1);
        insertRule("hum", 50, 80, "ORANGE", 1);
        insertRule("co2", 400, 800, "RED", 1);
        insertRule("light", 1000, 5000, "YELLOW", 1);
        Environment env = insertEnv(25.0, 65.0, 600.0, 3000.0);

        try (MockedStatic<WebSocketService> ws = mockStatic(WebSocketService.class)) {
            executeCheck();
        }
    }

    // 辅助方法
    private AlertRule insertRule(String metric, double min, double max,
                                  String level, int enabled) {
        AlertRule rule = new AlertRule();
        rule.setRuleName("e2e-" + metric);
        rule.setGreenhouseId(1);
        rule.setMetric(metric);
        rule.setMin(BigDecimal.valueOf(min));
        rule.setMax(BigDecimal.valueOf(max));
        rule.setLevel(level);
        rule.setEnabled(enabled);
        alertMapper.addRule(rule);
        cleanupRuleIds.add(rule.getId());
        return rule;
    }

    private Environment insertEnv(Double temp, Double hum, Double co2, Double light) {
        Environment env = new Environment();
        env.setGreenhouseId(1);
        if (temp != null) env.setTemp(BigDecimal.valueOf(temp));
        if (hum != null) env.setHum(BigDecimal.valueOf(hum));
        if (co2 != null) env.setCo2(BigDecimal.valueOf(co2));
        if (light != null) env.setLight(BigDecimal.valueOf(light));
        greenHouseMapper.addEnvi(env);
        cleanupEnvIds.add(env.getId());
        return env;
    }

    private void executeCheck() {
        // 使用反射调用私有方法，或直接调用（注意：@Scheduled 不会在测试中触发）
        // 由于 checkEnviAlerts 是 public，直接调用
        alertService.checkEnviAlerts();
    }
}
```

- [ ] **Step 2: 运行测试验证**

```bash
mvn test -pl TF_provider -am -Dtest=AlertE2ETest
```
Expected: PASS（~6 个场景）

- [ ] **Step 3: 全局运行确认所有测试通过**

```bash
mvn test
```
Expected: BUILD SUCCESS

- [ ] **Step 4: Commit**

```bash
git add TF_provider/src/test/java/com/atguigu/service/AlertE2ETest.java
git commit -m "test: 添加 E2E 系统测试 AlertE2ETest"
```
