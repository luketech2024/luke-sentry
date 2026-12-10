# service_b.py
import os
import json
from typing import Any
from flask import Flask, request, jsonify
from skywalking import agent, config
from skywalking.trace.context import get_context
from aspect import log_aspect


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
    agent_name='service-b-provider',
    agent_instance_name=f'service-b-{os.getpid()}',
    agent_logging_level='DEBUG'
)

agent.start()
# 日志自动初始化，无需手动调用 AspectLogger.init_logger()


app = Flask(__name__)

@app.route('/get-user-data', methods=['GET', 'POST'])
@log_aspect(api_note="查询数据库用户信息")
def get_user_data():
    # 获取 SkyWalking 上下文和 trace ID
    context = get_context()
    trace_id = None
    segment_id = None
    sw8_trace_id = None
    sw8_segment_id = None

    # 从 Sw8 请求头中解析 trace_id 和 segment_id（用于对比）
    sw8_header = request.headers.get('Sw8', '')
    if sw8_header:
        try:
            from skywalking.trace.carrier import Carrier
            carrier = Carrier()
            carrier.val = sw8_header
            if carrier.is_valid:
                sw8_trace_id = carrier.trace_id
                sw8_segment_id = carrier.segment_id
        except Exception as e:
            print(f"解析 Sw8 头时出错: {e}")

    # 从 SkyWalking 上下文中获取 trace ID（服务B自己的）
    if context:
        try:
            if hasattr(context, 'segment') and context.segment:
                if hasattr(context.segment, 'related_traces') and context.segment.related_traces:
                    trace_id = str(context.segment.related_traces[0])
                if hasattr(context.segment, 'segment_id') and context.segment.segment_id:
                    segment_id = str(context.segment.segment_id)
        except Exception as e:
            print(f"获取 trace ID 时出错: {e}")

    print("\n=== 服务B收到请求 ===")
    print(f"Trace ID (全局TID，来自Sw8头): {sw8_trace_id or 'None'}")
    print(f"Segment ID (服务A的，来自Sw8头): {sw8_segment_id or 'None'}")
    print(f"Trace ID (服务B关联的全局TID): {trace_id or 'None'}")
    print(f"Segment ID (服务B自己的): {segment_id or 'None'}")
    print(f"请求头: {dict(request.headers)}")
    print(f"请求体: {request.get_data(as_text=True)}")

    # 获取请求数据
    req_data = request.get_json() or {}

    # 模拟用户数据
    user_data = {
        'user_id': 12345,
        'username': 'john_doe',
        'email': 'john.doe@example.com',
        'full_name': 'John Doe',
        'role': 'admin',
        'created_at': '2023-01-01',
        'additional_data': req_data  # 包含来自服务A的原始请求数据
    }

    print(f"服务B生成的响应数据: {user_data}")

    # 准备响应头
    response_headers = {
        'Content-Type': 'application/json',
        'X-Service-B-Version': '1.0',
        'X-Processed-By': 'Service-B'
    }

    response = jsonify(user_data)
    for header_key, header_value in response_headers.items():
        response.headers[header_key] = header_value

    print(f"服务B返回的响应头: {dict(response.headers)}")
    print(f"服务B返回的响应体: {user_data}")

    return response


@app.route('/exception-test-1', methods=['GET', 'POST'])
@log_aspect(api_note="异常测试接口1 - 除零错误")
def exception_test_1():
    """测试异常处理 - ZeroDivisionError"""
    req_data = request.get_json() or {}
    print(f"\n=== 服务B异常测试接口1 - 收到请求: {req_data} ===")

    # 故意抛出 ZeroDivisionError
    result = 10 / 0  # 这会抛出 ZeroDivisionError
    return jsonify({'result': result})


@app.route('/exception-test-2', methods=['GET', 'POST'])
@log_aspect(api_note="异常测试接口2 - 类型错误")
def exception_test_2():
    """测试异常处理 - TypeError"""
    req_data = request.get_json() or {}
    print(f"\n=== 服务B异常测试接口2 - 收到请求: {req_data} ===")

    # 故意抛出 TypeError
    result = "字符串" + 123  # 这会抛出 TypeError
    return jsonify({'result': result})


