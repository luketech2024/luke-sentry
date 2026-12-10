<template>
  <div class="performancePreview">
    <div class="title">
      <div class="titleText"> 页面性能</div>
      <div>
        <DatePicker
          :disabled-date="disabledDate"
          @change="dateChange"
          placeholder="今日"
          :allowClear="false"
        />
      </div>
    </div>
    <div class="box">
      <div class="card-box">
        <div class="card-title">
          DNS解析耗时
          <a-tooltip>
            <template #title>域名解析到ip的时间</template>
            <question-circle-outlined/>
          </a-tooltip>
        </div>
        <div class="card-res"
        >{{ data.obj.dnsAverageTime || 0 }}<span class="card-span">ms</span>
        </div>
      </div>
      <div class="card-box">
        <div class="card-title">
          TCP连接耗时
          <a-tooltip>
            <template #title>TCP 连接耗时</template>
            <question-circle-outlined/>
          </a-tooltip>
        </div>
        <div class="card-res"
        >{{ data.obj.tcpAverageConnectionTime || 0 }}<span class="card-span">ms</span></div
        >
      </div>
      <div class="card-box">
        <div class="card-title">
          TTFB耗时
          <a-tooltip>
            <template #title>Time to First Byte（TTFB），网络请求耗时</template>
            <question-circle-outlined/>
          </a-tooltip>
        </div>
        <div class="card-res"
        >{{ data.obj.ttfbAverageLoadTime || 0 }}<span class="card-span">ms</span></div
        >
      </div>
      <div class="card-box">
        <div class="card-title">
          Dom解析耗时
          <a-tooltip>
            <template #title>Dom解析完成的时间，反映出DOM的复杂度</template>
            <question-circle-outlined/>
          </a-tooltip>
        </div>
        <div class="card-res"
        >{{ data.obj.domAverageLoadTime || 0 }}<span class="card-span">ms</span></div
        >
      </div>
      <div class="card-box">
        <div class="card-title">
          首次渲染时间
          <a-tooltip>
            <template #title>First Paint Time, 首次渲染时间 / 白屏时间</template>
            <question-circle-outlined/>
          </a-tooltip>
        </div>
        <div class="card-res"
        >{{ data.obj.averageFirstRenderTime || 0 }}<span class="card-span">ms</span></div
        >
      </div>
      <div class="card-box">
        <div class="card-title">
          页面完全加载时间
          <a-tooltip>
            <template #title>页面完全加载时间</template>
            <question-circle-outlined/>
          </a-tooltip>
        </div>
        <div class="card-res"
        >{{ data.obj.averagePageLoadTime || 0 }}<span class="card-span">ms</span></div
        >
      </div>
    </div>
    <NoodlesEcharts :hourData="data.obj"/>
  </div>
</template>

<script setup lang="ts">
import {DatePicker} from 'ant-design-vue';
import {QuestionCircleOutlined} from '@ant-design/icons-vue';
import moment, {Moment} from 'moment';
import NoodlesEcharts from '/@/views/performance/pagePerformance/components/noodlesEcharts.vue';
import {IndexQuery} from '/@/api/realTraffic/appList';
import {onMounted, reactive} from 'vue';

