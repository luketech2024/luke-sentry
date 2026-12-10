export interface userInfoItem {
  symbol: string;
  indexItem: string;
  title?: string;
  compYesterdayTrend: number;
  numVal: number;
}
interface durationItem {
  beginDate: String; // 开始时间，格式：yyyy-MM-dd HH:mm:ss
  endDate: String; // 结束时间，格式：yyyy-MM-dd HH:mm:ss
  num: Number; // 时间分组，数值
  unit: String; // 时间分组单位：MINUTE-分钟，HOUR-小时，DAY-天
}
export interface userCardDataParams {
  appName: String | null; // 应用名
  duration: durationItem;
  indexItem: String; // 指标项：REQ_COUNT-总请求量, SUCC_COUNT-成功量, FAIL_COUNT-失败量, ELPTIME_MEAN-平均耗时, ALT_COUNT-告警数量
}

export interface userTableItem {
  xData: Array<string>;
  newUser: Array<number>;
  oldUser: Array<number>;
}
export interface userCardDataListItem {
  nowData: Array<number>;
  beforeData: Array<number>;
  xData: Array<string>;
  appTitle: String;
  appTitleTooltip: String;
  appTime: String;
  percentage: number;
  type: String;
  time?: String;
}
export interface userTopDataParams {
  appName: String | null; // 应用名
  item: String; // 统计指标项: URL_TOP-网站访问量Top,IP_PROVINCE_TOP-IP省份Top,OS_TOP-系统版本Top,DEVICE_NAME_TOP-设备型号Top,BROWSER_NAME_TOP-浏览器使用量Top,DEVICE_SIZE_TOP-设备分辨率Top
  date: String; // 指定日期：yyyy-MM-dd
  topNum: Number; // top数值，大于1的整数
}
export interface userBarItem {
  yData: Array<string>;
  appTitle: String;
  appTitleTooltip: String;
  appTime: String;
  type: String;
  barData: Array<number>;
}
