<template>
  <div ref="chartRef" :style="{ width, height }"></div>
</template>
<script lang="ts" setup>
import {onMounted, Ref, ref, watch} from 'vue';
import { Card } from 'ant-design-vue';
import { useECharts } from '/@/hooks/web/useECharts';
const props = defineProps({
  loading: Boolean,
  width: {
    type: String as PropType<string>,
    default: '100%',
  },
  height: {
    type: String as PropType<string>,
    default: '150px',
  },
  MINUTEdayData: Array,
  MINUTEnum: String
});
const chartRef = ref<HTMLDivElement | null>(null);
const { setOptions } = useECharts(chartRef as Ref<HTMLDivElement>);
let xDataArr: string[] = [];
const setOptionsInit = () => {
  xDataArr = []
  for (let i = 0; i < 60; i++) {
    if(props.MINUTEnum){
      xDataArr.push(`${props.MINUTEnum}:${i < 10 ? `0${i}` : i}`);
    }else {
      xDataArr.push(`${String(new Date().getHours())}:${i < 10 ? `0${i}` : i}`);
    }
  }
  setOptions({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    grid: {
      top: '10%',
      left: '0',
      right: '3%',
      bottom: '0',
      containLabel: true
    },
    xAxis: [
      {
        type: 'category',
        data: props.MINUTEdayData.length > 0?xDataArr:[],
        axisTick: {
          show:false
        }
      }
    ],
    yAxis: [
      {
        type: 'value'
      }
    ],
    series: [
      {
        type: 'bar',
        barWidth: '60%',
        data: props.MINUTEdayData as any
      }
    ],
    // 后台没数据则展示暂无数据
    graphic: {
      type: 'text',     // 类型：文本
      left: 'center',
      top: 'middle',
      silent: true,     // 不响应事件
      invisible: props.MINUTEdayData.length > 0,   // 有数据就隐藏
      style: {
        fill: '#9d9d9d',
        fontWeight: 'bold',
        text: '暂无数据',
        fontFamily: 'Microsoft YaHei',
        fontSize: '25px'
      }
    }
  });
}
onMounted(async () => {
  setOptionsInit()
});
watch(props, () => {
  setOptionsInit()
})
</script>
