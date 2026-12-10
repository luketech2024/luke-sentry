# luke-sentry web

luke-sentry 的管理控制台，基于 [Vue Vben Admin](https://github.com/vbenjs/vue-vben-admin)（MIT）构建。

技术栈：Vue 3 · Vite 2 · TypeScript · Ant Design Vue 2 · Pinia · ECharts · D3

## 功能

- **前端监控**：PV/UV、JS 错误（支持 sourcemap 还原）、资源加载错误、接口请求、页面性能、用户行为轨迹、埋点
- **后端监控**：接口实时流量、耗时分布、异常明细与链路（SkyWalking）、JVM / GC 指标、K8s 资源（Prometheus）、Arthas 在线诊断
- **告警**：异常规则告警、阈值告警，支持站内信、邮件、钉钉、企业微信、短信、语音、Webhook

## 开发

要求 Node.js 16+。

```bash
yarn install      # 或 npm install / pnpm install
yarn dev          # 启动开发服务器 http://localhost:3100
```

开发环境通过 `.env.development` 中的 `VITE_PROXY` 把 `/api`、`/openApi`、`/arthas` 代理到后端（默认 `http://localhost:8080`）。

## 构建与部署

```bash
yarn build        # 输出到 dist/
```

`nginx.conf` 是部署示例：静态资源由 nginx 提供，`/api`、`/openApi`、`/agent`、`/arthas` 转发到 `luke-sentry-server:8080`。

如使用 sourcemap 还原 JS 错误，请把 `nginx.conf` 中 `/getSourcemap` 的域名白名单改为你自己的前端站点域名。

## 目录

| 目录 | 说明 |
|---|---|
| `src/views` | 前端监控页面 |
| `src/backSrc` | 后端监控与告警配置页面 |
| `src/api` | 接口定义 |
| `mock` | 本地 mock 数据 |
