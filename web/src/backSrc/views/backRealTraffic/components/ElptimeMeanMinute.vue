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
    ELPTIME_MEAN_MINUTE:{
      type: Object,
      default: () => {}
    },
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
        trigger: 'axis',
        formatter: function(params) {
          var result = ''
          var dotHtml = `<span style="display:inline-block;margin-right:5px;border-radius:10px;width:10px;height:10px;background-color:${props.options.color}"></span>`
          result += `${params[0].axisValue}</br>
                    ${dotHtml}${props.options.identification||'数量'}
                    <span style="margin-left:20px;font-weight:700;">
                      ${params[0].data}${props.options.company||''}
                    </span>
          `
          return result
        }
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
        data: props.ELPTIME_MEAN_MINUTE.keys,
        axisTick: {
          show:false
        },
        axisLine: {
          show: false, //隐藏X轴
        },
      },
      yAxis: {
        type: 'value',
        axisLabel: {
          formatter: props.options.type == "time" ? '{value} ms' : '{value}'
        }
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
          data:props.ELPTIME_MEAN_MINUTE.values
        },
      ]
    });
  }
  // 近2min pv 趋势数据
  let chartDataSUCC_COUNT = new Array(30).fill(0);
  let xAxisData = [];
  var n = true; //用来判断是否是第一次进入
  watch(()=>props.ELPTIME_MEAN_MINUTE,(curVal: number, oldVal: number)=>{
    if (n) {
      chartDataSUCC_COUNT = props.ELPTIME_MEAN_MINUTE.values// 初始值
      xAxisData = props.ELPTIME_MEAN_MINUTE.keys
      n = false;
      setOptionsData();
    }else{
      if(props.ELPTIME_MEAN_MINUTE.keys[0] != xAxisData[xAxisData.length-1]){ //判断这次返回的数据时间和上次返回的数据时间是否一样
        chartDataSUCC_COUNT.shift();
        chartDataSUCC_COUNT.push(...props.ELPTIME_MEAN_MINUTE.values);

        xAxisData.shift();
        xAxisData.push(...props.ELPTIME_MEAN_MINUTE.keys);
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
