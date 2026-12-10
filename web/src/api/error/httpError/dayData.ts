import { defHttp } from '/@/utils/http/axios';
import { DemoListGetResultModel, DetailGetResultModel, DemoParams } from './model/dayModel';

enum Api {
  DEMO_LIST = '/api/statistics/front/indexQuery',
  ERROR_LIST = '/api/statistics/front/indexQuery',
  DETAIL_LIST = '/api/statistics/front/apiInvokerErrorTop',
  RESOURCE_DETAIL_LIST = '/api/statistics/front/resourceErrorTop',
}

/**
 * @description: Get sample list value
 */

export const dayListApi = (begindate: string , enddate: string) =>
  defHttp.post({
    url: Api.DEMO_LIST,
    params: { 
    "appName":sessionStorage.getItem('appName'), // 应用名
    "duration":{
        "beginDate": begindate, // 开始时间，格式：yyyy-MM-dd HH:mm:ss
        "endDate": enddate, // 结束时间，格式：yyyy-MM-dd HH:mm:ss
        "num":1,                         // 时间分组，数值
        "unit":"DAY"                 // 时间分组单位：MINUTE-分钟，HOUR-小时，DAY-天
    },
    "indexItem":"RS_ERROR_COUNT"   
  }
  });
// 接口请求量报错 httpError
export const ErrorListApi = (begindate: string , enddate: string) =>
  defHttp.post({
    url: Api.ERROR_LIST,
    params: { 
      "appName":sessionStorage.getItem('appName'), // 应用名
      "duration":{
          "beginDate": begindate, // 开始时间，格式：yyyy-MM-dd HH:mm:ss
          "endDate": enddate, // 结束时间，格式：yyyy-MM-dd HH:mm:ss
          "num":1,                         // 时间分组，数值
          "unit":"DAY"                 // 时间分组单位：MINUTE-分钟，HOUR-小时，DAY-天
      },
      "indexItem":"API_INVOKE_FAIL"   
    }
  });

export const DetailListApi = (begindate: string ) =>
  defHttp.post({
    url: Api.DETAIL_LIST,
    params: { 
      "appName":sessionStorage.getItem('appName'), // 应用名
      "date": begindate,    
      "topNum":20   
    }
  });

  export const DetailListApi2 = (begindate: string ) =>
  defHttp.post({
    url: Api.RESOURCE_DETAIL_LIST,
    params: { 
      "appName":sessionStorage.getItem('appName'), // 应用名
      "date": begindate,    
      "topNum":20   
    }
  });
