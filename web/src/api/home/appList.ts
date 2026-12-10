import { defHttp } from '/@/utils/http/axios';
import { ApiRealTimeData } from '/@/api/home/model/apiRealTime';

enum Api {
  GetAppList = '/api/base/backApps',
  GetAppInfo = '/api/base/backApi',
  GetRealTimeData = '/api/statistics/back/realTime',
  DeleteApp = '/api/base/deleteApp',
}

/**
 * @description: 获取后端应用列表
 */

export const getAppListApi = () => {
  return defHttp.post({ url: Api.GetAppList });
};

/**
 * @description: 获取后端端应用信息
 */

export const getAppInfoApi = (data) => {
  return defHttp.post({ url: Api.GetAppInfo, data });
};

/**
 * @description: 数据统计-接口实时数据统计
 */

export const getRealTimeDataApi = (data) => {
  return defHttp.post<Array<ApiRealTimeData>>({ url: Api.GetRealTimeData, data });
};

/**
 * @description: 删除应用
 */

export const deleteApp = (data) => {
  return defHttp.post<boolean>({ url: Api.DeleteApp, data });
};
