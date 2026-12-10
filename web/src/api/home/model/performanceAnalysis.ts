import { defHttp } from '/@/utils/http/axios';

enum Api {
  GetPercentile = '/api/statistics/back/apiElpTime/percentileRange',
  GetApiElpTimeTop = '/api/statistics/back/apiElpTimeTopRange',
  GetApiAnalysis = '/api/statistics/back/apiAnalysisRange',
  Getproportion = '/api/statistics/back/apiExp/proportion',
  GetTimeGroup = '/api/statistics/back/apiExp/timeGroup',
  GetErrorMsgTop = '/api/statistics/back/errorMsgTop',
}

/**
 * @description: 获取后端平均耗时分段（柱状图）
 */

export const getPercentile = (data) => {
  return defHttp.post({ url: Api.GetPercentile, data: data });
};

/**
 * @description: 获取后端请求耗时TOP10
 */

export const getApiElpTimeTop = (data) => {
  return defHttp.post({ url: Api.GetApiElpTimeTop, data: data });
};

/**
 * @description: 获取后端请求耗时TOP10
 */

export const getErrorMsgTop = (data) => {
  return defHttp.post({ url: Api.GetErrorMsgTop, data: data });
};

/**
 * @description: 接口性能分析
 */

export const getApiAnalysis = (data) => {
  return defHttp.post({ url: Api.GetApiAnalysis, data: data });
};

/**
 * @description: 异常数量占比
 */

export const getproportion = (data) => {
  return defHttp.post({ url: Api.Getproportion, data: data });
};

/**
 * @description: 异常请求时间分布
 */

export const getTimeGroup = (data) => {
  return defHttp.post({ url: Api.GetTimeGroup, data: data });
};
