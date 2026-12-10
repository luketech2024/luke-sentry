<!--点位查询-->
<template>
  <div>
    <Header :headerRegion="data.headerRegion" @query="getCustomEventComplex" :showPUV='data.showPUV' @isLoadingFn="isLoadingFn"/>
    <a-table :columns="data.columns" :data-source="data.form" :pagination="false" @change="headerChange" :loading="data.loading">
      <template #action="{ record }">
        <a style="color: #ff7626;" @click="visualization(record)">可视化</a>
      </template>
    </a-table>
    <a-pagination
      class="pager"
      v-model:current="data.pageModel.page"
      show-size-changer
      :total="data.pageModel.total"
      :show-total="(total) => `共 ${total} 条`"
      :pageSizeOptions="['10', '20', '40',]"
      v-model:pageSize="data.pageModel.size"
      @change="handlePageChange"
      @showSizeChange="handleizeChange"
    />
    <Chart ref="chartRef" :parameter="data.parameter" :showPUV="data.showPUV"/>
  </div>
</template>
<script lang='ts' setup>
  import {ref,computed,onMounted,watch,reactive } from 'vue';
  import Header from './components/Header.vue'
  import Chart from './components/Chart.vue'
  import {message} from "ant-design-vue";
  import { customEventComplex } from '/@/api/buryingPoint/dataQuery'
  import { customEventType } from '/@/api/buryingPoint/pointQuery'
  import { isNumber } from '/@/utils/is';

  const columns = [
    {
      title: '埋点卡片',
      key: 'eventDesc',
      dataIndex: 'eventDesc',
    },
    {
      title: 'PV',
      dataIndex: 'pv',
      key: 'pv',
      sorter:true,
    },
    {
      title: 'UV',
      dataIndex: 'uv',
      key: 'uv',
      sorter:true,
    },
    {
      title: 'PUV',
      key: 'puv',
      dataIndex: 'puv',
      sorter:true,
    },
    {
      title: '操作',
      key: 'action',
      slots: { customRender: 'action' },
    },
  ];

  const data = reactive({
    headerRegion:[],//埋点卡片
    form:[],
    parameter:{},//搜索条件
    showPUV:false,
    columns,
    sorter:{},
    pageModel:{//分页
      page:1,
      total:10,
      size:10
    },
    allList:[],//全部表格数据
    loading:false,//表格loading
  }) 
  
  onMounted(()=>{
    getCustomEventType();
  });
  // 获取埋点卡片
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
  // 获取列表信息
  const getCustomEventComplex = (parameter:object,sort:object = data.sorter)=>{
    data.pageModel.page = 1;
    data.parameter = parameter;
    let obj = {
      ...parameter,
      beginDate:parameter.beginDate+' 00:00:00',
      endDate:parameter.endDate+' 23:59:59',
      eventType:parameter.eventType.length == 0 ? null : parameter.eventType,
      appName:sessionStorage.getItem('appName')
    }
    isLoadingFn(true)
    customEventComplex(obj).then(res=>{
      // 判断是否显示puv列
      if(Array.isArray(res)){
        data.showPUV = res.some(item=>{
          return (typeof item.puv == 'number' && item.puv > 0);
        });
        if(!data.showPUV){//去除puv
          for(let i = 0; i < data.columns.length; i++){
            if(data.columns[i].title == 'PUV'){
              data.columns.splice(i,1)
              break;
            } 
          }
        }else{//添加puv
          let bool = false;
          for(let i = 0; i < data.columns.length; i++){
            if(data.columns[i].title == 'PUV'){
              bool = true;
              break;
            } 
          }
          if(!bool){
            data.columns.splice(3,0,{
              title: 'PUV',
              key: 'puv',
              dataIndex: 'puv',
              sorter:true,
            })
          }
        }
      }
      // 排序
      if(sort.order){
        let num = sort.order == "ascend" ? 1 : -1
        res.sort((a,b)=>{
          return (a[sort.columnKey] - b[sort.columnKey]) * num
        })
      }
      data.allList = res;
      data.form = setPaging()
      data.pageModel.total = res.length
    }).finally(()=>{
      isLoadingFn(false)
    })
  }
  const isLoadingFn = function(bool:boolean){
    data.loading = bool;
  }
  // 排序
  const headerChange = (pagination, filters, sorter, { currentDataSource })=>{
    data.sorter = sorter;
    getCustomEventComplex(data.parameter,sorter)
  }

  // 分页
  const handlePageChange = ()=>{
    data.form = setPaging()
  }
  const handleizeChange = ()=>{
    data.form = setPaging()
  }
  // 分页处理
  const setPaging = ()=>{
    console.log(data.allList,'data.allList')
    let arr = data.allList.filter((item,index)=>{
      return index < data.pageModel.page * data.pageModel.size && index >= (data.pageModel.page - 1) * data.pageModel.size
    })
    return arr
  }


  // 可视化
  let chartRef = ref();
  const visualization = (record)=>{
    chartRef.value.showVisible(record)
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
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
