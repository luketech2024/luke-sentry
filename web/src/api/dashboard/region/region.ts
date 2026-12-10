import { defHttp } from '/@/utils/http/axios';

enum Api {
  cityTop = '/api/statistics/front/cityTop',
  topQuery = '/api/statistics/front/topQuery',
}

/**
 * @description: 获取城市排行
 */

export const cityTop = (data) => {
  return defHttp.post({ url: Api.cityTop, data });
};

export const topQuery = (data) => {
  return defHttp.post({ url: Api.topQuery, data });
};
