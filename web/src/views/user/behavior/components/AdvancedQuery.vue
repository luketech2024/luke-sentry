<template>
  <div>
    <div class="px-20px pt-20px filter-form AdvancedQuery" :style='AdvancedQueryStyle'>
      <a-form :model="listFilter" ref="listFilterForm" layout='inline'>
        <a-form-item name="tid" label="tid">
          <a-input allowClear v-model:value="listFilter.tid" placeholder="请输入tid"/>
        </a-form-item>
        <a-form-item name="httpUrl" label="请求路径">
          <a-input allowClear v-model:value="listFilter.httpUrl" placeholder="请输入请求路径"/>
        </a-form-item>
      </a-form>
      <a-form :model="listFilter" ref="listFilterForm" layout='inline'>
        <a-form-item name="reqData" label="请求参数">
          <a-input allowClear v-model:value="listFilter.reqData" placeholder="请输入请求参数"/>
        </a-form-item>
        <a-form-item name="responseText" label="响应参数">
          <a-input allowClear v-model:value="listFilter.responseText" placeholder="请输入响应参数"/>
        </a-form-item>
      </a-form>
      <div class="search-btns">
        <a-button type="primary" @click="getList">查询</a-button>
        <a-button class="ml-10px" @click="resetFilter">重置</a-button>
      </div>
    </div>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive } from 'vue';

  const emit = defineEmits(['query'])

  const listFilter = reactive({
    httpUrl:null,//请求路径
    reqData:null,//请求参数
    responseText:null,//响应参数
    tid:null,//tid
  })

  const porps = defineProps({
    AdvancedQueryStyle:{
      type:Object
    }
  })

  onMounted(()=>{
    // 设置label颜色
    let ele = document.getElementsByClassName('ant-form-item-label');
    for(let i = 0; i < ele.length; i++){
      ele[i].childNodes[1].style.color = porps.AdvancedQueryStyle.labelColor || '#333';
    }
  })

  const getList = ()=>{
    // 将空字符串转为null
    for(let k in listFilter){
      if(listFilter[k] == ""){
        listFilter[k] = null;
      }
    }
    emit('query',listFilter)
  }
  const resetFilter = ()=>{
    for(let k in listFilter){
      listFilter[k] = null;
    }
  }
  defineExpose({resetFilter});

  
</script>
<style lang='less' scoped>
:deep(.ant-form-item-label){
    // color:#fff !important;  
    width: 100px;
  }
  :deep(.ant-input-affix-wrapper){
    width: 430px;
    height: 40px;
  }
  :deep(.ant-form-item){
    margin-bottom:20px;
    align-items: center;
  }
.AdvancedQuery{
  // display: flex;
  // justify-content: flex-end;
  // flex-wrap: wrap;
  // margin-left:-100px;
  .search-btns{
    display: flex;
    justify-content: flex-end;
    margin-right:16px;
  }
}
</style>
