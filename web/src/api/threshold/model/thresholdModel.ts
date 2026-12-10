// 阈值告警配置接口-添加告警规则
export interface addParams {
  alerterName: string;
  appName: string;
  checkCycle: string;
  thresholdType: string;
  thresholdValue: number;
  noticeConfig: string;
  noticeMethod: string;
  noticeUsers: string;
  targetKey: string;
}

// 阈值告警配置接口-修改告警规则
export interface updateParams {
  id: number;
  alerterName: string;
  appName: string;
  checkCycle: string;
  thresholdType: string;
  thresholdValue: number;
  noticeConfig: string;
  noticeMethod: string;
  noticeUsers: string;
  targetKey: string;
}

// 阈值告警配置接口-删除告警规则
export interface deleteParams {
  id: number;
}

// 阈值告警配置接口-查询告警规则列表
export interface getListParams {
  appName: string;
  targetKey: string;
}

// 阈值告警配置接口-状态修改
export interface changeStateParams {
  id: number;
  enableStatus: number;
}
