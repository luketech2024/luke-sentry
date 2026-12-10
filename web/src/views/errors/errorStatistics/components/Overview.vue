<!--概览-->
<template>
  <div class="overview_box">
   <!-- 头部柱状图 -->
    <div class="overview_date_charts">
      <div class="overview_date">
        <div class="day">时间范围：{{ data.dateDay }}天</div>
        <div>
          <a-range-picker 
            @change="panelChange" 
            v-model:value="value" 
            :ranges="ranges"
            :disabled-date="disabledDate"
            :placeholder="['开始时间','结束时间']"
          >
            <template #suffixIcon>
              <CalendarOutlined />
            </template>
          </a-range-picker>
        </div>
      </div>
      <div ref="chartRef" class="chartBox" ></div>
    </div>
    <!-- 列表 -->
    <!-- <div class="overview_list">
      <OverviewList :errorData='data.frequencyError'/>
      <OverviewList :errorData='data.newError'/>
    </div> -->
    <div>
      <ErrorList/>
    </div>
  </div>
</template>
<script lang="ts" setup>
  import { CalendarOutlined } from '@ant-design/icons-vue';
  import { onMounted, ref, Ref,reactive } from 'vue';
  import { formatSeconds,getdiffdate,formatToDate } from '/@/utils/dateUtil.ts';
  import { useECharts } from '/@/hooks/web/useECharts';
  import moment, { Moment } from 'moment';
  import { notification } from 'ant-design-vue';
  import OverviewList from './OverviewList.vue';
  import {IndexQuery} from '/@/api/realTraffic/appList.ts';
  import {highJsError} from '/@/api/error/errorStatistics/errorStatistics.ts'
  import ErrorList from './ErrorList.vue'

  const data = reactive({
    bottomData:[],// 图表底部时间数据
    seriesData:[],// 图表时间对应数据
    dateDay:'30',// 时间天数
    frequencyError:{//高频错误
      columns:['frequencyError','frequency','influenceNum'],//表头
      listData:[], //列表数据
      pageSize:7,//最多每页显示条数
    },
    newError:{// 最新错误
      columns:['newError','frequency','influenceNum'],//表头
      listData:[], //列表数据
      pageSize:7,//最多每页显示条数
    },
  })
  const Moment1 = moment();
  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions } = useECharts(chartRef as Ref<HTMLDivElement>);
  const value = ref<Moment[]>([]);
  const ranges = {'30天': [moment().subtract(29, 'days'), moment()], '60天': [moment().subtract(59, 'days'), moment()], '180天': [moment().subtract(179, 'days'), moment()] };
  // 图表
  const setOptionsData = ()=>{
    setOptions({
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        }
      },
      grid: {
        left: '1%',
        right: '1%',
        bottom: '0%',
        containLabel: true
      },
      xAxis: [
        {
          type: 'category',
          data: data.bottomData,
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
          data: data.seriesData,
          itemStyle: {
            normal: {
              color: '#FF9800'
            }
          },
        }
      ]
    });
  }
  // 当前时间和30天前时间之间所有的时间
  const se30 = getdiffdate(formatToDate(new Date().getTime() - 1000 * 60 * 60 * 24 * 29),formatToDate(new Date().getTime()));
  // 选择日期
  const panelChange = (date)=>{
    let stime = new Date(date[0]);
    let etime = new Date(date[1]);
    if(stime == 'Invalid Date' && etime == 'Invalid Date'){
      data.dateDay = '30';
      // 默认图表底部时间数组 一个月
      data.bottomData = se30;
      getIndexQuery();
      return;
    }else if(formatSeconds(etime-stime + 60 * 60 * 24 * 1000,'day') < 2){ // 最少选择两天
      notification.error({
        message: '错误',
        description:'时间范围最少选择2天',
      });
      return;
    }else{
      // 获取天数
      data.dateDay = formatSeconds(etime-stime + 60 * 60 * 24 * 1000,'day');
      // 获取图表底部时间数组
      data.bottomData = getdiffdate(formatToDate(stime),formatToDate(etime));
    }
    // 重置图表
    stime = moment(stime).format('yyyy-MM-DD')+' 00:00:00';
    etime = moment(new Date(etime).getTime() + 24*3600000).format('yyyy-MM-DD')+' 00:00:00';
    getIndexQuery(stime,etime);
  };
  // 不可选日期
  const disabledDate = (current: Moment) => {
    return current && current > moment().endOf('day');
  };
  // 调用柱状图数据接口
  const getIndexQuery = (beginDate,endDate)=>{
    beginDate = beginDate || moment(Moment1-29*24*3600000).format('yyyy-MM-DD')+' 00:00:00'; // 开始时间，格式：yyyy-MM-dd HH:mm:ss
    endDate = endDate || moment(Moment1 + 24*3600000).format('yyyy-MM-DD')+' 00:00:00'; // 结束时间，格式：yyyy-MM-dd HH:mm:ss
    
    let obj = {
      appName:sessionStorage.getItem('appName'), // 应用名
      duration:{
        beginDate,
        endDate,
        num:1,  // 时间分组，数值
        unit:'DAY', // 时间分组单位：MINUTE-分钟，HOUR-小时，DAY-天
      },
      indexItem:'JS_ERROR_COUNT'
    }
    IndexQuery(obj).then((res)=>{
      data.seriesData = [];
      // 将返回的key值和value格式化
      for(var k in res){
        // 拆分value值
        let value = res[k].split('.')[0];
        // 拆分key值
        var key = k.slice(0,10);
        if(data.bottomData.indexOf(key) != -1){
          data.seriesData.push(value)
        }else{
          data.seriesData.push(0)
        }
      }
      
      setOptionsData();
    }).catch((err)=>{
      console.log(err)
    })
  }
    // 高频错误列表
  // const GethighJsError = ()=>{
  //   let obj = {
  //     appName:"pay-h5", // 应用名
  //     beginDateTime:"2022-05-25",  // 指定开始日期：yyyy-MM-dd
  //     endDataTime:"2022-05-26" // 指定结束日期：yyyy-MM-dd
  //   }
  //   data.frequencyError.listData = [];
  //   highJsError(obj).then((res)=>{
  //     if(Array.isArray(res)){
  //       res.forEach((item,index)=>{
  //         // 判断设备出现次数（没有不返回）
  //         let frequency = {
  //           android: 0,
  //           ios: 0,
  //           window: 0
  //         } 
  //         for(let k in item.osTop){
  //           if(~k.indexOf('Android')){
  //             frequency.android = item.osTop[k];
  //           }else if(~k.indexOf('iOS')){
  //             frequency.ios = item.osTop[k];    
  //           }else if(~k.indexOf('win')){
  //             frequency.window = item.osTop[k];
  //           }
  //         }
  //         // 添加到数组
  //         data.frequencyError.listData.push({
  //           key: index,//下标
  //           frequencyError: {
  //             customizeError:item.message, //错误
  //             reason:'网络开小差了，稍后再试吧网络开小差了，稍后再试吧',
  //           },
  //           frequency, //设备出现次数
  //           influenceNum: item.peopleNum, //影响人数
  //         })
  //       })
  //     }
  //   })
  // }
  onMounted(() => {
    // 默认图表底部时间数组 一个月
    data.bottomData = se30;
    getIndexQuery();
    // -------列表数据--------
    // 获取高频错误列表
    // GethighJsError();
    // 最新错误
    data.newError.listData = [
      {
        key: '1',
        newError: {
          customizeError:'CustomizeErrorCustomizeErrorCustomizeErrorCustomizeErrorCustomizeErrorCustomizeErrorCustomizeErrorCustomizeErrorCustomizeErrorCustomizeError',
          reason:'网络开小差了，稍后再试吧网络开小差了，稍后再试吧网络开小差了，稍后再试吧网络开小差了，稍后再试吧网络开小差了，稍后再试吧网络开小差了，稍后再试吧',
          timeDay:'20天前',
          time:'2022-03-03 00:45:01 ~ 22:44:43'
        },
        frequency: {
          android:456,
          ios:123,
          window:789,
        },
        influenceNum: '10001',
      },
    ];
    // ------列表数据结束------
  });

</script>
<style lang="less" scoped>
.overview_box{
  .overview_date_charts{
    padding-bottom:20px;
    .overview_date{
      margin:0 1%;
      display: flex;
      justify-content: space-between;
      .day{
        font-size: 18px;
      }
    }
    .chartBox{
      width: 100%;
      height: 200px;
    }
  }
  .overview_list{
    background:#F0F2F5;
    padding-top:10px;
    display:flex;
    justify-content:space-between;
  }
}

</style>
