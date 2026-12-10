<template>
  <div class="chart">
    <a-modal v-model:visible="data.visible" :title="data.record.eventDesc" :footer='null' :centered="true" width="1000px">
      <div class="modal_centent">
        <div ref="chartRef" class="chartRef"></div>
      </div>
    </a-modal>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive,defineEmits } from 'vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  import { CalendarOutlined,EllipsisOutlined } from '@ant-design/icons-vue';
  import {downloadByData} from '/@/utils/file/download'
  import moment, { Moment } from 'moment';
  import { customEvent,customEventExport } from '/@/api/buryingPoint/pointQuery'
  import { formatSeconds,getdiffdate,formatToDate } from '/@/utils/dateUtil';
  import { defHttp } from '/@/utils/http/axios';
  import { number, object } from 'vue-types';
  // 使用defineEmits创建名称，接受一个数组
  const emit = defineEmits(['clickChild'])
  
  const data = reactive({
    visible:false,
    record:{},//row
  })

  const props = defineProps({
    parameter:{
      type:Object
    },
    showPUV:{
      type:Boolean
    }
  })

  // 打开弹窗
  const showVisible = (record:object)=>{
    data.record = record;
    data.visible = true;
    getCustomEvent('pv');
    getCustomEvent('uv');
    if(props.showPUV) getCustomEvent('puv');
  }
  defineExpose({showVisible})

  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions,getInstance } = useECharts(chartRef as Ref<HTMLDivElement>);
  let seriesObj = {
    pv:[],
    uv:[],
    puv:[]
  }
  // 获取图表数据
  const getCustomEvent = (statisticType)=>{
    let beginDate = props.parameter.beginDate;
    let endDate = props.parameter.endDate;
    let obj = {
      statisticType,
      appName:sessionStorage.getItem('appName'), // 应用名称，必填
      eventType:data.record.eventType, // 事件类型，必填
      // beginDate, // 开始时间，必填
      // endDate// 结束时间，必填
      beginDate:beginDate+' 00:00:00',
      endDate:endDate+' 23:59:59',
    }
    customEvent(obj).then(res=>{
      let xAxisData:string[] = []
      // 将返回的数据对象修改成数组
      if(JSON.stringify(res) == '{}'){
        xAxisData = getdiffdate(beginDate,endDate);
      }else{
        xAxisData = Object.keys(res);
      }
      let seriesData = Object.values(res);
      seriesObj[statisticType] = seriesData;
      setOptionsData(xAxisData,seriesData)
    })
  }
  
  // 图表
  var setOptionsData = (xAxisData,seriesData)=>{
    let series = [
      {
        name: 'PV',
        type: 'line',
        data: seriesObj.pv,
        itemStyle:{normal: {color: "#5B9BD5",lineStyle: {color: "#5B9BD5"}}},
        label: getLabel("#5B9BD5")
      },
      {
        name: 'UV',
        type: 'line',
        data: seriesObj.uv,
        itemStyle:{normal: {color: "#ED7D31",lineStyle: {color: "#ED7D31"}}},
        label: getLabel("#ED7D31")
      }
    ]
    if(props.showPUV){
      series.push({
        name: 'PUV',
        type: 'line',
        data: seriesObj.puv,
        itemStyle:{normal: {color: "#A5A5A5",lineStyle: {color: "#A5A5A5"}}},
        label: getLabel('#A5A5A5')
      })
    }
    setOptions({
      tooltip: {
        trigger: 'axis'
      },
      legend: {
        bottom:'0',
        data: ['PV', 'UV', 'PUV']
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '20%',
        top:'12%',
        containLabel: true
      },
      toolbox: {
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: xAxisData,
        offset:20
      },
      yAxis: {
        type: 'value',
        offset:20
      },
      series:series
    });
  }

  function getLabel(color:string){
    return {
      show: true,
      position:'top',
      distance: -28,
      color,
      formatter: function(value){
        if(parseInt(value.data) == 0) return ''
        if(value.dataIndex % 2 != 0){
            return '\n\n\n' + parseInt(value.data);
        }else{
            return parseInt(value.data) + '\n\n\n';
        }
      },
      fontSize: 12,
    }
  }
  

</script>
<style lang='less' scoped>
.chart{
  
}
.modal_centent{
  width: 1000px;
  height: 350px;
  padding:20px;
}
.chartRef{
  width: 960px;
  height: 310px;
}
</style>
