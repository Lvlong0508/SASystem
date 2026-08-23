# 智慧农业管理系统（AI 应用开发项目）

> **持续迭代声明**：本项目是作者的个人学习项目，功能处于持续迭代中，本文档描述可能与实际实现存在出入，请以代码为准。

## 项目定位

一个面向温室大棚的农业物联网管理平台，围绕"环境监测 → 异常预警 → AI 辅助决策"三个环节建设。系统接收硬件上报的环境数据，通过可配置预警规则做定时阈值检测，以 WebSocket 实时推送告警，并接入通义千问提供农业场景 AI 问答。

项目的学习价值集中在：

- 如何用 Spring 6 纯 JavaConfig + Maven 多模块构建边界清晰的分层工程
- 如何构建"检测 → 判重 → 落库 → 推送"一致性的告警闭环
- 如何在不引入 Spring Boot 的情况下完成工程化落地（声明式事务、参数校验、三层测试）

## 架构亮点

### 1. 四模块分层工程

按"基础实体 → 业务接口 → 数据访问 → Web 控制"拆分为 TF_Common / TF_Interface / TF_provider / TF_backend 四个 Maven 模块，依赖严格单向（TF_backend → TF_provider → TF_Interface → TF_Common），模块边界清晰、职责单一：

- 无 Spring Boot 启动类，采用 Servlet 3.0+ 的 `AbstractAnnotationConfigDispatcherServletInitializer` 以纯 JavaConfig 装配 Root 容器（Mapper / Service / DataSource / WebSocket）与 Servlet 容器（WebMvc）
- 全部配置集中于 TF_backend，无 XML 配置（web.xml 仅剩 welcome-file 占位）

### 2. 规则化阈值检测的告警闭环

基于 `@Scheduled` 定时任务 + 可配置预警规则实现"检测 → 判重 → 落库 → 推送"的完整闭环：

- 每 10 秒扫描启用规则，按指标（温度 / 湿度 / CO2 / 光照）分派，取该棚最新环境数据比对，预警级别支持多级（YELLOW / ORANGE / RED）
- 落库前 `existsLog` 判重，避免同一环境与规则重复告警
- 整批扫描以 `@Transactional` 包裹，保证批次一致性

### 3. WebSocket 实时告警推送

服务端以静态线程安全 Set 管理会话，广播时单会话异常隔离、不影响其他会话；前端配套断线 5 秒自动重连、消息队列排队与弹窗节流（互斥显示），解决弱网下告警丢失与消息轰炸问题。

### 4. 硬件数据接入与容错

- 支持单条 / 批量上报，批量采用部分成功语义（逐条校验并统计成功 / 失败 / 错误）
- 对温度、湿度、CO2、光照做物理合理范围校验，非法数据直接拦截

### 5. 存储过程承载跨表事务 + 时序索引

- 新增大棚通过存储过程在事务内先插 greenhouse 再插 environment，OUT 参数回传新 ID；删除采用外键级联
- environment 表建 `(greenhouse_id, created_at DESC)` 时序索引，优化按棚查询最新环境数据的性能

### 6. 三层测试体系

- **单元测试**：Mockito 对四指标做边界值矩阵（min / max / 临界 / 极值），静态 mock 广播并断言消息格式
- **集成测试**：连接真实 MySQL，验证防重复告警、恢复后再告警、禁用规则不告警
- **控制器测试**：Spring Test + MockMvc，断言 JSON 反序列化结果

## 工程思想

| 实践 | 说明 |
|---|---|
| 分层职责 | 四模块严格单向依赖，实体 / 接口 / 数据 / Web 分离 |
| 声明式事务 | Service 层 `@Transactional`，扫描批次整体一致 |
| 静态会话管理 | 线程安全 Set + 单会话异常隔离，广播不因个别会话失败中断 |
| 判重优先 | 落库前 `existsLog` 判重，避免重复告警刷屏 |
| 测试分层 | 单测 / 集成 / 接口三层，用测试固化边界行为 |

## 技术栈

| 端 | 技术 |
|----|------|
| 后端 | Java 17 · Spring 6 · SpringMVC · MyBatis · Druid 连接池 |
| 实时通信 | Spring WebSocket |
| AI | DashScope 通义千问 SDK（qwen-turbo，需自行配置 API Key） |
| 前端 | 原生 HTML / JS · Vue 2（大屏） · ECharts · SweetAlert2 · axios |
| 数据库 | MySQL（存储过程 / 时序索引 / 外键级联） |

## 后端目录导读

```
TF_Common/      基础实体 + 工具类（无任何依赖）
TF_Interface/   业务接口层
TF_provider/    Mapper + MyBatis XML + Service 实现 + WebSocket 会话管理
TF_backend/     Controller + 全部 Spring JavaConfig（启动入口）
sql/            建库建表脚本（含存储过程）
```

## 本地运行

### 环境要求

- JDK 17+、Maven 3.8+
- MySQL 8.0+
- Tomcat 10.1+（Servlet 6.0，war 部署）

### 步骤

1. 依次执行 `sql/` 下的建表脚本初始化数据库（用户表 → 大棚和环境表 → 预警表 → 权限角色表）
2. 修改 `TF_backend/src/main/resources/jdbc.properties` 中的数据库连接
3. `mvn clean install` 构建
4. 将 TF_backend 打出的 war 部署到 Tomcat 后启动

### 运行测试

```bash
mvn test
```