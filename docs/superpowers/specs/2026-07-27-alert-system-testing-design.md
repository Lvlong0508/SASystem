# 智慧农业管理系统 — 预警模块测试设计方案

## 1. 概述

### 1.1 目标

梳理设备阈值、消息推送、实时告警核心业务流程，采用边界值 + 场景法设计 200+ 功能测试用例，覆盖正常数值、临界阈值、空数据、离线设备等异常场景。

### 1.2 测试范围

| 模块 | 范围 |
|------|------|
| **POJO 层** | AlertRule、AlertLog 的 setter 校验逻辑 |
| **Service 层** | AlertServiceImpl.checkEnviAlerts() 阈值判断、重复检查、通知触发 |
| **Mapper 层** | AlertMapper 的 CRUD SQL、existsLog 查询 |
| **Controller 层** | AlertController 6 个 REST API 端点 |
| **WebSocket** | 连接建立、消息广播、连接断开 |
| **E2E 流程** | 硬件上报 → 阈值判断 → 告警写入 → WebSocket 推送 |

### 1.3 测试技术栈

| 框架 | 版本 | 用途 |
|------|------|------|
| JUnit Jupiter | 5.10.1 | 测试引擎 |
| Mockito | 5.8.0 | Service 层 Mock |
| Spring Test | 6.0.6 | 集成测试上下文 |
| AssertJ | 3.24.2 | 链式断言 |
| MockMvc | 6.0.6 | Controller 测试 |

## 2. 测试架构（6 层金字塔）

```
E2E 系统测试         ~20 条   模拟硬件→告警→WebSocket（真实 DB）
Controller API 测试  ~40 条   MockMvc + Mock Service
Mapper 集成测试      ~30 条   真实 MySQL，@AfterEach 清理
WebSocket 测试       ~20 条   连接建立/断开/广播
Service 单元测试     ~80 条   Mockito Mock Mapper，纯逻辑覆盖  ⭐核心
POJO 单元测试        ~30 条   AlertRule/AlertLog setter 边界值
                    ─────
                    ~220 条
```

## 3. 测试数据管理

### 3.1 本地 MySQL 策略

- 连接现有 `mybatis-example` 数据库（复用 `jdbc.properties` 配置）
- 测试前通过显式 SQL 插入测试数据
- 测试后在 `@AfterEach` 中按依赖逆序删除插入的数据（子→父）
- 不使用 `@Transactional` 回滚（避免事务管理器未配置的风险）

### 3.2 清理顺序

```
alert_log → environment → alert_rule → greenhouse
（有外键约束，必须从子表向父表删除）
```

## 4. POJO 单元测试（~30 条）

### 4.1 AlertRuleTest

| 测试点 | 方法 | 输入 | 期望输出 |
|--------|------|------|---------|
| 有效指标 | setMetric() | "temp"/"hum"/"co2"/"light" | 原值返回 |
| 无效指标 | setMetric() | ""/"abc"/null | "Unknown" |
| 有效级别 | setLevel() | "YELLOW"/"ORANGE"/"RED" | 原值返回 |
| 大小写容错 | setLevel() | "yellow"/"Yellow" | "YELLOW" |
| 无效级别 | setLevel() | "invalid"/null | "Unknown" |
| 有效启用 | setEnabled() | 0/1 | 0/1 |
| 无效启用 | setEnabled() | 2/-1/null | -1 |

### 4.2 AlertLogTest

| 测试点 | 输入 | 期望输出 |
|--------|------|---------|
| setAlertLevel 有效值 | "YELLOW" | "YELLOW" |
| setAlertLevel 无效值 | "invalid" | "Unknown" |
| setIsResolved 0/1 | 0/1 | 0/1 |
| setIsResolved 非法值 | 2 | -1 |

**方法分布：** 等价类 50% + 边界值 30% + 异常 20%

## 5. Service 单元测试（~80 条）⭐

### 5.1 核心逻辑

```java
isAlert = (min <= value <= max)  // 范围即告警区
```

### 5.2 边界值 × 4 指标（~32 条）

| 测试点 | 规则 | value | 期望 |
|--------|------|-------|------|
| 范围内典型值 | [20,30] | 25.0 | 告警 |
| 等于 min | [20,30] | 20.0 | 告警 |
| 等于 max | [20,30] | 30.0 | 告警 |
| 略低于 min | [20,30] | 19.99 | 不告警 |
| 略高于 max | [20,30] | 30.01 | 不告警 |
| 极低值 | [20,30] | 0.0 | 不告警 |
| 极高值 | [20,30] | 100.0 | 不告警 |
| 单点 min=max | [25,25] | 25.0 | 告警 |

以上 × 4 指标（temp/hum/co2/light）= 32 条

### 5.3 异常场景（~25 条）

| 场景 | 条件 | 期望 |
|------|------|------|
| env 为 null | Mapper 返回 null | 跳过规则 |
| 规则已禁用 | enabled=0 | 不检查 |
| 重复告警 | existsLog 非空 | 不重复写入 |
| 多条规则同时命中 | 2 条规则都触发 | 写入 2 条 log |
| 无规则 | 空列表 | 不执行 |
| Mapper 异常 | 抛出 RuntimeException | 事务回滚 |

### 5.4 WebSocket 验证（~10 条）

- 使用 `Mockito.mockStatic(WebSocketService.class)` 验证 broadcast 调用次数和消息格式
- 验证消息模板：`{地址} -- {指标名} 超出范围[{min}, {max}], 当前值{value}, 级别:{level}`

### 5.5 定时调度验证（~5 条）

- 验证 `@Scheduled(fixedRate = 10000)` 注解存在

### 5.6 代码结构

