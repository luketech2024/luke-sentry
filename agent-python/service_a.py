# service_a.py
import os
import json
import asyncio
from typing import Any
from flask import Flask, request, jsonify
import requests
from skywalking import agent, config
from skywalking.trace.context import get_context

from aspect import log_aspect

# 服务B基础URL变量
SERVICE_B_BASE_URL = 'http://localhost:8001'

# Java 后端应用基础URL
JAVA_BACKEND_BASE_URL = os.environ.get("JAVA_BACKEND_BASE_URL", "http://localhost:8080")


# 业务异常定义（类似 Java 的 SentryException）
class BusinessException(Exception):
    """业务异常类，支持错误码"""
    def __init__(self, error_code: str, error_msg: str, data: Any = None):
        self.error_code = error_code
        self.error_msg = error_msg
        self.data = data
        super().__init__(f"[{error_code}] {error_msg}")


# 配置 SkyWalking
config.init(
    agent_collector_backend_services=os.environ.get("SW_AGENT_COLLECTOR_BACKEND_SERVICES", "localhost:11800"),  # SkyWalking OAP gRPC 地址
    agent_protocol='grpc',
    agent_name='service-a-consumer',
    agent_instance_name=f'service-a-{os.getpid()}',
    agent_logging_level='DEBUG'
)

agent.start()
# 日志自动初始化，无需手动调用 AspectLogger.init_logger()

app = Flask(__name__)

@app.route('/get-user-info', methods=['GET', 'POST'])
@log_aspect(api_note="获取用户信息接口")
def get_user_info():
    # 获取 SkyWalking 上下文和 trace ID
    context = get_context()
    trace_id = None
    segment_id = None

    if context:
        try:
            # 从 segment.related_traces[0] 获取 trace ID
            # 这是 SkyWalking 中获取 trace ID 的标准方式
            if hasattr(context, 'segment') and context.segment:
                if hasattr(context.segment, 'related_traces') and context.segment.related_traces:
                    trace_id = str(context.segment.related_traces[0])
                if hasattr(context.segment, 'segment_id') and context.segment.segment_id:
                    segment_id = str(context.segment.segment_id)
        except Exception as e:
            print(f"获取 trace ID 时出错: {e}")

    # 如果上面的方法获取不到，可以尝试使用 aspect.py 中的函数：
    # trace_id = get_skywalking_trace_id()

    print("\n=== 服务A收到请求 ===")
    print(f"Trace ID (TID): {trace_id or 'None'}")
    print(f"Segment ID: {segment_id or 'None'}")
    print(f"请求头: {dict(request.headers)}")
    print(f"请求体: {request.get_data(as_text=True)}")

    # 向服务B发起请求
    try:
        url = f'{SERVICE_B_BASE_URL}/get-user-data'
        headers = {
            'Content-Type': 'application/json',
            'User-Agent': 'Service-A/1.0'
        }

        # 如果有请求体数据，则发送过去
        req_body = request.get_json() or {}
        print(f"转发到服务B的请求体: {req_body}")

        response = requests.post(url, headers=headers, json=req_body)

        print(f"来自服务B的响应头: {dict(response.headers)}")
        print(f"来自服务B的响应体: {response.text}")

        # 返回服务B的响应
        result = {
            'status': 'success',
            'user_data': response.json(),
            'from_service': 'service-a'
        }

        print(f"服务A返回结果: {result}")
        return jsonify(result)

    except Exception as e:
        print(f"服务A调用服务B失败: {str(e)}")
        error_result = {
            'status': 'error',
            'message': str(e),
            'from_service': 'service-a'
        }
        print(f"服务A返回错误: {error_result}")
        return jsonify(error_result), 500


@app.route('/get-user-info-async', methods=['GET', 'POST'])
@log_aspect(api_note="异步获取用户信息接口")
async def get_user_info_async():
    """异步接口，测试 aspect.py 对异步函数的支持"""
    import asyncio

    print("\n=== 服务A收到异步请求 ===")
    print(f"请求头: {dict(request.headers)}")
    print(f"请求体: {request.get_data(as_text=True)}")

    # 模拟异步操作
    await asyncio.sleep(0.1)  # 模拟异步 I/O

    # 向服务B发起请求（使用同步 requests，但可以包装为异步）
    try:
        url = f'{SERVICE_B_BASE_URL}/get-user-data'
        headers = {
            'Content-Type': 'application/json',
            'User-Agent': 'Service-A/1.0'
        }

        req_body = request.get_json() or {}
        print(f"转发到服务B的请求体: {req_body}")

        # 在异步函数中使用同步 requests（实际项目中应该使用 aiohttp）
        loop = asyncio.get_event_loop()
        response = await loop.run_in_executor(None, lambda: requests.post(url, headers=headers, json=req_body))

        print(f"来自服务B的响应体: {response.text}")

        result = {
            'status': 'success',
            'user_data': response.json(),
            'from_service': 'service-a',
            'async': True
        }

        print(f"服务A异步返回结果: {result}")
        return jsonify(result)

    except Exception as e:
        print(f"服务A异步调用服务B失败: {str(e)}")
        error_result = {
            'status': 'error',
            'message': str(e),
            'from_service': 'service-a',
            'async': True
        }
        print(f"服务A异步返回错误: {error_result}")
        return jsonify(error_result), 500


