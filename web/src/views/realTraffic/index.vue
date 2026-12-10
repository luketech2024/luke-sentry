<!--实时流量-->
<template>
  <div class="realTraffic">
    <div class="box">
      <div class="two">
        <!-- pv/uv -->
        <Request 
          :SUCC_COUNT="data.left_PV" 
          :FAIL_COUNT="data.left_UV" 
          :SUCC_COUNT_FAIL_COUNT="data.left_PV_left_UV"
          :options="{
            text:'PV/UV',
            headerList:['PV', 'UV']
          }"
        />
      </div>
      <!-- pv -->
      <div class="one">
        <SuccessesNumber :data="data.right_PV" :options="{text:'PV',color:'#7F7EFF'}"/>
      </div>
      <!-- uv -->
      <div class="one">
        <SuccessesNumber :data="data.right_UV" :options="{text:'UV',color:'#FF9800'}"/>
      </div>
    </div>
    <div class="box">
      <!-- 接口请求量/接口成功率 -->
      <div class="two">
        <Interface 
          :barData="data.left_COUNT" 
          :lineData="data.left_SUCC_RATE" 
          :complete="data.left_COUNT_left_SUCC_RATE" 
          :options="{
            text:'接口请求量/接口成功率',
            barColor:'#3695FF',
            lineColor:'#FF9800',
            headerList:['接口请求量','接口成功率'],
            companys:['','%']
          }"
        />
      </div>
      <!-- 接口请求量 -->
      <div class="one">
        <SuccessesNumber :data="data.right_COUNT" :options="{text:'接口请求量',color:'#3695FF'}"/>
      </div>
      <!-- 接口成功率 -->
      <div class="one">
        <SuccessesNumber :data="data.right_SUCC_RATE" :options="{text:'接口成功率',color:'#FF9800',company:'%',identification:'成功率'}"/>
      </div>
    </div>
    <div class="box">
      <!-- 静态资源错误量/代码执行异常率 -->
      <div class="two">
        <Request 
          :SUCC_COUNT="data.left_RS_ERROR_COUNT" 
          :FAIL_COUNT="data.left_JS_ERROR_COUNT" 
          :SUCC_COUNT_FAIL_COUNT="data.left_RS_ERROR_COUNT_left_JS_ERROR_COUNT"
          :options="{
            text:'静态资源错误量/代码执行异常量',
            headerList:['静态资源错误量','代码执行异常量']
          }"
        />
      </div>
      <!-- 静态资源错误量 -->
      <div class="one">
        <SuccessesNumber :data="data.right_RS_ERROR_COUNT" :options="{text:'静态资源错误量',color:'#7F7EFF'}"/>
      </div>
      <!-- 代码执行异常量 -->
      <div class="one">
        <SuccessesNumber :data="data.right_JS_ERROR_COUNT" :options="{text:'代码执行异常量',color:'#FF9800'}"/>
      </div>
    </div>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive,onBeforeUnmount } from 'vue';
  import Request from '/@/backSrc/views/backRealTraffic/components/Request.vue';
  import SuccessesNumber from '/@/backSrc/views/backRealTraffic/components/SuccessesNumber.vue';
  import Interface from '/@/backSrc/views/backRealTraffic/components/Interface.vue';
  import TimeConsuming from '/@/backSrc/views/backRealTraffic/components/TimeConsuming.vue';
  import {IndexQuery} from '/@/api/realTraffic/appList.ts';
  import moment, { Moment } from 'moment';
  import useVisibilitychange from '/@/hooks/web/useVisibilitychange'
  const data = reactive({
    timer:null,//定时器
    left_PV_left_UV:true,//判断PV和UV是否都调用完成
    left_COUNT_left_SUCC_RATE:true,//判断成功总量和成功率是否都调用完成
    left_RS_ERROR_COUNT_left_JS_ERROR_COUNT:true,//代码执行异常量JS错误率 是否都调用完成
    left_PV:{//折线图PV
      keys:[],
      values:[]
    },
    left_UV:{//折线图UV
      keys:[],
      values:[]
    },
    right_PV:{//柱状图PV
      keys:[],
      values:[]
    },
    right_UV:{//柱状图UV
      keys:[],
      values:[]
    },
    left_COUNT:{//成功总量
      keys:[],
      values:[]
    },
    left_SUCC_RATE:{//成功率
      keys:[],
      values:[]
    },
    right_COUNT:{//柱状图成功总量
      keys:[],
      values:[]
    },
    right_SUCC_RATE:{//柱状图成功率
      keys:[],
      values:[]
    },
    left_RS_ERROR_COUNT:{//静态资源错误量
      keys:[],
      values:[]
    },
    left_JS_ERROR_COUNT:{//代码执行异常量
      keys:[],
      values:[]
    },
    right_RS_ERROR_COUNT:{//柱状图JS错误量
      keys:[],
      values:[]
    },
    right_JS_ERROR_COUNT:{//柱状图JS错误量
      keys:[],
      values:[]
    },
  })
  // 获取信息 //indexItem-指标项 dataKey-data中对应的key值 unit-时间分组单位 type-按天或分钟 num-当接口报错时默认展示条数
  const getIndexQuery = async (indexItem,dataKey,unit,type,num)=>{ 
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
    }
    let obj = {
      appName:sessionStorage.getItem('appName'), // 应用名
      duration:{
          beginDate, // 开始时间，格式：yyyy-MM-dd HH:mm:ss
          endDate, // 结束时间，格式：yyyy-MM-dd HH:mm:ss
          num:1,  // 时间分组，数值
          unit, // 时间分组单位：MINUTE-分钟，HOUR-小时，DAY-天
      },
      indexItem, /*指标项：
                    PV_COUNT-PV请求总量 
                    UV_COUNT-UV请求总量 
                    API_INVOKE_COUNT-接口请求总量 
                    API_INVOKE_SUCC_RATE-接口请求成功率 
                    API_INVOKE_FAIL-接口请求报错量 
                    API_LOAD_TIME_MEAN-接口平均耗时 
                    JS_ERROR_COUNT-代码执行异常量 
                    RS_ERROR_COUNT-静态资源错误量
                    JS_ERROR_RATE-代码执行异常率
                    */
    }
    return await IndexQuery(obj).then((res)=>{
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
      console.log(err)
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

  // 调用函数(两种属性图表)
  const callDouble = async (time)=>{
    // PV_COUNT-PV 分钟
    await getIndexQuery('PV_COUNT','left_PV','MINUTE','',time);
    // UV_COUNT--UV 分钟
    await getIndexQuery('UV_COUNT','left_UV','MINUTE','',time);
    data.left_PV_left_UV = !data.left_PV_left_UV;
    // API_INVOKE_COUNT 成功总量
    await getIndexQuery('API_INVOKE_COUNT','left_COUNT','MINUTE','',time);
    // API_INVOKE_SUCC_RATE 成功率
    await getIndexQuery('API_INVOKE_SUCC_RATE','left_SUCC_RATE','MINUTE','',time);
    data.left_COUNT_left_SUCC_RATE = !data.left_COUNT_left_SUCC_RATE;
    // RS_ERROR_COUNT 静态资源错误量
    await getIndexQuery('RS_ERROR_COUNT','left_RS_ERROR_COUNT','MINUTE','',time);
    // JS_ERROR_COUNT 代码执行异常量
    await getIndexQuery('JS_ERROR_COUNT','left_JS_ERROR_COUNT','MINUTE','',time);
    data.left_RS_ERROR_COUNT_left_JS_ERROR_COUNT = !data.left_RS_ERROR_COUNT_left_JS_ERROR_COUNT;
  }
  // 调用函数(一种属性图表)
  const callSingle = async (time)=>{
    // PV_COUNT-PV 小时 天
    getIndexQuery('PV_COUNT','right_PV','HOUR','day',time);
    // UV_COUNT-UV 小时 天
    getIndexQuery('UV_COUNT','right_UV','HOUR','day',time);
    // API_INVOKE_COUNT 成功总量
    getIndexQuery('API_INVOKE_COUNT','right_COUNT','HOUR','day',time);
    // API_INVOKE_SUCC_RATE 成功率
    getIndexQuery('API_INVOKE_SUCC_RATE','right_SUCC_RATE','HOUR','day',time);
    // RS_ERROR_COUNT 静态资源错误量
    getIndexQuery('RS_ERROR_COUNT','right_RS_ERROR_COUNT','HOUR','day',time);
    // JS_ERROR_COUNT 代码执行异常量
    getIndexQuery('JS_ERROR_COUNT','right_JS_ERROR_COUNT','HOUR','day',time);
  }
  
  // 监控页面后台运行
  // const { isHidden } = useVisibilitychange();
  // watch(isHidden,()=>{
  //   callDouble(30);
  //   callSingle(24);
  // })

  onMounted(async ()=>{
    callDouble(30);
    callSingle(24);
    if (data.timer) clearInterval(data.timer);
    data.timer = setInterval(() => {
      fn();
    }, 1000);
  });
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
    .one{
      padding:5px 5px;
      flex:1;
    }
    .two{
      padding:5px 5px;
      flex:2;
    }
  }
}
</style>
