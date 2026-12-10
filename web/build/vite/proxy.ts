/**
 * Used to parse the .env.development proxy configuration
 */
import type { ProxyOptions } from 'vite';

type ProxyItem = [string, string];

type ProxyList = ProxyItem[];

type ProxyTargetList = Record<string, ProxyOptions>;

const httpsRE = /^https:\/\//;

/**
 * Generate proxy
 * @param list
 */
export function createProxy(list: ProxyList = []) {
  const ret: ProxyTargetList = {};
  for (const [prefix, target] of list) {
    const isHttps = httpsRE.test(target);

    // https://github.com/http-party/node-http-proxy#options
    ret[prefix] = {
      target: target,
      changeOrigin: true,
      ws: true,
      rewrite: (path) => path.replace(new RegExp(`^${prefix}`), ''),
      // https is require secure=false
      ...(isHttps ? { secure: false } : {}),
    };
  }

  // sourcemap 代理
  const target = process.env.VITE_SOURCEMAP_PROXY_TARGET || 'http://localhost:3000';
  ret['/getSourcemap'] = {
    target,
    changeOrigin: true,
    ws: true,
    rewrite: (path) => {
      const reg = /\?.*sourceMapUrl=(https?:\/\/.+.map)/;
      const match = path.match(reg);
      const sourcemapPath = match && match[1] ? match[1] : '';

      return sourcemapPath;
    },
    // https is require secure=false
    ...(httpsRE.test(target) ? { secure: false } : {}),
  };
  return ret;
}
