import { BasicFetchResult } from '/@/api/model/baseModel';

// 异常规则-查询异常规则列表
export interface exepResultModel {
  id: number;
  appName: string;
  conditionVal: string;
  fieldName: string;
  operator: string;
  priority: number;
  ruleName: string;
  targetKey: string;
}
export interface ListParams {
  appName: string | any;
  targetKey: string | any;
}

// 异常规则-新增异常规则
export interface exepAddModel {
  appName: string;
  conditionVal: string;
  fieldName: string;
  operator: string;
  priority: number;
  ruleName: string;
  targetKey: string;
}

// 异常规则-修改异常规则
export interface deleteModel {
  id: number;
}
// 异常规则-修改异常规则
export interface changeParams {
  id: number;
  enableStatus: number;
}
// 异常规则-分页查询查询异常规则列表
export interface pageQry {
  appName: string;
  targetKey: string;
  ruleName: string
  page: number
  pageSize: number
}

export type RuleParams = ListParams;
export type exepResultParams = BasicFetchResult<exepResultModel>;
export type exepAddParams = exepAddModel;
export type deleteParams = deleteModel;
export type exepUpdateModel = exepResultModel;
export type changeStateParams = changeParams;
export type pageQryParams= pageQry
