import { BasicPageParams, BasicFetchResult } from '/@/api/model/baseModel';
/**
 * @description: Request list interface parameters
 */
export type DemoParams = BasicPageParams;
export interface DemoListItem {
  title?: string;
  num?: number;
  url?: string;
  userNum?: number;
  time?: string;
}

export interface DetailListItem {
  error?: string;
  errorHtml?: string;
  flagInfo?: string;
  beginTime?: string;
  id?: string;
}

/**
 * @description: Request list return value
 */
export type DemoListGetResultModel = Array<DemoListItem>;

export type DetailGetResultModel = BasicFetchResult<DetailListItem>;
