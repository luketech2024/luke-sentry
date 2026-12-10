import type { RouteLocationNormalized, RouteRecordNormalized } from 'vue-router';
import type { App, Plugin } from 'vue';

import { unref } from 'vue';
import { isObject } from '/@/utils/is';

export const noop = () => {};

/**
 * @description:  Set ui mount node
 */
export function getPopupContainer(node?: HTMLElement): HTMLElement {
  return (node?.parentNode as HTMLElement) ?? document.body;
}

/**
 * Add the object as a parameter to the URL
 * @param baseUrl url
 * @param obj
 * @returns {string}
 * eg:
 *  let obj = {a: '3', b: '4'}
 *  setObjToUrlParams('www.baidu.com', obj)
 *  ==>www.baidu.com?a=3&b=4
 */
export function setObjToUrlParams(baseUrl: string, obj: any): string {
  let parameters = '';
  for (const key in obj) {
    parameters += key + '=' + encodeURIComponent(obj[key]) + '&';
  }
  parameters = parameters.replace(/&$/, '');
  return /\?$/.test(baseUrl) ? baseUrl + parameters : baseUrl.replace(/\/?$/, '?') + parameters;
}

export function deepMerge<T = any>(src: any = {}, target: any = {}): T {
  let key: string;
  for (key in target) {
    src[key] = isObject(src[key]) ? deepMerge(src[key], target[key]) : (src[key] = target[key]);
  }
  return src;
}

export function openWindow(
  url: string,
  opt?: { target?: TargetContext | string; noopener?: boolean; noreferrer?: boolean },
) {
  const { target = '__blank', noopener = true, noreferrer = true } = opt || {};
  const feature: string[] = [];

  noopener && feature.push('noopener=yes');
  noreferrer && feature.push('noreferrer=yes');

  window.open(url, target, feature.join(','));
}

// dynamic use hook props
export function getDynamicProps<T, U>(props: T): Partial<U> {
  const ret: Recordable = {};

  Object.keys(props).map((key) => {
    ret[key] = unref((props as Recordable)[key]);
  });

  return ret as Partial<U>;
}

export function getRawRoute(route: RouteLocationNormalized): RouteLocationNormalized {
  if (!route) return route;
  const { matched, ...opt } = route;
  return {
    ...opt,
    matched: (matched
      ? matched.map((item) => ({
          meta: item.meta,
          name: item.name,
          path: item.path,
        }))
      : undefined) as RouteRecordNormalized[],
  };
}

/**
 * 获取随机数
 * @param max 随机数范围
 * @returns 随机数
 */
export const getRandom = (max: number) => {
  return Math.floor(Math.random() * max);
};

export const withInstall = <T>(component: T, alias?: string) => {
  const comp = component as any;
  comp.install = (app: App) => {
    app.component(comp.name || comp.displayName, component);
    if (alias) {
      app.config.globalProperties[alias] = component;
    }
  };
  return component as T & Plugin;
};

// 显示单位
export const company = (num: number) => {
  let newNum = '';
  if (num >= 100000000) {
    newNum = (num / 100000000).toFixed(2) + '亿';
  } else if (num >= 10000) {
    newNum = (num / 10000).toFixed(2) + '万';
  } else if (num >= 1000) {
    newNum = (num / 1000).toFixed(2) + '千';
  } else {
    newNum = num + '';
  }
  return newNum;
};

/**
 * 转为 万
 * @param num 数字
 * @param toFix 保留小数位数, 默认取整
 * @param ifAddPostFix 是否增加单位后缀，默认不保留
 * @returns 转换结果 1002333 => 100.2万
 */
export const getTenThousand = (num, toFix = 0, ifAddPostFix = false): number | string => {
  if (num < 99999) return num;
  const result = (num / 10000).toFixed(toFix);
  return ifAddPostFix ? result + '万' : result;
};

//去除左右两边空格
export const trim = (s) => {
  return s.replace(/(^\s*)|(\s*$)/g, '');
};

// 用户明细 详情 类型
export const behaviorDetailType = (value) => {
  switch (value) {
    case 'api_invoke':
      return 'http请求';
      break;
    case 'js_error':
      return '代码执行异常';
      break;
    case 'pv_uv':
      return 'PV/UV';
      break;
    case 'page_loader':
      return '页面加载';
      break;
    case 'loader_resource':
      return '资源加载错误';
      break;
    case 'user_action':
      return '用户行为';
      break;
    case 'custom_event':
      return '自定义事件';
      break;
  }
};
