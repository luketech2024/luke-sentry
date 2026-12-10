import { defHttp } from '/@/utils/http/axios';

enum Api {
  podInfo = '/api/k8s/podInfo',
  cpuUsage = '/api/k8s/pod/cpuUsage',
  memoryUsage = '/api/k8s/pod/memoryUsage',
}

/**
 * @description: 获取Pod容器信息
 */

export const getPodInfo = (data) => {
  return defHttp.post({ url: Api.podInfo, data: data });
};

/**
 * @description: 获取Pod容器CPU使用率
 */

export const getCpuUsage = (data) => {
  return defHttp.post({ url: Api.cpuUsage, data: data });
};

/**
 * @description: 获取Pod容器内存使用率
 */

export const getMemoryUsage = (data) => {
  return defHttp.post({ url: Api.memoryUsage, data: data });
};