@app.route('/exception-test-3', methods=['GET', 'POST'])
@log_aspect(api_note="异常测试接口3 - 索引错误")
def exception_test_3():
    """测试异常处理 - IndexError"""
    req_data = request.get_json() or {}
    print(f"\n=== 服务B异常测试接口3 - 收到请求: {req_data} ===")

    # 故意抛出 IndexError
    my_list = [1, 2, 3]
    result = my_list[10]  # 这会抛出 IndexError
    return jsonify({'result': result})


@app.route('/exception-test-4', methods=['GET', 'POST'])
@log_aspect(api_note="异常测试接口4 - 属性错误")
def exception_test_4():
    """测试异常处理 - AttributeError"""
    req_data = request.get_json() or {}
    print(f"\n=== 服务B异常测试接口4 - 收到请求: {req_data} ===")

    # 故意抛出 AttributeError
    my_dict = {'key': 'value'}
    result = my_dict.nonexistent_method()  # 这会抛出 AttributeError
    return jsonify({'result': result})


@app.route('/exception-test-5', methods=['GET', 'POST'])
@log_aspect(api_note="异常测试接口5 - 嵌套异常")
def exception_test_5():
    """测试异常处理 - 嵌套异常"""
    req_data = request.get_json() or {}
    print(f"\n=== 服务B异常测试接口5 - 收到请求: {req_data} ===")

    try:
        # 第一层异常
        try:
            # 第二层异常
            result = 10 / 0
        except ZeroDivisionError as e:
            # 在内部异常处理中再次抛出异常
            raise ValueError(f"内部异常处理失败: {str(e)}") from e
    except ValueError as e:
        # 最终抛出异常
        raise RuntimeError(f"外部异常处理失败: {str(e)}") from e


@app.route('/exception-test-6', methods=['GET', 'POST'])
@log_aspect(api_note="异常测试接口6 - 业务异常（带错误码）")
def exception_test_6():
    """测试异常处理 - 业务逻辑异常（使用 BusinessException）"""
    req_data = request.get_json() or {}
    print(f"\n=== 服务B异常测试接口6 - 收到请求: {req_data} ===")

    # 模拟业务逻辑检查，使用 BusinessException 支持错误码
    if 'user_id' not in req_data:
        raise BusinessException(
            error_code="E101",
            error_msg="缺少必需的参数: user_id",
            data={"required_fields": ["user_id"]}
        )

    user_id = req_data.get('user_id')
    if not isinstance(user_id, int):
        raise BusinessException(
            error_code="E102",
            error_msg=f"user_id 必须是整数，当前类型: {type(user_id).__name__}",
            data={"user_id": user_id, "expected_type": "int", "actual_type": type(user_id).__name__}
        )

    if user_id < 0:
        raise BusinessException(
            error_code="E103",
            error_msg=f"user_id 不能为负数: {user_id}",
            data={"user_id": user_id, "constraint": "user_id >= 0"}
        )

    # 如果都正常，返回结果
    return jsonify({
        'status': 'success',
        'user_id': user_id,
        'message': '业务逻辑检查通过'
    })


@app.route('/exception-test-7', methods=['GET', 'POST'])
@log_aspect(api_note="异常测试接口7 - 业务异常（嵌套异常）")
def exception_test_7():
    """测试异常处理 - 嵌套异常中使用 BusinessException"""
    req_data = request.get_json() or {}
    print(f"\n=== 服务B异常测试接口7 - 收到请求: {req_data} ===")

    try:
        # 第一层异常
        result = 10 / 0
    except ZeroDivisionError as e:
        # 在内部异常处理中抛出 BusinessException
        raise BusinessException(
            error_code="E201",
            error_msg="计算过程中发生除零错误",
            data={"original_error": str(e), "operation": "10 / 0"}
        ) from e


if __name__ == '__main__':
    app.run(host='0.0.0.0', port=8001, debug=True)
