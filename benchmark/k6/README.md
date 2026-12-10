# k6 压测脚本

需要先安装 [k6](https://k6.io/docs/get-started/installation/)。

| 脚本 | 说明 |
|---|---|
| `frontend-submit.js` | 压测前端 H5 上报接口 `/agent/frontApi/submit` |
| `backend-submit.js` | 压测后端探针 HTTP 直连上报接口 `/agent/backApi/submit` |
| `app-api.js` | 压测任意被监控应用的接口，验证探针开销 |

通用环境变量：`SENTRY_URL`（默认 `http://localhost:8080`）、`VUS`（默认 100）、`RAMP`（默认 `1m`）、`DURATION`（默认 `5m`）、`APP_NAME`。

```bash
k6 run -e SENTRY_URL=http://localhost:8080 -e VUS=200 frontend-submit.js
k6 run -e BATCH=50 backend-submit.js
k6 run -e TARGET_URL=http://localhost:8000/get-user-info -e PAYLOAD='{"query":"user_info"}' app-api.js
```
