export interface altMsgParams {
  appName: string;
  beginDateTime: string;
  endDataTime: string;
}
export interface timeParams {
  appName: string;
  date: string;
  timeSegments: Array;
}


export type httpModel = altMsgParams;
export type timeModel = timeParams;
