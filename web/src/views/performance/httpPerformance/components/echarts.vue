<template>
  <div ref="chartRef" :style="{ width, height }"></div>
</template>
<script lang="ts" setup>
import {onMounted, reactive, Ref, ref, watch} from 'vue';
import { useECharts } from '/@/hooks/web/useECharts';
import {formatToDate, getdiffdate} from "/@/utils/dateUtil";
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
  dayData: Array
});


const data = reactive({momentData: [] as string[],});
const chartRef = ref<HTMLDivElement | null>(null);
const { setOptions, getInstance } = useECharts(chartRef as Ref<HTMLDivElement>);
const setOptionsInit = () => {
  data.momentData = getdiffdate(
    formatToDate(new Date().getTime() - 60 * 60 * 24 * 30000),
    formatToDate(new Date().getTime()),
    1,
  );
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
        data: data.momentData,
        axisTick: {
          show:false
        },

      }
    ],
    yAxis: [
      {
        type: 'value',
      }
    ],
    series: [
      {
        type: 'bar',
        barWidth: '60%',
        data: props.dayData as any
      }
    ],
    // 后台没数据则展示暂无数据
    graphic: {
      type: 'text',     // 类型：文本
      left: 'center',
      top: 'middle',
      silent: true,     // 不响应事件
      invisible: props.dayData.length > 0,   // 有数据就隐藏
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
//柱状图点击事件
const emit= defineEmits<{
  (e: 'click', time: string): void
}>()
onMounted(async () => {
  setOptionsInit()
  const chartInit = getInstance()
  chartInit?.on('click', function (params) {
    emit('click',params.name)
  });
});
watch(props, () => {
  setOptionsInit()
})
</script>
