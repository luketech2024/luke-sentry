<template>
  <PageWrapper>
    <div class="top">
      <div class="title">{{ msg }}</div>
      <div class="time-select"
        ><a-date-picker
          placeholder="今日"
          v-model:value="analysisTime"
          :format="dateFormat"
          @change="onTimeChange"
          :allowClear="false"
      /></div>
    </div>
    <Card title="流量数据" :loading="infoLoading">
      <ul class="user-info-list">
        <li class="first-title">
          <div v-for="(item, index) in userInfoList" :key="index">{{ item.title }}</div>
        </li>
      </ul>
      <ul class="user-info-list">
        <li class="list-today">
          <div v-for="(item, index) in userInfoList" :key="index"
            >{{ item.total }}
            <span v-if="item.title == '平均耗时'" style="font-size: 24px"> ms</span></div
          >
        </li>
      </ul>
    </Card>
    <Card class="middle-table" title="请求量统计">
      <div ref="chartRef" class="user-pic"></div>
    </Card>
    <userCard
      v-for="(item, index) in userCardData"
      :key="index"
      :appIndex="index"
      :loading="cardLoading"
      :userData="item"
    />
  </PageWrapper>
</template>
<script lang="ts" setup>
  import { ref, onMounted, Ref, reactive } from 'vue';
  import { PageWrapper } from '/@/components/Page';
  import { Card } from 'ant-design-vue';
  import { userInfoItem, userCardDataParams, userTableItem, userCardDataListItem } from './data';
  import userCard from './components/userCard.vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  import { dateUtil } from '/@/utils/dateUtil';
  import { getAppListApi, GetAppSumListApi } from '/@/api/home/model/backAnalysis';
  let infoLoading = ref(true);
  let cardLoading = ref(true);
  let userInfoList = ref<userInfoItem[] | null>(null);
  const msg = ref('核心数据');
  const analysisTime = ref(dateUtil().format('YYYY-MM-DD'));
  const chartRef = ref<HTMLDivElement | null>(null);
  const dateFormat = ref('YYYY-MM-DD');
  let userTableData: userTableItem = reactive({
    xData: [],
    sumUser: [],
    succUser: [],
  });
  let userCardData = ref<userCardDataListItem[] | null>(null);
  const getUserData = async (
    num: Number,
    unit: String,
    indexItem: String,
    subNum: any,
    flag: any,
  ) => {
    const params: userCardDataParams = {
      apiName: sessionStorage.getItem('apiName'),
      appName: sessionStorage.getItem('appName'),
      duration: {
        beginDate: dateUtil(analysisTime.value)
          .subtract(subNum, flag)
          .isBefore(dateUtil(analysisTime.value))
          ? dateUtil(analysisTime.value).subtract(subNum, flag).format('YYYY-MM-DD')
          : dateUtil(analysisTime.value).format('YYYY-MM-DD'),
        endDate: dateUtil(analysisTime.value)
          .subtract(subNum, flag)
          .isBefore(dateUtil(analysisTime.value))
          ? dateUtil(analysisTime.value).format('YYYY-MM-DD')
          : dateUtil(analysisTime.value).subtract(subNum, flag).format('YYYY-MM-DD'),
        num: num,
        unit: unit,
      },
      indexItem: indexItem,
    };
    let res = await getAppListApi(params);
    return res;
  };
  const getTableData = async (num: Number, unit: String, indexItem: String) => {
    let endTime = dateUtil(analysisTime.value).add(15, 'days').isBefore(dateUtil())
      ? dateUtil(analysisTime.value).add(15, 'days').format('YYYY-MM-DD')
      : dateUtil().format('YYYY-MM-DD');
    let beginTime = dateUtil(endTime).subtract(30, 'days').format('YYYY-MM-DD');
    const params: userCardDataParams = {
      apiName: sessionStorage.getItem('apiName'),
      appName: sessionStorage.getItem('appName'),
      duration: {
        beginDate: beginTime,
        endDate: endTime,
        num: num,
        unit: unit,
      },
      indexItem: indexItem,
    };
    let res = await getAppListApi(params);
    return res;
  };
  const getUserInfoList = async () => {
    infoLoading.value = true;
    let params = {
      apiName: sessionStorage.getItem('apiName'),
      appName: sessionStorage.getItem('appName'),
      date: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
    };
    let res = await GetAppSumListApi(params);
    userInfoList.value = [
      {
        title: '总请求量',
        total: res.req_count ? `${Math.floor(res.req_count)}` : '0',
      },
      {
        title: '成功请求',
        total: res.succ_count ? `${Math.floor(res.succ_count)}` : '0',
      },
      {
        title: '异常请求',
        total: res.fail_count ? `${Math.floor(res.fail_count)}` : '0',
      },
      {
        title: '平均耗时',
        total: res.elptime_mean ? `${res.elptime_mean}` : '0',
      },
      {
        title: '告警次数',
        total: res.alt_count ? `${Math.floor(res.alt_count)}` : '0',
      },
    ];
    infoLoading.value = false;
  };
  const dataPricess = (keyArr, originObj, targetObj) => {
    // 处理如果key值缺失的情况
    if (JSON.stringify(originObj) !== '{}') {
      for (let key in originObj) {
        if (keyArr.indexOf(key) != -1) {
          targetObj[keyArr.indexOf(key)] = originObj[key];
        } else {
          targetObj[keyArr.indexOf(key)] = undefined;
        }
      }
      for (let i = 0; i < targetObj.length; i++) {
        if (targetObj[i] == undefined) {
          targetObj.splice(i, 0, '0.0');
        }
      }
    } else {
      for (let i = 0; i < keyArr.length; i++) {
        targetObj.splice(i, 0, '0.0');
      }
    }
  };
  const getUserTableData = async () => {
    let keyArr: string[] = [];
    userTableData.xData = [];
    let endTime = dateUtil(analysisTime.value).add(15, 'days').isBefore(dateUtil())
      ? dateUtil(analysisTime.value).add(15, 'days').format('YYYY-MM-DD')
      : dateUtil().format('YYYY-MM-DD');
    for (let i = 1; i <= 30; i++) {
      userTableData.xData.push(dateUtil(endTime).subtract(i, 'days').format('MM-DD'));
      keyArr.push(`${dateUtil(endTime).subtract(i, 'days').format('YYYY-MM-DD')} 00:00:00`);
    }

    let [reqCount, succCount] = await Promise.all([
      getTableData(1, 'DAY', 'REQ_COUNT'),
      getTableData(1, 'DAY', 'SUCC_COUNT'),
    ]);
    dataPricess(keyArr, reqCount, userTableData.sumUser);
    dataPricess(keyArr, succCount, userTableData.succUser);
    setOptions(
      {
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow',
          },
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          top: '3%',
          containLabel: true,
        },
        xAxis: [
          {
            type: 'category',
            data: userTableData.xData,
            axisLabel: {
              interval: 1,
            },
            axisTick: {
              show: false,
            },
            axisLine: {
              lineStyle: { color: 'rgb(179, 179, 179)' },
            },
          },
        ],
        yAxis: [
          {
            type: 'value',
            axisLine: {
              lineStyle: { color: 'rgb(179, 179, 179)' },
            },
          },
        ],
        series: [
          {
            name: '总请求',
            type: 'bar',
            itemStyle: {
              color: 'rgb(255, 221, 199)',
            },
            data: userTableData.sumUser,
          },
          {
            name: '成功请求',
            type: 'bar',
            itemStyle: {
              color: 'rgb(255, 134, 57)',
            },
            data: userTableData.succUser,
            barGap: '-100%',
          },
        ],
      },
      true,
    );
  };
  const getCardData = async () => {
    // let nowReqTrend = await getUserData(1, 'HOUR', 'REQ_COUNT', -1, 'days'); // 请求趋势(今日)
    // let reqTrend = await getUserData(1, 'HOUR', 'REQ_COUNT', 1, 'days'); // 请求趋势(昨日)
    // let berforeReqTrend = await getUserData(1, 'HOUR', 'REQ_COUNT', 7, 'days'); // 请求趋势(一周前)
    // let berforeMonReqTrend = await getUserData(1, 'HOUR', 'REQ_COUNT', 1, 'months'); // 请求趋势(一月前)
    // let nowSuccTrend = await getUserData(1, 'HOUR', 'SUCC_RATE', -1, 'days'); // 成功趋势(今日)
    // let succTrend = await getUserData(1, 'HOUR', 'SUCC_RATE', 1, 'days'); // 成功趋势(昨日)
    // let berforeSuccTrend = await getUserData(1, 'HOUR', 'SUCC_RATE', 7, 'days'); // 成功趋势(一周前)
    // let berforeMonSuccTrend = await getUserData(1, 'HOUR', 'SUCC_RATE', 1, 'months'); // 成功趋势(一月前)
    // let nowMeanTrend = await getUserData(1, 'HOUR', 'ELPTIME_MEAN', -1, 'days'); // 接口耗时趋势(当日)
    // let meanTrend = await getUserData(1, 'HOUR', 'ELPTIME_MEAN', 1, 'days'); // 接口耗时趋势(昨日)
    // let berforeMeanTrend = await getUserData(1, 'HOUR', 'ELPTIME_MEAN', 7, 'days'); // 接口耗时趋势(一周前)
    // let berforeMonMeanTrend = await getUserData(1, 'HOUR', 'ELPTIME_MEAN', 1, 'months'); // 接口耗时趋势(一月前)
    let [
      nowReqTrend,
      reqTrend,
      berforeReqTrend,
      berforeMonReqTrend,
      nowSuccTrend,
      succTrend,
      berforeSuccTrend,
      berforeMonSuccTrend,
      nowMeanTrend,
      meanTrend,
      berforeMeanTrend,
      berforeMonMeanTrend,
    ] = await Promise.all([
      getUserData(1, 'HOUR', 'REQ_COUNT', -1, 'days'), // 请求趋势(今日)
      getUserData(1, 'HOUR', 'REQ_COUNT', 1, 'days'), // 请求趋势(昨日)
      getUserData(1, 'HOUR', 'REQ_COUNT', 7, 'days'), // 请求趋势(一周前)
      getUserData(1, 'HOUR', 'REQ_COUNT', 1, 'months'), // 请求趋势(一月前)
      getUserData(1, 'HOUR', 'SUCC_RATE', -1, 'days'), // 成功趋势(今日)
      getUserData(1, 'HOUR', 'SUCC_RATE', 1, 'days'), // 成功趋势(昨日)
      getUserData(1, 'HOUR', 'SUCC_RATE', 7, 'days'), // 成功趋势(一周前)
      getUserData(1, 'HOUR', 'SUCC_RATE', 1, 'months'), // 成功趋势(一月前)
      getUserData(1, 'HOUR', 'ELPTIME_MEAN', -1, 'days'), // 接口耗时趋势(当日)
      getUserData(1, 'HOUR', 'ELPTIME_MEAN', 1, 'days'), // 接口耗时趋势(昨日)
      getUserData(1, 'HOUR', 'ELPTIME_MEAN', 7, 'days'), // 接口耗时趋势(一周前)
      getUserData(1, 'HOUR', 'ELPTIME_MEAN', 1, 'months'), // 接口耗时趋势(一月前)
    ]);
    let nowKey: string[] = [];
    let keyArr: string[] = [];
    let berforeKeyArr: string[] = [];
    let berforeMonKeyArr: string[] = [];
    let xDataArr: string[] = [];
    for (let i = 0; i < 24; i++) {
      nowKey.push(
        `${dateUtil(analysisTime.value).subtract(0, 'days').format('YYYY-MM-DD')} ${
          i < 10 ? `0${i}` : i
        }:00:00`,
      );
      keyArr.push(
        `${dateUtil(analysisTime.value).subtract(1, 'days').format('YYYY-MM-DD')} ${
          i < 10 ? `0${i}` : i
        }:00:00`,
      );
      berforeKeyArr.push(
        `${dateUtil(analysisTime.value).subtract(7, 'days').format('YYYY-MM-DD')} ${
          i < 10 ? `0${i}` : i
        }:00:00`,
      );
      berforeMonKeyArr.push(
        `${dateUtil(analysisTime.value).subtract(1, 'month').format('YYYY-MM-DD')} ${
          i < 10 ? `0${i}` : i
        }:00:00`,
      );
      xDataArr.push(`${i < 10 ? `0${i}` : i}:00`);
    }
    let userCardDataList: userCardDataListItem[] = [
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '请求量趋势',
        appTitleTooltip: '接口处理的请求总量',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        time: 'day',
        type: 'line',
      },
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '成功率趋势',
        appTitleTooltip: '成功请求数占总请求数的比例',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        tooltipFormatter: '%',
        time: 'day',
        type: 'line',
      },
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '接口耗时趋势',
        appTitleTooltip: '接口处理完成的用时',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        tooltipFormatter: 'ms',
        time: 'day',
        type: 'line',
      },
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '请求量趋势',
        appTitleTooltip: '接口处理的请求总量',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        time: 'week',
        type: 'line',
      },
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '成功率趋势',
        appTitleTooltip: '成功请求数占总请求数的比例',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        tooltipFormatter: '%',
        time: 'week',
        type: 'line',
      },
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '接口耗时趋势',
        appTitleTooltip: '接口处理完成的用时',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        tooltipFormatter: 'ms',
        time: 'week',
        type: 'line',
      },
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '请求量趋势',
        appTitleTooltip: '接口处理的请求总量',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        time: 'month',
        type: 'line',
      },
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '成功率趋势',
        appTitleTooltip: '成功请求数占总请求数的比例',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        tooltipFormatter: '%',
        time: 'month',
        type: 'line',
      },
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '接口耗时趋势',
        appTitleTooltip: '接口处理完成的用时',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        tooltipFormatter: 'ms',
        time: 'month',
        type: 'line',
      },
    ];
    // 当天的数据
    dataPricess(nowKey, nowReqTrend, userCardDataList[0].nowData); // 请求趋势(今日)
    dataPricess(keyArr, reqTrend, userCardDataList[0].beforeData); // 请求趋势（昨天）
    dataPricess(nowKey, nowSuccTrend, userCardDataList[1].nowData); // 成功趋势(今日)
    dataPricess(keyArr, succTrend, userCardDataList[1].beforeData); // 成功趋势(昨天)
    dataPricess(nowKey, nowMeanTrend, userCardDataList[2].nowData); // 接口耗时趋势(当日)
    dataPricess(keyArr, meanTrend, userCardDataList[2].beforeData); // 接口耗时趋势(昨日)
    dataPricess(nowKey, nowReqTrend, userCardDataList[3].nowData); // 请求趋势(今日)
    dataPricess(berforeKeyArr, berforeReqTrend, userCardDataList[3].beforeData); // 请求趋势（一周前）
    dataPricess(nowKey, nowSuccTrend, userCardDataList[4].nowData); // 成功趋势(今日)
    dataPricess(berforeKeyArr, berforeSuccTrend, userCardDataList[4].beforeData); // 成功趋势(一周前)
    dataPricess(nowKey, nowMeanTrend, userCardDataList[5].nowData); // 接口耗时趋势(当日)
    dataPricess(berforeKeyArr, berforeMeanTrend, userCardDataList[5].beforeData); // 接口耗时趋势(一周前)
    dataPricess(nowKey, nowReqTrend, userCardDataList[6].nowData); // 请求趋势(今日)
    dataPricess(berforeMonKeyArr, berforeMonReqTrend, userCardDataList[6].beforeData); // 请求趋势（一月前）
    dataPricess(nowKey, nowSuccTrend, userCardDataList[7].nowData); // 成功趋势(今日)
    dataPricess(berforeMonKeyArr, berforeMonSuccTrend, userCardDataList[7].beforeData); // 成功趋势(一月前)
    dataPricess(nowKey, nowMeanTrend, userCardDataList[8].nowData); // 接口耗时趋势(当日)
    dataPricess(berforeMonKeyArr, berforeMonMeanTrend, userCardDataList[8].beforeData); // 接口耗时趋势(一月前)
    userCardData.value = userCardDataList;
    console.log(cardLoading);
  };
  const onTimeChange = () => {
    getUserTableData();
    getUserInfoList();
    getCardData();
  };
  const { setOptions } = useECharts(chartRef as Ref<HTMLDivElement>);
  onMounted(async () => {
    cardLoading.value = true;
    await Promise.all([getUserTableData(), getUserInfoList(), getCardData()]);
    cardLoading.value = false;
  });
