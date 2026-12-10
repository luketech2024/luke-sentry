import {defHttp} from "/@/utils/http/axios";
import {
  addParams,
  updateParams,
  deleteParams,
  getListParams, changeStateParams
} from "/@/api/threshold/model/thresholdModel";

enum Api {
  ADD_LIST = '/api/alerterThreshold/add',
  UP_LIST = '/api/alerterThreshold/update',
  DELETE_LIST = '/api/alerterThreshold/delete',
  GET_LIST = '/api/alerterThreshold/getList',
  STATE_LIST = '/api/alerterThreshold/changeState',
  TYPE_LIST = '/api/base/thresholdType',
}

// 阈值告警配置接口-添加告警规则
export const alerterThresholdAddApi = (params: addParams) =>
  defHttp.post({
    url: Api.ADD_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 阈值告警配置接口-修改告警规则
export const alerterThresholdUpdateApi = (params: updateParams) =>
  defHttp.post({
    url: Api.UP_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 阈值告警配置接口-删除告警规则
export const alerterThresholdDeleteApi = (params: deleteParams) =>
  defHttp.post({
    url: Api.DELETE_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 阈值告警配置接口-查询告警规则列表
export const alerterThresholdGetListApi = (params: getListParams) =>
  defHttp.post({
    url: Api.GET_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 阈值告警配置接口-状态修改
export const alerterThresholdChangeStateApi = (params: changeStateParams) =>
  defHttp.post({
    url: Api.STATE_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 基础信息-阈值类型
export const thresholdTypeApi = () =>
  defHttp.post({
    url: Api.TYPE_LIST,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
