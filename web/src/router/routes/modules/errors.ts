import type { AppRouteModule } from '/@/router/types';
import { LAYOUT } from '/@/router/constant';

const errors: AppRouteModule = {
  path: '/errors',
  name: 'errors',
  component: LAYOUT,
  redirect: '/errors/errorStatistics',
  meta: {
    orderNo: 30,
    icon: 'bx:error',
    title: '错误',
  },
  children: [
    {
      path: 'httpError',
      name: 'httpError',
      component: () => import('/@/views/errors/httpError/index.vue'),
      meta: {
        // affix: true,
        title: 'API接口错误统计',
      },
    },
    {
      path: 'httpErrorDetail',
      name: 'httpErrorDetail',
      component: () => import('/@/views/errors/httpError/httpErrorDetail.vue'),
      meta: {
        hideMenu: true,
        title: '错误详情',
      },
    },
    {
      path: 'resourceError',
      name: 'resourceError',
      component: () => import('/@/views/errors/resourceError/index.vue'),
      meta: {
        // affix: true,
        title: '静态资源错误统计',
      },
    },
    {
      path: 'errorStatistics',
      name: 'errorStatistics',
      component: () => import('/@/views/errors/errorStatistics/index.vue'),
      meta: {
        // affix: true,
        title: '错误统计',
      },
    },
  ],
};

export default errors;
