import { defHttp } from '/@/utils/http/axios';

enum Api {
  customEventType = '/api/statistics/front/customEventType',
  customEvent = '/api/statistics/front/customEvent',
  customEventExport = '/api/statistics/front/customEventExport',
  addCustomEvent = '/api/statistics/front/addCustomEvent',
  deleteCustomEvent = '/api/statistics/front/deleteCustomEvent',
  queryCustomEvent = '/api/statistics/front/queryCustomEvent'
}

/**
 * @description: Get sample list value
 */
// 前端获取自定义事件类型
export const customEventType = (params:object) =>
  defHttp.post({
    url: Api.customEventType,
    params,
  });
// 前端自定义事件发生次数统计
export const customEvent = (params:object) =>
  defHttp.post({
    url: Api.customEvent,
    params,
  });
// 前端自定义事件发生次数导出
export const customEventExport = (params:object) =>{
  return defHttp.post({
    url: Api.customEventExport,
    responseType: 'blob',
    params,
  });
}
// 前端添加用户绑定埋点信息
export const addCustomEvent = (params:object) =>
  defHttp.post({
    url: Api.addCustomEvent,
    params,
  });

// 前端删除用户绑定埋点信息
export const deleteCustomEvent = (params:object) =>
  defHttp.post({
    url: Api.deleteCustomEvent,
    params,
  });

// 前端查询用户绑定埋点信息
export const queryCustomEvent = (params:object) =>
  defHttp.post({
    url: Api.queryCustomEvent,
    params,
  });

  
  
