import { defHttp } from '/@/utils/http/axios';

enum Api {
  GetAppList = '/api/statistics/back/ApiIndexQuery',
  GetAppSumList = '/api/statistics/back/apiOverview'
}

/**
 * @description: 获取后端接口指标统计
 */

export const getAppListApi = (data) => {
  return defHttp.post({ url: Api.GetAppList, data: data });
};

/**
 * @description: 获取后端接口概览统计
 */

 export const GetAppSumListApi = (data) => {
  return defHttp.post({ url: Api.GetAppSumList, data: data });
};
