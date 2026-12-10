import { defHttp } from '/@/utils/http/axios';
import { altMsgItemModel, altMsgModel, RealTimeNoticeListModel } from '/@/api/notify/model/model';

enum Api {
  ALTMSG_LIST = '/api/notice/altMsg',
  ISREAD_LIST = '/api/notice/isRead',
  GET_REALTIME_NOTICE = '/api/notice/realTime',
}

// 通知接口-告警信息
export const altMsgApi = (params: altMsgModel) =>
  defHttp.post<altMsgItemModel>({
    url: Api.ALTMSG_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 通知接口-消息已读
export const isReadApi = (data: string) =>
  defHttp.post({
    url: Api.ISREAD_LIST,
    data,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

// 获取实时通知
export const getRealTimeNotice = (data: string) =>
  defHttp.post<RealTimeNoticeListModel>({
    url: Api.GET_REALTIME_NOTICE,
    data,
  });
