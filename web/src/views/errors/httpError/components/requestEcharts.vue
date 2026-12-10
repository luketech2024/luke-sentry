<template>
  <a-tabs v-model:activeKey="activeKey">
    <a-tab-pane key="1">
      <template #tab>
        <span>
          <area-chart-outlined />
          接口请求报错<span class="tab-title">(点击柱状图查看其它日期)</span>
        </span>
      </template>
      <div class="echarts">
        <div ref="chartRef" :style="{ height, width }"></div>
      </div>
    </a-tab-pane>
  </a-tabs>
</template>
<script lang="ts" setup>
import { onMounted, ref, Ref, reactive, watch } from 'vue';
import { AreaChartOutlined } from '@ant-design/icons-vue';
import { useECharts } from '/@/hooks/web/useECharts';
import { getdiffdate, formatToDate } from '/@/utils/dateUtil';
import { basicProps } from './props'
const activeKey = ref('1');
const props = defineProps({
  ...basicProps
})

const data = reactive({
  momentData: [] as string[],
});

const chartRef = ref<HTMLDivElement | null>(null);

//柱状图点击事件
const emit= defineEmits<{
    (e: 'click', time: string): void
  }>()

const { setOptions, getInstance } = useECharts(chartRef as Ref<HTMLDivElement>);
const setOptionsInit = () => {
  data.momentData = getdiffdate(
    formatToDate(new Date().getTime() - 1000 * 60 * 60 * 24 * 29),
    formatToDate(new Date().getTime()),
    1,
  );
  setOptions({
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        lineStyle: {
          width: 1,
          color: '#019680',
        },
        type: 'shadow'
      },
    },
    grid: { left: '5%', right: '3%', top: '14 %', bottom: 10, containLabel: true }, // 整个表格的左右上下的padding
    xAxis: {
      type: 'category', // x轴类型  ，数字，或者类目等
      axisTick: {
        alignWithLabel: true,
        length: 0,
      },
      axisLine: {
        lineStyle: {
          width: 1,
          type: 'dashed',
        },
      },
      axisLabel: {
        interval: 1, // x轴下列间隔n个标签显示
      },
      data: data.momentData,
    },
    yAxis: {
      type: 'value',
      name: '次数',
    },
    series: [
      {
        name: 'Error发生次数：', // 移入柱条提示的文字
        data: props.dayData as any,
        type: 'bar',
        barMaxWidth: 25,
        itemStyle: {
          color: '#5d5cb6',
        },
        barCategoryGap: '5px',
      },
    ],
  });
}
onMounted(async () => {
  setOptionsInit()
  const chartInit = getInstance()
  chartInit?.on('click', function (params) {
    emit('click',params.name)
    console.log(params.name, `点击了第${params.dataIndex + 1}根柱子`);
  });
});

watch(props, () => {
  setOptionsInit()
})
</script>

<style lang="less" scoped>
:deep(.ant-tabs-tab-active) {
  color: #5d5cb6;

  .tab-title {
    font-size: 12px;
  }

  .echarts {
    height: 300px;
  }
}

:deep(.ant-tabs-ink-bar) {
  background-color: #5d5cb6;
}
</style>
