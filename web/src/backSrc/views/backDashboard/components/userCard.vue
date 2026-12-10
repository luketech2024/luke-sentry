<template>
  <Card
    class="app-card"
    :class="(appIndex - 1) % 3 == 0 || appIndex - 1 == 0 ? 'middle-card' : ''"
    :loading="loading"
    :canExpan="false"
    :bordered="false"
  >
    <template #title>
      <p class="title-click">
        {{ userData.appTitle }}
        <a-tooltip placeholder="top">
          <template #title>
            <span>{{ userData.appTitleTooltip }}</span>
          </template>
          <question-circle-outlined />
        </a-tooltip>
      </p>
      <div class="app-time">{{ userData.appTime }}</div>
    </template>
    <template #extra v-if="userData.type == 'line'">
      <div class="state-box">
        <div class="result-box">
          <span class="text">{{
            userData.time == 'day'
              ? '较一天前'
              : userData.time == 'week'
              ? '较一周前'
              : userData.time == 'month'
              ? '较一月前'
              : ''
          }}</span>
          <span class="app-right-time">{{
            userData.time == 'day'
              ? `${dateUtil(userData.appTime).subtract(1, 'days').format('YYYY-MM-DD')}`
              : userData.time == 'week'
              ? `${dateUtil(userData.appTime).subtract(7, 'days').format('YYYY-MM-DD')}`
              : userData.time == 'month'
              ? `${dateUtil(userData.appTime).subtract(1, 'months').format('YYYY-MM-DD')}`
              : ''
          }}</span>
        </div>
      </div>
    </template>
    <div class="app-pic" ref="chartLineRef" v-if="userData.type == 'line'"></div>
    <div class="app-pic" ref="chartBarRef" v-if="userData.type == 'bar'"></div>
  </Card>
</template>
<script lang="ts" setup>
  import { ref, Ref, watch } from 'vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  import { Card } from 'ant-design-vue';
  import { graphic } from 'echarts';
  import { dateUtil } from '/@/utils/dateUtil';
  import { QuestionCircleOutlined } from '@ant-design/icons-vue';
  interface picData<U, T> {
    nowData?: Array<U>;
    beforeData?: Array<U>;
    barData?: Array<U>;
    xData?: Array<T>;
    yData?: Array<T>;
    appTitle: String;
    appTitleTooltip: String;
    appTime: any;
    ifUp?: String;
    time?: String;
    tooltipFormatter?:String,
    percentage?: Number;
    type: String;
  }
  const props = defineProps<{
    userData: picData<number, string>;
    loading: boolean;
    appIndex: number;
  }>();
  const chartLineRef = ref<HTMLDivElement | null>(null);
  const chartLineRefPic = useECharts(chartLineRef as Ref<HTMLDivElement>);
  const chartBarRef = ref<HTMLDivElement | null>(null);
  const chartBarRefPic = useECharts(chartBarRef as Ref<HTMLDivElement>);
  watch([() => props.userData, () => props.loading], ([], []) => {
    if (!props.loading) {
      if (props.userData.type == 'line') {
        chartLineRefPic.setOptions(
          {
            tooltip: {
              trigger: 'axis',
              valueFormatter: (value) => `${value}${props.userData.tooltipFormatter? props.userData.tooltipFormatter : ''}`,
              axisPointer: {
                type: 'cross',
                label: {
                  backgroundColor: '#6a7985',
                },
              },
            },
            grid: {
              top: '3%',
              left: '1%',
              right: '1%',
              bottom: '3%',
              containLabel: true,
            },
            xAxis: [
              {
                type: 'category',
                boundaryGap: false,
                data: props.userData.xData,
                axisLabel: {
                  interval: 6,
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
                name: `${
                  props.userData.time == 'day'
                    ? '一天前'
                    : props.userData.time == 'week'
                    ? '一周前'
                    : props.userData.time == 'month'
                    ? '一月前'
                    : ''
                }`,
                type: 'line',
                smooth: true,
                areaStyle: {
                  color: new graphic.LinearGradient(0, 0, 0, 1, [
                    {
                      // 1代表上面
                      offset: 0,
                      color: '#D3DAF5',
                    },
                    {
                      offset: 1,
                      color: '#FDFAF9',
                    },
                  ]),
                },
                lineStyle: {
                  width: 4, //折线粗细
                },
                itemStyle: {
                  color: '#ADBEF0',
                },
                data: props.userData.beforeData,
              },
              {
                name: '当日',
                type: 'line',
                smooth: true,
                areaStyle: {
                  color: new graphic.LinearGradient(0, 0, 0, 1, [
                    {
                      // 1代表上面
                      offset: 0,
                      color: '#F0AE7B',
                    },
                    {
                      offset: 1,
                      color: '#FDFAF9',
                    },
                  ]),
                },
                lineStyle: {
                  width: 4, //折线粗细
                },
                itemStyle: {
                  color: '#FF9700',
                },
                data: props.userData.nowData,
              },
            ],
          },
          true,
        );
      } else if (props.userData.type == 'bar') {
        chartBarRefPic.setOptions(
          {
            tooltip: {
              trigger: 'axis',
              axisPointer: {
                type: 'shadow',
              },
            },
            grid: {
              top: '3%',
              left: '1%',
              right: '1%',
              bottom: '3%',
              containLabel: true,
            },
            xAxis: {
              type: 'value',
              position: 'top',
              axisLine: {
                lineStyle: { color: 'rgb(179, 179, 179)' },
              },
            },
            yAxis: {
              type: 'category',
              data: props.userData.yData,
              axisTick: {
                show: false,
              },
              axisLine: {
                lineStyle: { color: 'rgb(179, 179, 179)' },
              },
            },
            series: [
              {
                name: '数量',
                type: 'bar',
                label: {
                  show: true,
                  position: 'right',
                },
                data: props.userData.barData,
              },
            ],
          },
          true,
        );
      }
    }
  });
</script>
<style lang="less" scoped>
  .app-card {
    border-radius: 8px;
    width: calc((100% - 40px) / 3);
    margin-top: 20px;
    height: 312px;
    display: inline-block;
    /deep/.ant-card-head {
      border: none;
    }
    /deep/.ant-card-extra {
      padding: 0px;
    }
    /deep/.ant-card-body {
      padding-top: 0px;
    }
    .title-click {
      cursor: pointer;
      font-size: 16px;
      margin-bottom: 0px;
      font-weight: 500;
    }
    .state-box {
      height: 50px;
      font-size: 14px;
      color: #333;
      .result-box {
        float: right;
        height: 100%;
        display: flex;
        flex-direction: column;
        .percent {
          font-size: 18px;
          font-weight: 700;
          line-height: 18px;
        }
        .text {
          color: #333;
          font-size: 12px;
          text-align: right;
          padding-top: 5px;
        }
        .app-right-time {
          color: #a3a5b0;
          font-size: 12px;
        }
      }
    }
    .app-time {
      color: #a3a5b0;
      font-size: 12px;
    }
    .app-pic {
      width: 100%;
      height: 208px;
    }
  }
  .middle-card {
    margin-left: 20px;
    margin-right: 20px;
  }
  .up {
    color: #00af56;
  }
  .down {
    color: #f85149;
  }
</style>
