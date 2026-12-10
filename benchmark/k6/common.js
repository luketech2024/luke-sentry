// 共用配置：通过环境变量调整并发与时长
//   VUS       目标并发（默认 100）
//   RAMP      加压/减压时长（默认 1m）
//   DURATION  稳定压测时长（默认 5m）
export function stages() {
  const vus = Number(__ENV.VUS || '100');
  const ramp = __ENV.RAMP || '1m';
  const duration = __ENV.DURATION || '5m';
  return [
    { duration: ramp, target: vus },
    { duration: duration, target: vus },
    { duration: ramp, target: 0 },
  ];
}

export const jsonParams = {
  headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
  timeout: '30s',
};

export function sentryUrl() {
  return (__ENV.SENTRY_URL || 'http://localhost:8080').replace(/\/$/, '');
}

export function randomTid() {
  const a = Math.floor(Math.random() * 90000) + 10000;
  const b = Math.floor(Math.random() * 900) + 100;
  return `${a}.${Date.now()}.${b}`;
}
