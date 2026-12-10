import { defHttp } from '/@/utils/http/axios';

enum Api {
  GetAppList = '/api/statistics/front/indexQuery',
  GetAppSumList = '/api/statistics/front/appOverview',
  GetTopList = '/api/statistics/front/topQuery',
  GETHEALTH = '/api/statistics/front/healthMonitoring',
}

/**
 * @description: 获取前端接口指标统计
 */

export const getAppListApi = (data) => {
  return defHttp.post({ url: Api.GetAppList, data: data });
};

/**
 * @description: 获取前端接口概览统计
 */

export const GetAppSumListApi = (data) => {
  return defHttp.post({ url: Api.GetAppSumList, data: data });
};
/**
 * @description: 获取前端top统计
 */

export const GetTopList = (data) => {
  return defHttp.post({ url: Api.GetTopList, data: data });
};
/**
 * @description: 获取前端健康监测
 */

export const getHealth = (data) => {
  return defHttp.post({ url: Api.GETHEALTH, data: data });
};
