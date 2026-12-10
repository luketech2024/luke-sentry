import os
import asyncio
from typing import Any, Dict, Optional

import requests
from fastapi import Body, FastAPI, Request
from pydantic import BaseModel
from skywalking import agent, config

from aspect import log_aspect


SERVICE_B_BASE_URL = "http://localhost:8001"
JAVA_BACKEND_BASE_URL = os.environ.get("JAVA_BACKEND_BASE_URL", "http://localhost:8080")


class BusinessException(Exception):
    """业务异常类，支持错误码"""

    def __init__(self, error_code: str, error_msg: str, data: Any = None):
        self.error_code = error_code
        self.error_msg = error_msg
        self.data = data
        super().__init__(f"[{error_code}] {error_msg}")


class UserInfoReq(BaseModel):
    query: Optional[str] = None
    filters: Optional[Dict[str, Any]] = None


class TenantReq(BaseModel):
    name: Optional[str] = None


# 配置 SkyWalking
config.init(
    agent_collector_backend_services=os.environ.get("SW_AGENT_COLLECTOR_BACKEND_SERVICES", "localhost:11800"),  # SkyWalking OAP gRPC 地址
    agent_protocol="grpc",
    agent_name="service-a-fastapi-consumer",
    agent_instance_name=f"service-a-fastapi-{os.getpid()}",
    agent_logging_level="DEBUG",
)
agent.start()

app = FastAPI(title="service-a-fastapi")


def _model_to_dict(model: BaseModel) -> Dict[str, Any]:
    return model.model_dump() if hasattr(model, "model_dump") else model.dict()


@app.post("/get-user-info-fastapi")
@log_aspect(api_note="FastAPI 获取用户信息接口")
async def get_user_info_fastapi(request: Request, payload: UserInfoReq = Body(default=UserInfoReq())):
    req_body = _model_to_dict(payload)
    try:
        url = f"{SERVICE_B_BASE_URL}/get-user-data"
        headers = {"Content-Type": "application/json", "User-Agent": "Service-A-FastAPI/1.0"}
        resp = requests.post(url, headers=headers, json=req_body, timeout=10)
        return {"status": "success", "user_data": resp.json(), "from_service": "service-a-fastapi"}
    except requests.exceptions.Timeout as e:
        raise BusinessException("E103", "请求 service_b 超时", {"error": str(e)})
    except requests.exceptions.RequestException as e:
        raise BusinessException("E104", "请求 service_b 失败", {"error": str(e)})


@app.post("/get-user-info")
@log_aspect(api_note="获取用户信息接口")
def get_user_info(request: Request, payload: UserInfoReq = Body(default=UserInfoReq())):
    req_body = _model_to_dict(payload)
    try:
        url = f"{SERVICE_B_BASE_URL}/get-user-data"
        headers = {"Content-Type": "application/json", "User-Agent": "Service-A/1.0"}
        response = requests.post(url, headers=headers, json=req_body, timeout=10)
        return {"status": "success", "user_data": response.json(), "from_service": "service-a"}
    except Exception as e:
        return {"status": "error", "message": str(e), "from_service": "service-a"}


@app.post("/get-user-info-async")
@log_aspect(api_note="异步获取用户信息接口")
async def get_user_info_async(request: Request, payload: UserInfoReq = Body(default=UserInfoReq())):
    req_body = _model_to_dict(payload)
    await asyncio.sleep(0.1)
    try:
        url = f"{SERVICE_B_BASE_URL}/get-user-data"
        headers = {"Content-Type": "application/json", "User-Agent": "Service-A/1.0"}
        loop = asyncio.get_event_loop()
        response = await loop.run_in_executor(None, lambda: requests.post(url, headers=headers, json=req_body, timeout=10))
        return {"status": "success", "user_data": response.json(), "from_service": "service-a", "async": True}
    except Exception as e:
        return {"status": "error", "message": str(e), "from_service": "service-a", "async": True}


@app.post("/test-exception-1")
@log_aspect(api_note="测试异常接口1 - ValueError")
def test_exception_1(request: Request, payload: Dict[str, Any] = Body(default={})):
    raise ValueError("这是一个测试的 ValueError 异常")


@app.post("/test-exception-2")
@log_aspect(api_note="测试异常接口2 - KeyError")
def test_exception_2(request: Request, payload: Dict[str, Any] = Body(default={})):
    data = {}
    _ = data["missing_key"]
    return {"ok": True}


@app.post("/test-exception-3")
@log_aspect(api_note="测试异常接口3 - 自定义业务异常（带错误码）")
def test_exception_3(request: Request, payload: Dict[str, Any] = Body(default={})):
    raise BusinessException(
        error_code="21001",
        error_msg="用户不存在",
        data={"user_id": payload.get("user_id", "unknown")},
    )


@app.post("/test-exception-4")
@log_aspect(api_note="测试异常接口4 - 调用服务B的异常接口")
def test_exception_4(request: Request, payload: Dict[str, Any] = Body(default={})):
    try:
        url = f"{SERVICE_B_BASE_URL}/exception-test-1"
        headers = {"Content-Type": "application/json"}
        response = requests.post(url, headers=headers, json=payload, timeout=5)
        return {"status": "success", "response": response.json() if response.status_code == 200 else {"error": response.text}}
    except requests.exceptions.RequestException as e:
        raise Exception(f"调用服务B异常接口失败: {str(e)}")


@app.post("/get-tenant-id-by-name")
@app.get("/get-tenant-id-by-name")
@log_aspect(api_note="根据租户名称获取租户ID（调用Java后端）")
def get_tenant_id_by_name(request: Request, payload: TenantReq = Body(default=TenantReq())):
    tenant_name = request.query_params.get("name") or _model_to_dict(payload).get("name")
    if not tenant_name:
        raise BusinessException("21001", "缺少必需参数: name", {"required_fields": ["name"]})

    try:
        url = f"{JAVA_BACKEND_BASE_URL}/admin-api/system/tenant/get-id-by-name"
        params = {"name": tenant_name}
        headers = {"Content-Type": "application/json", "User-Agent": "Service-A-Python/1.0"}
        response = requests.get(url, params=params, headers=headers, timeout=10)
        if response.status_code == 200:
            result = response.json()
            if result.get("code") == 0:
                return {
                    "status": "success",
                    "tenant_name": tenant_name,
                    "tenant_id": result.get("data"),
                    "from_service": "service-a",
                    "backend_type": "java",
                }
            raise BusinessException(
                error_code=f"E{result.get('code', 'UNKNOWN')}",
                error_msg=result.get("msg", "Java后端返回错误"),
                data={"java_response": result},
            )
        raise BusinessException(
            error_code="E102",
            error_msg=f"Java后端请求失败，HTTP状态码: {response.status_code}",
            data={"status_code": response.status_code, "response": response.text},
        )
    except requests.exceptions.Timeout:
        raise BusinessException("E103", "请求Java后端超时", {"url": url, "tenant_name": tenant_name})
    except requests.exceptions.RequestException as e:
        raise BusinessException("E104", f"请求Java后端失败: {str(e)}", {"url": url, "tenant_name": tenant_name, "error": str(e)})