let data = reactive({
  obj: {
    dnsAverageTime: '',
    tcpAverageConnectionTime: '',
    ttfbAverageLoadTime: '',
    domAverageLoadTime: '',
    averageFirstRenderTime: '',
    averagePageLoadTime: '',
    hourDnsAverageTime: [],
    hourTcpAverageConnectionTime: [],
    hourTtfbAverageLoadTime: [],
    hourDomAverageLoadTime: [],
    hourAverageFirstRenderTime: [],
    hourAveragePageLoadTime: [],
  },
});
const disabledDate = (current: Moment) => {
  return current && current > moment().endOf('day');
};
const dateChange = (e) => {
  let date = moment(new Date(e).getTime()).format('YYYY-MM-DD');
  let nowDate = moment(new Date()).format('YYYY-MM-DD');
  let isToday = date == nowDate;
  let beginTime = moment(new Date(e).getTime()).format('YYYY-MM-DD') + ' 00:00:00';
  let endTime = moment(new Date(e)).format('YYYY-MM-DD') + ' 23:59:59'; //结束时间
  init(beginTime, endTime, isToday);
};
const init = (beginDate, endDate, isToday) => {
  Promise.all([
    getIndexQuery(beginDate, endDate, 'DAY', 'PAGE_DNS_MEAN', 'dnsAverageTime', isToday), // DNS平均耗时
    getIndexQuery(beginDate, endDate, 'DAY', 'PAGE_TCP_MEAN', 'tcpAverageConnectionTime', isToday), // tcp连接平均耗时
    getIndexQuery(beginDate, endDate, 'DAY', 'PAGE_TTFB_MEAN', 'ttfbAverageLoadTime', isToday), // ttfb加载平均耗时
    getIndexQuery(beginDate, endDate, 'DAY', 'PAGE_DOM_MEAN', 'domAverageLoadTime', isToday), // 页面DOM加载平均耗时
    getIndexQuery(beginDate, endDate, 'DAY', 'PAGE_FPT_MEAN', 'averageFirstRenderTime', isToday), // 首次渲染平均耗时
    getIndexQuery(beginDate, endDate, 'DAY', 'PAGE_LOAD_MEAN', 'averagePageLoadTime', isToday), // 页面加载平均耗时
    getIndexQuery(beginDate, endDate, 'HOUR', 'PAGE_DNS_MEAN', 'hourDnsAverageTime', isToday), // DNS平均耗时
    getIndexQuery(beginDate, endDate, 'HOUR', 'PAGE_TCP_MEAN', 'hourTcpAverageConnectionTime', isToday,), // tcp连接平均耗时
    getIndexQuery(beginDate, endDate, 'HOUR', 'PAGE_TTFB_MEAN', 'hourTtfbAverageLoadTime', isToday,), // ttfb加载平均耗时
    getIndexQuery(beginDate, endDate, 'HOUR', 'PAGE_DOM_MEAN', 'hourDomAverageLoadTime', isToday), // 页面DOM加载平均耗时
    getIndexQuery(beginDate, endDate, 'HOUR', 'PAGE_FPT_MEAN', 'hourAverageFirstRenderTime', isToday,), // 首次渲染平均耗时
    getIndexQuery(beginDate, endDate, 'HOUR', 'PAGE_LOAD_MEAN', 'hourAveragePageLoadTime', isToday,), // 页面加载平均耗时
  ]);
};
// 页面耗时接口封装
const getIndexQuery = (beginDate, endDate, unit, indexItem, accept, isToday) => {
  const searchInfo = {
    appName: sessionStorage.getItem('appName'),
    duration: {
      beginDate,
      endDate,
      num: '1',
      unit,
    },
    realTime: isToday,
    indexItem,
  };
  IndexQuery(searchInfo)
    .then((res) => {
      data.obj[accept] = '';
      if (res) {
        if (unit === 'HOUR') {
          let dayList = Object.values(res) || [];
          data.obj[accept] = dayList as number[];
        } else {
          data.obj[accept] = Object.keys(res).length === 0 ? '' : Object.entries(res)[0][1];
        }
      }
    })
    .catch((error) => {
      console.log('error', error);
    });
};
// 页面首次加载请求
onMounted(() => {
  let isToday = true;
  let beginDate = moment(new Date()).format('YYYY-MM-DD') + ' 00:00:00'; //进入页面获取传值的开始时间
  let endDate = moment(new Date()).format('YYYY-MM-DD') + ' 23:59:59'; //进入页面传值的结束时间
  init(beginDate, endDate, isToday);
});
</script>
<style scoped lang="less">
.performancePreview {
  padding: 1%;

  .box {
    display: flex;
    flex-wrap: wrap;

    .card-box {
      width: 245px;
      background: #ffffff;
      margin: 0px 30px 30px 0px;
      padding: 16px 16px 10px 16px;

      .card-title {
        color: #363b52;
        // 文字自适应
        font-size: 16px;
        display: flex;
        align-items: center;
        // 不让text文字自动换行
        white-space: nowrap;
      }

      .card-res {
        font-weight: 700;
        font-size: 28px;
        padding-top: 10px;

        .card-span {
          font-size: 16px;
        }
      }
    }
  }

  .title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-bottom: 20px;

    .titleText {
      font-weight: bold;
      font-size: 20px;
    }
  }
}
</style>
