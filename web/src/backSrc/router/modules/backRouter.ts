import type { AppRouteModule } from '/@/router/types';

import { LAYOUT } from '/@/router/constant';
// import { t } from '/@/hooks/web/useI18n';

const backDashboard: AppRouteModule = {
  path: '/back',
  name: 'back',
  component: LAYOUT,
  redirect: '/back',
  // @ts-ignore
  routeType: 'back',
  meta: {
    title: '后端应用',
  },
  children: [
    {
      path: '/backRealTraffic',
      name: 'backRealTraffic',
      component: () => import('/@/backSrc/views/backRealTraffic/index.vue'),
      meta: {
        icon: 'carbon:data-check',
        title: '实时数据',
      },
    },
    {
      path: '/backDashboard',
      name: 'backDashboard',
      component: () => import('/@/backSrc/views/backDashboard/index.vue'),
      meta: {
        icon: 'ion:grid-outline',
        title: '接口概览',
      },
    },
    {
      path: '/k8sMonitor',
      name: 'k8sMonitor',
      component: () => import('/@/backSrc/views/k8sMonitor/index.vue'),
      meta: {
        icon: 'carbon:text-link-analysis',
        title: 'K8S监控',
      },
    },
    {
      path: '/performanceAnalysis',
      name: 'performanceAnalysis',
      component: () => import('/@/backSrc/views/performanceAnalysis/index.vue'),
      meta: {
        icon: 'carbon:text-link-analysis',
        title: '性能分析',
      },
    },
    {
      path: '/apiExecuteList',
      name: 'ApiExecuteList',
      component: () => import('../../views/apiExecuteDetail/list.vue'),
      meta: {
        icon: 'ant-design:file-search-outlined',
        title: '接口细查',
      },
    },
    {
      path: 'apiExecuteDetail',
      name: 'apiExecuteDetail',
      component: () => import('/@/backSrc/views/apiExecuteDetail/reqDetail.vue'),
      meta: {
        title: '接口细查详情',
        hideMenu: true,
      },
    },
    {
      path: '/backAlert',
      name: 'backAlert',
      component: () => import('/@/backSrc/views/alert/index.vue'),
      meta: {
        icon: 'carbon:rule',
        title: '异常规则',
      },
    },
    {
      path: '/backGiveAnAlarm',
      name: 'backGiveAnAlarm',
      component: () => import('/@/backSrc/views/giveAnAlarm/index.vue'),
      meta: {
        icon: 'carbon:security',
        title: '异常告警配置',
      },
    },
    {
      path: '/threshold',
      name: 'threshold',
      component: () => import('/@/backSrc/views/threshold/index.vue'),
      meta: {
        icon: 'carbon:security',
        title: '阈值告警配置',
      },
    },
  ],
};

export default backDashboard;
