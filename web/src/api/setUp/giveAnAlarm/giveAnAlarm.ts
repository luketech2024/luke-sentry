import {defHttp} from "/@/utils/http/axios";
import {
  addParams,
  giveAnAlarmParams,
  giveParams,
  deleteParams, changeStateParams
} from "/@/api/setUp/giveAnAlarm/model/giveAnAlarmModel";

enum Api {
  DEMO_LIST = '/api/alerterRule/getList',
  DEATAUNTI_LIST = '/api/base/dateUnit',
  NOTICE_LIST = '/api/base/noticeMethod',
  ADD_LIST = '/api/alerterRule/add',
  DELETE_LIST = '/api/alerterRule/delete',
  PROJECT_USERS = '/api/base/projectUsers',
  UNPDATE_LIST = '/api/alerterRule/update',
  STATE_LIST = '/api/alerterRule/changeState'
}

// 告警相关接口-状态修改
export const changeStateApi = (params: changeStateParams) =>
  defHttp.post({
    url: Api.STATE_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
// 告警相关接口-修改告警规则
export const updateApi = (params: giveAnAlarmParams) =>
  defHttp.post({
    url: Api.UNPDATE_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 告警相关接口-删除告警规则
export const exepDelete = (params: deleteParams) =>
  defHttp.post({
    url: Api.DELETE_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 告警相关接口-添加告警规则
export const AddApi = (params: addParams) =>
  defHttp.post({
    url: Api.ADD_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 基础信息-通知方式
export const noticeMethodApi = () =>
  defHttp.post({
    url: Api.NOTICE_LIST,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 基础信息-通知方式
export const bizMethodApi = () =>
  defHttp.post({
    url: Api.PROJECT_USERS,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 基础信息-时间单位
export const dateUnitApi = () =>
  defHttp.post({
    url: Api.DEATAUNTI_LIST,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 告警相关接口-查询告警规则列表
export const alerterRuleApi = (params: giveParams) =>
  defHttp.post<giveAnAlarmParams>({
    url: Api.DEMO_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
