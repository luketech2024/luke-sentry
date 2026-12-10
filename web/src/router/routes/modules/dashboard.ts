import type { AppRouteModule } from '/@/router/types';

import { LAYOUT } from '/@/router/constant';
import { t } from '/@/hooks/web/useI18n';

const dashboard: AppRouteModule = {
  path: '/dashboard',
  name: 'Dashboard',
  component: LAYOUT,
  redirect: '/dashboard/analysis',
  meta: {
    orderNo: 10,
    icon: 'ion:grid-outline',
    title: t('routes.dashboard.dashboard'),
  },
  children: [
    {
      path: 'analysis',
      name: 'Analysis',
      component: () => import('/@/views/dashboard/analysis/index.vue'),
      meta: {
        // affix: true,
        title: '概览',
      },
    },
    {
      path: 'healthState',
      name: 'healthState',
      component: () => import('/@/views/dashboard/healthState/index.vue'),
      meta: {
        title: '健康状况',
      },
    },
    {
      path: 'performancePreview',
      name: 'performancePreview',
      component: () => import('/@/views/dashboard/performancePreview/index.vue'),
      meta: {
        title: '性能预览',
      },
    },
    {
      path: 'region',
      name: 'region',
      component: () => import('/@/views/dashboard/region/index.vue'),
      meta: {
        title: '地域分布',
      },
    },
    {
      path: '/realTraffic',
      name: 'realTraffic',
      component: () => import('/@/views/realTraffic/index.vue'),
      meta: {
        // affix: true,
        title: '实时流量',
      },
    },
    // {
    //   path: '/k8sMonitor',
    //   name: 'k8sMonitor',
    //   component: () => import('/@/backSrc/views/k8sMonitor/index.vue'),
    //   meta: {
    //     // affix: true,
    //     title: 'K8S监控',
    //   },
    // },
  ],
};

export default dashboard;
