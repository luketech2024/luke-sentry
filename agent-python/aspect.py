"""
切面装饰器模块 - SkyWalking 集成版本
实现类似Java切面的功能，记录方法入参、出参、耗时、接口名、类名
已集成 SkyWalking Python Agent，支持分布式追踪
"""
import time
import functools
import traceback
import inspect
from typing import Any, Callable, Optional
import json
import logging
import logging.handlers
import os
import queue
import threading
import urllib.request

def _safe_serialize_obj(val: Any) -> Any:
    """
    将常见 Web 框架对象序列化为可 JSON 化的数据结构。
    - FastAPI / Pydantic: BaseModel -> dict
    - Starlette Request: 提取 method/path/query
    - 其他对象：尽量转为 str
    """
    if val is None or isinstance(val, (str, int, float, bool)):
        return val

    # bytes
    if isinstance(val, (bytes, bytearray)):
        try:
            return val.decode("utf-8")
        except Exception:
            return str(val)

    # dict / list / tuple
    if isinstance(val, dict):
        return {str(k): _safe_serialize_obj(v) for k, v in val.items()}
    if isinstance(val, (list, tuple, set)):
        return [_safe_serialize_obj(v) for v in list(val)]

    # Pydantic v2: model_dump
    if hasattr(val, "model_dump") and callable(getattr(val, "model_dump")):
        try:
            return _safe_serialize_obj(val.model_dump())
        except Exception:
            pass
    # Pydantic v1: dict
    if hasattr(val, "dict") and callable(getattr(val, "dict")):
        try:
            return _safe_serialize_obj(val.dict())
        except Exception:
            pass

    # Starlette/FastAPI Request
    if hasattr(val, "method") and hasattr(val, "url") and hasattr(val, "query_params"):
        try:
            return {
                "_type": "Request",
                "method": str(getattr(val, "method", "")),
                "path": str(getattr(getattr(val, "url", None), "path", "")),
                "query_params": dict(getattr(val, "query_params", {}) or {}),
            }
        except Exception:
            return str(val)

    return str(val)


def _is_request_obj(val: Any) -> bool:
    """判断是否为 Flask/FastAPI/Starlette Request 对象。"""
    return hasattr(val, "method") and hasattr(val, "url") and hasattr(val, "query_params")


def format_exception_reason(error: Exception) -> str:
    """
    格式化异常信息，支持自定义异常编码（类似 Java 的 ExceptionUtil.toString）

    如果异常具有 error_code 和 error_msg 属性（业务异常），会提取错误码和错误消息
    格式类似 Java: BusinessException: 业务通知发送异常\nBusinessException(errorCode='21001', errorMsg='业务通知发送异常', data=...)
    否则使用标准的异常格式
    """
    # 检查异常是否具有 error_code 和 error_msg 属性（业务异常）
    if hasattr(error, 'error_code') and hasattr(error, 'error_msg'):
        # 业务异常，提取错误码和消息（类似 Java 的 SentryException 格式）
        error_code = getattr(error, 'error_code', 'UNKNOWN')
        error_msg = getattr(error, 'error_msg', str(error))
        exception_name = type(error).__name__
        
        # 第一行：异常类名: 异常消息（类似 Java 的 SentryException: 业务通知发送异常）
        reason = f"{exception_name}: {error_msg}\n"
        
        # 第二行：异常详细信息，包含错误码和错误消息（类似 Java 的 SentryException(errorCode=..., errorMsg=...)）
        # 这样便于提取和统计 code='21001', msg='业务通知发送异常'
        error_details = f"{exception_name}(errorCode='{error_code}', errorMsg='{error_msg}'"
        
        # 如果有 data 属性，也包含进去
        if hasattr(error, 'data') and getattr(error, 'data'):
            data = getattr(error, 'data')
            data_str = json.dumps(data, ensure_ascii=False, default=str)
            error_details += f", data={data_str}"
        else:
            error_details += ", data=null"
        
        error_details += ")\n"
        reason += error_details
        
        # 第三行及以后：堆栈信息
        reason += "".join(traceback.format_exception(type(error), error, error.__traceback__))
        return reason
    else:
        # 标准异常格式（类似 Java 的 ExceptionUtil.toString）
        # 第一行：异常类名: 异常消息
        # 后续：堆栈信息
        return f"{type(error).__name__}: {str(error)}\n{traceback.format_exc()}"

# SkyWalking 集成
SKYWALKING_AVAILABLE = False
get_context = None
Tag = None

