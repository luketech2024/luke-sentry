<!--接口请求量/接口成功率-->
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
    barData:{
      type: Object,
      default: () => {}
    },
    lineData:{
      type: Object,
      default: () => {}
    },
    complete:Boolean,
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
          var result = setResult(params);
          return result
        }
      },
      legend: {
        data: props.options.headerList,
        right: 10,
        itemWidth:15,
        itemHeight:1,
        lineStyle:{
          width:2,
        },
        itemStyle:{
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
        data: props.barData.keys,
        axisTick: {
          show:false
        },
        axisLine: {
          show: false, //隐藏X轴
        },
      },
      yAxis: [
        {
          type: 'value',
          splitLine: {
            show: false
          }
        },
        {
          type: 'value',
          min: 0,
          max: 100,
          interval: 20,
          axisLabel: {
            formatter: '{value} %'
          }
        },
      ],
      series: [
        {
          name:props.options.headerList[1],
          type:'line',
          symbol:'circle',//拐点设置为实心
          symbolSize:8,//拐点大小
          animation:true,//false: hover圆点不缩放 .true:hover圆点默认缩放
          lineStyle:{
            normal:{
              color:props.options.lineColor,//折线的颜色
              width:'3'//折线粗细
            }
          },
          itemStyle:{
            normal:{
              color:props.options.lineColor,//拐点颜色
              borderColor:'#FFF',//拐点边框颜色
              borderWidth:2//拐点边框大小
            },
          },
          data:props.lineData.values,
          yAxisIndex: 1,
        },
        {
          name: props.options.headerList[0],
          type: 'bar',
          barWidth: '35%',
          itemStyle: {
            normal: {
              color: props.options.barColor
            }
          },
          data:props.barData.values
        },
      ]
    });
  };
  
  const setResult = (params)=>{
    var element = ''; 
    var dotHtml1 = `<span style="display:inline-block;margin-right:5px;border-radius:10px;width:10px;height:10px;background-color:${props.options?.barColor}"></span>`
    var dotHtml2 = `<span style="display:inline-block;margin-right:5px;border-radius:10px;width:10px;height:10px;background-color:${props.options?.lineColor}"></span>`
    for(var i = 0; i < params.length; i++){
      if(i == 0){
        element += `${params[0]?.axisValue}</br>`
      }
      if(params[i].seriesType == 'bar'){
        element+=`
                  <div v-if="${params[i]?.data}">
                    ${dotHtml1}${props.options?.headerList[0]}
                    <span style="margin-left:20px;font-weight:700;">
                      ${params[i]?.data}${props.options?.companys[0]||''}
                    </span>  
                  </div>
        `
      }
      if(params[i].seriesType == 'line'){
        element+=`
                  <div v-if="${params[i]?.data}">
                      ${dotHtml2}${props.options?.headerList[1]}
                      <span style="margin-left:20px;font-weight:700;">
                        ${params[i]?.data}${props.options?.companys[1]||''}
                      </span>
                    </div>
        `
      }
    }
    return element;
  }
  // 近2min pv 趋势数据
  let bar = new Array(30).fill(0);
  let line = new Array(30).fill(0);
  let xAxisData = [];
  var n = true; //用来判断是否是第一次进入
  watch(()=>props.complete,(curVal: number, oldVal: number)=>{
    if (n) {
      bar = props.barData.values// 初始值
      xAxisData = props.barData.keys
      line = props.lineData.values// 初始值
      n = false;
      setOptionsData();
    }else{
      if(props.barData.keys[0] != xAxisData[xAxisData.length-1]){ //判断这次返回的数据时间和上次返回的数据时间是否一样
        bar.shift();
        bar.push(...props.barData.values);

        line.shift();
        line.push(...props.lineData.values);

        xAxisData.shift();
        xAxisData.push(props.barData.keys);
      }
    }

    let chartInstance = getInstance();

    chartInstance && chartInstance.setOption({
      xAxis: {
        data: xAxisData,
      },
      series: [
        {
          data: line,
        },
        {
          data: bar,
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
