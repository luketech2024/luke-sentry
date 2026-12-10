<template>
  <div class="chart">
    <div class="times">
      <div class="title" :title="title">{{title}}</div>
      <div class="rightBox">
        <!-- 时间 -->
        <a-range-picker 
          @change="panelChange" 
          v-model:value="value" 
          :ranges="ranges"
          :allowClear="false"
          :placeholder="['开始时间','结束时间']"
          style="width:250px"
        >
          <template #suffixIcon>
            <CalendarOutlined />
          </template>
        </a-range-picker>
        <!-- 下拉框 -->
        <a-dropdown>
          <a class="ant-dropdown-link" @click.prevent>
            <EllipsisOutlined />
          </a>
          <template #overlay>
            <a-menu>
              <a-menu-item>
                <div style="padding:5px 10px" @click="exportBtn">导出</div>
              </a-menu-item>
              <a-menu-item>
                <div style="padding:5px 10px" @click="del">删除</div>
              </a-menu-item> 
            </a-menu>
          </template>
        </a-dropdown>
      </div>
      
    </div>
    <div ref="chartRef" class="chartRef"></div>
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
import { number } from 'vue-types';
  // 使用defineEmits创建名称，接受一个数组
  const emit = defineEmits(['clickChild'])
  const data = reactive({
    beginDate:new Date(),//开始时间
    endDate:new Date(),//结束时间
  })
  const props = defineProps({
    eventType:{
      type: String,
      default: ''
    },
    title:{
      type: String,
      default: ''
    },
    id:{
      type:Number,
    }
  })

  onMounted(()=>{
    panelChange()
  })

  let stime = new Date();
  let etime = new Date();
  const Moment1 = moment();
  stime = formatToDate(new Date().getTime() - 1000 * 60 * 60 * 24 * 30);
  etime = formatToDate(new Date().getTime() - 1000 * 60 * 60 * 24);
  const value = ref<Moment[]>([stime,etime]);
  const ranges = {
    '30天': [moment().subtract(30, 'days'), moment().subtract(1, 'days')], 
    '60天': [moment().subtract(60, 'days'), moment().subtract(1, 'days')],
    '90天': [moment().subtract(90, 'days'), moment().subtract(1, 'days')], 
    '180天': [moment().subtract(180, 'days'), moment().subtract(1, 'days')] };
  // 选择日期
  const panelChange = (date?:Date[])=>{
    if(date && date.length>0){
      stime = new Date(date[0]);
      etime = new Date(date[1]);
    }
    stime = moment(stime).format('yyyy-MM-DD')
    etime = moment(etime).format('yyyy-MM-DD')
    getCustomEvent(stime,etime)
  };
  

  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions,getInstance } = useECharts(chartRef as Ref<HTMLDivElement>);
  
  // 获取图表数据
  const getCustomEvent = (beginDate:Date,endDate:Date)=>{
    // 保存当前展示时间，用于导出时使用
    data.beginDate = beginDate;
    data.endDate = endDate;
    let obj = {
      appName:sessionStorage.getItem('appName'), // 应用名称，必填
      eventType:props.eventType, // 事件类型，必填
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
      
      setOptionsData(xAxisData,seriesData)
    })
  }
  // 图表
  var setOptionsData = (xAxisData,seriesData)=>{
    setOptions({
      tooltip: {
        trigger: 'axis'
      },
      grid: {
        left: '4%',
        right: '8%',
        bottom: '15%',
        top:'15%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: xAxisData
      },
      yAxis: {
        type: 'value'
      },
      series: [
        {
          data: seriesData,
          type: 'bar'
        }
      ]
    });
  }

  // 导出
  function exportBtn(){
    let obj = {
      appName:sessionStorage.getItem('appName'), // 应用名称，必填
      eventType:props.eventType, // 事件类型，必填
      eventDesc:props.title, // 事件描述，必填
      beginDate:data.beginDate, // 开始时间，必填
      endDate:data.endDate// 结束时间，必填
    }
    defHttp.options.requestOptions.isTransformResponse = false;
    customEventExport(obj).then(res=>{
      downloadByData(res,props.title+'.xlsx')
    })
    defHttp.options.requestOptions.isTransformResponse = true;
  }
  // 删除
  function del(){
    emit('delList',props.id)
  }

</script>
<style lang='less' scoped>
.chart{
  width: 100%;
  height: 100%;
  background-color: #fff;
  border-radius: 10px;
  padding:20px;
  .times{
    display: flex;
    align-items: center;
    justify-content: space-between;
    .title{
      font-size: 16px;
      white-space:nowrap;
      overflow:hidden;
      text-overflow:ellipsis;
      padding-right:10px;
    }
    .rightBox{
      display: flex;
      >a{
        margin-left:20px;
        font-weight: 700;
        font-size: 20px;
      }
    }
  }
  .chartRef{
    width: 100%;
    height: 100%;
  }
}
</style>
