<!--列表-->
<template>
  <div class="OverviewList_box">
    <a-table 
      :columns="data.columns" 
      @change="tableChange" 
      :data-source="errorData.listData" 
      :row-selection="errorData.rowSelection?rowSelection:false" 
      :pagination="{ pageSize: errorData.pageSize }" 
      :hideOnSinglePage="false"
    >
      <!-- 高频错误（最近60分钟） -->
      <template #frequencyError="{ text: frequencyError }">
        <div @click="click(frequencyError.reason)" class="cursor">
          <div class="flex_center">
            <div class="customize">{{frequencyError.customizeError}}</div>
            <div class="reason">{{frequencyError.reason}}</div>
          </div>
          <!-- <div class="flex_center">
            <ClockCircleOutlined />
              <div class="timeDay"><a-tag class="tag">{{frequencyError.timeDay}}</a-tag></div>
            <div>{{frequencyError.time}}</div>
          </div> -->
        </div>
      </template>
      <!-- 最新错误（最近5分钟） -->
      <template #newError="{ text: newError }">
        <div @click="click(newError.reason)" class="cursor">
          <div class="flex_center ">
            <div class="customize">{{newError.customizeError}}</div>
            <div class="reason">{{newError.reason}}</div>
          </div>
          <!-- <div class="flex_center">
            <ClockCircleOutlined />
              <div class="timeDay"><a-tag class="tag">{{newError.timeDay}}</a-tag></div>
            <div>{{newError.time}}</div>
          </div> -->
        </div>
      </template>
      <!-- 错误信息 -->
      <template #errorData="{ text: errorData }">
        <div @click="click(errorData)" class="cursor">
          <div class="flex_center ">
            <div class="customize">{{errorData.customizeError}}</div>
            <div class="reason">{{errorData.reason}}</div>
          </div>
          <!-- <div class="flex_center">
            <ClockCircleOutlined />
              <div class="timeDay"><a-tag class="tag">{{errorData.timeDay}}</a-tag></div>
            <div>{{errorData.time}}</div>
          </div> -->
        </div>
      </template>
      <!-- 发生次数 -->
      <template #frequency="{ text: frequency }">
        <div class="flex_center frequency">
          <div class="android">
            <AndroidFilled class="icon"/>
            <div>{{frequency.android}}</div>
          </div>
          <div class="ios">
            <AppleFilled class="icon"/>
            <div>{{frequency.ios}}</div>
          </div>
          <div class="window">
            <WindowsFilled class="icon" twoToneColor="#eb2f96"/>
            <div>{{frequency.window}}</div>
          </div>
        </div>
      </template>
      <!-- 影响人数 -->
      <template #influenceNum="{ text: influenceNum }">
        <div class="influenceNum">{{company(influenceNum)}}</div>
      </template>
      <!-- 解决 忽略 按钮 -->
      <template #customTitle>
        <span>
          <div class="OverviewList_btn">
            <a-button :disabled="data.selectedRowKeys == ''" @click="solveBtn">
              <template #icon><CheckCircleOutlined /></template>
              解决
            </a-button>
            <a-button :disabled="data.selectedRowKeys == ''" @click="ignoreBtn">
              <template #icon><StopOutlined /></template>
              忽略
            </a-button>
          </div>
        </span>
      </template>
      <template #button="{ text: button }">
        <div @click="click" class="cursor">
          <div class="flex_center ">
            <div class="customize">{{button.customizeError}}</div>
            <div class="reason">{{button.reason}}</div>
          </div>
          <div class="flex_center">
            <ClockCircleOutlined />
              <div class="timeDay"><a-tag class="tag">{{button.timeDay}}</a-tag></div>
            <div>{{button.time}}</div>
          </div>
        </div>
      </template>
      <!-- 状态 -->
      <template #type="{ text: type }">
        <div class="type">
          <div class="android">
            <a-badge
              :count="type.handleType"
              :number-style="{
                backgroundColor: '#fff',
                color: '#298FFF',
                borderColor:'#298FFF'
              }"
            />
          </div>
          <div class="text">{{type.handleTime}}</div>
        </div>
      </template>
      <!-- 报错趋势 -->
      <template #errorErend="{ text: errorErend }">
        <Echarts :errorErend="errorErend"/>
      </template>
      <!-- 处理人 -->
      <template #handler="{ text: handler }">
        <Select />
      </template>
      <!-- 版本号 -->
      <template #version="{ text: version }">
        <div class="version">
          <div class="flex_center">
            <div class="versionNumber">产品监控{{version.versionNumber}}</div>
          </div>
          <div class="flex_center">
            <ClockCircleOutlined />
              <div class="timeDay">{{version.date}}</div>
          </div>
        </div>
      </template>
      <!-- 影响人数 -->
      <template #errorNum="{ text: errorNum }">
        <div class="errorNum">{{errorNum}}</div>
      </template>
      <!-- 最近发生时间 -->
      <template #recentDate="{ text: recentDate }">
        <div class="recentDate">{{recentDate}}</div>
      </template>
    </a-table>
  </div>