</script>
<style scoped lang="less">
  .top {
    display: flex;
    justify-content: space-between;
    align-items: center;
    height: 66px;
    .title {
      font-size: 18px;
      display: inline-block;
      font-weight: 600;
    }
  }
  .user-info-list {
    list-style: none;
    color: #666;
    font-size: 12px;
    max-height: 240px;
    padding-left: 0;
    overflow-y: auto;
    margin-bottom: 0;
    li {
      width: 100%;
      padding: 3px 0;
      display: flex;
      justify-content: space-around;
    }
    .first-title {
      div {
        width: 20%;
        text-align: center;
        font-size: 13px;
      }
    }
    .list-today {
      font-size: 32px;
      font-weight: 700;
      color: #363b52;
      div {
        width: 20%;
        text-align: center;
      }
    }
    .user-date {
      font-size: 12px;
      color: #999999;
    }
    .arrow-style {
      font-size: 12px;
    }
  }
  .middle-table {
    height: 220px;
    margin-top: 20px;
    .middle-table-title {
      display: flex;
      align-items: center;
      padding-top: 16px;
      padding-bottom: 0px;
      font-size: 16px;
    }
    .user-pic {
      height: 150px;
    }
    /deep/.ant-card-head-title {
      padding-top: 16px;
      padding-bottom: 0px;
    }
    /deep/.ant-card-head {
      border-bottom: none;
    }
    /deep/.ant-card-body {
      padding: 0px;
    }
  }
  .left-title {
    line-height: 25px;
    margin-top: 20px;
    float: left;
    height: 28px;
    width: 100%;
    display: flex;
    align-items: center;
    .left-title-text {
      font-size: 18px;
      font-weight: 600;
      color: #434343;
      margin-right: 15px;
      margin-bottom: 0px;
    }
  }
</style>
