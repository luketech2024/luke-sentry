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
    <Card title="流量数据" :loading="loading">
      <ul class="user-info-list">
        <li class="first-title">
          <div v-for="(item, index) in userInfoList" :key="index">{{ item.title }}</div>
        </li>
      </ul>
      <ul class="user-info-list">
        <li class="list-today">
          <div v-for="(item, index) in userInfoList" :key="index">{{ company(item.numVal) }}</div>
        </li>
        <li class="first-title">
          <div v-for="(item, index) in userInfoList" :key="index">
            <p class="before-title"
              ><span class="user-date">较昨日</span
              ><span :class="item.symbol == 'UP' ? 'user-up-value' : 'user-dowm-value'"
                >{{ item.compYesterdayTrend
                }}<Icon
                  class="arrow-style"
                  :icon="
                    item.symbol == 'UP' ? 'eva:arrow-upward-fill' : 'eva:arrow-downward-outline'
                  " /></span
            ></p>
          </div>
        </li>
      </ul>
    </Card>
    <Card class="middle-table" title="用户量统计">
      <div ref="chartRef" class="user-pic"></div>
    </Card>
    <div>
      <userCard
        v-for="(item, index) in userCardData"
        :key="index"
        :appIndex="index"
        :loading="loading"
        :userData="item"
      />
    </div>

    <div class="left-title">
      <p class="left-title-text">综合数据</p>
      <a-radio-group v-model:value="number" button-style="solid" @change="radioChange">
        <a-radio-button :value="10">10</a-radio-button>
        <a-radio-button :value="20">20</a-radio-button>
        <a-radio-button :value="30">30</a-radio-button>
      </a-radio-group>
    </div>
    <userCard
      v-for="(item, index) in userBarCardData"
      :key="index"
      :appIndex="index"
      :loading="loading"
      :userData="item"
    />
  </PageWrapper>
