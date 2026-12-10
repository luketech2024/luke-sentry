export interface ApiIndexQueryModel {
  apiName:string;
  appName:string;
  duration:{
      beginDate:string; 
      endDate:string;
      num:number;  
      unit:string;
  },
  indexItem:string;
}

export type ApiIndexQueryType = ApiIndexQueryModel;
