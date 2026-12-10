<template>
  <!-- <Card :loading="loading"> -->
  <div>
    <div ref="chartRef" :style="{ width, height }"></div>
  </div>

  <!-- </Card> -->
</template>
<script lang="ts" setup>
  import { Ref, ref, watch } from 'vue';

  // import { Card } from 'ant-design-vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  const props = defineProps({
    loading: Boolean,
    width: {
      type: String as PropType<string>,
      default: '100%',
    },
    height: {
      type: String as PropType<string>,
      default: '400px',
    },
    performancePie: Array,
  });

  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions } = useECharts(chartRef as Ref<HTMLDivElement>);

  const setOptionsData = (seriesData) => {
    const { xData = [], series } = seriesData;
    setOptions({
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xData,
      },
      yAxis: {
        type: 'value',
      },
      tooltip: {
        trigger: 'axis',
        formatter: function (params) {
          let toolTiphtml = '';
          // 增加日期展示
          const date = Array.isArray(params) ? params[0]?.axisValue : params.axisValue;
          if (date) {
            toolTiphtml += `<div style="font-weight:bold;margin-bottom:4px;">${date}</div>`;
          }
          if (Array.isArray(params)) {
            params.forEach((item, idx) => {
              toolTiphtml += `${item.seriesName}：${item.value} ms`;
              if (idx !== params.length - 1) toolTiphtml += '<br/>';
            });
          } else {
            toolTiphtml += `${params.seriesName}：${params.value} ms`;
          }
          return toolTiphtml;
        },
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '0%',
        containLabel: true,
      },
      legend: {
        data: series.map((item) => item.name),
      },
      series,
    });
  };
  watch(
    () => props.performancePie,
    () => {
      let colors = ['#FF3200', '#ff8b5d', '#ffc936', '#71c78c', '#ff7626'];
      const series = [
        {
          name: 'p50',
          type: 'line',
          stack: '总量',
          data: [],
          itemStyle: {
            color: colors[0],
          },
        },
        {
          name: 'p75',
          type: 'line',
          stack: '总量',
          data: [],
          itemStyle: {
            color: colors[1],
          },
        },
        {
          name: 'p90',
          type: 'line',
          stack: '总量',
          data: [],
          itemStyle: {
            color: colors[2],
          },
        },
        {
          name: 'p95',
          type: 'line',
          stack: '总量',
          data: [],
          itemStyle: {
            color: colors[3],
          },
        },
        {
          name: 'p99',
          type: 'line',
          stack: '总量',
          data: [],
          itemStyle: {
            color: colors[4],
          },
        },
      ];

      let xData = [];

      props.performancePie.forEach((item) => {
        const { date, p50, p75, p90, p95, p99 } = item;
        xData.push(date);

        series.forEach((seriesItem) => {
          const { name } = seriesItem;
          if (name === 'p50') {
            seriesItem.data.push(p50);
          } else if (name === 'p75') {
            seriesItem.data.push(p75);
          } else if (name === 'p90') {
            seriesItem.data.push(p90);
          } else if (name === 'p95') {
            seriesItem.data.push(p95);
          } else if (name === 'p99') {
            seriesItem.data.push(p99);
          }
        });
      });

      console.log('seriesData', series, xData);

      setOptionsData({ xData, series });
    },
    { deep: true },
  );
</script>
