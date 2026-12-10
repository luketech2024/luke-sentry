<template>
  <div ref="chartRef" class="chart-line" :style="{ height: height || '70px' }"></div>
</template>

<script setup lang="ts">
  import { useECharts } from '/@/hooks/web/useECharts';
  import { onMounted, Ref, ref, watch } from 'vue';
  import { graphic } from 'echarts';

  const props = defineProps<{
    curData: number;
    loading?: boolean;
    height?: string | number;
    setDefault?: boolean;
  }>();

  // 近2min pv 趋势数据
  let chartData = props.setDefault
    ? new Array(24).fill(0).map(() => parseInt(Math.random() * 100))
    : new Array(24).fill(0);
  const xAxisData = new Array(24).fill('').map(() => Math.random().toString());

  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions, getInstance } = useECharts(chartRef as Ref<HTMLDivElement>);

  // 趋势图前一个节点数据
  let oldVal = 0;

  const initChart = () => {
    setOptions({
      xAxis: {
        type: 'category',
        data: xAxisData,
        boundaryGap: false,
        show: true,
        axisLine: {
          lineStyle: {
            type: 'dotted',
            color: '#e0e4e8',
          },
        },
      },
      yAxis: {
        type: 'value',
        boundaryGap: false,
        splitNumber: 1,
        show: true,
        splitLine: {
          lineStyle: {
            color: ['#e0e4e8'],
            type: 'dotted',
          },
        },
      },
      grid: {
        top: 0,
        left: 0,
        right: 0,
        bottom: 1,
      },
      series: [
        {
          data: chartData,
          type: 'line',
          symbol: 'none',
          itemStyle: {
            color: '#FFD899',
          },
          areaStyle: {
            color: new graphic.LinearGradient(0, 0, 0, 1, [
              {
                offset: 0,
                color: '#FFD899',
              },
              {
                offset: 1,
                color: '#FFFFFF',
              },
            ]),
          },
        },
      ],
    });
  };

  onMounted(() => {
    initChart();
  });

  // pv 变化时，更新 echarts 趋势图
  function renderChart() {
    const curVal = props.curData;
    let delta;

    if (!oldVal) {
      delta = 0; // 初始值
    } else {
      delta = curVal - oldVal;
    }
    chartData.shift();
    chartData.push(delta);
    xAxisData.shift();
    xAxisData.push(Math.random().toString());

    let chartInstance = getInstance();

    chartInstance &&
      chartInstance.setOption({
        xAxis: {
          data: xAxisData,
        },
        series: [
          {
            data: chartData,
          },
        ],
      });

    oldVal = curVal;
  }

  // 针对动态 setDefault 问题
  watch(
    () => props.setDefault,
    (val) => {
      chartData = val
        ? new Array(24).fill(0).map(() => parseInt(Math.random() * 100))
        : new Array(24).fill(0);

      renderChart();
    },
  );

  watch(
    () => props.loading,
    (val) => {
      if (val) {
        renderChart();
      }
    },
  );
</script>
<style lang="less">
  .chart-line {
    width: 100%;
    padding: 0;
  }
</style>
