<!--实时请求-->
<template>
  <div class="request">
    <div ref="chartRef" class="chartBox" ></div>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive } from 'vue';
  import { useECharts } from '/@/hooks/web/useECharts';

  // 获取父传参
  const props = defineProps({
    SUCC_COUNT:{
      type: Object,
      default: () => {}
    },
    FAIL_COUNT:{
      type: Object,
      default: () => {}
    },
    SUCC_COUNT_FAIL_COUNT:Boolean,
    options:{
      type: Object,
      default: () => {}
    },
  })

  const data = reactive({
    dateList:[],//时间列表
  })
  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions,getInstance } = useECharts(chartRef as Ref<HTMLDivElement>);
  // 图表
  const setOptionsData = ()=>{
    setOptions({
      title: {
        text: props.options.text,
        textStyle:{
          fontWeight:'normal'
        }
      },
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        data: props.options.headerList,
        right: 10,
        itemWidth:15,
        itemHeight:1,
        lineStyle:{
          width:2
        },
        itemStyle:{
          color:'rgba(0,0,0,0)',
          borderColor:'rgba(0,0,0,0)'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top:'20%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: props.SUCC_COUNT.keys,
        axisTick: {
          show:false
        },
        axisLine: {
          show: false, //隐藏X轴
        },
      },
      yAxis: {
        type: 'value',
      },
      series: [
        {
          name:props.options.headerList[0],
          type:'line',
          symbol:'circle',//拐点设置为实心
          symbolSize:8,//拐点大小
          animation:true,//false: hover圆点不缩放 .true:hover圆点默认缩放
          lineStyle:{
            normal:{
              color:'#7A79FF',//折线的颜色
              width:'3'//折线粗细
            }
          },
          itemStyle:{
            normal:{
              color:'#7A79FF',//拐点颜色
              borderColor:'#FFF',//拐点边框颜色
              borderWidth:2//拐点边框大小
            },
          },
          data:props.SUCC_COUNT.values
        },
        {
          name: props.options.headerList[1],
          type: 'line',
          symbol:'circle',//拐点设置为实心
          symbolSize:8,//拐点大小
          animation:true,//false: hover圆点不缩放 .true:hover圆点默认缩放
          lineStyle:{
            normal:{
              color:'#FF9800',//折线的颜色
              width:'3'//折线粗细
            }
          },
          itemStyle:{
            normal:{
              color:'#FF9800',//拐点颜色
              borderColor:'#FFF',//拐点边框颜色
              borderWidth:2//拐点边框大小
            },
          },
          data:props.FAIL_COUNT.values
        },
      ]
    });
  }
  // 近2min pv 趋势数据
  let chartDataSUCC_COUNT = new Array(30).fill(0);
  let chartDataFAIL_COUNT = new Array(30).fill(0);
  let xAxisData = [];
  var n = true; //用来判断是否是第一次进入
  watch(()=>props.SUCC_COUNT_FAIL_COUNT,(curVal: number, oldVal: number)=>{
    if (n) {
      chartDataSUCC_COUNT = props.SUCC_COUNT.values// 初始值
      xAxisData = props.SUCC_COUNT.keys
      chartDataFAIL_COUNT = props.FAIL_COUNT.values// 初始值
      n = false;
      setOptionsData();
    }else{
      if(props.SUCC_COUNT.keys[0] != xAxisData[xAxisData.length-1]){ //判断这次返回的数据时间和上次返回的数据时间是否一样
        chartDataSUCC_COUNT.shift();
        chartDataSUCC_COUNT.push(...props.SUCC_COUNT.values);

        chartDataFAIL_COUNT.shift();
        chartDataFAIL_COUNT.push(...props.FAIL_COUNT.values);

        xAxisData.shift();
        xAxisData.push(...props.SUCC_COUNT.keys);
      }
    }
    let chartInstance = getInstance();

    chartInstance && chartInstance.setOption({
      xAxis: {
        data: xAxisData,
      },
      series: [
        {
          data: chartDataSUCC_COUNT,
        },
        {
          data: chartDataFAIL_COUNT,
        },
      ],
    });
  },{deep:true});


  onMounted(()=>{
    setOptionsData();
  })
</script>
<style lang='less'>
.request{
  width: 100%;
  height: 100%;
  padding:20px;
  background-color: #fff;
  border-radius: 10px;
  .chartBox{
    width: 100%;
    height: 100%;
  }
}

</style>
