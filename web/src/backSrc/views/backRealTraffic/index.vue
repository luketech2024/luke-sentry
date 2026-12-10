<!--实时流量-->
<template>
  <div class="realTraffic">
    <div class="box">
      <div class="two">
        <Request 
          :SUCC_COUNT="data.SUCC_COUNT" 
          :FAIL_COUNT="data.FAIL_COUNT" 
          :SUCC_COUNT_FAIL_COUNT="data.SUCC_COUNT_FAIL_COUNT"
          :options="{
            text:'实时请求',
            headerList:['接口成功数', '接口异常数']
          }"
        />
      </div>
      <div class="two">
        <div class="one">
          <SuccessesNumber :data="data.column_SUCC_COUNT" :options="{text:'接口成功数',color:'#7F7EFF'}"/>
        </div>
        <div class="one">
          <SuccessesNumber :data="data.column_FAIL_COUNT" :options="{text:'接口异常数',color:'#FF9800'}"/>
        </div>
      </div>
      
    </div>
    <div class="box">
      <div class="two">
        <Interface 
          :barData="data.REQ_COUNT" 
          :lineData="data.SUCC_RATE" 
          :complete="data.REQ_COUNT_SUCC_RATE" 
          :options="{
            text:'接口请求量/接口成功率',
            barColor:'#FF9800',
            lineColor:'#3695FF',
            headerList:['接口请求量','接口成功率'],
            companys:['','%']
          }"
        />
      </div>
      <div class="two">
        <div class="one">
          <SuccessesNumber :data="data.SUCC_RATE_COUNT" :options="{text:'接口成功率',color:'#7F7EFF',identification:'成功率',company:'%'}"/>
        </div>
        <div class="one">
          <TimeConsuming :data="data.ALT_COUNT" :options="{text:'警告数量',color:'#7F7EFF',type:'num'}"/>
        </div>
      </div>
      
    </div>
    <div class="box">
      <div class="two">
        <ElptimeMeanMinute 
          :ELPTIME_MEAN_MINUTE="data.ELPTIME_MEAN_MINUTE"
          :options="{
            text:'接口耗时',
            headerList:['接口耗时'],
            color:'#7F7EFF',
            identification:'耗时',
            type:'time',
            company:'ms'
          }"
        />
      </div>
      <div class="two">
        <div class="one">
          <TimeConsuming :data="data.ELPTIME_MEAN" :options="{text:'接口耗时',color:'#7F7EFF',type:'time'}"/>
        </div>
      </div>
    </div>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive,onBeforeUnmount } from 'vue';
  import Request from './components/Request.vue';
  import SuccessesNumber from './components/SuccessesNumber.vue';
  import Interface from './components/Interface.vue';
  import TimeConsuming from './components/TimeConsuming.vue';
  import ElptimeMeanMinute from "./components/ElptimeMeanMinute.vue";
  import {ApiIndexQuery} from '/@/api/realTraffic/appList.ts';
  import moment, { Moment } from 'moment';
  const data = reactive({
    timer:null,//定时器
    SUCC_COUNT_FAIL_COUNT:true,//判断成功和异常是否都调用完成
    REQ_COUNT_SUCC_RATE:true,//判断成功总量和成功率是否都调用完成
    SUCC_COUNT:{//折线图成功量
      keys:[],
      values:[]
    },
    FAIL_COUNT:{//折线图失败量
      keys:[],
      values:[]
    },
    column_SUCC_COUNT:{//柱状图成功量
      keys:[],
      values:[]
    },
    column_FAIL_COUNT:{//柱状图失败量
      keys:[],
      values:[]
    },
    REQ_COUNT:{//成功总量
      keys:[],
      values:[]
    },
    SUCC_RATE:{//成功率
      keys:[],
      values:[]
    },
    SUCC_RATE_COUNT:{//成功率-小时
      keys:[],
      values:[]
    },
    ELPTIME_MEAN:{//接口耗时
      keys:[],
      values:[]
    },
    ALT_COUNT:{//警告数量
      keys:[],
      values:[]
    },
    ELPTIME_MEAN_MINUTE:{//接口耗时-分钟
      keys:[],
      values:[]
    }
    
  })
  // 获取信息 //indexItem-指标项 dataKey-data中对应的key值 unit-时间分组单位 type-按天或分钟 num-当接口报错时默认展示条数
  const getApiIndexQuery = async (indexItem,dataKey,unit,type,num)=>{ 
    const Moment1 = moment();
    let beginDate = ''
    let endDate = ''
    if(type == 'day'){
      let yyyy_MM_DD = moment(Moment1).format('yyyy-MM-DD');
      if(num == 24){
        beginDate = yyyy_MM_DD + ' 00:00:00'
        endDate = yyyy_MM_DD + ' 23:59:59'
      }else if(num == 1){
        beginDate = moment(Moment1 - 3600000).format('yyyy-MM-DD HH:mm') + ':00'
        endDate = moment(Moment1).format('yyyy-MM-DD HH:mm') + ':00'
      }
    }else{
      // 获取当前时间到前errorNum分钟的时间
      beginDate = moment(Moment1 - num * 60000).format('yyyy-MM-DD HH:mm') + ':00'
      endDate = moment(Moment1).format('yyyy-MM-DD HH:mm') + ':00'

      // beginDate = '2022-04-25 10:30:33'
      // endDate = '2022-04-25 11:00:33'
    }
    let obj = {
      apiName:sessionStorage.getItem('apiName'), // 应用接口
      appName:sessionStorage.getItem('appName'), // 应用名
      duration:{
          beginDate, // 开始时间，格式：yyyy-MM-dd HH:mm:ss
          endDate, // 结束时间，格式：yyyy-MM-dd HH:mm:ss
          num:1,  // 时间分组，数值
          unit, // 时间分组单位：MINUTE-分钟，HOUR-小时，DAY-天
      },
      indexItem,// 指标项：REQ_COUNT-总请求量, SUCC_COUNT-成功量, FAIL_COUNT-失败量, ELPTIME_MEAN-平均耗时, ALT_COUNT-告警数量 SUCC_RATE-成功率
    }
    return await ApiIndexQuery(obj).then((res)=>{
      data[dataKey].keys = [];
      data[dataKey].values = [];
      // 设置X轴
      for(var i = 0; i < num; i++){
        if(type == 'day'){
          data[dataKey].keys = ['00','01','02','03','04','05','06','07','08','09','10','11','12','13','14','15','16','17','18','19','20','21','22','23'];
        }else{
          var time = moment(Moment1 - num * 60000 + (i * 60000)).format('HH:mm');
          data[dataKey].keys.push(time);
        }
        data[dataKey].values.push('0');
      }
      // 将返回的key值和value格式化
      for(var k in res){
        // 拆分value值
        let value = res[k].split('.')[0];
        // 拆分key值
        if(type == 'day'){
          var key = k.slice(11,13);
        }else{
          var key = k.slice(11,16);
        }
        
        if(data[dataKey].keys.indexOf(key) != -1){
          data[dataKey].values[data[dataKey].keys.indexOf(key)] = value;
        }
      }
      return true;
    }).catch((err)=>{
      clearInterval(data.timer);
      data.timer = null
    })
  }


  const fn = async ()=>{
    const Moment1 = moment();
    // 按分钟分的
    if(moment(Moment1).format('ss') == '05'){ //判断时间是否是整分钟(晚5秒调防止数据延时)
      callDouble(1);
    }
    // 按小时分的
    if(moment(Moment1).format('mm:ss') == '00:05'){ //判断时间是否是整点(晚5秒调防止数据延时)
      callSingle(24);
    }
  }
  onMounted(async ()=>{
    callDouble(30);
    callSingle(24);

    if (data.timer) clearInterval(data.timer);
    data.timer = setInterval(() => {
      fn();
    }, 1000);
  });

  // 调用函数(两种属性图表)
  const callDouble = async (time)=>{
    // SUCC_COUNT-成功量 分钟
    await getApiIndexQuery('SUCC_COUNT','SUCC_COUNT','MINUTE','',time);
    // FAIL_COUNT--失败量 分钟
    await getApiIndexQuery('FAIL_COUNT','FAIL_COUNT','MINUTE','',time);
    data.SUCC_COUNT_FAIL_COUNT = !data.SUCC_COUNT_FAIL_COUNT;
    // REQ_COUNT 成功总量
    await getApiIndexQuery('REQ_COUNT','REQ_COUNT','MINUTE','',time);
    // SUCC_RATE 成功率
    await getApiIndexQuery('SUCC_RATE','SUCC_RATE','MINUTE','',time);
    data.REQ_COUNT_SUCC_RATE = !data.REQ_COUNT_SUCC_RATE;
    // ELPTIME_MEAN_MINUTE 接口耗时-分钟
    await getApiIndexQuery('ELPTIME_MEAN','ELPTIME_MEAN_MINUTE','MINUTE','',time);
  }
  // 调用函数(一种属性图表)
  const callSingle = async (time)=>{
    // SUCC_COUNT-成功量 小时 天
    getApiIndexQuery('SUCC_COUNT','column_SUCC_COUNT','HOUR','day',time);
    // SUCC_COUNT-失败量 小时 天
    getApiIndexQuery('FAIL_COUNT','column_FAIL_COUNT','HOUR','day',time);
    // ELPTIME_MEAN 接口耗时
    getApiIndexQuery('ELPTIME_MEAN','ELPTIME_MEAN','HOUR','day',time);
    // ALT_COUNT 警告数量
    getApiIndexQuery('ALT_COUNT','ALT_COUNT','HOUR','day',time);
    //SUCC_RATE_COUNT 接口成功率
    getApiIndexQuery('SUCC_RATE','SUCC_RATE_COUNT','HOUR','day',time);
  }
  
 

  // 离开页面关闭定时器
  onBeforeUnmount(()=>{
    clearInterval(data.timer);
    data.timer = null
  });
