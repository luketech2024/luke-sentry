import { defHttp } from '/@/utils/http/axios';
import {modifyModel} from "/@/api/userData/model/modifyModel";

enum Api {
  MODIFY = '/api/base/user/modify',
}

// 通知接口-告警信息
export const modifyApi = (params: modifyModel) =>
  defHttp.post<modifyModel>({
    url: Api.MODIFY,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
