// 压测前端 H5 上报接口 /agent/frontApi/submit
//   k6 run -e SENTRY_URL=http://localhost:8080 -e VUS=200 frontend-submit.js
import http from 'k6/http';
import { check, sleep } from 'k6';
import { stages, jsonParams, sentryUrl, randomTid } from './common.js';

export const options = {
  stages: stages(),
  thresholds: { http_req_failed: ['rate<0.01'], http_req_duration: ['p(95)<2000'] },
};

const APP = __ENV.APP_NAME || 'demo-h5';

function payload() {
  const agentData = {
    reqData: JSON.stringify({ orderId: '10001', source: 'web' }),
    loadTime: Math.floor(Math.random() * 1500) + 50,
    method: 'POST',
    httpUrl: 'https://demo.example.com/api/order/detail',
    responseText: JSON.stringify({ code: '0', message: 'ok' }),
    status: 200,
    statusText: 'OK',
    tid: randomTid(),
  };
  return JSON.stringify({
    agentType: 'API_INVOKE',
    agentData: JSON.stringify(agentData),
    metaData: {
      webMonitorId: APP,
      compeleteUrl: 'https://demo.example.com/#/',
      routeName: 'pages-home',
      customerKey: `k6-${__VU}`,
      userId: `user-${__VU}`,
      browserName: 'chrome120',
      os: 'win10',
      deviceName: 'unknown',
      deviceSize: '1440x900',
      projectVersion: '1.0.0',
      hanppenTime: Date.now(),
    },
  });
}

export default function () {
  const res = http.post(`${sentryUrl()}/agent/frontApi/submit`, payload(), jsonParams);
  check(res, { 'status 200': (r) => r.status === 200 });
  sleep(1);
}
