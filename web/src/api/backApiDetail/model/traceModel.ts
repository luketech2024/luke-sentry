import { ReqDetail } from './reqModel';

export type TraceModel = ReqDetail & {
  skwData: string;
};

export interface Span {
  endpointName: string;
  serviceCode: string;
  parentSpanId: number;
  segmentId: string;
  label?: string;
  layer: string;
  spanId: number;
  traceId: string;
  type: string;
  peer: string;
  component: string;
  isError: boolean;
  isBroken?: boolean;
  refs: Array<Ref>;
  startTime: number;
  endTime: number;
  dur?: number;
  children?: Span[];
  tags?: Array<Map<string, string>>;
  logs?: log[];
}

export interface log {
  time: number;
  data: Map<string, string>;
}

export interface Ref {
  traceId: string;
  parentSegmentId: string;
  parentSpanId: number;
  type: string;
}
