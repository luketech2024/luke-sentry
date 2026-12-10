<template>
  <div class="performancePreview">
    <div v-if="curAppStore.getTags === 'H5'">
      <div class="title">
        <div class="titleText"> 页面性能 </div>
        <div>
          <DatePicker
            :disabled-date="disabledDate"
            @change="dateChange"
            :allowClear="false"
            placeholder="今日"
          />
        </div>
      </div>
      <div style="margin-top: 30px; display: flex; justify-content: space-between">
        <div style="width: 32.6%">
          <Card size="small">
            <div style="font-size: 16px">
              TTFB平均时间
              <Tooltip>
                <template #title>发起请求到第一个字节到达的时间，涉及DNS,TCB等</template>
                <QuestionCircleOutlined />
              </Tooltip>
            </div>
            <div style="font-size: 28px; font-weight: bold; height: 44px"
              >{{ data.performanceObj.ttfbTime }}ms</div
            >
          </Card>
        </div>
        <div style="width: 32.6%">
          <Card size="small">
            <div style="font-size: 16px">
              Dom解析时间
              <Tooltip>
                <template #title>Dom解析完成的时间，反映出DOM的复杂度</template>
                <QuestionCircleOutlined />
              </Tooltip>
            </div>
            <div style="font-size: 28px; font-weight: bold; height: 44px"
              >{{ rounded(data.performanceObj.domParsingTime) }}s</div
            >
          </Card>
        </div>
        <div style="width: 32.6%">
          <Card size="small">
            <div style="font-size: 16px">
              页面平均加载时间
              <Tooltip>
                <template #title>页面加载完成的总时间</template>
                <QuestionCircleOutlined />
              </Tooltip>
            </div>
            <div style="font-size: 28px; font-weight: bold; height: 44px"
              >{{ rounded(data.performanceObj.loadinTime) }}s</div
            >
          </Card>
        </div>
      </div>
      <div style="margin-top: 1%; margin-bottom: 1%; display: flex; justify-content: space-between">
        <Card title="页面加载耗时分段数量占比" style="width: 39%">
          <performanceEchart :performancePie="data.performanceObj.pageLoadingPiecewise" />
        </Card>
        <Card style="width: 60%" title="页面加载耗时路由Top10">
          <Table
            :columns="pageLoadingColumns"
            :data-source="data.performanceObj.pageTimeConsumingTop"
            :pagination="false"
            size="small"
          />
        </Card>
      </div>
    </div>
    <div>
      <div class="title">
        <div class="titleText"> 接口性能 </div>
        <div v-if="curAppStore.getTags !== 'H5'">
          <DatePicker
            :disabled-date="disabledDate"
            @change="dateChange"
            :allowClear="false"
            placeholder="今日"
          />
        </div>
      </div>
      <div style="margin-top: 30px; display: flex; justify-content: space-between">
        <div style="width: 32.6%">
          <Card size="small">
            <div style="font-size: 16px">
              接口请求总量
              <Tooltip>
                <template #title>发起请求的总数量</template>
                <QuestionCircleOutlined />
              </Tooltip>
            </div>
            <div style="font-size: 28px; font-weight: bold; height: 44px">{{
              data.performanceObj.requestTotal ? parseInt(data.performanceObj.requestTotal) : ''
            }}</div>
          </Card>
        </div>
        <div style="width: 32.6%">
          <Card size="small">
            <div style="font-size: 16px">
              接口请求平均耗时
              <Tooltip>
                <template #title>取24小时平均值</template>
                <QuestionCircleOutlined />
              </Tooltip>
            </div>
            <div style="font-size: 28px; font-weight: bold; height: 44px"
              >{{ data.performanceObj.requestTimeConsuming }}ms</div
            >
          </Card>
        </div>
        <div style="width: 32.6%">
          <Card size="small">
            <div style="font-size: 16px">
              接口请求成功率
              <Tooltip>
                <template #title>请求次数/请求总和</template>
                <QuestionCircleOutlined />
              </Tooltip>
            </div>
            <div style="font-size: 28px; font-weight: bold; height: 44px"
              >{{
                data.performanceObj.requestSeccessRate
                  ? parseInt(data.performanceObj.requestSeccessRate)
                  : ''
              }}%</div
            >
          </Card>
        </div>
      </div>
      <div style="margin-top: 1%; display: flex; justify-content: space-between">
        <Card title="接口请求耗时分段数量占比" style="width: 39%">
          <performanceEchart :performancePie="data.performanceObj.requestPiecewise" />
        </Card>
        <Card style="width: 60%" title="接口请求耗时Top10">
          <Table
            :columns="interfaceRequestColumns"
            :data-source="data.performanceObj.requestTimeConsumingTop"
            :pagination="false"
            size="small"
          />
        </Card>
      </div>
    </div>
  </div>
