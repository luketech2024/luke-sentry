import { BasicFetchListResult } from '../model/baseModel';
import { ReqDetail } from './model/reqModel';
import { TraceModel } from './model/traceModel';
import { defHttp } from '/@/utils/http/axios';

enum Api {
  GetReqList = '/api/detail/reqQry',
  GetSwkTrace = '/api/detail/swkTrace',
  getSwkDetail = '/api/detail/swkDetail',
}

/**
 * @description: 获取请求列表
 */
export const getReqList = (data) => {
  return defHttp.post<BasicFetchListResult<ReqDetail>>({ url: Api.GetReqList, data });
};

/**
 * @description: 获取 trace 信息
 */
export const getSwkTrace = (data: {
  apiName: string | null;
  appName: string | null;
  traceID: string | null;
}) => {
  return defHttp.post<TraceModel>({ url: Api.GetSwkTrace, data });
};

/**
 * @description: 获取 trace 列表
 */
export const getSwkDetail = (data: { instanceName: string; traceID: string }) => {
  return defHttp.post({ url: Api.getSwkDetail, data });
};
