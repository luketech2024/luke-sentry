export interface userInfoItem {
  title: string;
  total: string|number;
}
export interface userTableItem {
  xData: Array<string>;
  sumUser: Array<number>;
  succUser: Array<number>;
}
export interface userCardDataListItem {
  nowData: Array<number>;
  beforeData: Array<number>;
  xData: Array<string>;
  appTitle: String;
  appTitleTooltip: String;
  appTime: String;
  percentage: number;
  tooltipFormatter?: String
  type: String;
  time: String;
}
interface durationItem {
  beginDate: String; // 开始时间，格式：yyyy-MM-dd HH:mm:ss
  endDate: String; // 结束时间，格式：yyyy-MM-dd HH:mm:ss
  num: Number; // 时间分组，数值
  unit: String; // 时间分组单位：MINUTE-分钟，HOUR-小时，DAY-天
}
export interface userCardDataParams {
  apiName: String|null; // 应用接口
  appName: String|null; // 应用名
  duration: durationItem;
  indexItem: String; // 指标项：REQ_COUNT-总请求量, SUCC_COUNT-成功量, FAIL_COUNT-失败量, ELPTIME_MEAN-平均耗时, ALT_COUNT-告警数量
}