try:
    from skywalking.trace.context import get_context as _get_context
    from skywalking.trace.tags import Tag as _Tag
    get_context = _get_context
    Tag = _Tag
    SKYWALKING_AVAILABLE = True
except ImportError:
    def get_context():
        return None


def get_app_name() -> str:
    """获取应用名称：LUKE_SENTRY_APP_NAME 环境变量 > app.id / project.name > SkyWalking agent_name"""
    app_name = (os.environ.get('LUKE_SENTRY_APP_NAME')
                or os.environ.get('app.id') or os.environ.get('project.name'))
    if app_name:
        return app_name

    if SKYWALKING_AVAILABLE:
        try:
            from skywalking import config as sw_config
            if hasattr(sw_config, 'agent_name') and sw_config.agent_name:
                return sw_config.agent_name
        except Exception:
            pass

    return "unknown-app"


def get_instance_name() -> str:
    """获取实例名称"""
    instance_name = os.environ.get('instance.name')
    if instance_name:
        return instance_name

    if SKYWALKING_AVAILABLE:
        try:
            from skywalking import config as sw_config
            if hasattr(sw_config, 'agent_instance_name') and sw_config.agent_instance_name:
                return sw_config.agent_instance_name
        except Exception:
            pass

    try:
        import socket
        return socket.gethostname()
    except Exception:
        return "未知实例"


def get_skywalking_trace_id() -> str:
    """从 SkyWalking 上下文中获取 trace_id"""
    if not SKYWALKING_AVAILABLE:
        return None

    try:
        context = get_context()
        if context is None:
            return None

        if hasattr(context, 'segment') and context.segment:
            if hasattr(context.segment, 'related_traces') and context.segment.related_traces:
                trace_id = str(context.segment.related_traces[0])
                if trace_id and trace_id != 'None':
                    return trace_id
    except Exception:
        pass

    return None



# ---------------------------------------------------------------------------
# 上报方式（与 Java SDK 一致）
#   LUKE_SENTRY_REPORTER   log（默认，写日志文件，由 filebeat 推送 Kafka） | http（直连服务端） | both
#   LUKE_SENTRY_SERVER_URL http 上报的服务端地址，如 http://localhost:8080
# ---------------------------------------------------------------------------
_REPORTER = (os.environ.get("LUKE_SENTRY_REPORTER") or "log").strip().lower()
_SERVER_URL = (os.environ.get("LUKE_SENTRY_SERVER_URL") or "").strip().rstrip("/")


class _HttpReporter:
    """内存队列 + 后台线程批量 POST 到 /agent/backApi/submit；队列满时丢弃，失败不重试，不影响业务。"""

    QUEUE_CAPACITY = 10000
    BATCH_SIZE = 200
    FLUSH_INTERVAL = 1.0
    TIMEOUT = 3

    def __init__(self, server_url: str):
        self._endpoint = server_url + "/agent/backApi/submit"
        self._queue = queue.Queue(maxsize=self.QUEUE_CAPACITY)
        self._dropped = 0
        threading.Thread(target=self._loop, name="luke-sentry-reporter", daemon=True).start()

    def offer(self, api_entity: dict):
        entity = dict(api_entity)
        # 服务端按 JSON 结构解析 args / returnVal，非对象值包装为数组
        for key in ("args", "returnVal"):
            val = entity.get(key)
            if val is not None and not isinstance(val, (list, dict)):
                entity[key] = [val]
        try:
            self._queue.put_nowait(entity)
        except queue.Full:
            self._dropped += 1
            if self._dropped == 1 or self._dropped % 10000 == 0:
                logging.getLogger(__name__).warning("luke-sentry 上报队列已满，已丢弃 %d 条", self._dropped)

    def _loop(self):
        while True:
            try:
                batch = [self._queue.get(timeout=self.FLUSH_INTERVAL)]
            except queue.Empty:
                continue
            while len(batch) < self.BATCH_SIZE:
                try:
                    batch.append(self._queue.get_nowait())
                except queue.Empty:
                    break
            try:
                body = json.dumps(batch, ensure_ascii=False, default=str).encode("utf-8")
                req = urllib.request.Request(self._endpoint, data=body, method="POST",
                                             headers={"Content-Type": "application/json; charset=UTF-8"})
                with urllib.request.urlopen(req, timeout=self.TIMEOUT) as resp:
                    resp.read()
            except Exception as e:  # noqa: BLE001 上报失败不影响业务
                logging.getLogger(__name__).debug("luke-sentry 上报失败: %s", e)


