import type { AppRouteModule } from '/@/router/types';

import { LAYOUT } from '/@/router/constant';
// import { t } from '/@/hooks/web/useI18n';

const k8sMonitor: AppRouteModule = {
  path: '/k8s',
  name: 'k8s',
  component: LAYOUT,
  redirect: '/k8sMonitor',
  // @ts-ignore
  routeType: 'k8sMonitor',
  meta: {
    title: 'k8s',
  },
  children: [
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
      path: '/arthasList',
      name: 'arthasList',
      component: () => import('/@/backSrc/views/arthasList/index.vue'),
      meta: {
        icon: 'icon-park-solid:market-analysis',
        title: '在线诊断',
      },
    },
  ],
};

export default k8sMonitor;
