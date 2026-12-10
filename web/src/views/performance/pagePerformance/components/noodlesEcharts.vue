<template>
  <div ref="chartRef" :style="{ width, height }"></div>
</template>
<script lang="ts" setup>
import {onMounted, Ref, ref, watch} from 'vue';
import {Card} from 'ant-design-vue';
import {useECharts} from '/@/hooks/web/useECharts';

const props = defineProps({
  loading: Boolean,
  width: {
    type: String as PropType<string>,
    default: '100%',
  },
  height: {
    type: String as PropType<string>,
    default: '500px',
  },
  hourData: Array
});

let xDataArr: string[] = [];
const chartRef = ref<HTMLDivElement | null>(null);
const {setOptions} = useECharts(chartRef as Ref<HTMLDivElement>);
const setOptionsInit = () => {
  xDataArr = []
  for (let i = 0; i < 24; i++) {
    xDataArr.push(`${i < 10 ? `0${i}` : i}:00`);
  }
  setOptions({
    title: {
      text: '各项加载耗时变化趋势'
    },
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    legend: {
      data: ['DNS解析耗时', 'TCP连接耗时', 'TTFB平均时间', 'DOM解析耗时', '首次渲染时间', '页面完全加载时间'],
      right: '0',
      top: '50',
      orient: 'vertical',  //垂直显示,
    },
    grid: {
      left: '3%',
      right: '10%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      axisTick: {
        show: false
      },
      data: xDataArr,
    },
    yAxis: {
      type: 'value',
      min: 0
    },
    series: [
      {
        name: 'DNS解析耗时',
        type: 'line',
        stack: 'Total',
        data: props.hourData.hourDnsAverageTime as any,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#37a2da' // 0% 处的颜色
            }, {
              offset: 1, color: 'white' // 100% 处的颜色
            }],
            global: false // 缺省为 false
          }
        }
      },
      {
        name: 'TCP连接耗时',
        type: 'line',
        stack: 'Total',
        data: props.hourData.hourTcpAverageConnectionTime as any,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#67e0e3' // 0% 处的颜色
            }, {
              offset: 1, color: 'white' // 100% 处的颜色
            }],
            global: false // 缺省为 false
          }
        }
      },
      {
        name: 'TTFB平均时间',
        type: 'line',
        stack: 'Total',
        data: props.hourData.hourTtfbAverageLoadTime as any,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#ffdb5c' // 0% 处的颜色
            }, {
              offset: 1, color: 'white' // 100% 处的颜色
            }],
            global: false // 缺省为 false
          }
        }
      },
      {
        name: 'DOM解析耗时',
        type: 'line',
        stack: 'Total',
        data: props.hourData.hourDomAverageLoadTime as any,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#ff9f7f' // 0% 处的颜色
            }, {
              offset: 1, color: 'white' // 100% 处的颜色
            }],
            global: false // 缺省为 false
          }
        }
      },
      {
        name: '首次渲染时间',
        type: 'line',
        stack: 'Total',
        data: props.hourData.hourAverageFirstRenderTime as any,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#e062ae' // 0% 处的颜色
            }, {
              offset: 1, color: 'white' // 100% 处的颜色
            }],
            global: false // 缺省为 false
          }
        }
      },
      {
        name: '页面完全加载时间',
        type: 'line',
        stack: 'Total',
        data: props.hourData.hourAveragePageLoadTime as any,
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [{
              offset: 0, color: '#ff7626' // 0% 处的颜色
            }, {
              offset: 1, color: 'white' // 100% 处的颜色
            }],
            global: false // 缺省为 false
          }
        }
      }
    ],
    // 后台没数据则展示暂无数据
    graphic: {
      type: 'text',     // 类型：文本
      left: 'center',
      top: 'middle',
      silent: true,     // 不响应事件
      invisible: (props.hourData.hourDnsAverageTime.length) + (props.hourData.hourTcpAverageConnectionTime.length) + (props.hourData.hourTtfbAverageLoadTime.length) + (props.hourData.hourDomAverageLoadTime.length) + (props.hourData.hourAverageFirstRenderTime.length) + (props.hourData.hourAveragePageLoadTime.length) > 0,   // 有数据就隐藏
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
