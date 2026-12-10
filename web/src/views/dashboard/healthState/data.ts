interface detailItem {
  valueAnimation: boolean;
  offsetCenter: string[];
}
interface gaugeDataItem {
  value: number;
  name: string;
  detail: detailItem;
  itemStyle: itemStyleItem;
}
interface itemStyleItem {
  color: string;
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
export interface userCardDataListItem {
  nowData: Array<number>;
  beforeData: Array<number>;
  xData: Array<string>;
  appTitle: String;
  appTitleTooltip: String;
  appTime: String;
  path: string;
  percentage?: number;
  type?: String;
  time?: String;
}

export const gaugeData: gaugeDataItem[] = [
  {
    value: 20,
    name: '健康监测',
    detail: {
      valueAnimation: true,
      offsetCenter: ['0%', '-20%'],
    },
    itemStyle: {
      color: 'rgb(252, 52, 74)',
    },
  },
];
export const gaugeErrorData: gaugeDataItem[] = [
  {
    value: 50,
    name: '',
    detail: {
      valueAnimation: true,
      offsetCenter: ['0%', '0%'],
    },
    itemStyle: {
      color: 'rgb(252, 52, 74)',
    },
  },
];
