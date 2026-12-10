export interface BasicPageParams {
  page: number;
  pageSize: number;
}

export interface BasicFetchResult<T> {
  items: T[];
  total: number;
}

export interface BasicPage {
  page: number;
  size: number;
}
export interface BasicFetchListResult<T> {
  records: T[];
  total: number;
  size: number;
  pages: number;
  page: number;
}
