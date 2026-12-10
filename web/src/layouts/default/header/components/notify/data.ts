export interface ListItem {
  id: string;
  avatar: string;
  // 通知的标题内容
  title: string;
  // 是否在标题上显示删除线
  titleDelete?: boolean;
  datetime: string;
  type: string;
  read?: boolean;
  description: string;
  clickClose?: boolean;
  extra?: string;
  color?: string;
}

export interface TabItem {
  key: string;
  name: string;
  total:number;
  list: ListItem[];
}

export const tabListData: TabItem[] = [
  {
    key: '1',
    name: '未读消息',
    total: 0,
    list:[]
  },
  {
    key: '2',
    name: '已读消息',
    total:0,
    list:[]
  },
];
