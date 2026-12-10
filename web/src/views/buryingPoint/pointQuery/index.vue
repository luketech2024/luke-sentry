<!--点位查询-->
<template>
  <div>
    <Header :headerRegion="data.headerRegion" @getCustomEvent="getCustomEvent"/>
    <div class="charts">
      <div v-for="item,index of data.list" :key="index">
        <Chart :eventType="item.eventType" :id="item.id" :title="item.eventDesc" @delList="delList"/>
      </div>
      <div></div>
    </div>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive } from 'vue';
  import Header from './components/Header.vue'
  import Chart from './components/Chart.vue'
  import {message} from "ant-design-vue";
  import { customEventType,queryCustomEvent,deleteCustomEvent } from '/@/api/buryingPoint/pointQuery'
  const data = reactive({
    headerRegion:[],//埋点列表
    list:<object[]>([])
  })

  onMounted(()=>{
    getCustomEventType()
    getCustomEvent();
  })
  // 查询埋点
  const getCustomEvent = ()=>{
    data.list = [];
    queryCustomEvent({appName:sessionStorage.getItem('appName')}).then(res=>{
      if(res){
        data.list.push(...res);
      }
    })
  }
  // 删除
  const delList = (id:Number)=>{
    console.log(id)
    deleteCustomEvent([id]).then(res=>{
      getCustomEvent();
    })
  }
  // 获取自定义事件类型
  const getCustomEventType = ()=>{
    customEventType({appName:sessionStorage.getItem('appName')}).then(res=>{
      data.headerRegion = [];
      // 将对象转为数组对象
      for(let k in res){
        data.headerRegion.push({
          value:k,
          label:res[k]
        })
      }
    })
  }
</script>
<style lang='less' scoped>
.charts{
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
  padding:0 8px 8px;
  >div{
    width: 49.5%;
    height: 300px;
    margin-bottom:8px;
  }
}
</style>
