<!--接口耗时 警告数量-->
<template>
  <div class="SuccessesNumber">
    <div ref="chartRef" class="chartRef"></div>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive } from 'vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  import { graphic } from 'echarts';

  // 获取父传参
  const props = defineProps({
    data:{
      type: Object,
      default: () => {}
    },
    options:{
      type: Object,
      default: () => {}
    },
  })

  const data = reactive({
    xAxisData:[]
  });

  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions,getInstance } = useECharts(chartRef as Ref<HTMLDivElement>);
  // 图表
  var setOptionsData = ()=>{
    console.log(props.data,'ff')
    setOptions({
      title: {
        text: props.options.text,
        textStyle:{
          fontWeight:'normal'
        }
      },
      tooltip: {
        trigger: 'axis',
        formatter: function(params) {
          var result = ''
          var dotHtml = `<span style="display:inline-block;margin-right:5px;border-radius:10px;width:10px;height:10px;background-color:${props.options.color}"></span>`
          result += `${params[0].axisValue}:00</br>
            ${dotHtml}${props.options.identification?props.options.identification:props.options.type == "time"?'耗时':'数量'}
            <span style="margin-left:20px;font-weight:700;">${params[0].data}${props.options.type == "time"?'ms':''}</span>`
          return result
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top:'20%',
        containLabel: true
      },
      xAxis: [
        {
          type: 'category',
          boundaryGap: false,
          data: props.data.keys?props.data.keys:['00','01','02','03','04','05','06','07','08','09','10','11','12','13','14','15','16','17','18','19','20','21','22','23'],
          axisTick: {
            show:false
          },
          axisLine: {
            show: false, //隐藏X轴
          },
        }
      ],
      yAxis: [
        {
          type: 'value',
          axisLabel: {
            formatter: props.options.type == "time" ? '{value} ms' : '{value}'
          }
        },
      ],
      series: [
        {
          name: '数量',
          type: 'line',
          lineStyle:{
            normal:{
              width:'1'//折线粗细
            }
          },
          data: props.data.values,
          areaStyle: {
            color: new graphic.LinearGradient(0, 0, 0, 1, [{ // 1代表上面
              offset: 0,
              color: props.options.color
            }, {
              offset: 1,
              color: '#fff'
            }]),
          },
          itemStyle: {
            normal: {
              color: props.options.color
            }
          },
        }
      ],
    });
  }
  
  let seriesData = [];
  var n = true; //用来判断是否是第一次进入
  watch(()=>props.data,()=>{
    if (n) {
      seriesData = props.data.values// 初始值
      n = false;
      setOptionsData();
    }else{
      seriesData = props.data.values;
    }
    let chartInstance = getInstance();
    chartInstance && chartInstance.setOption({
      series: [
        {
          data: seriesData,
        },
      ],
    });
  },{deep:true});

  onMounted(()=>{
    setOptionsData();
  })
</script>
<style lang='less' scoped>
.SuccessesNumber{
  height: 100%;
  padding:20px;
  background-color: #fff;
  border-radius: 10px;
  .chartRef{
    width: 100%;
    height: 100%;
  }
}
</style>