</script>
<style lang='less'>
.realTraffic{
  width: 100%;
  .box{
    height: 300px;
    display: flex;
    
    .two{
      padding:5px 5px;
      flex:2;
      height: 300px;
      display: flex;
      .one{
        flex:1;
        &:nth-child(2){
          padding-left:10px;
        }
      }
    }
  }
}
</style>







<!-- // const arr = {}
// const arr1 = {
//   "2022-05-19 00:00:00": "3.00",
//   "2022-05-19 01:00:00": "4.00",
//   "2022-05-19 02:00:00": "5.00",
//   "2022-05-19 03:00:00": "2.00",
//   "2022-05-19 04:00:00": "5.00",
//   "2022-05-19 05:00:00": "3.00",
//   "2022-05-19 06:00:00": "1.00",
//   "2022-05-19 07:00:00": "6.00",
//   "2022-05-19 08:00:00": "7.00",
//   "2022-05-19 09:00:00": "3.00",
//   "2022-05-19 10:00:00": "9.00",
//   "2022-05-19 11:00:00": "44.00",
//   "2022-05-19 12:00:00": "5.00",
//   "2022-05-19 13:00:00": "6.00",
//   "2022-05-19 14:00:00": "86.00",
//   "2022-05-19 15:00:00": "34.00",
//   "2022-05-19 16:00:00": "54.00",
//   "2022-05-19 17:00:00": "32.00",
//   "2022-05-19 18:00:00": "23.00",
//   "2022-05-19 19:00:00": "34.00",
//   "2022-05-19 20:00:00": "56.00",
//   "2022-05-19 21:00:00": "34.00",
//   "2022-05-19 22:00:00": "43.00",
//   "2022-05-19 23:00:00": "22.00",
// }
// const fn1 = ()=>{
//   getApiIndexQuery('SUCC_COUNT','column_SUCC_COUNT','HOUR','day',24);
//     // SUCC_COUNT-失败量 小时 天
//     getApiIndexQuery('FAIL_COUNT','column_FAIL_COUNT','HOUR','day',24);
//     // ELPTIME_MEAN 接口耗时
//     getApiIndexQuery('ELPTIME_MEAN','ELPTIME_MEAN','HOUR','day',24);
//     // ALT_COUNT 警告数量
//     getApiIndexQuery('ALT_COUNT','ALT_COUNT','HOUR','day',24);
// }
// var i = -1000;
// for(let k in arr1){
//   i+=5000
//   setTimeout(() => {
//     arr[k] = arr1[k];
//   }, i);
// } -->
