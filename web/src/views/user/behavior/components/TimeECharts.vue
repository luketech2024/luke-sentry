<template>
  <div ref="chartRef" class="chartRef_TimeECharts"></div>
</template>
<script lang="ts" setup>
  import { ref, Ref, onMounted, watch } from 'vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  import { dateUtil } from '/@/utils/dateUtil';
  const props = defineProps<{
    // eslint-disable-next-line vue/prop-name-casing
    List: Object;
    default: () => {};
  }>();
  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions } = useECharts(chartRef as Ref<HTMLDivElement>);
  const setOptionsData = (list) => {
    console.log(Object.keys(list), 'Object.keys(list)props====================================');
    let dataAll = Object.keys(list).map((item) => {
      item = dateUtil(item).format('HH');
      return item;
    });
    if (Object.keys(list).length === 0) {
      console.log('ppppp空数据');
      dataAll = [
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
      ];
    }
    console.log(dataAll);
    setOptions({
      color: ['#c23531', '#2f4554', '#61a0a8'],
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          lineStyle: {
            width: 1,
            color: '#019680',
          },
          type: 'shadow',
        },
      },
      xAxis: {
        type: 'category',
        data: dataAll,
        axisTick: {
          show: false, // 不显示坐标轴刻度线
        },
      },
      yAxis: {
        type: 'value',
        min: 0,
        max: Object.values(list).length > 0 ? null : 500,
      },
      series: [
        {
          data: Object.values(list).length > 0 ? Object.values(list) : [],
          type: 'bar',
          itemStyle: {
            color: '#ff7626',
          },
        },
      ],
    });
  };
  watch(
    () => props.List,
    () => {
      if (props.List) {
        setOptionsData(props.List);
      }
      console.log(props, 'propspropsprops');
    },
  );
  onMounted(() => {});
</script>
<style lang="less">
  .chartRef_TimeECharts {
    width: 100%;
    height: 240px;
    canvas {
      top: -33px !important;
    }
  }
</style>
