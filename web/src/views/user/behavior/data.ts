import { FormProps, FormSchema } from '/@/components/Table';
import { BasicColumn } from '/@/components/Table/src/types/table';
import { ref } from 'vue';
export function getBasicColumns(): BasicColumn[] {
  return [
    {
      title: '用户ID',
      dataIndex: 'userId',
      slots: { customRender: 'userId' },
    },
    {
      title: '页面',
      dataIndex: 'compeleteUrl',
      ellipsis: true,
      width: '270px',
    },
    // {
    //   title: '浏览器',
    //   dataIndex: 'browserName',
    // },
    // {
    //   title: '设备平台',
    //   dataIndex: 'os',
    //   slots: { customRender: 'equipment' },
    // },
    {
      title: '设备平台',
      dataIndex: 'os',
    },
    {
      title: '浏览器',
      dataIndex: 'browserName',
    },
    {
      title: '用户IP地址',
      dataIndex: 'monitorIp',
    },
    {
      title: '地址',
      dataIndex: 'address',
    },
    {
      title: '创建时间',
      // sorter: true,
      slots: { title: 'customTitle', customRender: 'time' },
    },
    { title: '操作', dataIndex: '', key: 'x', slots: { customRender: 'action' } },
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

export interface OptionsItem {
  label: string;
  value: string;
}

export const optionsList: OptionsItem[] = [
  {
    label: '今天',
    value: 'day',
  },
  {
    label: '00:00',
    value: '00:00',
  },
  {
    label: '01:00',
    value: '01:00',
  },
  {
    label: '02:00',
    value: '02:00',
  },
  {
    label: '03:00',
    value: '03:00',
  },
  {
    label: '04:00',
    value: '04:00',
  },
  {
    label: '05:00',
    value: '05:00',
  },
  {
    label: '06:00',
    value: '06:00',
  },
  {
    label: '07:00',
    value: '07:00',
  },
  {
    label: '08:00',
    value: '08:00',
  },
  {
    label: '09:00',
    value: '09:00',
  },
  {
    label: '10:00',
    value: '10:00',
  },
  {
    label: '11:00',
    value: '11:00',
  },
  {
    label: '12:00',
    value: '12:00',
  },
  {
    label: '13:00',
    value: '13:00',
  },
  {
    label: '14:00',
    value: '14:00',
  },
  {
    label: '15:00',
    value: '15:00',
  },
  {
    label: '16:00',
    value: '16:00',
  },
  {
    label: '17:00',
    value: '17:00',
  },
  {
    label: '18:00',
    value: '18:00',
  },
  {
    label: '19:00',
    value: '19:00',
  },
  {
    label: '20:00',
    value: '20:00',
  },
  {
    label: '21:00',
    value: '21:00',
  },
  {
    label: '22:00',
    value: '22:00',
  },
  {
    label: '23:00',
    value: '23:00',
  },
];

// 每行个数
export const grid = ref(12);
// slider属性
export const useSlider = (min = 6, max = 12) => {
  // 每行显示个数滑动条
  const getMarks = () => {
    const l = {};
    for (let i = min; i < max + 1; i++) {
      l[i] = {
        style: {
          color: '#fff',
        },
        label: i,
      };
    }
    return l;
  };
  return {
    min,
    max,
    marks: getMarks(),
    step: 1,
  };
};
