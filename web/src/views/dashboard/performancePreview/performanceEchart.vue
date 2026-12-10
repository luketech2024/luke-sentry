<template>
  <!-- <Card :loading="loading"> -->
  <div ref="chartRef" :style="{ width, height }"></div>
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
    type: String,
  });
  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions } = useECharts(chartRef as Ref<HTMLDivElement>);
  watch(
    [
      () => props.loading,
      () => props.performancePie,
    ],
    () => {
      
      if (props.loading) {
        return;
      }
      setOptions({
        tooltip: {
          trigger: 'item',
        },
        legend: {
          orient: 'vertical',
          bottom: 'bottom',
          show: props.type && props.type == 'back' ? false : true,
        },
        series: [
          {
            name: '',
            type: 'pie',
            radius: ['40%', '80%'],
            data: props.performancePie,
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)',
              },
            },
          },
        ],
      });
    },
    { deep: true },
  );
</script>
