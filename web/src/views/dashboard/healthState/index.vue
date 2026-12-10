<template>
  <PageWrapper>
    <div class="top">
      <div class="title">{{ msg }}</div>
      <div class="time-select"
        ><a-date-picker
          placeholder="今日"
          :disabled-date="disabledDate"
          v-model:value="analysisTime"
          :format="dateFormat"
          @change="onTimeChange"
          :allowClear="false"
      /></div>
    </div>
    <Card>
      <div class="score-box">
        <div class="first-circle">
          <div ref="chartFirstRef" class="chart-style"></div>
          <div
            class="chart-tooltip"
            :class="
              data.healthScore < 50
                ? 'danger'
                : data.healthScore >= 50 && data.healthScore < 80
                ? 'warn'
                : 'green'
            "
            >{{
              data.healthScore < 50
                ? '不佳'
                : data.healthScore >= 50 && data.healthScore < 80
                ? '一般'
                : '良好'
            }}</div
          >
        </div>
        <div class="error-circle">
          <div class="circle-progress">
            <div ref="chartJsRef" class="circle-progress-pic"></div>
            <div class="error-title">代码执行异常</div>
          </div>
          <div class="circle-progress">
            <div ref="chartInterfaceRef" class="circle-progress-pic"></div>
            <div class="error-title">接口异常</div>
          </div>
          <div class="circle-progress" v-if="curAppStore.getTags === 'H5'">
            <div ref="chartStaticRef" class="circle-progress-pic"></div>
            <div class="error-title">静态资源异常</div>
          </div>
        </div>
      </div>
    </Card>
    <healthCard
      v-for="(item, index) in healthCardData"
      :key="index"
      :appIndex="index"
      :loading="loading"
      :healthData="item"
      :len="healthCardData.length"
    />
  </PageWrapper>
