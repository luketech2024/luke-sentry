<template>
  <div class="performancePreview">
    <div class="title">
      <div class="titleText"> 接口性能 </div>
      <div>
        <!-- <DatePicker
          :disabled-date="disabledDate"
          v-model:value="dateValue"
          @change="dateChange"
          :allowClear="false"
          placeholder="今日"
        /> -->
        <a-range-picker
          :allowClear="false"
          v-model:value="dateValue"
          @change="dateChange"
          :disabled-date="disabledDate"
        />
      </div>
    </div>
    <div style="margin-top: 30px; display: flex; justify-content: space-between">
      <div style="width: 24.1%">
        <Card size="small">
          <div style="font-size: 16px">
            总请求数
            <Tooltip>
              <template #title>总请求数</template>
              <QuestionCircleOutlined />
            </Tooltip>
          </div>
          <div style="font-size: 28px; font-weight: bold; height: 44px">{{ data.reqCount }}</div>
        </Card>
      </div>
      <div style="width: 24.1%">
        <Card size="small">
          <div style="font-size: 16px">
            请求平均耗时
            <Tooltip>
              <template #title>请求平均耗时</template>
              <QuestionCircleOutlined />
            </Tooltip>
          </div>
          <div style="font-size: 28px; font-weight: bold; height: 44px"
            >{{ data.elptimeMean }}ms</div
          >
        </Card>
      </div>
      <div style="width: 24.1%">
        <Card size="small">
          <div style="font-size: 16px">
            成功请求数
            <Tooltip>
              <template #title>成功请求数</template>
              <QuestionCircleOutlined />
            </Tooltip>
          </div>
          <div style="font-size: 28px; font-weight: bold; height: 44px">{{ data.succCount }}</div>
        </Card>
      </div>
      <div style="width: 24.1%">
        <Card size="small">
          <div style="font-size: 16px">
            成功请求平均耗时
            <Tooltip>
              <template #title>成功请求平均耗时</template>
              <QuestionCircleOutlined />
            </Tooltip>
          </div>
          <div style="font-size: 28px; font-weight: bold; height: 44px"
            >{{ data.succElptimeMean }}ms</div
          >
        </Card>
      </div>
    </div>
    <div style="margin-top: 1%; margin-bottom: 1%; display: flex; justify-content: space-between">
      <Card title="请求平均耗时分段数量占比" style="width: 39%">
        <colimnarEchart :performancePie="data.columnarList" />
      </Card>
      <Card style="width: 60%" title="请求耗时Top10">
        <a-table
          :columns="pageLoadingColumns"
          :data-source="data.performanceObj.pageTimeConsumingTop"
          :pagination="false"
          size="small"
          :customRow="toDetail"
        />
      </Card>
    </div>
    <div class="title" v-if="false">
      <div class="titleText"> 异常分析 </div>
    </div>
    <div style="margin-top: 30px; display: flex; justify-content: space-between" v-if="false">
      <div style="width: 32.6%">
        <Card size="small">
          <div style="font-size: 16px">
            总请求异常数
            <Tooltip>
              <template #title>总请求异常数</template>
              <QuestionCircleOutlined />
            </Tooltip>
          </div>
          <div style="font-size: 28px; font-weight: bold; height: 44px">{{ data.failCount }}</div>
        </Card>
      </div>
      <div style="width: 32.6%">
        <Card size="small">
          <div style="font-size: 16px">
            自定义异常数
            <Tooltip>
              <template #title>自定义异常数</template>
              <QuestionCircleOutlined />
            </Tooltip>
          </div>
          <div style="font-size: 28px; font-weight: bold; height: 44px">{{
            data.customExpCount
          }}</div>
        </Card>
      </div>
      <div style="width: 32.6%">
        <Card size="small">
          <div style="font-size: 16px">
            运行时异常数
            <Tooltip>
              <template #title>运行时异常数</template>
              <QuestionCircleOutlined />
            </Tooltip>
          </div>
          <div style="font-size: 28px; font-weight: bold; height: 44px">{{
            data.runtimeExpCount
          }}</div>
        </Card>
      </div>
    </div>
    <div style="margin-top: 1%; display: flex; justify-content: space-between" v-if="false">
      <Card title="异常数量占比" style="width: 39%">
        <performanceEchart :performancePie="data.abnormalAnalysis" :type="data.type" />
      </Card>
      <Card style="width: 60%" title="接口异常TOP10">
        <a-table
          :columns="abnormalInterfaceColumns"
          :data-source="data.abnormalTopList"
          :pagination="false"
          size="small"
        />
      </Card>
    </div>
  </div>
