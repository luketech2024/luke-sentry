import { resultSuccess } from '../_util';
import { MockMethod } from 'vite-plugin-mock';
import { getRandom } from '/@/utils';
let init1 = 0;
let init2 = 0;
let init3 = 0;

export default [
  {
    url: '/api/statistics/front/realTime1',
    timeout: 1000,
    method: 'post',
    response: () => {
      const appList = [
        {
          appName: '叶子H5钱包',
          webMonitorId: 'pay-h5',
          curPv: (() => {
            init1 = init1 + getRandom(10);
            return init1;
          })(),
          totalUv: getRandom(10000),
          oldUv: getRandom(10000),
          newUv: getRandom(10000),
          errTrendList: new Array(24).fill(0).map(() => getRandom(1000)),
          healthScore: getRandom(100),
          jsErrorRate: 0.42,
          customErrorRate: 0.42,
          apiErrorRate: 0.42,
          resourceErrorRate: 0.42,
        },
        {
          appName: 'vkH5钱包',
          webMonitorId: 'pay-h5vk',
          curPv: (() => {
            init2 = init2 + getRandom(10);
            return init2;
          })(),
          totalUv: getRandom(10000),
          oldUv: getRandom(10000),
          newUv: getRandom(10000),
          errTrendList: new Array(24).fill(0).map(() => getRandom(1000)),
          healthScore: getRandom(100),
          jsErrorRate: 0.42,
          customErrorRate: 0.42,
          apiErrorRate: 0.42,
          resourceErrorRate: 0.42,
        },
        {
          appName: '门户',
          webMonitorId: 'pay-portal',
          curPv: (() => {
            init3 = init3 + getRandom(10);
            return init3;
          })(),
          totalUv: getRandom(10000),
          oldUv: getRandom(10000),
          newUv: getRandom(10000),
          errTrendList: new Array(24).fill(0).map(() => getRandom(1000)),
          healthScore: getRandom(100),
          jsErrorRate: 0.42,
          customErrorRate: 0.42,
          apiErrorRate: 0.42,
          resourceErrorRate: 0.42,
        },
      ];

      return resultSuccess(appList);
    },
  },

  {
    url: '/api/statistics/front/createApp',
    timeout: 1000,
    method: 'post',
    response: () => {
      return resultSuccess(true);
    },
  },
] as MockMethod[];
