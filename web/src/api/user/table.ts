import { defHttp } from '/@/utils/http/axios';
import { DemoParams, DemoListGetResultModel } from './model/tableModel';

enum Api {
  GetuserActionListApi = '/api/userAction/list',
  DEMO_LIST = '/api/getDemoList',
  userActiongDetail = '/api/userAction/detail',
  advancedSearch = '/api/userAction/advanced/search',
  advancedDetail = '/api/userAction/advanced/detail',
}

/**
 * @description: 用户行为列表
 */
export const getuserActionListApi = (data) => {
  return defHttp.post<boolean>({ url: Api.GetuserActionListApi, data });
};

/**
 * @description: 用户行为列表详情
 */
export const getuserActiongDetail = (data) => {
  return defHttp.post<boolean>({ url: Api.userActiongDetail, data });
};

/**
 * @description: Get sample list value
 */

export const demoListApi = (params: DemoParams) =>
  defHttp.post<DemoListGetResultModel>({
    url: Api.DEMO_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });

/**
 * @description: 高级查询
 */
export const advancedSearch = (data) => {
  return defHttp.post<boolean>({ url: Api.advancedSearch, data });
};
/**
 * @description: 用户高级查询-明细记录
 */
export const advancedDetail = (data) => {
  return defHttp.post<boolean>({ url: Api.advancedDetail, data });
};
