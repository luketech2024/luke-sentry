import {BasicFetchResult} from "/@/api/model/baseModel";


// 告警相关接口-删除告警规则
export interface deleteModel {
  id: number;
}

// 告警相关接口-添加告警规则
export interface addModel {
  alerterName: string | any;
  appName: string | any;
  chekcNumber: number | any;
  checkCycle: string | any;
  excepRuleId: number | any;
  hitCount: number | any;
  noticeConfig: string | any;
  noticeMethod: string | any;
  noticeUsers: string | Array<any> | undefined;
  targetKey: string | any;
}

// 告警相关接口-查询告警规则列表
export interface giveModel {
  id: number;
  alerterName: string;
  appName: string;
  checkCycle: string;
  excepRuleId: number;
  hitCount: number;
  noticeConfig: string;
  noticeMethod: string;
  noticeUsers: string;
  targetKey: string;
}
export interface ListParams {
  appName: string;
  targetKey: string;
}
export interface changeState{
  id: number;
  enableStatus: number
}

export type giveParams = ListParams;
export type giveAnAlarmParams = BasicFetchResult<giveModel>;
export type addParams = addModel;
export type deleteParams = deleteModel;
export type changeStateParams = changeState;
