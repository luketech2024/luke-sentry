import { defHttp } from '/@/utils/http/axios';

enum Api {
  customEventComplex = 'api/statistics/front/customEventComplex',
  customEventComplexExport = '/api/statistics/front/customEventComplex/export',
}

/**
 * @description: Get sample list value
 */
// 前端自定义事件数据查询
export const customEventComplex = (params:object) =>
  defHttp.post({
    url: Api.customEventComplex,
    params,
  });

// 数据统计-前端自定义事件详情数据导出
export const customEventComplexExport = (params:object) =>{
  return defHttp.post({
    url: Api.customEventComplexExport,
    responseType: 'blob',
    params,
  });
}

  
  
