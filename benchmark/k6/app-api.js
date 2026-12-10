// 压测任意被监控应用的接口（用于验证探针在高并发下的开销与数据完整性）
//   k6 run -e TARGET_URL=http://localhost:8000/get-user-info -e PAYLOAD='{"query":"user_info"}' app-api.js
import http from 'k6/http';
import { check, sleep } from 'k6';
import { stages, jsonParams } from './common.js';

export const options = { stages: stages() };

const TARGET_URL = __ENV.TARGET_URL;
const PAYLOAD = __ENV.PAYLOAD || '{}';

export function setup() {
  if (!TARGET_URL) {
    throw new Error('请通过 -e TARGET_URL=... 指定被压测接口');
  }
}

export default function () {
  const res = http.post(TARGET_URL, PAYLOAD, jsonParams);
  check(res, { 'status 200': (r) => r.status === 200 });
  sleep(1);
}
