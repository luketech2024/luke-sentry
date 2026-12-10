<template>
  <div class="header">
    <a-form 
      layout="inline" 
      :label-col="{span:5}"
    >
      <a-form-item label="时间区间">
        <a-range-picker 
          v-model:value="value" 
          style="width:300px"
          @change="panelChange"
        />
      </a-form-item>
      <a-form-item label="埋点卡片">
        <!-- <a-select
          v-model:value="data.eventType"
          mode="multiple"
          placeholder="请选择埋点卡片"
          :options="props.headerRegion"
          @change="handleChange"
          style="width:500px"
        ></a-select> -->
        <a-select mode="multiple" v-model:value="data.eventType" placeholder="请选择埋点卡片" show-search :options="props.headerRegion" :filter-option="filterOption" style="width:500px">
          <!-- <a-select-option v-for="(item,index) in props.headerRegion" :key="index" :value="item.value">{{item.label}}</a-select-option> -->
        </a-select>
      </a-form-item>
    </a-form>
    <div class="btns">
      <a-button type="primary" @click="query">查询</a-button>
      <a-button type="primary" @click="reset">重置</a-button>
      <a-button @click="exportBtn">导出</a-button>
    </div>
  </div>
</template>
<script lang='ts' setup>
  import { PlusOutlined } from '@ant-design/icons-vue';
  import moment, { Moment } from 'moment';
  import {ref,computed,onMounted,watch,reactive,defineEmits    } from 'vue';
  import { formatSeconds,getdiffdate,formatToDate } from '/@/utils/dateUtil';
  import {customEventComplexExport} from '/@/api/buryingPoint/dataQuery'
  import {downloadByData} from '/@/utils/file/download'
  import { defHttp } from '/@/utils/http/axios';

  // 使用defineEmits创建名称，接受一个数组
  const emit = defineEmits(['query','isLoadingFn'])

  const props = defineProps({
    headerRegion:{
      type: Array,
      default: () => []
    },
    showPUV:{
      type:Boolean
    }
  })

  const filterOption = (input: string, option: any) => {
    return option.label.toLowerCase().indexOf(input.toLowerCase()) >= 0;
  };
  
  const data = reactive({
    beginDate:'',//开始时间
    endDate:'',//结束时间
    eventType:[],//埋点卡片
  })
  // 埋点卡片选择
  const handleChange = (value: string[]) => {
    console.log(`selected ${value}`);
  };
  let stime = new Date();
  let etime = new Date();
  let value = ref<Moment[]>([]);
  const setTime = ()=>{
    data.beginDate = stime = formatToDate(new Date().getTime() - (1000 * 60 * 60 * 24 * 30));
    data.endDate = etime = formatToDate(new Date().getTime() - (1000 * 60 * 60 * 24));
    value.value = [data.beginDate,data.endDate]
  }
  
  // 选择日期
  const panelChange = (date?:Date[])=>{
    console.log(date)
    if(date && date.length>0){
      stime = new Date(date[0]);
      etime = new Date(date[1]);
      data.beginDate = moment(stime).format('yyyy-MM-DD')
      data.endDate = moment(etime).format('yyyy-MM-DD')
    }else{
      setTime()
    }
  };

  onMounted(()=>{
    setTime()
    query()
  })
  // 查询
  const query = ()=>{
    emit('query',data)
  }
  // 重置
  const reset = ()=>{
    setTime();
    data.eventType = [];
    query()
  }
  // 导出
  const exportBtn = ()=>{
    let parameter = {
      ...data,
      beginDate:data.beginDate+' 00:00:00',
      endDate:data.endDate+' 23:59:59',
      eventType:data.eventType.length==0?null:data.eventType,
      appName:sessionStorage.getItem('appName')
    }
    defHttp.options.requestOptions.isTransformResponse = false;
    emit('isLoadingFn',true)
    customEventComplexExport(parameter).then(res=>{
      let store_appNote = sessionStorage.getItem('store_appNote');
      let time = moment(stime).format('yyyy-MM-DD')
      downloadByData(res, store_appNote+'-'+time+'.xlsx')
    }).finally(()=>{
      emit('isLoadingFn',false)
    })
    defHttp.options.requestOptions.isTransformResponse = true;
  }

</script>
<style lang='less' scoped>
  .header{
    padding:20px;
    display: flex;
    align-items: center;
    .btns{
      margin-left:50px;
      >button{
        margin-right:15px;
      }
    }
  }
</style>