_HTTP_REPORTER = None
if _REPORTER in ("http", "both"):
    if _SERVER_URL:
        _HTTP_REPORTER = _HttpReporter(_SERVER_URL)
    else:
        logging.getLogger(__name__).warning("LUKE_SENTRY_REPORTER=%s 但未设置 LUKE_SENTRY_SERVER_URL，HTTP 上报未启用", _REPORTER)


class AspectLogger:
    """
    切面日志记录器（类似 Java 的 ApiMonitorLogger）
    自动初始化，支持按天分割日志文件
    """
    _logger = None
    _initialized = False

    @classmethod
    def _get_log_path(cls) -> str:
        """获取日志文件路径，类似 Java 的 ${logging.path}/monitor/ApiMonitor.log"""
        # 优先从环境变量获取
        logging_path = os.environ.get('logging.path') or os.environ.get('LOG_PATH')
        if logging_path:
            log_dir = os.path.join(logging_path, 'monitor')
            return os.path.join(log_dir, 'ApiMonitor.log')

        # 默认使用当前目录下的 logs/monitor/ApiMonitor.log
        return os.path.join('logs', 'monitor', 'ApiMonitor.log')

    @classmethod
    def _init_logger(cls):
        """初始化日志记录器（单例模式，类似 Java 的 Holder.INSTANCE）"""
        if cls._initialized:
            return

        log_file = cls._get_log_path()
        log_dir = os.path.dirname(log_file)

        # 确保日志目录存在
        if log_dir and not os.path.exists(log_dir):
            os.makedirs(log_dir, exist_ok=True)

        # 创建 logger（单例）
        logger = logging.getLogger('AspectLogger')
        logger.setLevel(logging.INFO)
        logger.propagate = False  # 不向上级 logger 传播（类似 Java 的 setAdditive(false)）

        # 如果已经有 handler，说明已经初始化过了
        if logger.handlers:
            cls._logger = logger
            cls._initialized = True
            return

        # 创建按天分割的文件 handler（类似 Java 的 TimeBasedRollingPolicy）
        # 日志文件名格式：ApiMonitor.log（当前），ApiMonitor.2026-01-26（历史）
        file_handler = logging.handlers.TimedRotatingFileHandler(
            filename=log_file,
            when='midnight',  # 每天午夜分割
            interval=1,  # 每1天
            backupCount=2,  # 保留2天历史（类似 Java 的 MAX_HISTORY = 2）
            encoding='utf-8',
            delay=False
        )
        file_handler.setLevel(logging.INFO)
        file_handler.suffix = '%Y-%m-%d'  # 历史文件后缀格式
        formatter = logging.Formatter('%(message)s')  # 只输出消息，不包含时间戳和级别
        file_handler.setFormatter(formatter)
        logger.addHandler(file_handler)

        # 可选：添加控制台输出（类似 Java 的 ConsoleAppender）
        console_handler = logging.StreamHandler()
        console_handler.setLevel(logging.INFO)
        console_handler.setFormatter(formatter)
        logger.addHandler(console_handler)

        cls._logger = logger
        cls._initialized = True

    @classmethod
    def get_logger(cls):
        """获取日志记录器（类似 Java 的 getLogger()）"""
        if not cls._initialized:
            cls._init_logger()
        return cls._logger

    @classmethod
    def log_method_info(
        cls,
        target_api: str,
        api_note: str,
        args_list: list,
        return_val: Any,
        entry_time: int,
        elapsed_time: int,
        trace_id: str,
        successed: bool,
        failure_reason: str,
        log_file: str = None  # 保留参数以兼容，但不再使用
    ):
        """记录方法信息，输出格式和 Java agent 一致"""
        logger = cls.get_logger()

        out_time = entry_time + elapsed_time

        api_entity = {
            "obtainArgs": True,
            "obtainReturn": True,
            "targetApi": target_api,
            "apiNote": api_note,
            "args": args_list,
            "returnVal": return_val,
            "entryTime": entry_time,
            "outTime": out_time,
            "elpasedTime": elapsed_time,
            "traceID": trace_id,
            "successed": successed,
            "failureReason": failure_reason,
            "instanceName": get_instance_name(),
            "appName": get_app_name(),
            "appType": "python"  # 固定应用类型，用于区分 Python 和 Java 应用
        }

        event_object = {
            "type": "api_invoke",
            "obj": api_entity
        }

        if _REPORTER in ("log", "both"):
            log_message = json.dumps(event_object, ensure_ascii=False, default=str)
            logger.info(log_message)
        if _HTTP_REPORTER is not None:
            _HTTP_REPORTER.offer(api_entity)