</template>
<script lang="ts" setup>
  import { ref, onMounted, Ref, reactive } from 'vue';
  import { PageWrapper } from '/@/components/Page';
  import { Icon } from '/@/components/Icon';
  import { Card } from 'ant-design-vue';
  import { company } from '/@/utils';
  import {
    userTableItem,
    userInfoItem,
    userCardDataParams,
    userCardDataListItem,
    userTopDataParams,
    userBarItem,
  } from './data';
  import userCard from './components/userCard.vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  import { dateUtil } from '/@/utils/dateUtil';
  import { getAppListApi, GetAppSumListApi, GetTopList } from '/@/api/dashboard/analysis';
  import { useCurAppStore } from '/@/store/modules/curApp';

  const loading = ref(true);
  const number = ref(10);
  const msg = ref('核心数据');
  let userTableData: userTableItem = reactive({
    xData: [],
    newUser: [],
    oldUser: [],
  });
  const chartRef = ref<HTMLDivElement | null>(null);
  let userInfoList = ref<userInfoItem[] | null>(null);
  let userCardData = ref<userCardDataListItem[] | null>(null);
  const dateFormat = ref('YYYY-MM-DD');
  let userBarCardData = ref<userBarItem[] | null>(null);
  const analysisTime = ref(dateUtil().format('YYYY-MM-DD'));
  const curAppStore = useCurAppStore();

  const getCardData = async () => {
    let [nowReqTrend, berforeReqTrend] = await Promise.all([
      getUserData(1, 'HOUR', 'PV_COUNT', -1, 'days'),
      getUserData(1, 'HOUR', 'PV_COUNT', 7, 'days'),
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
    let userCardDataList: userCardDataListItem[] = [
      {
        nowData: [],
        beforeData: [],
        xData: xDataArr,
        appTitle: '页面访问量趋势',
        appTitleTooltip:
          '1. 用户访问一次页面，增加一个PV数据。 2. 数量代表展示时段的总和，仅供参考，实际数据请看「今日流量」',
        appTime: `${dateUtil(analysisTime.value).format('YYYY-MM-DD')}`,
        percentage: 75,
        time: 'day',
        type: 'line',
      },
    ];
    // 当天的数据
    dataPricess(nowKey, nowReqTrend, userCardDataList[0].nowData); // 页面访问量趋势(今日)
    dataPricess(berforeKeyArr, berforeReqTrend, userCardDataList[0].beforeData); // 页面访问量趋势(一周前)
    userCardData.value = userCardDataList;
  };
  const getTopData = async (itemName: String, num: number) => {
    const params: userTopDataParams = {
      appName: sessionStorage.getItem('appName'),
      item: itemName,
      date: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
      topNum: num,
    };
    let res = await GetTopList(params);
    return res;
  };
  const getUserInfoList = async () => {
    let params = {
      appName: sessionStorage.getItem('appName'),
      date: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
    };
    let res = await GetAppSumListApi(params);
    userInfoList.value = res;
    userInfoList.value?.forEach((item) => {
      if (item.indexItem == 'PV_COUNT') {
        item.title = '浏览量(PV)';
        item.numVal = Math.floor(item.numVal);
      } else if (item.indexItem == 'UV_COUNT') {
        item.title = '访客数(UV)';
        item.numVal = Math.floor(item.numVal);
      } else if (item.indexItem == 'NUV_COUNT') {
        item.title = '新访客';
        item.numVal = Math.floor(item.numVal);
      } else if (item.indexItem == 'IP_COUNT') {
        item.title = 'IP数';
        item.numVal = Math.floor(item.numVal);
      } else if (item.indexItem == 'FREQUENCY_COUNT') {
        item.title = '频次(人均)';
      }
    });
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
  const barDataDeal = (originArr, xTargetArr, yTargetArr) => {
    if (originArr.length > 0) {
      originArr.forEach((item) => {
        xTargetArr.push(item.val);
        yTargetArr.push(item.name);
      });
    }
  };
  const getUserTableData = async () => {
    let keyArr: string[] = [];
    userTableData.xData = [];
    for (let i = 1; i <= 30; i++) {
      userTableData.xData.push(dateUtil(analysisTime.value).subtract(i, 'days').format('MM-DD'));
      keyArr.push(
        `${dateUtil(analysisTime.value).subtract(i, 'days').format('YYYY-MM-DD')} 00:00:00`,
      );
    }

    let [nuvCount, ouvCount] = await Promise.all([
      getUserData(1, 'DAY', 'NUV_COUNT', 30, 'days'),
      getUserData(1, 'DAY', 'OUV_COUNT', 30, 'days'),
    ]);
    dataPricess(keyArr, nuvCount, userTableData.newUser);
    dataPricess(keyArr, ouvCount, userTableData.oldUser);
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
            name: '新用户',
            type: 'bar',
            stack: 'Ad',
            itemStyle: {
              color: 'rgb(255, 134, 57)',
            },
            data: userTableData.newUser,
          },
          {
            name: '老用户',
            type: 'bar',
            stack: 'Ad',
            itemStyle: {
              color: 'rgb(255, 221, 199)',
            },
            data: userTableData.oldUser,
          },
        ],
      },
      true,
    );
  };
  const getUserBarData = async () => {
    // osTop,browserNameTop, deviceSizeTop, deviceNameTop
    let [urlTop, ipProvinceTop, projectVersion] = await Promise.all([
      getTopData('URL_TOP', number.value), // 页面访问量
      getTopData('IP_PROVINCE_TOP', number.value), //城市名称访问用户量
      // getTopData('DEVICE_NAME_TOP', number.value), // 设备型号用户量
      getTopData('PROJECT_VERSION_TOP', number.value), // 应用版本
    ]);
    // getTopData('OS_TOP', number.value), // 系统版本用户量
    // getTopData('BROWSER_NAME_TOP', number.value), // 浏览器使用量
    // getTopData('DEVICE_SIZE_TOP', number.value), // 设备分辨率
    let userBarCardDataList: userBarItem[] = [
      {
        yData: [],
        appTitle: `页面访问量Top${number.value}`,
        appTitleTooltip: '统计网站的访问数量',
        appTime: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
        type: 'bar',
        barData: [],
      },
      {
        yData: [],
        appTitle: `城市名称访问用户量Top${number.value}`,
        appTitleTooltip:
          '在不同城市使用App的用户量分布情况。ps: 城市是根据ip地址查询出来的，并不是每个ip都能查询出来，查询出来的结果也未必准确，只作为趋势参考。',
        appTime: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
        type: 'bar',
        barData: [],
      },
      // {
      //   yData: [],
      //   appTitle: `设备型号用户量Top${number.value}`,
      //   appTitleTooltip: '不同设备型号的用户量分布情况',
      //   appTime: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
      //   type: 'bar',
      //   barData: [],
      // },
      // {
      //   yData: [],
      //   appTitle: `系统版本用户量Top${number.value}`,
      //   appTitleTooltip: '不同设备型号的用户量分布情况。',
      //   appTime: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
      //   type: 'bar',
      //   barData: [],
      // },
      // {
      //   yData: [],
      //   appTitle: `设备分辨率Top${number.value}`,
      //   appTitleTooltip: '数值代表设备的物理分辨率。',
      //   appTime: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
      //   type: 'bar',
      //   barData: [],
      // },
      {
        yData: [],
        appTitle: `应用版本Top${number.value}`,
        appTitleTooltip: '应用版本。',
        appTime: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
        type: 'bar',
        barData: [],
      },
    ];
    barDataDeal(urlTop, userBarCardDataList[0].barData, userBarCardDataList[0].yData); // 页面访问量
    barDataDeal(ipProvinceTop, userBarCardDataList[1].barData, userBarCardDataList[1].yData); //城市名称访问用户量
    // barDataDeal(deviceNameTop, userBarCardDataList[2].barData, userBarCardDataList[2].yData); // 设备型号用户量
    // barDataDeal(osTop, userBarCardDataList[3].barData, userBarCardDataList[3].yData); // 系统版本用户量
    // barDataDeal(deviceSizeTop, userBarCardDataList[3].barData, userBarCardDataList[3].yData); // 设备分辨率
    barDataDeal(projectVersion, userBarCardDataList[2].barData, userBarCardDataList[2].yData); // 应用版本

    // 如果是 H5 才有浏览器使用
    // if (curAppStore.getTags === 'H5') {
    //   const browserData = {
    //     yData: [],
    //     appTitle: `浏览器使用量Top${number.value}`,
    //     appTitleTooltip: '数值代表使用的浏览器的数量。',
    //     appTime: dateUtil(analysisTime.value).format('YYYY-MM-DD'),
    //     type: 'bar',
    //     barData: [],
    //   };

    //   barDataDeal(browserNameTop, browserData.barData, browserData.yData);
    //   userBarCardDataList.push(browserData);
    // }
    userBarCardData.value = userBarCardDataList;
    console.log(userBarCardDataList, '----userBarCardDataList');
  };
  const onTimeChange = async () => {
    await getRemoteData();
  };
  const radioChange = async () => {
    await getUserBarData();
  };
  const { setOptions } = useECharts(chartRef as Ref<HTMLDivElement>);

  const getRemoteData = async () => {
    await Promise.all([getUserTableData(), getUserInfoList(), getCardData(), getUserBarData()]);
  };

  onMounted(async () => {
    await getRemoteData();
    loading.value = false;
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
    :deep(.ant-card-head-title) {
      padding-top: 16px;
      padding-bottom: 0px;
    }
    :deep(.ant-card-head) {
      border-bottom: none;
    }
    :deep(.ant-card-body) {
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
  .user-up-value {
    color: #00af56;
  }
  .user-dowm-value {
    color: #f85149;
  }
</style>