</template>
<script lang="ts" setup>
  import { DatePicker, Card, Tooltip, Table } from 'ant-design-vue';
  import { QuestionCircleOutlined } from '@ant-design/icons-vue';
  import performanceEchart from './performanceEchart.vue';
  import moment, { Moment } from 'moment';
  import { reactive, onMounted } from 'vue';
  import { IndexQuery } from '/@/api/realTraffic/appList';
  import { topQuery } from '/@/api/dashboard/region/region';
  import {
    apiTimeConsumingQuery,
    pageTimeConsumingQuery,
  } from '/@/api/performance/httpPerformance/httpApi'; //API请求耗时
  import { useCurAppStore } from '/@/store/modules/curApp';

  const curAppStore = useCurAppStore();
  const disabledDate = (current: Moment) => {
    return current && current > moment().endOf('day');
  };
  const columns = [
    {
      title: '页面路由',
      dataIndex: 'pageRoute',
      key: 'pageRoute',
      width: 400,
      ellipsis: true,
    },
    {
      title: '接口地址',
      dataIndex: 'interfaceUrl',
      key: 'interfaceUrl',
      width: 400,
      ellipsis: true,
    },
    {
      title: '平均耗时',
      dataIndex: 'averageTime',
      width: 80,
      key: 'averageTime',
    },
  ];
  const pageLoadingColumns = columns.filter((item) => item.dataIndex != 'interfaceUrl');
  const interfaceRequestColumns = columns.filter((item) => item.dataIndex != 'pageRoute');
  let data = reactive({
    performanceObj: {
      ttfbTime: '',
      domParsingTime: '',
      loadinTime: '',
      pageLoadingPiecewise: [
        { name: '<1秒' },
        { name: '1-5秒' },
        { name: '5-10秒' },
        { name: '10-30秒' },
        { name: '>30秒' },
      ],
      pageTimeConsumingTop: [],
      requestTotal: '',
      requestTimeConsuming: '',
      requestSeccessRate: '',
      requestPiecewise: [
        { name: '<1秒' },
        { name: '1-5秒' },
        { name: '5-10秒' },
        { name: '10-30秒' },
        { name: '>30秒' },
      ],
      requestTimeConsumingTop: [],
    },
  });
  onMounted(async () => {
    let date = moment(new Date()).format('YYYY-MM-DD');
    let beginDate = moment(new Date()).format('YYYY-MM-DD') + ' 00:00:00'; //进入页面获取传值的开始时间
    let endDate =
      moment(new Date().getTime() + 60 * 60 * 24 * 1000).format('YYYY-MM-DD') + ' 00:00:00'; //进入页面传值的结束时间
    await init(beginDate, endDate, true, date);
  });
  const dateChange = (e) => {
    console.log(e, new Date(e).getTime(), 'e');
    let date = moment(new Date(e).getTime()).format('YYYY-MM-DD');
    let nowDate = moment(new Date()).format('YYYY-MM-DD');
    let isToday = date == nowDate;
    console.log(date, nowDate, date == nowDate, 'xxxxxxx');
    let beginTime = moment(new Date(e).getTime()).format('YYYY-MM-DD') + ' 00:00:00';
    let endTime =
      moment(new Date(e).getTime() + 60 * 60 * 24 * 1000).format('YYYY-MM-DD') + ' 00:00:00'; //结束时间
    init(beginTime, endTime, isToday, date);
  };
  const init = async (beginDate, endDate, isToday, date) => {
    Promise.all([
      getIndexQuery(beginDate, endDate, isToday, 'PAGE_TTFB_MEAN', 'ttfbTime'), // TTFB加载耗时
      getIndexQuery(beginDate, endDate, isToday, 'API_INVOKE_COUNT', 'requestTotal'), // 接口请求总量
      getIndexQuery(beginDate, endDate, isToday, 'API_INVOKE_SUCC_RATE', 'requestSeccessRate'), // 接口请求成功率
      getIndexQuery(beginDate, endDate, isToday, 'API_LOAD_TIME_MEAN', 'requestTimeConsuming'), // 接口平均耗时
      getIndexQuery(beginDate, endDate, isToday, 'PAGE_LOAD_MEAN', 'loadinTime'), // 页面加载平均耗时
      getIndexQuery(beginDate, endDate, isToday, 'PAGE_DOM_MEAN', 'domParsingTime'), // 页面DOM加载平均耗时
      getTopQuery(date, 'PAGE_LOAD_MEAN_TOP', 'pageTimeConsumingTop'), //页面加载耗时TOP
      getTopQuery(date, 'API_LOAD_MEAN_TOP', 'requestTimeConsumingTop'), // 接口请求耗时TOP
      getApiTime(date, 'requestPiecewise', 'API'), // 请求耗时饼图
      getApiTime(date, 'pageLoadingPiecewise', 'PAGE'), // 加载耗时饼图
    ]);
  };
  const getIndexQuery = async (beginDate, endDate, isToday, indexItem, accept) => {
    const searchInfo = {
      appName: sessionStorage.getItem('appName'),
      duration: {
        beginDate,
        endDate,
        num: '1',
        unit: 'day',
      },
      realTime: isToday, // 今日就传true 其他传false
      indexItem,
    };
    return await IndexQuery(searchInfo).then((res) => {
      data.performanceObj[accept] = '';
      if (res) {
        data.performanceObj[accept] = Object.entries(res)[0][1] || '';
      }
    });
  };
  const setAllZero = function (list) {
    const AllZero = list.every((element) => element.value < 1);
    if (AllZero) {
      list.forEach((item) => {
        item.value = 0;
      });
    } else {
      list.forEach((item) => {
        if (item.value == 0) {
          item.value = null;
        }
      });
    }
  };
  // 接口请求耗时
  const getApiTime = async (date, accept, type) => {
    const searchData = {
      appName: sessionStorage.getItem('appName'),
      date,
      timeSegments: [
        {
          right: 1000,
        },
        {
          left: 1000,
          right: 5000,
        },
        {
          left: 5000,
          right: 10000,
        },
        {
          left: 10000,
          right: 30000,
        },
        {
          left: 30000,
        },
      ],
    };
    // 接口请求
    if (type == 'API') {
      await apiTimeConsumingQuery(searchData).then((res) => {
        for (let i = 0; i < res.length; i++) {
          data.performanceObj[accept][i].value = res[i];
        }
        // 如果全部为0则各个为0，如果个别为0则个别的设为Null,(解决为0的时候不显示线和值的问题)
        setAllZero(data.performanceObj[accept]);
      });
    }
    // 页面加载
    if (type == 'PAGE') {
      await pageTimeConsumingQuery(searchData).then((res) => {
        for (let i = 0; i < res.length; i++) {
          data.performanceObj[accept][i].value = res[i];
        }
        // 如果全部为0则各个为0，如果个别为0则个别的设为Null,(解决为0的时候不显示线和值的问题)
        setAllZero(data.performanceObj[accept]);
      });
    }
  };
  // 四舍五入
  const rounded = function (val) {
    val = val / 1000;
    return val.toFixed(2);
  };
  const getTopQuery = async (date, topType, accept) => {
    const serchInfo = {
      appName: sessionStorage.getItem('appName'),
      date,
      item: topType,
      topNum: 10,
    };
    await topQuery(serchInfo).then((res) => {
      if (res) {
        data.performanceObj[accept].splice(0, data.performanceObj[accept].length);
        res.forEach((element, index) => {
          let obj = {
            key: index,
            pageRoute: element.name,
            interfaceUrl: element.name,
            averageTime: rounded(element.val) + 's',
          };
          data.performanceObj[accept].push(obj);
        });
      }
    });
  };
</script>
<style lang="less" scoped>
  .performancePreview {
    padding: 1%;
    .title {
      display: flex;
      align-items: center;
      justify-content: space-between;
      .titleText {
        font-weight: bold;
        font-size: 20px;
      }
    }
  }
</style>
