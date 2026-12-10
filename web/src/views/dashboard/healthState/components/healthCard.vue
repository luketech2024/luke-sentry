<template>
  <Card
    class="app-card"
    :class="(appIndex - 1) % len == 0 || appIndex - 1 == 0 ? 'middle-card' : ''"
    :loading="loading"
    :canExpan="false"
    :bordered="false"
  >
    <p class="title-click" @click="jumpPage()">
      {{ healthData.appTitle }}>
      <a-tooltip placeholder="top">
        <template #title>
          <span>{{ healthData.appTitleTooltip }}</span>
        </template>
        <question-circle-outlined />
      </a-tooltip>
    </p>
    <div class="app-time">{{ healthData.appTime }}</div>
    <div class="app-pic" ref="chartRef"> </div>
  </Card>
</template>
<script lang="ts" setup>
  import { ref, Ref, watch } from 'vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  import { Card } from 'ant-design-vue';
  import { graphic } from 'echarts';
  import { QuestionCircleOutlined } from '@ant-design/icons-vue';
  import { useRouter } from 'vue-router';
  interface picData<U, T> {
    nowData: Array<U>;
    beforeData: Array<U>;
    xData: Array<T>;
    appTitle: String;
    appTitleTooltip: String;
    appTime: String;
    path: string;
  }
  const props = defineProps<{
    healthData: picData<number, string>;
    loading: boolean;
    appIndex: number;
    len: number;
  }>();
  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions } = useECharts(chartRef as Ref<HTMLDivElement>);
  const router = useRouter();
  const jumpPage = () => {
    router.push(props.healthData.path);
  };
  watch([() => props.healthData, () => props.loading], ([], []) => {
    setOptions({
      tooltip: {
        trigger: 'axis',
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
          data: props.healthData.xData,
          axisTick: {
            show: false,
          },
        },
      ],
      yAxis: [
        {
          type: 'value',
        },
      ],
      series: [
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
          data: props.healthData.nowData,
        },
        {
          name: '一周前',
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
          data: props.healthData.beforeData,
        },
      ],
    });
  });
</script>
<style lang="less">
  .app-card {
    border-radius: 8px;
    width: calc((100% - 40px) / v-bind(len));
    margin-top: 20px;
    height: 312px;
    display: inline-block;
    .title-click {
      cursor: pointer;
      font-size: 16px;
      margin-bottom: 0px;
      font-weight: 500;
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
</style>
