# luke-sentry

一个面向中小团队的应用监控与告警平台：后端接口调用追踪、JVM/GC 指标、前端（H5）监控、K8s 资源监控与多渠道告警，自带 Arthas 在线诊断。

## 功能

- **后端监控**：通过 Java SDK（`@ApiMonitor`）或 SkyWalking 插件、Python 装饰器（`@log_aspect`）采集接口入参、出参、耗时、异常和 traceId；实时流量、耗时分位、异常明细、链路详情（SkyWalking）
- **JVM / GC**：堆与非堆内存、CPU、Young/Old GC 次数与耗时，应用启停通知
- **前端监控**：PV/UV、JS 错误（sourcemap 还原）、资源加载错误、接口请求、页面性能、用户行为轨迹、自定义埋点
- **K8s**：Pod CPU / 内存 / 重启（基于 Prometheus + kube-state-metrics，可选）
- **告警**：异常规则（JSONPath）告警与阈值告警，支持站内信、邮件、钉钉、企业微信、短信、语音、Webhook
- **在线诊断**：内置 Arthas Tunnel Server
- **项目隔离**：用户与应用按项目隔离；每个项目可使用独立的 InfluxDB / Prometheus / SkyWalking

## 架构

```
 ┌──────────────┐  HTTP 直连 / 日志 → filebeat → Kafka(可选)
 │ Java SDK     │──────────────────────────┐
 │ SkyWalking 插件│                          ▼
 │ Python 探针   │                 ┌──────────────────┐     ┌──────────┐
 └──────────────┘                 │ luke-sentry-server│────▶│ InfluxDB │ 时序数据
 ┌──────────────┐  HTTP           │  (Netty, :8080)   │     └──────────┘
 │ 前端 H5 SDK   │───────────────▶│                   │────▶ MySQL   配置/用户/告警
 └──────────────┘                 │                   │────▶ Redis   缓存同步/任务锁
 ┌──────────────┐  /api /openApi  └──────────────────┘
 │ web 控制台    │────────────────────────▲      └─────▶ SkyWalking / Prometheus（可选）
 └──────────────┘
```

| 目录 | 说明 |
|---|---|
| `luke-sentry-server` | 服务端：采集、统计查询、告警、定时任务、Arthas tunnel |
| `luke-sentry-storage` | InfluxDB / Prometheus 访问、MySQL 实体与 Mapper |
| `luke-sentry-common` | 公共类型：错误码、异常、分页、查询条件 |
| `luke-sentry-sdk` | Java SDK（Java 8+，无 Spring 依赖） |
| `luke-sentry-agent` | SkyWalking Java agent 插件 |
| `agent-python` | Python 探针（Flask / FastAPI） |
| `web` | 控制台（Vue 3） |
| `deploy` | docker-compose、建表 SQL |
| `benchmark/k6` | 压测脚本 |

## 快速开始

需要 JDK 8+（推荐 17）、Maven 3.6+、Docker。

```bash
# 1. 构建服务端
mvn -pl luke-sentry-server -am package -DskipTests

# 2. 启动 MySQL、Redis、InfluxDB、服务端和控制台
cd deploy
export JWT_SECRET=$(openssl rand -hex 32)
docker compose up -d --build

# 3. 打开 http://localhost:8000 ，注册账号时项目选择“默认项目”
```

需要 Kafka 通道时：`docker compose --profile kafka up -d`，并以 `KAFKA_ENABLED=true` 启动服务端。

## 接入应用

### Java

```xml
<dependency>
    <groupId>com.luke.sentry</groupId>
    <artifactId>luke-sentry-sdk</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

```java
@ApiMonitor(note = "订单详情")
public OrderDTO detail(Long id) { ... }
```

使用 SkyWalking Java agent 运行应用，并把 `luke-sentry-agent-*.jar` 放进 agent 的 `plugins/` 目录。上报方式通过 JVM 参数或环境变量配置：

| 系统属性 / 环境变量 | 说明 |
|---|---|
| `luke.sentry.app-name` / `LUKE_SENTRY_APP_NAME` | 应用名（默认取 `spring.application.name`） |
| `luke.sentry.reporter` / `LUKE_SENTRY_REPORTER` | `log`（默认，写 `${logging.path}/monitor/*.log`，由 filebeat 推送 Kafka）、`http`、`both` |
| `luke.sentry.server-url` / `LUKE_SENTRY_SERVER_URL` | `http` 模式的服务端地址，如 `http://localhost:8080` |

Kafka 模式下 filebeat 需把 `ApiMonitor.log`、`JvmMonitor.log`、GC 日志分别推送到 `api-monitor-log`、`jvm-monitor-log`、`jvm-gc-monitor-log` 主题，消息内容为日志原文。

### Python

见 [agent-python/README.md](agent-python/README.md)。

### 前端 H5

页面埋点 SDK 向 `/agent/frontApi/submit`（单条）或 `/agent/frontApi/batchSubmit`（批量）上报，`metaData.webMonitorId` 即应用名。

未在控制台登记的应用首次上报时会自动归入 `luke-sentry.auto-register-project` 指定的项目（默认 `default`）。

## 配置

服务端配置见 [`luke-sentry-server/src/main/resources/application.yml`](luke-sentry-server/src/main/resources/application.yml)，主要项：

| 配置 | 说明 |
|---|---|
| `luke-sentry.jwt.secret` | **必填**，登录令牌签名密钥 |
| `luke-sentry.influx.*` | InfluxDB 1.x 地址与账号 |
| `luke-sentry.kafka.enabled` | 是否消费 Kafka（默认 false） |
| `luke-sentry.prometheus.*` / `luke-sentry.skywalking.*` | K8s 资源监控、链路详情，默认关闭 |
| `luke-sentry.projects.<key>.*` | 按项目覆盖 influx / prometheus / skywalking |
| `luke-sentry.job.*` | 定时任务周期，多实例部署时通过 Redis 锁保证单实例执行 |
| `luke-sentry.notice.*` | 邮件 SMTP、企业微信、短信/语音网关 |

## 开发

```bash
mvn test                       # 后端单元测试
cd web && yarn install && yarn dev
```

## 许可证

[MIT](LICENSE)。第三方组件及其许可证见 [NOTICE](NOTICE)。
