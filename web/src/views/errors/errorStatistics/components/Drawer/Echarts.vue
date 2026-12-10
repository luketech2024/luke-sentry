<template>
  <div class="Echarts">
    <div ref="error" class="error"></div>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive } from 'vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  const myEmit = defineEmits(["setData60"])
  // 获取父传参
  const props = defineProps({
    res:{
      type: Object,
      default: () => {}
    }
  })
  const data = reactive({
    xAxisData:[]
  });

  const error = ref<HTMLDivElement | null>(null);
  var myChart = useECharts(error as Ref<HTMLDivElement>);
  // 图表
  var setOptionsData = (res)=>{
    myChart.setOptions({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '0%',
        top:'15%',
        containLabel: true
      },
      xAxis: [
        {
          type: 'category',
          data: data.xAxisData,
          axisTick: {
            alignWithLabel: true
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
          name: '发生次数',
          type: 'bar',
          barWidth: '60%',
          data: res.dataRes,
          itemStyle: {
            normal: {
              color: '#FF9800'
            }
          },
        }
      ],
    });
    if(props.res.type == 'hour'){ //小时
      myChart.on('click', function(params) {
        setMinute(params.name);
        myEmit('setData60',params.dataIndex)
      });
    }
  }
  // 获取分钟
  const setMinute = (hour:number|string)=>{
    let arr = [];
    let h = hour > 9 ? hour : '0'+ hour;
    for(var i = 0; i < 60; i++){
      if(i < 10){
        arr.push(h+':0'+i)
      }else{
        arr.push(h+':'+i)
      }
    }
    return arr;
  }
  
  watch(()=>props.res,()=>{
    if(props.res.type == 'hour'){ //小时
      data.xAxisData = ['00','01','02','03','04','05','06','07','08','09','10','11','12','13','14','15','16','17','18','19','20','21','22','23'];
    }else if(props.res.type == 'minute'){ //分钟
      if(typeof props.res.date == 'number'){ //判断是否有选中的时间
        data.xAxisData = setMinute(props.res.date)
      }else{
        data.xAxisData = setMinute(new Date().getHours())
      }
    }
    setOptionsData(props.res);
  },{deep:true});
  onMounted(()=>{
  })
</script>
<style lang='less' scoped>
.Echarts{
  .error{
    width: 320px;
    height: 100px;
  }
}
</style>
