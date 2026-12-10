<!--列表中echarts-->
<template>
  <div ref="errorErend" class="errorErend"></div>
</template>
<script setup lang="ts">
  import { reactive,onMounted,PropType,ref,watch  } from 'vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  // 获取父传参
  const props = defineProps({
    errorErend:{
      type: Array,
      default: () => []
    }
  })
  const errorErend = ref<HTMLDivElement | null>(null);
  const { setOptions } = useECharts(errorErend as Ref<HTMLDivElement>);
  // 图表
  var setOptionsData = ()=>{
    setOptions({
      xAxis: {
        type: 'category',
        data: [],
        show:false,
      },
      yAxis: {
        type: 'value',
        show:false,
      },
      series: [
        {
          data: props.errorErend,
          type: 'bar',
          itemStyle: {
            normal: {
              color: '#8F909A'
            }
          },
        },
      ]
    });
  }
  
  onMounted(()=>{
    setOptionsData();
  })
</script>

<style lang="less" scoped>
  .errorErend{
    width: 200px;
    height: 60px;
    margin-left: -30px;
  }
</style>
