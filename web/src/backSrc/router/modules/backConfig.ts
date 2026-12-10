import type { AppRouteModule } from '/@/router/types';

import { LAYOUT } from '/@/router/constant';
// import { t } from '/@/hooks/web/useI18n';

const backConfig: AppRouteModule = {
  path: '/backConfig',
  name: 'backConfig',
  component: LAYOUT,
  redirect: '/backConfig',
  // @ts-ignore
  routeType: 'backConfig',
  meta: {
    title: '后端规则配置',
  },
  children: [
    {
      path: 'backConfigAlert',
      name: 'backConfigAlert',
      component: () => import('/@/backSrc/views/alert/index.vue'),
      meta: {
        icon: 'carbon:rule',
        title: '异常规则',
      },
    },
    {
      path: 'backGiveAnAlarm',
      name: 'backConfigAlarm',
      component: () => import('/@/backSrc/views/giveAnAlarm/index.vue'),
      meta: {
        icon: 'carbon:security',
        title: '异常告警配置',
      },
    },
    {
      path: 'threshold',
      name: 'backConfigThreshold',
      component: () => import('/@/backSrc/views/threshold/index.vue'),
      meta: {
        icon: 'carbon:security',
        title: '阈值告警配置',
      },
    },
  ],
};

export default backConfig;