```java
@ExtendWith(MockitoExtension.class)
class AlertServiceImplUnitTest {
    @Mock GreenHouseMapper greenHouseMapper;
    @Mock AlertMapper alertMapper;
    @InjectMocks AlertServiceImpl alertService;

    @Test void shouldAlertWhenValueInRange() { ... }
    @Test void shouldNotAlertWhenValueBelowMin() { ... }
    @Test void shouldSkipWhenEnvNull() { ... }
    @Test void shouldNotDuplicateAlert() { ... }
}
```

**方法分布：** 边界值 40% + 场景法 35% + 异常 25%

## 6. Mapper 集成测试（~30 条）

### 6.1 测试配置

```java
@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = "classpath:test-config.xml")
```

test-config.xml 复用项目的 `DataSourceJavaConfig` + `MapperJavaConfig`。

### 6.2 用例分组

| 方法 | 用例数 | 关键测试点 |
|------|--------|-----------|
| getAllRules | 3 | 正常返回、空表 |
| getAllEnabledRules | 4 | enabled=0/1 混合筛选 |
| addRule | 4 | 写入后自增 id、各指标类型 |
| updateRule | 4 | 更新 min/max/level、不存在 id |
| deleteRule | 3 | 正常删除、不存在 id |
| addLog | 3 | 正常写入、自增 |
| getAllLogs | 3 | 关联查询字段正确 |
| existsLog | 4 | 存在/不存在/null 参数 |
| updateAlertStatus | 2 | 0→1、不存在 id |

### 6.3 数据清理

```java
@AfterEach void tearDown() {
    cleanupLogIds.forEach(id -> alertMapper.deleteLog(id));
    cleanupRuleIds.forEach(id -> alertMapper.deleteRule(id));
}
```

**方法分布：** 场景法 50% + 等价类 30% + 边界值 20%

## 7. Controller 测试（~40 条）

### 7.1 用例分组

| 端点 | 方法 | 用例 | 验证内容 |
|------|------|------|---------|
| /alert/getRules | GET | 4 | JSON 数组、空数组、字段完整 |
| /alert/addRule | POST | 8 | 合法 JSON、缺字段、null min/max、无效级别/指标 |
| /alert/updateRule | POST | 6 | 完整更新、id 不存在、部分更新 |
| /alert/deleteRule/{id} | POST | 4 | 存在、不存在、负数、0 |
| /alert/getLogs | GET | 4 | JSON 数组、空数组 |
| /alert/updateLogStatus/{id}/{status} | POST | 6 | 0→1、1→0、无效 status、不存在 id、负数 |

### 7.2 代码结构

```java
@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = { WebJavaConfig.class })
@WebAppConfiguration
class AlertControllerTest {
    MockMvc mockMvc;

    @Test void addRule_shouldReturnSuccess() throws Exception {
        mockMvc.perform(post("/alert/addRule")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.code").value(200));
    }
}
```

**方法分布：** 场景法 40% + 异常 35% + 边界值 25%

## 8. E2E 系统测试（~20 条）

### 8.1 场景用例

| # | 场景 | 前置 | 操作 | 验证 |
|---|------|------|------|------|
| 1 | 正常运行不告警 | 规则 [30,35] | 上报 temp=28.5 | log 无新增 |
| 2 | 进入告警区 | 规则 [30,35] | 上报 temp=32.0 | log 1 条 YELLOW |
| 3 | 重复不重复写 | 同 2 | 重复上报 32.0 | log 仍 1 条 |
| 4 | 恢复后再次触发 | 规则 [30,35] | 32.0→29.0→32.0 | log 最终 2 条 |
| 5 | 禁用规则不告警 | 规则 disabled | 上报 temp=32.0 | log 无新增 |
| 6 | 4 指标同时触发 | 4 条规则 | 全部在范围内 | log 4 条 |
| 7 | 无环境数据 | greenhouse 无数据 | 无上报 | 跳过不告警 |
| 8 | 多规则同指标 | 2 条 temp 规则 | 命中二者 | log 2 条 |

### 8.2 代码结构

```java
@ExtendWith(SpringExtension.class)
@ContextConfiguration(locations = {"classpath:test-config.xml"})
class AlertE2ETest {
    @AfterEach void tearDown() {
        cleanupLogIds.forEach(id -> alertMapper.deleteLog(id));
        cleanupEnvIds.forEach(id -> environmentMapper.deleteEnv(id));
    }
    // 完整调用链路验证
}
```

## 9. 测试用例汇总

| 层级 | 测试类 | 用例数 | 占比 |
|------|--------|--------|------|
| POJO 单元 | AlertRuleTest + AlertLogTest | 30 | 14% |
| Service 单元 | AlertServiceImplUnitTest | 80 | 36% |
| Mapper 集成 | AlertMapperTest | 30 | 14% |
| Controller | AlertControllerTest | 40 | 18% |
| WebSocket | WebSocketServiceTest | 20 | 9% |
| E2E 系统 | AlertE2ETest | 20 | 9% |
| **合计** | | **~220** | **100%** |

**方法分布：** 场景法 35% + 边界值 30% + 等价类 25% + 错误路径 10%

## 10. 测试实施步骤

| 阶段 | 内容 | 预计工时 |
|------|------|---------|
| 1 | 根 pom.xml 添加测试依赖 + maven-surefire-plugin | 0.5h |
| 2 | 各模块创建 test 目录 + test-config.xml | 0.5h |
| 3 | 编写 POJO 单元测试 | 1h |
| 4 | 编写 Service 单元测试（核心 ~80 条） | 3h |
| 5 | 编写 Mapper 集成测试 | 1.5h |
| 6 | 编写 Controller 测试 | 2h |
| 7 | 编写 E2E 测试 + WebSocket | 2h |
| 8 | 全局运行验证 + 修复 | 1h |
| **合计** | | **~11.5h** |
