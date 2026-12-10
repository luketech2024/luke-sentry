import type { AppRouteModule } from '/@/router/types';
import { LAYOUT } from '/@/router/constant';

const buryingPoint: AppRouteModule = {
  path: '/buryingPoint',
  name: 'buryingPoint',
  component: LAYOUT,
  redirect: '/buryingPoint/pointQuery',
  meta: {
    orderNo: 50,
    icon: 'pajamas:bulb',
    title: '埋点',
  },
  children: [
    {
      path: 'pointQuery',
      name: 'pointQuery',
      component: () => import('/@/views/buryingPoint/pointQuery/index.vue'),
      meta: {
        // affix: true,
        title: '点位查询',
      },
    },
    {
      path: 'dataQuery',
      name: 'dataQuery',
      component: () => import('/@/views/buryingPoint/dataQuery/index.vue'),
      meta: {
        // affix: true,
        title: '数据查询',
      },
    },
  ],
};

export default buryingPoint;
