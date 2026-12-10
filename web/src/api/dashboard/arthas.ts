import { defHttp } from '/@/utils/http/axios';

enum Api {
  podInfo = '/arthas/api/agentInfo',
}

/**
 * @description: 获取Pod容器信息
 * 
 *  {
      "agentId": "demo-service_ABCDEF1234567890",
      "arthasVersion": "3.4.5",
      "clientConnectHost": "192.0.2.10",
      "connectionString": "/arthas/?targetServer=192.0.2.10&agentId=demo-service_ABCDEF1234567890",
      "host": "127.0.0.1",
      "port": 61822
    }
 */

export const getAgentInfo = (data) => {
  return defHttp.post({ url: Api.podInfo, data: data });
};
