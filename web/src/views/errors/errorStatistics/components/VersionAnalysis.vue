<!--版本分析-->
<template>
  <div class="VersionAnalysis">
    <div class="header">
      <div class="left">全部错误（7）</div>
      <div class="right">
        <a-space direction="vertical">
          <a-date-picker 
            v-model:value="data.timeValue" 
            :disabled-date="disabledDate"
          />
        </a-space>
      </div>
    </div>
    <!-- 列表 -->
    <div class="ErrorList_list">
      <OverviewList :errorData='data.errorList'/>
    </div>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive } from 'vue';
  import OverviewList from './OverviewList.vue';
  import moment, { Moment } from 'moment';
  const data = reactive({
    timeValue:'',// 时间
    errorList:{ // 列表数据
      columns:['version','errorNum','recentDate'],//表头
      listData:[], //列表数据
      pageSize:7,//最多每页显示条数
    }
  })
  // 不可选日期
  const disabledDate = (current: Moment) => {
    return current && current > moment().endOf('day');
  };
  onMounted(()=>{
    setTimeout(()=>{
      for(var i = 0; i < 30; i++){
        data.errorList.listData.push({
          key: i+1,
          version:{ //版本号
            date:'41小时前',
            versionNumber:'@3.0.1'+i,
          },
          errorNum:1025,//错误数量
          recentDate:'41小时前',//最近发生时间
        })
      }
    },1000)
  })
</script>
<style lang='less' scoped>
.VersionAnalysis{
  /* justify-content: space-between; */
  .header{
    display: flex;
    justify-content: space-between;
    padding:0 20px;
    .left{
      font-size: 18px;
    }
  }
}
</style>
