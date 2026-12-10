import { defHttp } from '/@/utils/http/axios';
import { IFrontBanner, IBackBanner } from '/@/api/home/model/mainApp';

enum Api {
  GetFrontAppBanner = '/api/appView/front/banner',
  GetBackAppBanner = '/api/appView/back/banner',
  GetAppInfo = '/api/base/getAppInfo',
  SetRetention = '/api/base/app/setRetention',
}

/**
 * @description: 获取前端应用 banner
 */
export const getFrontAppBanner = () => {
  return defHttp.post<IFrontBanner>({ url: Api.GetFrontAppBanner });
};

/**
 * @description: 获取后端应用 banner 列表
 */
export const getBackAppBanner = () => {
  return defHttp.post<IBackBanner[]>({ url: Api.GetBackAppBanner });
};
// 基础信息-获取应用详情
export const GetAppInfo = (data) => {
  return defHttp.post<IBackBanner[]>({ url: Api.GetAppInfo,data }, { isTransformResponse: false });
};
// 基础信息-设置应用数据保留期限
export const SetRetention = (data) => {
  return defHttp.post<IBackBanner>({ url: Api.SetRetention,data });
};
