import type { AppRouteModule } from '/@/router/types';
import { LAYOUT } from '/@/router/constant';

const user: AppRouteModule = {
  path: '/user',
  name: 'user',
  component: LAYOUT,
  redirect: '/user/behavior',
  meta: {
    orderNo: 20,
    icon: 'ic:round-supervised-user-circle',
    title: '用户',
  },
  children: [
    {
      path: 'behavior',
      name: 'behavior',
      component: () => import('/@/views/user/behavior/index.vue'),
      meta: {
        // affix: true,
        title: '用户细查',
      },
    },
    {
      path: 'behavior_detail/:id',
      name: 'BehaviorDetail',
      meta: {
        hideMenu: true,
        title: '用户细查详情',
        showMenu: false,
        currentActiveMenu: '/user/behavior_detail',
      },
      component: () => import('/@/views/user/behavior/behaviorDetail.vue'),
    },
  ],
};

export default user;
