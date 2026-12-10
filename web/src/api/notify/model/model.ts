import { BasicFetchResult } from '/@/api/model/baseModel';

export interface altMsgParams {
  page: number;
  pageSize: number;
  readFlag: number;
}

export interface altMsgItem {
  msgId: string;
  msgInfo: string;
  noticeMethod: string;
  noticeTime: string;
}

export type altMsgModel = altMsgParams;
export type altMsgItemModel = BasicFetchResult<altMsgItem>;
export type RealTimeNoticeModel = altMsgItem & { title: string };
export type RealTimeNoticeListModel = {
  msgList: RealTimeNoticeModel[];
  offSet: string;
};
