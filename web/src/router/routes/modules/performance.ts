import type { AppRouteModule } from '/@/router/types';
import { LAYOUT } from '/@/router/constant';

const performance: AppRouteModule = {
  path: '/performance',
  name: 'performance',
  component: LAYOUT,
  redirect: '/performance/httpPerformance',
  meta: {
    orderNo: 40,
    icon: 'dashicons:performance',
    title: '性能',
  },
  children: [
    {
      path: 'httpPerformance',
      name: 'httpPerformance',
      component: () => import('/@/views/performance/httpPerformance/index.vue'),
      meta: {
        // affix: true,
        title: '接口耗时分析',
      },
    },
    {
      path: 'pagePerformance',
      name: 'pagePerformance',
      component: () => import('/@/views/performance/pagePerformance/index.vue'),
      meta: {
        // affix: true,
        title: '页面性能分析',
      },
    },
  ],
};

export default performance;
