import { defHttp } from '/@/utils/http/axios';
import { httpModel, timeModel } from '/@/api/performance/httpPerformance/model/httpModel';

enum Api {
  FRONT_LIST = '/api/statistics/front/apiInvokerAnalysis',
  TIME_LIST = '/api/statistics/front/apiTimeConsumingQuery',
  PAGE_LIST = '/api/statistics/front/pageTimeConsumingQuery',
}

// 数据统计-前端接口性能分析
export const apiInvokerAnalysis = (params: httpModel) =>
  defHttp.post({
    url: Api.FRONT_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
// 数据统计-前端Api请求耗时区间查询
export const apiTimeConsumingQuery = (params: timeModel) =>
  defHttp.post({
    url: Api.TIME_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
// 数据统计-前端加载区间耗时查询
export const pageTimeConsumingQuery = (params: timeModel) =>
  defHttp.post({
    url: Api.PAGE_LIST,
    params,
    headers: {
      // @ts-ignore
      ignoreCancelToken: true,
    },
  });
