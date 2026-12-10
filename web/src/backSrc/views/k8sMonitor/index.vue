<template>
  <div class="k8sMonitor">
    <div class="top">
      <!-- 头部 时间 -->
      <div class="title">
        <div class="titleText">容器信息</div>
        <div>
          <a-range-picker
            v-model:value="data.dateValue"
            style="width: 400px"
            :disabled-date="disabledDate"
            show-time
            :allowClear='false'
            format="YYYY-MM-DD HH:mm:ss"
            :placeholder="['开始时间', '结束时间']"
            @ok="dateOk"
          />
        </div>
      </div>
      <!-- 卡片 -->
      <div class="cardBox">
        <div class="cardList" v-for="(item,index) in data.cards" :key="index">
          <Card size="small">
            <div class="top_title">
              {{item.title }}
              <Tooltip>
                <template #title>{{item.title}}</template>
                <QuestionCircleOutlined />
              </Tooltip>
            </div>
            <div class="text">{{ item.value }}</div>
          </Card>
        </div>
      </div>
    </div>
    <!-- 折叠面板 -->
    <div class="collapses">
      <div class="titleText">容器指标</div>
      <a-collapse v-model:activeKey="data.activeKey" expandIconPosition='right'>
        <a-collapse-panel :header="item.title + '（'+ item.text +'）'" v-for="(item) of data.pods" :key="item.title">
          <div class="cpu">
            <ElptimeMeanMinute
              :ELPTIME_MEAN_MINUTE="item.cpu"
              :options="{
                text:'CPU使用率',
                headerList:[''],
                color:'#7F7EFF',
                identification:'CPU使用率',
              }"
            />
          </div>
          <div class="cpu">
            <TimeConsuming 
              :data="item.memory" 
              :options="{
                text:'内存使用率',
                color:'#7F7EFF',
                identification:'内存使用率',
              }"
            />
          </div>
        </a-collapse-panel>
      </a-collapse>
    </div>
  </div>
</template>
<script lang='ts' setup>
  import { DatePicker, Card, Tooltip, } from 'ant-design-vue';
  import { QuestionCircleOutlined } from '@ant-design/icons-vue';
  import moment, { Moment } from 'moment';
  import { getPodInfo,getCpuUsage,getMemoryUsage } from '/@/api/dashboard/k8sMonitor'
  import {ref,computed,onMounted,watch,reactive } from 'vue';
  import { formatToDateTime } from '/@/utils/dateUtil';
  import ElptimeMeanMinute from "/@/backSrc/views/backRealTraffic/components/ElptimeMeanMinute.vue";
  import TimeConsuming from "/@/backSrc/views/backRealTraffic/components/TimeConsuming.vue";
  const data = reactive({
    dateValue:[moment().startOf('date'), moment().endOf('date')],//时间
    pods:[],//容器指标
    activeKey:[],
    cards:[],//卡片
  })
  // 设置时间
  const disabledDate = (current: Moment) => {
    return current && ((current + 29 * 24 * 60 *60 *1000) < moment().startOf('day') || current > moment().endOf('day'));
  };
  // 切换时间
  const dateOk = ()=>{
    getPodInfoFn()
  }
  // 获取Pod容器信息
  const getPodInfoFn = ()=>{
    let obj = {
      beginDateTime:formatToDateTime(data.dateValue[0]),
      endDateTime:formatToDateTime(data.dateValue[1]),
      appName:sessionStorage.getItem('store_appName')
    }
    getPodInfo(obj).then(res=>{
      data.cards = [
        {
          title:'应用名称',
          value:res.appNote
        },{
          title:'容器副本数',
          value:Object.keys(res.pods).length
        },{
          title:'CPU（核数） 初始值/最大值',
          value:res.cpuRequests +'/'+ res.cpuLimits
        },{
          title:'内存（MB） 初始值/最大值',
          value:res.memoryRequests +'/'+ res.memoryLimits
        },
      ];
      data.pods = [];
      data.activeKey = []
      for(let k in res.pods){
        getCpuUsageAndGetMemoryUsage(res.pods[k],k)
      }
    })
  }
  // 获取 CPU使用率 内存使用率
  const getCpuUsageAndGetMemoryUsage = async (v,k)=>{
    let obj = {
      beginDateTime:formatToDateTime(data.dateValue[0]),
      endDateTime:formatToDateTime(data.dateValue[1]),
      pod:k,
      appName:sessionStorage.getItem('store_appName')
    }
    let arr = {
      title:'',
      text:'',
      cpu:{},
      memory:{}
    };
    // CPU使用率
    let cpuRes = await getCpuUsage(obj);
    // 内存使用率
    let memoryRes = await getMemoryUsage(obj)
    arr.title = k;
    arr.text = v;
    arr.cpu = {
      keys:Object.keys(cpuRes).map(item=>moment(item*1000).format('yyyy-MM-DD HH:mm:ss')),
      values:Object.values(cpuRes)
    }
    arr.memory = {
      keys:Object.keys(memoryRes).map(item=>moment(item*1000).format('yyyy-MM-DD HH:mm:ss')),
      values:Object.values(memoryRes)
    }
    data.pods.push(arr)
  }

  onMounted(()=>{
    // 获取Pod容器信息
    getPodInfoFn();
  })
</script>
<style lang='less' scoped>
.k8sMonitor{
  background-color: #fff;
  padding: 20px;
  .top{
    position: fixed;
    z-index: 100;
    background-color: #fff;
    top:48px;
    width: calc(100% - 257px);
    padding:18px 0px 10px;
  }
  .title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    .titleText {
      font-weight: bold;
      font-size: 20px;
    }
  }
  .cardBox{
    margin-top: 40px; 
    display: flex; 
    justify-content: space-between;
    .cardList{
      width: 24.1%;
      /deep/.ant-card{
        .top_title{
          font-size: 16px;
        }
        .text{
          font-size: 28px; 
          font-weight: bold; 
          height: 44px;
        }
      }
    }
  }
  .collapses{
    .titleText {
      font-weight: bold;
      font-size: 20px;
      margin-bottom:20px;
    }
    margin-top:187px;
    /deep/.ant-collapse-header{
      color:#FF7626
    }
    .cpu{
      width: 100%;
      height: 300px;
    }
  }
}
</style>
