import { FormProps, FormSchema } from '/@/components/Table';
import { BasicColumn } from '/@/components/Table/src/types/table';
export function getBasicColumns(): BasicColumn[] {
  return [
    {
      title: '报错接口',
      dataIndex: 'errorApi',
      fixed: 'left',
    },
    {
      title: '页面',
      dataIndex: 'errorHtml',
    },
    {
      title: '标识信息',
      dataIndex: 'flagInfo',
    },
    {
      title: '发生时间',
      width: 150,
      sorter: true,
      dataIndex: 'beginTime',
    }
  ];
}
export const getAdvanceSchema = (itemNumber = 2): FormSchema[] => {
  const arr: any = [];
  for (let index = 0; index < itemNumber; index++) {
    arr.push({
      field: `field${index}`,
      label: `字段${index}`,
      component: 'Input',
      colProps: {
        xl: 12,
        xxl: 8,
      },
    });
  }
  return arr;
};
export function getFormConfig(): Partial<FormProps> {
  return {
    labelWidth: 100,
    schemas: [...getAdvanceSchema(1)],
  };
}

export interface GrowCardItem {
  title: string;
  value: number;
}

export const loadTimeList: GrowCardItem[] = [
  {
    title: 'e_bankcard',
    value: 30,
  },
  {
    title: 'l/app_bill',
    value: 70,
  },
  {
    title: 'fe/cl/home',
    value: 80,
  },
];

export const userData = {
  userTag: '角色D',
  deviceName: 'COL-AL10',
  systemVersion: 'android 10',
  websiteAddress: '183.192.229.124',
  yourArea: '深圳',
  systemMessage:
    'Mozilla/5.0 (Linux; U; Android 10; zh-CN; COL-AL10 Build/HUAWEICOL-AL10) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/78.0.3904.108 UCBrowser/13.3.8.1118 Mobile Safari/537.36',
};

export interface TimeEChartsItem {
  title: string;
  value: number;
}

export const TimeEChartsList: TimeEChartsItem[] = [
  {
    title: 'e_bankcard',
    value: 30,
  },
  {
    title: 'l/app_bill',
    value: 70,
  },
  {
    title: 'fe/cl/home',
    value: 80,
  },
];

export interface DataItem {
  title: string;
  num: number;
  url: string;
  userNum: number;
  time: string;
}
