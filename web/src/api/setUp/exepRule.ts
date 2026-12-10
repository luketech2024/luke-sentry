import { defHttp } from '/@/utils/http/axios';
import {
  changeStateParams,
  deleteParams,
  exepAddParams,
  exepResultModel,
  exepUpdateModel, pageQryParams,
  RuleParams,
} from '/@/api/setUp/model/exepRuleModel';

enum Api {
  DEMO_LIST = '/api/exepRule/getList',
  DETAIL_LIST = '/api/base/ruleOpt',
  BASE_LIST = '/api/base/backRuleField',
  EXEP_LIST = '/api/exepRule/add',
  UPDATE_LIST = '/api/exepRule/update',
  DELETE_LIST = '/api/exepRule/delete',
  STATE_LIST = '/api/exepRule/changeState',
  QRY_LIST = '/api/exepRule/pageQry',
  ALERTER_LIST = '/api/alerterRule/pageQry',
  THRES_LIST = '/api/alerterThreshold/pageQry',
}
// 阈值告警配置接口-分页查询告警规则列表
export const thresholdQryApi = (params: pageQryParams) =>
  defHttp.post({
    url: Api.THRES_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
// 告警相关接口-分页查询告警规则列表
export const alerterQryApi = (params: pageQryParams) =>
  defHttp.post({
    url: Api.ALERTER_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
// 异常规则-分页查询查询异常规则列表
export const pageQryApi = (params: pageQryParams) =>
  defHttp.post({
    url: Api.QRY_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
// 异常规则-状态修改
export const changeState = (params: changeStateParams) =>
  defHttp.post({
    url: Api.STATE_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
// 异常规则-删除异常规则
export const exepDelete = (params: deleteParams) =>
  defHttp.post({
    url: Api.DELETE_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 异常规则-修改异常规则
export const exepUpdate = (params: exepUpdateModel) =>
  defHttp.post({
    url: Api.UPDATE_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 异常规则-新增异常规则
export const exepAdd = (params: exepAddParams) =>
  defHttp.post({
    url: Api.EXEP_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 异常规则-查询异常规则列表
export const listApi = (params: RuleParams) =>
  defHttp.post<exepResultModel[]>({
    url: Api.DEMO_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 基础信息-获取运算符
export const baseRuleOpt = () =>
  defHttp.post({
    url: Api.DETAIL_LIST,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 基础信息-获取条件项
export const backRuleField = () =>
  defHttp.post({
    url: Api.BASE_LIST,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
