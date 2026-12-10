import type { AppRouteRecordRaw, AppRouteModule } from '/@/router/types';

import { PAGE_NOT_FOUND_ROUTE, REDIRECT_ROUTE } from '/@/router/routes/basic';

import { mainOutRoutes } from './mainOut';
import { PageEnum } from '/@/enums/pageEnum';
import { t } from '/@/hooks/web/useI18n';
//引入后端路由
import { backModules } from '/@/backSrc/router/index';

const modules = import.meta.globEager('./modules/**/*.ts');

const routeModuleList: AppRouteModule[] = [];
// 后端路由
Object.keys(backModules).forEach((key) => {
  const mod = backModules[key].default || {};
  const modList = Array.isArray(mod) ? [...mod] : [mod];
  modList[0].routeType = mod.routeType;
  routeModuleList.push(...modList);
});
// 前端路由
Object.keys(modules).forEach((key) => {
  const mod = modules[key].default || {};
  const modList = Array.isArray(mod) ? [...mod] : [mod];
  modList[0].routeType = 'front';
  routeModuleList.push(...modList);
});

export const asyncRoutes = [PAGE_NOT_FOUND_ROUTE, ...routeModuleList];

export const RootRoute: AppRouteRecordRaw = {
  path: '/',
  name: 'Root',
  redirect: PageEnum.BASE_HOME,
  meta: {
    title: 'Root',
  },
};

export const LoginRoute: AppRouteRecordRaw = {
  path: '/login',
  name: 'Login',
  component: () => import('/@/views/sys/login/Login.vue'),
  meta: {
    title: t('routes.basic.login'),
  },
};

export const homeRoutes: Array<AppRouteRecordRaw> = [
  {
    path: '/',
    name: 'main',
    component: () => import('/@/views/home/main/index.vue'),
    meta: {
      title: '应用中心',
    },
  },
  {
    path: '/appList',
    name: 'appList',
    component: () => import('/@/views/home/appList/index.vue'),
    meta: {
      title: '后端应用',
    },
  },
  {
    path: '/frontAppList',
    name: 'frontAppList',
    component: () => import('/@/views/home/frontAppList/index.vue'),
    meta: {
      title: '前端应用',
    },
  },
  {
    path: '/commondata',
    name: 'commondata',
    component: () => import('/@/views/home/commondata/index.vue'),
    meta: {
      title: '综合数据',
    },
  },
];

// Basic routing without permission
export const basicRoutes = [
  ...homeRoutes,
  LoginRoute,
  RootRoute,
  ...mainOutRoutes,
  REDIRECT_ROUTE,
  PAGE_NOT_FOUND_ROUTE,
];
