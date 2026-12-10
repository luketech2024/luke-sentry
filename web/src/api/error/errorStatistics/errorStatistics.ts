import { defHttp } from '/@/utils/http/axios';

enum Api {
  HighJsError = '/api/statistics/front/highJsError',
  ErrorDetails = '/api/statistics/front/jsErrorDetail',
}

/**
 * @description: Get sample list value
 */
// 错误列表
export const highJsError = (params:object) =>
  defHttp.post({
    url: Api.HighJsError,
    params,
  });
// 错误详情
export const errorDetails = (params:object) =>
  defHttp.post({
    url: Api.ErrorDetails,
    params,
  });