</template>
<script setup lang="ts">
  import {ClockCircleOutlined,AndroidFilled,AppleFilled,WindowsFilled,CheckCircleOutlined,StopOutlined } from '@ant-design/icons-vue';
  import { SelectTypes } from 'ant-design-vue/es/select';
  import { reactive,onMounted,PropType,ref,watch,provide  } from 'vue';
  import { company } from '/@/utils';
  import { useECharts } from '/@/hooks/web/useECharts';
  import Echarts from './ColumnarEcharts.vue'
  import Select from './Select.vue'
  import { useErrorLogStore } from '/@/store/modules/errorLog';
  import { useErrorLogStoreWithOut } from '/@/store/modules/errorLog';

  const errorLogStore = useErrorLogStoreWithOut();
  const emit = defineEmits(['listClick']);

  interface InterfaceErrorData{
    columns:Array<string>;// 表头
    listData:Array<object>;//列表数据
    rowSelection:Boolean;//是否可选
    pageSize:Number;//显示多少行
    type:Object;//状态
    errorErend:Array;//报错趋势
    handler:Object;//处理人
    version:Object;//版本号
  }
  // 获取父传参
  const props = defineProps({
    errorData:{
      type: Object as PropType<InterfaceErrorData>,
      default: () => {}
    }
  })
  // 规定所有表头
  const allColumns = [
    {
      title: '高频错误（最近60分钟）',
      dataIndex: 'frequencyError',
      key: 'frequencyError',
      slots: { customRender: 'frequencyError' },
    },{
      title: '最新错误（最近5分钟）',
      dataIndex: 'newError',
      key: 'newError',
      slots: { customRender: 'newError' },
    },{
      title: '错误信息',
      dataIndex: 'errorData',
      key: 'errorData',
      slots: { customRender: 'errorData' },
    },{
      title: '发生次数',
      dataIndex: 'frequency',
      key: 'frequency',
      slots: { customRender: 'frequency' },
    },{
      title: '影响人数',
      dataIndex: 'influenceNum',
      key: 'influenceNum',
      slots: { customRender: 'influenceNum' },
    },{// 解决忽略 按钮
      dataIndex: 'button',
      key: 'button',
      slots: { title: 'customTitle', customRender: 'button' },
    },{
      title:'状态',
      dataIndex: 'type',
      key: 'type',
      slots: { customRender: 'type' },
    },{
      title:'报错趋势',
      dataIndex: 'errorErend',
      key: 'errorErend',
      slots: { customRender: 'errorErend' },
    },{
      title:'处理人',
      dataIndex: 'handler',
      key: 'handler',
      slots: { customRender: 'handler' },
    },{
      title:'版本号',
      dataIndex: 'version',
      key: 'version',
      slots: { customRender: 'version' },
    },{
      title:'错误数量',
      dataIndex: 'errorNum',
      key: 'errorNum',
      slots: { customRender: 'errorNum' },
    },{
      title:'最近发生时间',
      dataIndex: 'recentDate',
      key: 'recentDate',
      slots: { customRender: 'recentDate' },
    },
  ];
  const data = reactive({
    columns:[],// 表头
    selectedRowKeys:'',//选中列 id
  })
  // 动态生成表头
  props.errorData.columns.filter((item)=>{
    allColumns.filter((ele)=>{
      if(item == ele.key){
        data.columns.push(ele);
      }
    })
  });
  // 选择列发生变化
  const rowSelection = {
    onChange: (selectedRowKeys: (string | number)[], selectedRows: DataItem[]) => {
      console.log(`selectedRowKeys: ${selectedRowKeys}`, 'change');
      data.selectedRowKeys = selectedRowKeys;
    },
    onSelect: (record: DataItem, selected: boolean, selectedRows: DataItem[]) => {
      console.log(record, selected, selectedRows,'132');
    },
    onSelectAll: (selected: boolean, selectedRows: DataItem[], changeRows: DataItem[]) => {
      console.log(selected, selectedRows, changeRows,'全选');
    },
  };
  // 解决按钮
  const solveBtn = ()=>{
    console.log(data.selectedRowKeys,'解决')
  }
  // 忽略按钮
  const ignoreBtn = ()=>{
    console.log(data.selectedRowKeys,'忽略')
  }
  // 表格发生变化
  const tableChange = ()=>{
    data.selectedRowKeys = ''
    console.log(data.selectedRowKeys,'表格发的变化')
  }
  // 列表行点击事件
  const click = (errorData)=>{
    errorLogStore.setErrorLogIsShowDrawer(true,errorData);
  }
  onMounted(()=>{
    
  })
</script>

<style lang="less" scoped>
.OverviewList_box{
  background:#fff;
  min-width:49.6%;
  :deep(.ant-table-pagination.ant-pagination){
    margin:10px;
  }
  .flex_center{
    display:flex;
    align-items: center;
    color:#6C6E7A;
  };
  .customize{
    color:#208AFF;
    font-size:18px;
    font-weight:500;
    margin-right:10px;
    max-width: 150px;
    /* min-width: 50px; */
    overflow: hidden;
    text-overflow:ellipsis;
    white-space: nowrap;
  }
  .version{
    .versionNumber{
      font-size: 16px;
      color:#000;
    }
  }
  .reason{
    // max-width: 300px;
    max-width: 900px;
    overflow: hidden;
    text-overflow:ellipsis;
    white-space: nowrap;
  }
  .timeDay{
    margin:0 0 0 5px;
    .tag{
      color:#6C6E7A;
      border:0;
      background-color: #F2F2F2;
    }
  }
  .frequency{
    >div{
      color:#6C6E7A;
      display: flex;
      align-items: center;
      min-width:50px;
      .icon{
        margin-right:2px;
      }
    }
  }
  .android{
    .icon{
      color:#81BD43;
    }
  }
  .ios{
    margin:0 7px;
    .icon{
      color:#666666;
    }
  }
  .window{
    .icon{
      color:#1FADE7;
    }
  }
  .influenceNum{
    color:#6C6E7A;
  }
  .OverviewList_btn{
    >button{
      margin:0 5px;  
    }
    .ant-btn:hover, .ant-btn:focus{
      color: rgba(0, 0, 0, 0.85);
      border-color: #d9d9d9;
    }
  }
  .type{
    .text{
      color:#6C6E7A;
      font-size:12px;
      margin-top:10px;
    }
  }
  .cursor{
    cursor:pointer;
  }
}
</style>