</template>
<script lang="ts" setup>
  import { ref, Ref, onMounted, watch, reactive } from 'vue';
  import { PageWrapper } from '/@/components/Page';
  import { useECharts } from '/@/hooks/web/useECharts';
  import { Card } from 'ant-design-vue';
  import { userCardDataListItem, userCardDataParams } from './data';
  import { getAppListApi, getHealth } from '/@/api/dashboard/analysis';
  import healthCard from './components/healthCard.vue';
  import { dateUtil } from '/@/utils/dateUtil';
  import moment, { Moment } from 'moment';
  import { useCurAppStore } from '/@/store/modules/curApp';
  // import { watch } from 'fs';
  const disabledDate = (current: Moment) => {
    return current && current > moment().endOf('day');
  };
  let data = reactive({
    apiErrorRate: 0,
    healthScore: 0,
    jsErrorRate: 0,
    rsErrorRate: 0,
  });
  const loading = ref(true);
  const msg = ref('健康监测');
  setTimeout(() => {
    loading.value = false;
  }, 1500);
  const dateFormat = ref('YYYY-MM-DD');
  const analysisTime = ref(dateUtil().format('YYYY-MM-DD'));
  const chartFirstRef = ref<HTMLDivElement | null>(null);
  const chartJsRef = ref<HTMLDivElement | null>(null);
  const chartStaticRef = ref<HTMLDivElement | null>(null);
  const chartInterfaceRef = ref<HTMLDivElement | null>(null);
  const chartFirstRefPic = useECharts(chartFirstRef as Ref<HTMLDivElement>);
  const chartJsRefPic = useECharts(chartJsRef as Ref<HTMLDivElement>);
  const chartStaticRefPic = useECharts(chartStaticRef as Ref<HTMLDivElement>);
  const chartInterfaceRefPic = useECharts(chartInterfaceRef as Ref<HTMLDivElement>);
  let healthCardData = ref<userCardDataListItem[] | null>(null);
  const curAppStore = useCurAppStore();

  const getCardData = async () => {
    let [
      nowJsErrorCount,
      berforeJsErrorCount,
      nowRsErrorCount,
      berforeRsErrorCount,
      nowApiInvokeFail,
      berforeApiInvokeFail,
    ] = await Promise.all([
      getUserData(1, 'HOUR', 'JS_ERROR_COUNT', -1, 'days'), // 代码执行异常趋势(今日)
      getUserData(1, 'HOUR', 'JS_ERROR_COUNT', 7, 'days'), // 代码执行异常趋势(一周前)
      getUserData(1, 'HOUR', 'RS_ERROR_COUNT', -1, 'days'), // 静态资源加载报错(今日)
      getUserData(1, 'HOUR', 'RS_ERROR_COUNT', 7, 'days'), // 静态资源加载报错(一周前)
      getUserData(1, 'HOUR', 'API_INVOKE_FAIL', -1, 'days'), // 接口请求报错(今日)
      getUserData(1, 'HOUR', 'API_INVOKE_FAIL', 7, 'days'), // 接口请求报错(一周前)
    ]);
    let nowKey: string[] = [];
    let berforeKeyArr: string[] = [];
    let xDataArr: string[] = [];
    for (let i = 0; i < 24; i++) {
      nowKey.push(
        `${dateUtil(analysisTime.value).subtract(0, 'days').format('YYYY-MM-DD')} ${
          i < 10 ? `0${i}` : i
        }:00:00`,
      );
      berforeKeyArr.push(
        `${dateUtil(analysisTime.value).subtract(7, 'days').format('YYYY-MM-DD')} ${
          i < 10 ? `0${i}` : i
        }:00:00`,
      );
      xDataArr.push(`${i < 10 ? `0${i}` : i}:00`);
    }
    let healthCardDataList: userCardDataListItem[] = [
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '代码执行异常趋势',
        path: '/errors/errorStatistics',
        appTitleTooltip: '程序运行时出错，使用window.onerror进行异常捕获并上报',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        type: 'line',
      },
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '接口请求报错',
        path: '/errors/httpError',
        appTitleTooltip: '接口请求发生400，500等状态的报错数量',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        type: 'line',
      },
    ];

    // 如果是 H5 才有静态资源报错
    if (curAppStore.getTags === 'H5') {
      const item = {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '静态资源加载报错',
        path: '/errors/resourceError',
        appTitleTooltip: '静态资源加载失败的数量统计',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        type: 'line',
      };

      healthCardDataList.push(item);
    }
    // 当天的数据
    dataPricess(nowKey, nowJsErrorCount, healthCardDataList[0].nowData); // 页面访问量趋势(今日)
    dataPricess(berforeKeyArr, berforeJsErrorCount, healthCardDataList[0].beforeData); // 页面访问量趋势(一周前)
    dataPricess(nowKey, nowApiInvokeFail, healthCardDataList[1].nowData); // 页面访问量趋势(今日)
    dataPricess(berforeKeyArr, berforeApiInvokeFail, healthCardDataList[1].beforeData); // 页面访问量趋势(一周前)
    if (curAppStore.getTags === 'H5') {
      dataPricess(nowKey, nowRsErrorCount, healthCardDataList[2].nowData); // 页面访问量趋势(今日)
      dataPricess(berforeKeyArr, berforeRsErrorCount, healthCardDataList[2].beforeData); // 页面访问量趋势(一周前)
    }
    healthCardData.value = healthCardDataList;
    console.log(curAppStore.getTags, 'curAppStore.getTags');
  };
  const onTimeChange = () => {
    getHealthData();
    getCardData();
  };
  const getUserData = async (
    num: Number,
    unit: String,
    indexItem: String,
    subNum: any,
    flag: any,
  ) => {
    const params: userCardDataParams = {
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
  const countColor = function (num, type) {
    let color = '';
    if (num < 50) {
      if (type == 'positive') {
        color = '#ed6f6f';
      } else {
        color = '#55d187';
      }
    } else if (num >= 50 && num < 80) {
      color = '#efbd47';
    } else {
      if (type == 'positive') {
        color = '#55d187';
      } else {
        color = '#ed6f6f';
      }
    }
    return color;
  };
  const getHealthData = async () => {
    const searchData = {
      appName: sessionStorage.getItem('appName'),
      date: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
    };
    await getHealth(searchData).then((res) => {
      console.log(res, '环形图');
      data.healthScore = res.healthScore; // 健康分
      data.jsErrorRate = res.jsErrorRate; // 代码执行异常
      data.rsErrorRate = res.rsErrorRate; // 静态资源
      data.apiErrorRate = res.apiErrorRate; //接口异常
    });
  };
  const dataPricess = (keyArr, originObj, targetObj) => {
    // 处理如果key值缺失的情况
    if (JSON.stringify(originObj) !== '{}') {
      for (let key in originObj) {
        if (keyArr.indexOf(key) != -1) {
          targetObj.splice(keyArr.indexOf(key), 1, originObj[key]);
        }
      }
      for (let i = 0; i < targetObj.length; i++) {
        if (targetObj[i] == undefined) {
          targetObj.splice(i, 1, '0.0');
        }
      }
    } else {
      for (let i = 0; i < keyArr.length; i++) {
        targetObj.splice(i, 1, '0.0');
      }
    }
  };
  watch(
    [
      () => data.healthScore,
      () => data.jsErrorRate,
      () => data.rsErrorRate,
      () => data.apiErrorRate,
    ],
    () => {
      // 健康分
      chartFirstRefPic.setOptions({
        series: [
          {
            type: 'gauge',
            startAngle: 90,
            endAngle: -270,
            radius: '100%',
            pointer: {
              show: false,
            },
            progress: {
              show: true,
              overlap: false,
              roundCap: true,
              clip: false,
            },
            axisLine: {
              lineStyle: {
                width: 10,
                // color: [[0.1, 'rgb(252, 52, 74)']],
              },
            },
            splitLine: {
              show: false,
              distance: 0,
              length: 10,
            },
            axisTick: {
              show: false,
            },
            axisLabel: {
              show: false,
              distance: 50,
            },
            data: [
              {
                value: data.healthScore,
                name: '健康监测',
                detail: {
                  valueAnimation: true,
                  offsetCenter: ['0%', '0%'],
                },
                itemStyle: {
                  color: countColor(data.healthScore, 'positive'),
                },
              },
            ],
            title: {
              show: true,
              offsetCenter: ['0%', '50%'],
              fontSize: 12,
            },
            detail: {
              width: 50,
              height: 20,
              fontSize: 36,
              color: 'auto',
              formatter: '{value}',
            },
          },
        ],
      });
      // JS错误率
      chartJsRefPic.setOptions({
        color: 'rgb(252, 52, 74)',
        series: [
          {
            type: 'gauge',
            startAngle: 90,
            endAngle: -270,
            radius: '100%',
            pointer: {
              show: false,
            },
            progress: {
              show: true,
              overlap: false,
              roundCap: true,
              clip: false,
            },
            axisLine: {
              lineStyle: {
                width: 5,
              },
            },
            splitLine: {
              show: false,
              distance: 0,
              length: 10,
            },
            axisTick: {
              show: false,
            },
            axisLabel: {
              show: false,
              distance: 50,
            },
            data: [
              {
                value: data.jsErrorRate,
                name: '',
                detail: {
                  valueAnimation: true,
                  offsetCenter: ['0%', '0%'],
                },
                itemStyle: {
                  color: countColor(data.jsErrorRate, 'reserve'),
                },
              },
            ],
            title: {
              show: true,
            },
            detail: {
              width: 50,
              height: 20,
              fontSize: 25,
              color: 'rgba(23, 21, 21, 1)',
              formatter: '{value}%',
            },
          },
        ],
      });
      // 静态资源
      chartStaticRefPic.setOptions({
        color: 'rgb(44, 126, 254)',
        series: [
          {
            type: 'gauge',
            startAngle: 90,
            endAngle: -270,
            radius: '100%',
            pointer: {
              show: false,
            },
            progress: {
              show: true,
              overlap: false,
              roundCap: true,
              clip: false,
            },
            axisLine: {
              lineStyle: {
                width: 5,
              },
            },
            splitLine: {
              show: false,
              distance: 0,
              length: 10,
            },
            axisTick: {
              show: false,
            },
            axisLabel: {
              show: false,
              distance: 50,
            },
            data: [
              {
                value: data.rsErrorRate,
                name: '',
                detail: {
                  valueAnimation: true,
                  offsetCenter: ['0%', '0%'],
                },
                itemStyle: {
                  color: countColor(data.rsErrorRate, 'reserve'),
                },
              },
            ],
            title: {
              show: true,
            },
            detail: {
              width: 50,
              height: 20,
              fontSize: 25,
              color: 'rgba(23, 21, 21, 1)',
              formatter: '{value}%',
            },
          },
        ],
      });
      // 接口异常
      chartInterfaceRefPic.setOptions({
        color: 'rgb(253, 132, 29)',
        series: [
          {
            type: 'gauge',
            startAngle: 90,
            endAngle: -270,
            radius: '100%',
            pointer: {
              show: false,
            },
            progress: {
              show: true,
              overlap: false,
              roundCap: true,
              clip: false,
            },
            axisLine: {
              lineStyle: {
                width: 5,
              },
            },
            splitLine: {
              show: false,
              distance: 0,
              length: 10,
            },
            axisTick: {
              show: false,
            },
            axisLabel: {
              show: false,
              distance: 50,
            },
            data: [
              {
                value: data.apiErrorRate,
                name: '',
                detail: {
                  valueAnimation: true,
                  offsetCenter: ['0%', '0%'],
                },
                itemStyle: {
                  color: countColor(data.apiErrorRate, 'reserve'),
                },
              },
            ],
            title: {
              show: true,
            },
            detail: {
              width: 50,
              height: 20,
              fontSize: 25,
              color: 'rgba(23, 21, 21, 1)',
              formatter: '{value}%',
            },
          },
        ],
      });
    },
  );
  onMounted(() => {
    getHealthData();
    getCardData();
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
  .score-box {
    display: flex;
    // position: absolute;
    height: 156px;
    .first-circle {
      width: 400px;
      border-right: 1px solid #ebebeb;
      display: inline-block;
      position: relative;
      vertical-align: top;
      margin-top: 5px;
      height: 151px;
      .chart-style {
        width: 160px;
        height: 148px;
        margin-left: auto;
        margin-right: auto;
      }
      .chart-tooltip {
        width: 64px;
        height: 32px;
        border-radius: 19px 19px 19px 0;
        position: absolute;
        right: 60px;
        top: 0;
        color: #fff;
        text-align: center;
        line-height: 32px;
        // background-color: rgb(255, 156, 26);
      }
      .danger {
        background-color: #ed6f6f;
      }
      .warn {
        background-color: #efbd47;
      }
      .green {
        background-color: #55d187;
      }
    }
    .error-circle {
      display: flex;
      width: calc(100% - 400px);
      margin-top: 10px;
      height: 151px;
      padding: 0 80px;
      justify-content: space-around;
      .circle-progress {
        width: 33%;
        display: flex;
        flex-direction: column;
        .circle-progress-pic {
          height: 80px;
          width: 80px;
          margin-top: 23px;
          margin-left: auto;
          margin-right: auto;
        }
        .error-title {
          font-size: 14px;
          line-height: 20px;
          color: #363b52;
          margin-top: 23px;
          text-align: center;
        }
      }
    }
  }
</style>