@app.route('/test-exception-1', methods=['GET', 'POST'])
@log_aspect(api_note="测试异常接口1 - ValueError")
def test_exception_1():
    """测试异常处理 - ValueError"""
    req_data = request.get_json() or {}
    print(f"\n=== 测试异常接口1 - 收到请求: {req_data} ===")

    # 故意抛出 ValueError
    raise ValueError("这是一个测试的 ValueError 异常")


@app.route('/test-exception-2', methods=['GET', 'POST'])
@log_aspect(api_note="测试异常接口2 - KeyError")
def test_exception_2():
    """测试异常处理 - KeyError"""
    req_data = request.get_json() or {}
    print(f"\n=== 测试异常接口2 - 收到请求: {req_data} ===")

    # 故意抛出 KeyError
    data = {}
    missing_key = data['missing_key']  # 这会抛出 KeyError


@app.route('/test-exception-3', methods=['GET', 'POST'])
@log_aspect(api_note="测试异常接口3 - 自定义业务异常（带错误码）")
def test_exception_3():
    """测试异常处理 - 自定义业务异常（带错误码）"""
    req_data = request.get_json() or {}
    print(f"\n=== 测试异常接口3 - 收到请求: {req_data} ===")

    # 使用 BusinessException，支持错误码（类似 Java 的 SentryException）
    raise BusinessException(
        error_code="21001",
        error_msg="用户不存在",
        data={"user_id": req_data.get("user_id", "unknown")}
    )


@app.route('/test-exception-4', methods=['GET', 'POST'])
@log_aspect(api_note="测试异常接口4 - 调用服务B的异常接口")
def test_exception_4():
    """测试异常处理 - 调用服务B的异常接口"""
    req_data = request.get_json() or {}
    print(f"\n=== 测试异常接口4 - 调用服务B异常接口: {req_data} ===")

    try:
        url = f'{SERVICE_B_BASE_URL}/exception-test-1'
        headers = {'Content-Type': 'application/json'}
        response = requests.post(url, headers=headers, json=req_data, timeout=5)
        return jsonify({
            'status': 'success',
            'response': response.json() if response.status_code == 200 else {'error': response.text}
        })
    except requests.exceptions.RequestException as e:
        # 捕获请求异常
        raise Exception(f"调用服务B异常接口失败: {str(e)}")


@app.route('/get-tenant-id-by-name', methods=['GET', 'POST'])
@log_aspect(api_note="根据租户名称获取租户ID（调用Java后端）")
def get_tenant_id_by_name():
    """调用 Java 后端应用，根据租户名称获取租户ID"""
    # 获取请求参数
    tenant_name = request.args.get('name') or (request.get_json() or {}).get('name')

    if not tenant_name:
        raise BusinessException(
            error_code="21001",
            error_msg="缺少必需参数: name",
            data={"required_fields": ["name"]}
        )

    print(f"\n=== 调用Java后端获取租户ID ===")
    print(f"租户名称: {tenant_name}")

    try:
        # 调用 Java 后端接口
        url = f'{JAVA_BACKEND_BASE_URL}/admin-api/system/tenant/get-id-by-name'
        params = {'name': tenant_name}
        headers = {
            'Content-Type': 'application/json',
            'User-Agent': 'Service-A-Python/1.0'
        }

        print(f"请求URL: {url}")
        print(f"请求参数: {params}")

        response = requests.get(url, params=params, headers=headers, timeout=10)

        print(f"响应状态码: {response.status_code}")
        print(f"响应内容: {response.text}")

        # 检查响应状态
        if response.status_code == 200:
            result = response.json()
            # Java 后端返回格式: {"code":0,"msg":"","data":1}
            if result.get('code') == 0:
                return jsonify({
                    'status': 'success',
                    'tenant_name': tenant_name,
                    'tenant_id': result.get('data'),
                    'from_service': 'service-a',
                    'backend_type': 'java'
                })
            else:
                # Java 后端返回错误
                raise BusinessException(
                    error_code=f"E{result.get('code', 'UNKNOWN')}",
                    error_msg=result.get('msg', 'Java后端返回错误'),
                    data={"java_response": result}
                )
        else:
            # HTTP 状态码错误
            raise BusinessException(
                error_code="E102",
                error_msg=f"Java后端请求失败，HTTP状态码: {response.status_code}",
                data={"status_code": response.status_code, "response": response.text}
            )

    except requests.exceptions.Timeout:
        raise BusinessException(
            error_code="E103",
            error_msg="请求Java后端超时",
            data={"url": url, "tenant_name": tenant_name}
        )
    except requests.exceptions.RequestException as e:
        raise BusinessException(
            error_code="E104",
            error_msg=f"请求Java后端失败: {str(e)}",
            data={"url": url, "tenant_name": tenant_name, "error": str(e)}
        )
    except BusinessException:
        # 重新抛出业务异常
        raise
    except Exception as e:
        # 其他未知异常
        raise BusinessException(
            error_code="E105",
            error_msg=f"处理请求时发生未知异常: {str(e)}",
            data={"tenant_name": tenant_name, "error": str(e)}
        )


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=8000, debug=True)
