// 压测后端探针 HTTP 直连上报接口 /agent/backApi/submit（每次请求提交一批接口调用数据）
//   k6 run -e SENTRY_URL=http://localhost:8080 -e BATCH=50 backend-submit.js
import http from 'k6/http';
import { check, sleep } from 'k6';
import { stages, jsonParams, sentryUrl, randomTid } from './common.js';

export const options = {
  stages: stages(),
  thresholds: { http_req_failed: ['rate<0.01'], http_req_duration: ['p(95)<2000'] },
};

const APP = __ENV.APP_NAME || 'demo-service';
const BATCH = Number(__ENV.BATCH || '20');
const APIS = ['OrderController.detail', 'OrderController.create', 'UserController.login'];

function apiEntity() {
  const now = Date.now();
  const elapsed = Math.floor(Math.random() * 300) + 5;
  const ok = Math.random() > 0.02;
  return {
    appName: APP,
    instanceName: `k6-instance-${__VU % 4}`,
    targetApi: APIS[Math.floor(Math.random() * APIS.length)],
    apiNote: 'k6 压测',
    args: [{ id: 1 }],
    returnVal: [{ code: ok ? '0' : '500' }],
    entryTime: now - elapsed,
    outTime: now,
    elpasedTime: elapsed,
    traceID: randomTid(),
    successed: ok,
    failureReason: ok ? null : 'java.lang.RuntimeException: k6 simulated error',
  };
}

export default function () {
  const batch = [];
  for (let i = 0; i < BATCH; i++) batch.push(apiEntity());
  const res = http.post(`${sentryUrl()}/agent/backApi/submit`, JSON.stringify(batch), jsonParams);
  check(res, { 'status 200': (r) => r.status === 200 });
  sleep(1);
}
