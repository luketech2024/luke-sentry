export interface ApiRealTimeData {
  alerterCount: number;
  apiName: string;
  apiNote: string;
  appName: string;
  avgElpasedTime: string;
  exceptionCount: number;
  exceptionRate: string;
  healthScore: number;
  requestCount: number;
  successCount: number;
  runtimeExpCount: number;
  customExpCount: number;
  tags: string;
}

export interface frontAppRealTimeData {
  appName: string;
  appNote: string;
  webMonitorId?: string;
  curPv: number;
  totalUv: number;
  oldUv: number;
  newUv: number;
  errTrendList: number[];
  healthScore: number;
  jsErrorRate: number;
  customErrorRate: number;
  apiErrorRate: number;
  resourceErrorRate: number;
  tags?: string;
}
