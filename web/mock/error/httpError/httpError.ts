import { MockMethod } from 'vite-plugin-mock';
import { resultSuccess, resultPageSuccess } from '../../_util';


const dayList = () => {
  const result: any[] = [];
  for (let index = 0; index < 30; index++) {
    result.push(Math.floor(Math.random() * (1000 - 0)));
  }
  return result;
};

const demoList = (datetime:string) => {
  const result: any[] = [];
  const arr = ['400', '404', '500', '405', '401']
  for (let index = 0; index < 5; index++) {
    result.push({
      title: arr[index],
      num: Math.floor(Math.random() * (100 - 1)),
      url: 'https://www.test.com:8513/iceberg/message/detail/',
      userNum:Math.floor(Math.random() * (100 - 1)),
      time: `@date('${datetime} HH:mm')`,
    });
  }
  return result;
};

const errorDetailList = (() => {
  const result: any[] = [];
  for (let index = 0; index < 200; index++) {
    result.push({
      id: `${index}`,
      beginTime: '@datetime',
      errorApi: '@url()',
      errorHtml: '@url()',
      flagInfo: '@url()',
    });
  }
  return result;
})();

export default [
  {
    url: '/api/getDayList',
    timeout: 100,
    method: 'post',
    response: () => {
      return resultSuccess(dayList());
    },
  },
  {
    url: '/api/getErrorList',
    timeout: 100,
    method: 'post',
    response: ({ body }) => {
      const {datetime} = body
      return resultSuccess(demoList(datetime));
    },
  },
  {
    url: '/api/getErrorDetailList',
    timeout: 100,
    method: 'get',
    response: ({ query }) => {
      const { page = 1, pageSize = 20 } = query;
      return resultPageSuccess(page, pageSize, errorDetailList);
    },
  },
] as MockMethod[];

