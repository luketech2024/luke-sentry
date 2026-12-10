import { defHttp } from '/@/utils/http/axios';
import {ApiIndexQueryType} from './model/baseModel'

enum Api {
  ApiIndexQuery = '/api/statistics/back/ApiIndexQuery',
  IndexQuery = '/api/statistics/front/indexQuery'
}

/**
 * @description: 获取后端实时请求
 */

export const ApiIndexQuery = (data:ApiIndexQueryType) => {
  return defHttp.post({ url: Api.ApiIndexQuery,data });
};

/**
 * @description: 获取前端实时请求
 */

export const IndexQuery = (data) => {
  return defHttp.post({ url: Api.IndexQuery,data });
};
