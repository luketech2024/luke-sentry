<!--错误列表-->
<template>
  <!-- 头部筛选 -->
  <div class="ErrorList_top">
    <!-- 错误类型 -->
    <!-- <div class="errorType">
      <a-select
        v-model:value="data.errorTypeValue"
        label-in-value
        style="width: 120px"
        :options="data.errorTypeOptions"
        @change="handleChange"
        :bordered="false"
      >
      </a-select>
    </div> -->
    <div></div>
    <div class="sortAndTime">
      <div class="filer-item">
        <span style="display: block;width: 40px;">版本</span>
        <a-input allowClear v-model:value="projectVersion" class="version" type="text" placeholder="版本号" />
      </div>
      <!-- 排序 -->
      <div class="filer-item">
        <span>排序</span>
        <a-select
          v-model:value="data.sortValue"
          label-in-value
          style="width: 120px"
          :options="data.sortOptions"
          @change="handleChange"
          :bordered="false"
        >
        </a-select>
      </div>
      <!-- 时间 -->
      <div class="time">
        <a-space direction="vertical">
          <a-date-picker 
            v-model:value="data.timeValue" 
            :disabled-date="disabledDate"
            format="YYYY-MM-DD"
            placeholder="选择时间"
            @change="timeChange"
            :allowClear="false"
          />
        </a-space>
      </div>
      <div class="ml-10px">
        <a-button type="primary" @click="GethighJsError">查询</a-button>
      </div>
    </div>
  </div>
  <!-- 列表 -->
  <div class="ErrorList_list">
    <OverviewList :errorData='data.errorList'/>
  </div>
</template>
<script setup lang="ts">
  import { SelectTypes } from 'ant-design-vue/es/select';
  import { defineComponent, ref,reactive,onMounted } from 'vue';
  import moment, { Moment } from 'moment';
  import OverviewList from './OverviewList.vue';
  import {highJsError} from '/@/api/error/errorStatistics/errorStatistics.ts'

  interface Value {
    value?: string;
    label?: string;
  }

  const projectVersion = ref(null) // 应用版本

  const data = reactive({
    // 查询数据
    form:{
      appName:'',// 应用名
      beginDateTime:"",  // 指定开始日期：yyyy-MM-dd
      endDataTime:"", // 指定结束日期：yyyy-MM-dd
      orderBy:0,//排序方式
    },
    // 错误类型
    errorTypeValue:{ value: 'all' },
    errorTypeOptions:<SelectTypes['options']>([
      {
        value: 'all',
        label: '全部错误',
      },
      {
        value: 'lucy',
        label: '错误',
      },{
        value: 'luc11y',
        label: '自定义异常',
      },
    ]),
    // 排序
    sortValue:{ value: 0 },
    sortOptions:<SelectTypes['options']>([
      {
        value: 0,
        label: '发生次数',
      },
      {
        value: 1,
        label: '影响人数',
      }
    ]),
    
    timeValue:moment(new Date().getTime()).format('yyyy-MM-DD'),// 时间
    errorList:{ // 列表数据
      columns:['errorData','frequency','influenceNum'],//表头
      listData:[], //列表数据
      rowSelection:false,//是否可选
      pageSize:7,//最多每页显示条数
    }
  })
  // 排序变化
  const handleChange = (value: Value) => {
    data.form.orderBy = value.key;
    // 获取错误列表
    GethighJsError();
  };
  // 时间发生变化
  const timeChange = (val)=>{
    if(!val){//删除
      defaultDate();
    }else{//选择时间
      data.form.beginDateTime = moment(val._d).format('yyyy-MM-DD');
      data.form.endDataTime = moment((new Date(val._d).getTime() + 24*60*60*1000)).format('yyyy-MM-DD');
    }
    // 获取错误列表
    GethighJsError();
  }
  // 不可选日期
  const disabledDate = (current: Moment) => {
    return current && (current > moment().endOf('day') || (new Date(current._d).getTime() + 7 *24 * 60 *60 *1000) < moment().startOf('day'));
  };
  // 默认筛选时间 当天
  const defaultDate = ()=>{
    data.form.beginDateTime = moment(new Date()).format('yyyy-MM-DD');
    data.form.endDataTime = moment(new Date().getTime() + 24 * 60 *60 *1000).format('yyyy-MM-DD');
  }
  // 错误列表
  const GethighJsError = ()=>{
    data.errorList.listData = [];
    highJsError({ ...data.form, projectVersion: projectVersion.value || null }).then((res)=>{
      if(Array.isArray(res)){
        res.forEach((item,index)=>{
          // 判断设备出现次数（没有不返回）
          let frequency = {
            android: 0,
            ios: 0,
            window: 0
          } 
          for(let k in item.osTop){
            if(~k.indexOf('Android')){
              frequency.android = item.osTop[k];
            }else if(~k.indexOf('iOS')){
              frequency.ios = item.osTop[k];    
            }else if(~k.indexOf('win')){
              frequency.window = item.osTop[k];
            }
          }
          // 添加到数组
          data.errorList.listData.push({
            key: index,//下标
            errorData: {
              customizeError:item.infoType, //错误
              reason:item.message,
              date:data.form.beginDateTime,//时间
              osTop:item.osTop,//所有发生的设备
              influenceNum: item.peopleNum, //影响人数
            },
            frequency, //设备出现次数
            influenceNum: item.peopleNum, //影响人数
          })
        })
      }
    })
  }

  onMounted(() => {
    data.form.appName = sessionStorage.getItem('appName')
    // 赋值默认时间
    defaultDate();
    // -------列表数据--------
    data.errorList.listData = [];
    // 获取错误列表
    GethighJsError();
    // ------列表数据结束------
  });
</script>

<style lang="less" scoped>
.ErrorList_top{
  display: flex;
  justify-content: space-between;
  padding:0 20px;
  .filer-item, .errorType{
    display: flex;
    align-items: center;
    justify-content: center;
    padding:0 5px;
    border:1px solid #D9D9D9;
    box-sizing: border-box;
    border-radius: 5px;
    margin-right:10px;
    color:#6C6E7A;
  }
  .sortAndTime{
    display:flex;
  }
}

.version {
  border: none;
  box-shadow: none;
  width: 120px;
}

.ErrorList_list{
  margin-top: 10px;
}
</style>