</template>
<script lang="ts" setup>
  import { Card, Tooltip } from 'ant-design-vue';
  import { QuestionCircleOutlined } from '@ant-design/icons-vue';
  // import performanceEchart from './components/performanceEchart.vue';
  import performanceEchart from '../../../views/dashboard/performancePreview/performanceEchart.vue';
  import colimnarEchart from './components/columnarEchart.vue';
  // import SuccessesNumber from '../backRealTraffic/components/SuccessesNumber.vue';
  import {
    getPercentile,
    getApiElpTimeTop,
    getErrorMsgTop,
    getApiAnalysis,
    getproportion,
  } from '/@/api/home/model/performanceAnalysis';
  import moment, { Moment } from 'moment';
  import { ref, reactive, onMounted } from 'vue';
  import { topQuery } from '/@/api/dashboard/region/region.ts';
  import { router } from '/@/router';
  import { computed } from 'vue';
  import { useMessage } from '/@/hooks/web/useMessage';
  const { createMessage } = useMessage();

  // 时间范围，默认近7天
  const dateValue = ref<Moment[]>([moment().subtract(7, 'd'), moment()]);
  const disabledDate = (current: Moment) => {
    // 只能选择今天及之前，最远为一年内，最大跨度为 31 天
    // 禁止选择未来日期
    if (current && current > moment().endOf('day')) {
      return true;
    }
    // 禁止选择一年以前的日期
    if (current && current < moment().subtract(1, 'year').startOf('day')) {
      return true;
    }

    return false;
  };
  const pageLoadingColumns = [
    {
      title: '请求TraceID',
      dataIndex: 'pageRoute',
      key: 'pageRoute',
      width: 400,
      ellipsis: true,
    },
    {
      title: '请求耗时',
      dataIndex: 'averageTime',
      width: 80,
      key: 'averageTime',
    },
  ];
  const abnormalInterfaceColumns = [
    {
      title: '异常原因',
      dataIndex: 'reason',
      key: 'reason',
      width: 400,
      ellipsis: true,
    },
    {
      title: '次数',
      dataIndex: 'theNumber',
      width: 80,
      key: 'theNumber',
    },
  ];
  let data = reactive({
    type: 'back',
    columnarList: [] as any[], // 上柱状图
    abnormalList: {
      keys: [
        '00',
        '01',
        '02',
        '03',
        '04',
        '05',
        '06',
        '07',
        '08',
        '09',
        '10',
        '11',
        '12',
        '13',
        '14',
        '15',
        '16',
        '17',
        '18',
        '19',
        '20',
        '21',
        '22',
        '23',
      ],
      values: [],
    }, //下柱状图
    elptimeMean: '', // 请求平均耗时
    succCount: '', // 成功请求数
    runtimeExpCount: '', // 运行时异常数
    customExpCount: '', // 自定义异常数
    reqCount: '', // 总请求数
    succElptimeMean: '', // 成功请求耗时
    failCount: '', // 总异常请求数
    abnormalAnalysis: [], // 异常分析饼图
    performanceObj: {
      pageTimeConsumingTop: [],
    },
    abnormalTopList: [], //异常top10
  });
  onMounted(() => {
    init();
  });

  const dateChange = (value) => {
    const [startDate, endDate] = value;
    // 如果日期范围大于31天，则不允许选择
    if (value && value.length === 2 && endDate.diff(startDate, 'days') > 31) {
      createMessage.error('日期范围不能超过31天');
      return;
    }
    init();
  };

  const getDateRange = computed(() => {
    return dateValue.value.map((item) => item.format('YYYY-MM-DD'));
  });
  const toDetail = (record, index) => {
    return {
      onclick: () => {
        router.push(
          '/back/apiExecuteDetail?traceID=' + record.interfaceUrl + '&date=' + record.date,
        );
      },
    };
  };
  const renderTimeBackground = (record) => {
    console.log(record, 'xxx');
  };
  const init = async () => {
    Promise.all([
      getPercentileList(), // 柱状图
      // getproportionList(date), //饼图
      getApiElpTimeTopList('pageTimeConsumingTop'), // 请求耗时TOP
      getApiAnalysisObj(), // 总请求数，异常数等
      // getTimeGroupList(), //下柱状图
      // getErrorMsgTopList(date), //异常TOP10
    ]);
  };
  // 七个统计
  const getApiAnalysisObj = async () => {
    const [startDate, endDate] = getDateRange.value;
    const searchInfo = {
      appName: sessionStorage.getItem('appName'),
      apiName: sessionStorage.getItem('apiName'),
      startDate,
      endDate,
    };
    getApiAnalysis(searchInfo).then((res) => {
      data.elptimeMean = res.elptime_mean;
      data.succCount = Math.trunc(res.succ_count);
      data.runtimeExpCount = Math.trunc(res.runtime_exp_count);
      data.customExpCount = Math.trunc(res.custom_exp_count);
      data.reqCount = Math.trunc(res.req_count);
      data.succElptimeMean = res.succ_elptime_mean;
      data.failCount = Math.trunc(res.fail_count);
    });
  };
  // 下柱状图
  // const getTimeGroupList = async () => {
  //   const [startDate, endDate] = getDateRange.value;
  //   const searchInfo = {
  //     appName: sessionStorage.getItem('appName'),
  //     apiName: sessionStorage.getItem('apiName'),
  //     startDate,
  //     endDate,
  //   };
  //   getTimeGroup(searchInfo).then((res) => {
  //     data.abnormalList.values = Object.values(res).map((item) => {
  //       return item.split('.')[0];
  //     });
  //   });
  // };
  // 上柱状图
  const getPercentileList = async () => {
    const [startDate, endDate] = getDateRange.value;
    // console.log(JSON.stringify(data.columnarList), '清空了嘛');
    const searchInfo = {
      appName: sessionStorage.getItem('appName'),
      apiName: sessionStorage.getItem('apiName'),
      percentileList: [50, 75, 90, 95, 99], // 百分位数
      startDate,
      endDate,
    };
    await getPercentile(searchInfo).then((res) => {
      data.columnarList = res || [];
    });
  };
  // TOP10
  const getApiElpTimeTopList = async (accept) => {
    const [startDate, endDate] = getDateRange.value;
    const searchInfo = {
      appName: sessionStorage.getItem('appName'),
      apiName: sessionStorage.getItem('apiName'),
      topNum: '10',
      startDate,
      endDate,
    };
    data.performanceObj[accept].splice(0, data.performanceObj[accept].length);
    await getApiElpTimeTop(searchInfo).then((res) => {
      let list = Object.entries(res);
      list.forEach((element, index) => {
        const { elapsedTime, traceId, date } = element[1] as any;
        let obj = {
          key: index,
          pageRoute: traceId,
          interfaceUrl: traceId,
          date,
          averageTime: elapsedTime + 'ms',
        };
        data.performanceObj[accept].push(obj);
      });
    });
  };
  // 异常top10
  const getErrorMsgTopList = async (date) => {
    const searchInfo = {
      appName: sessionStorage.getItem('appName'),
      apiName: sessionStorage.getItem('apiName'),
      topNum: '10',
      date,
    };
    data.abnormalTopList.splice(0, data.abnormalTopList.length);
    await getErrorMsgTop(searchInfo).then((res) => {
      let list = Object.entries(res);
      list.forEach((element, index) => {
        let obj = {
          key: index,
          reason: element[0],
          theNumber: element[1],
        };
        data.abnormalTopList.push(obj);
      });
    });
  };
  const getproportionList = async (date) => {
    data.abnormalAnalysis = [];
    const searchInfo = {
      appName: sessionStorage.getItem('appName'),
      apiName: sessionStorage.getItem('apiName'),
      date,
    };
    getproportion(searchInfo).then((res) => {
      console.log(res);
      let list = Object.entries(res);
      list.forEach((element, _index) => {
        let obj = {};
        obj.name = element[0];
        obj.value = element[1];
        data.abnormalAnalysis.push(obj);
      });
    });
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
  /deep/ .ant-table-row-level-0 {
    > td:first-child {
      color: #ff7626 !important;
    }
  }
  /deep/ .ant-table-tbody > tr > td {
    cursor: pointer;
  }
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
