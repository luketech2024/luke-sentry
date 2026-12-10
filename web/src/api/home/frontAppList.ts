import { defHttp } from '/@/utils/http/axios';
import { frontAppRealTimeData } from '/@/api/home/model/apiRealTime';
import { Result } from '/#/axios';

enum Api {
  GetRealTimeData = '/api/statistics/front/realTime',
  CreateApp = '/api/base/addApp',
}

/**
 * @description: 数据统计-应用实时数据统计
 */

export const getRealTimeDataApi = (data) => {
  return defHttp.post<Array<frontAppRealTimeData>>({ url: Api.GetRealTimeData, data });
};

/**
 * @description: 新建应用
 */

export const createApp = (data) => {
  return defHttp.post<Result>({ url: Api.CreateApp, data }, { isTransformResponse: false });
};

