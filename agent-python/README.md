# Python Aspect 插件使用说明

> luke-sentry Python 探针：用 `@log_aspect` 装饰接口函数，采集入参、出参、耗时、异常和 SkyWalking traceId，数据格式与 Java SDK 一致。

## 上报方式

| 环境变量 | 说明 |
|---|---|
| `LUKE_SENTRY_APP_NAME` | 应用名（未设置时依次取 `app.id`、`project.name`、SkyWalking `agent_name`） |
| `LUKE_SENTRY_REPORTER` | `log`（默认，写 `logs/monitor/ApiMonitor.log`，由 filebeat 推送到 Kafka 的 `api-monitor-log`）、`http`（直连服务端）、`both` |
| `LUKE_SENTRY_SERVER_URL` | `http` 模式下的服务端地址，如 `http://localhost:8080` |

示例服务额外支持：`SW_AGENT_COLLECTOR_BACKEND_SERVICES`（SkyWalking OAP 地址，默认 `localhost:11800`）、`JAVA_BACKEND_BASE_URL`（被调用的 Java 服务地址）。

## 安装依赖

```bash
python3 -m pip install -r requirements.txt


#请求框架  
# 1、Flask（轻量级 同步 Web 框架）  
# 2、FastAPI（现代化、高性能 Web 框架）需含 Uvicorn（ASGI 服务器）
# Requests（HTTP 客户端库）

```

## 快速开始

### 1. 基本使用

```python
from aspect import log_aspect

@app.route('/api/example', methods=['GET', 'POST'])
@log_aspect(api_note="示例接口")
def example():
    return {"status": "success"}
```

### 2. 日志自动初始化

日志会自动初始化，无需手动调用：
- 日志路径：`logs/monitor/ApiMonitor.log`（默认）
- 可通过环境变量 `logging.path` 或 `LOG_PATH` 自定义路径
- 自动按天分割日志文件（类似 Java 的 TimeBasedRollingPolicy）
- 保留 2 天历史日志

**不再需要以下代码：**
```python
# ❌ 不再需要
AspectLogger.init_logger(log_file_a)
TraceContext.set_default_log_file(log_file_a)
```

### 3. 业务异常定义

在业务代码中定义自己的异常类（类似 Java 的 SentryException）：

```python
# 在业务代码中定义
class BusinessException(Exception):
    """业务异常类，支持错误码"""
    def __init__(self, error_code: str, error_msg: str, data: Any = None):
        self.error_code = error_code
        self.error_msg = error_msg
        self.data = data
        super().__init__(f"[{error_code}] {error_msg}")

# 使用
@app.route('/api/user', methods=['GET'])
@log_aspect(api_note="获取用户信息")
def get_user():
    user_id = request.args.get('user_id')
    if not user_id:
        raise BusinessException(
            error_code="E001",
            error_msg="缺少必需参数: user_id",
            data={"required_fields": ["user_id"]}
        )
    # ...
```

aspect.py 会自动识别具有 `error_code` 和 `error_msg` 属性的异常，并格式化输出。

## 运行示例

```bash
# 启动服务A
python3 service_a.py

# 启动服务B
python3 service_b.py

# 启动服务A（FastAPI 版本，用于验证 @log_aspect 对 FastAPI Request/Pydantic 的支持）
uvicorn service_a_fastapi:app --host 0.0.0.0 --port 8002

```

## 测试请求  service_a_fastapi.py

```bash

# 测试正常接口，请求python服务
curl -X POST http://localhost:8000/get-user-info \
  -H "Content-Type: application/json" \
  -d '{"query": "user_info", "filters": {"active": true}}'

# 测试正常接口，请求java后端服务
curl -X POST http://localhost:8000/get-tenant-id-by-name \
-H "Content-Type: application/json" \
-d '{"name": "ADMIN"}'

# 测试异步接口
curl -X POST http://localhost:8000/get-user-info-async \
  -H "Content-Type: application/json" \
  -d '{"query": "user_info", "filters": {"active": true}}'

# 测试异常接口
curl -X POST http://localhost:8000/test-exception-1 \
  -H "Content-Type: application/json" \
  -d '{"test": "data"}'

# 测试业务异常（带错误码）
curl -X POST http://localhost:8000/test-exception-3 \
  -H "Content-Type: application/json" \
  -d '{"user_id": "123"}'  

# 测试 FastAPI 接口（验证 @log_aspect 对 FastAPI Request + Pydantic 入参）
curl -X POST http://localhost:8002/get-user-info-fastapi \
  -H "Content-Type: application/json" \
  -d '{"query": "user_info", "filters": {"active": true}}'
```

## 测试请求  service_a.py

```bash

# 测试正常接口，请求python服务
curl -X POST http://localhost:8002/get-user-info \
  -H "Content-Type: application/json" \
  -d '{"query": "user_info", "filters": {"active": true}}'

# 测试正常接口，请求java后端服务
curl -X POST http://localhost:8002/get-tenant-id-by-name \
-H "Content-Type: application/json" \
-d '{"name": "ADMIN"}'

# 测试异步接口
curl -X POST http://localhost:8002/get-user-info-async \
  -H "Content-Type: application/json" \
  -d '{"query": "user_info", "filters": {"active": true}}'

# 测试异常接口
curl -X POST http://localhost:8002/test-exception-1 \
  -H "Content-Type: application/json" \
  -d '{"test": "data"}'

# 测试业务异常（带错误码）
curl -X POST http://localhost:8002/test-exception-3 \
  -H "Content-Type: application/json" \
  -d '{"user_id": "123"}'  

# 测试 FastAPI 接口（验证 @log_aspect 对 FastAPI Request + Pydantic 入参）
curl -X POST http://localhost:8002/get-user-info-fastapi \
  -H "Content-Type: application/json" \
  -d '{"query": "user_info", "filters": {"active": true}}'
```


## 日志文件

- 当前日志：`logs/monitor/ApiMonitor.log`
- 历史日志：`logs/monitor/ApiMonitor.2026-01-26`（按日期分割）
- 保留 2 天历史

## 环境变量配置

```bash
# 自定义日志路径
export logging.path=/var/log/myapp
# 或
export LOG_PATH=/var/log/myapp

# 日志将输出到：/var/log/myapp/monitor/ApiMonitor.log
```