def log_aspect(func: Callable = None, api_note: str = None, obtain_args: bool = True, obtain_return: bool = True):
    """
    SkyWalking 集成的切面装饰器

    使用方式:
        @log_aspect(api_note="接口说明")
        def my_method():
            ...

    参数：
    - api_note: 接口说明（类似 Java 的 @ApiMonitor(note="...")）
    - obtain_args: 是否获取入参，默认 True
    - obtain_return: 是否获取返回值，默认 True
    """
    def decorator(f: Callable):
        import asyncio
        is_async = asyncio.iscoroutinefunction(f)

        def get_class_name(fn: Callable) -> str:
            """获取类名或模块名"""
            if hasattr(fn, '__module__'):
                module_name = fn.__module__
                if module_name == '__main__':
                    try:
                        import sys
                        if hasattr(sys.modules.get('__main__'), '__file__'):
                            import os
                            file_name = os.path.basename(sys.modules['__main__'].__file__)
                            return file_name.replace('.py', '')
                        return 'main'
                    except:
                        return 'main'
                return module_name.split('.')[-1]
            return 'Unknown'

        def get_flask_request_params():
            """获取 Flask 请求参数"""
            try:
                from flask import request as flask_request
                if not flask_request:
                    return {}

                params = {}
                # 优先获取 JSON 数据
                if flask_request.is_json:
                    try:
                        json_data = flask_request.get_json()
                        if json_data:
                            return json_data
                    except:
                        pass

                # 获取 GET 参数
                if flask_request.args:
                    params.update(dict(flask_request.args))

                # 获取表单数据
                if flask_request.form:
                    params.update(dict(flask_request.form))

                return params
            except ImportError:
                return {}
            except Exception:
                return {}

        def extract_flask_response_data(result):
            """提取 Flask Response 的实际数据"""
            try:
                from flask import Response as FlaskResponse
                if isinstance(result, FlaskResponse):
                    # 尝试从 response 中提取数据
                    if hasattr(result, 'get_json'):
                        try:
                            return result.get_json()
                        except:
                            pass
                    if hasattr(result, 'data'):
                        try:
                            data = result.data
                            if isinstance(data, bytes):
                                data = data.decode('utf-8')
                            try:
                                return json.loads(data)
                            except:
                                return data
                        except:
                            pass
            except ImportError:
                pass
            except Exception:
                pass
            return result

        def serialize_args(args: tuple, kwargs: dict, func: Callable) -> list:
            """序列化参数"""
            if not obtain_args:
                return []

            all_params = {}

            # 处理位置参数（跳过self）
            start_idx = 0
            if args and hasattr(args[0], '__class__') and hasattr(args[0], '__dict__'):
                start_idx = 1

            # 获取参数名
            param_names = []
            if func:
                try:
                    sig = inspect.signature(func)
                    param_list = list(sig.parameters.keys())
                    if param_list and start_idx > 0:
                        param_list = param_list[start_idx:]
                    param_names = param_list
                except:
                    pass

            # 处理关键字参数
            for key, value in (kwargs or {}).items():
                # Request 参数默认不作为业务入参记录，保持与 Flask 风格一致
                if _is_request_obj(value):
                    continue
                all_params[key] = _safe_serialize_obj(value)

            # 处理位置参数
            position_args = args[start_idx:]
            for i, arg in enumerate(position_args):
                # Request 参数默认不作为业务入参记录
                if _is_request_obj(arg):
                    continue
                if param_names and i < len(param_names):
                    param_name = param_names[i]
                    if param_name not in all_params:
                        all_params[param_name] = _safe_serialize_obj(arg)
                else:
                    all_params[f"arg_{i+1}"] = _safe_serialize_obj(arg)

            # 如果是 Flask 路由函数且没有参数，从 request 获取
            if not all_params and not position_args and not kwargs:
                flask_params = get_flask_request_params()
                if flask_params:
                    all_params = flask_params

            # FastAPI 常见写法：只有一个 payload/body/data 参数时，扁平化输出，
            # 让日志 args 结构与 Flask 更一致（直接是业务字段）
            if len(all_params) == 1:
                only_key = next(iter(all_params.keys()))
                only_val = all_params.get(only_key)
                if only_key in {"payload", "body", "data"} and isinstance(only_val, dict):
                    all_params = only_val

            return [all_params] if all_params else []

        def serialize_return(result: Any) -> Any:
            """序列化返回值"""
            if not obtain_return or result is None:
                return None

            # 尝试提取 Flask Response 数据
            result = extract_flask_response_data(result)

            # 处理可序列化对象
            if isinstance(result, (dict, list, str, int, float, bool, type(None))):
                return result

            return _safe_serialize_obj(result)

        if is_async:
            @functools.wraps(f)
            async def async_wrapper(*args, **kwargs):
                class_name = get_class_name(f)
                method_name = f.__name__
                target_api = f"{class_name}.{method_name}"
                final_api_note = api_note or target_api

                # SkyWalking Span
                span = None
                if SKYWALKING_AVAILABLE:
                    try:
                        context = get_context()
                        if context:
                            span = context.new_local_span(op=final_api_note)
                            span.start()
                            span.tag(Tag(key="class", val=class_name))
                            span.tag(Tag(key="method", val=method_name))
                    except Exception:
                        pass

                start_time = time.time()
                entry_time_ms = int(start_time * 1000)
                error = None
                result = None

                try:
                    result = await f(*args, **kwargs)
                    if span:
                        try:
                            span.tag(Tag(key="status", val="success"))
                        except Exception:
                            pass
                    return result
                except Exception as e:
                    error = e
                    if span:
                        try:
                            span.tag(Tag(key="status", val="error"))
                            span.tag(Tag(key="error", val=str(e)))
                            span.error_occurred()
                        except Exception:
                            pass
                    raise
                finally:
                    duration = time.time() - start_time
                    elapsed_time_ms = int(duration * 1000)

                    if span:
                        try:
                            span.stop()
                        except Exception:
                            pass

                    current_trace_id = get_skywalking_trace_id()
                    args_list = serialize_args(args, kwargs, f)
                    return_val = serialize_return(result) if not error else None
                    failure_reason = format_exception_reason(error) if error else None

                    AspectLogger.log_method_info(
                        target_api=target_api,
                        api_note=final_api_note,
                        args_list=args_list,
                        return_val=return_val,
                        entry_time=entry_time_ms,
                        elapsed_time=elapsed_time_ms,
                        trace_id=current_trace_id,
                        successed=error is None,
                        failure_reason=failure_reason
                    )

            return async_wrapper
        else:
            @functools.wraps(f)
            def sync_wrapper(*args, **kwargs):
                class_name = get_class_name(f)
                method_name = f.__name__
                target_api = f"{class_name}.{method_name}"
                final_api_note = api_note or target_api

                # SkyWalking Span
                span = None
                if SKYWALKING_AVAILABLE:
                    try:
                        context = get_context()
                        if context:
                            span = context.new_local_span(op=final_api_note)
                            span.start()
                            span.tag(Tag(key="class", val=class_name))
                            span.tag(Tag(key="method", val=method_name))
                    except Exception:
                        pass

                start_time = time.time()
                entry_time_ms = int(start_time * 1000)
                error = None
                result = None

                try:
                    result = f(*args, **kwargs)
                    if span:
                        try:
                            span.tag(Tag(key="status", val="success"))
                        except Exception:
                            pass
                    return result
                except Exception as e:
                    error = e
                    if span:
                        try:
                            span.tag(Tag(key="status", val="error"))
                            span.tag(Tag(key="error", val=str(e)))
                            span.error_occurred()
                        except Exception:
                            pass
                    raise
                finally:
                    duration = time.time() - start_time
                    elapsed_time_ms = int(duration * 1000)

                    if span:
                        try:
                            span.stop()
                        except Exception:
                            pass

                    current_trace_id = get_skywalking_trace_id()
                    args_list = serialize_args(args, kwargs, f)
                    return_val = serialize_return(result) if not error else None
                    failure_reason = format_exception_reason(error) if error else None

                    AspectLogger.log_method_info(
                        target_api=target_api,
                        api_note=final_api_note,
                        args_list=args_list,
                        return_val=return_val,
                        entry_time=entry_time_ms,
                        elapsed_time=elapsed_time_ms,
                        trace_id=current_trace_id,
                        successed=error is None,
                        failure_reason=failure_reason
                    )

            return sync_wrapper

    if func is None:
        return decorator
    else:
        return decorator(func)


class TraceContext:
    """
    Trace上下文管理器（保留以兼容旧代码，但不再需要）
    日志文件路径现在由 AspectLogger 自动管理
    """
    @classmethod
    def set_default_log_file(cls, log_file: str):
        """设置默认日志文件路径（已废弃，保留以兼容旧代码）"""
        pass  # 不再需要，日志路径由 AspectLogger 自动管理

    @classmethod
    def get_log_file(cls) -> str:
        """获取当前服务的日志文件路径（已废弃，保留以兼容旧代码）"""
        return None  # 不再需要
