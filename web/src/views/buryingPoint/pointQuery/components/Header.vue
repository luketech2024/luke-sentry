<template>
  <div class="header">
    <!-- 按钮 -->
    <a-button type="primary" @click="add">
      <template #icon><PlusOutlined /></template>
      新增卡片
    </a-button>
    <!-- 弹窗 -->
    <a-modal v-model:visible="visible" title="新建数值卡片" @ok="handleOk" :bodyStyle="{padding:'20px'}">
      <a-form :label-col="{ span: 4 }" :wrapper-col="{ span: 14 }">
        <a-form-item label="点位：" v-bind="validateInfos.region">
          <a-select v-model:value="data.region" placeholder="请选择点位" show-search :options="data.options" :filter-option="filterOption">
            <!-- <a-select-option v-for="(item,index) in props.headerRegion" :key="index" :value="item.value">{{item.label}}</a-select-option> -->
          </a-select>
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>
<script lang='ts' setup>
  import {addCustomEvent} from '/@/api/buryingPoint/pointQuery'
  import { PlusOutlined } from '@ant-design/icons-vue';
  import { Form } from 'ant-design-vue';
  const useForm = Form.useForm;
  import {ref,computed,onMounted,watch,reactive,defineEmits    } from 'vue';
  import { string } from 'vue-types';
  // 使用defineEmits创建名称，接受一个数组
  const emit = defineEmits(['clickChild'])
  const props = defineProps({
    headerRegion:{
      type: Array,
      default: () => []
    }
  })

  const data = reactive({
    region:undefined,
    options:[]
  })

  const filterOption = (input: string, option: any) => {
    return option.label.toLowerCase().indexOf(input.toLowerCase()) >= 0;
  };
  watch(()=>props.headerRegion,()=>{
    
  })
  

  const rulesRef = reactive({
    region: [
      {
        required: true,
        message: '请选择点位',
      },
    ],
  });
  const { validate,validateInfos,resetFields } = useForm(data, rulesRef);

  onMounted(()=>{
  })
  
  
  const visible = ref<boolean>(false);
  // 清除表单数据和验证
  watch(()=>visible.value,(curVal: boolean)=>{
    
    if(curVal){
      resetFields();
      data.options = ref<SelectProps['options']>(props.headerRegion);
      
    }
  })

  // 新增卡片-弹窗
  const add = ()=>{
    visible.value = true;
  }
  // 确认
  const handleOk = (e: MouseEvent) => {
    console.log(props.headerRegion)
    validate().then(() => {//表单验证
      let arr = props.headerRegion.filter((item:Object)=>{
        return item.value == data.region
      })
      let obj = {
        appName:sessionStorage.getItem('appName'), // 应用名称，必填
        eventType:arr[0].value,
        eventDesc:arr[0].label
      }
      addCustomEvent(obj).then(res=>{
        if(res){
          visible.value = false;
          emit('getCustomEvent')
        }
      })
    })
    .catch(err => {
      console.log('error', err);
    });
    
  };
</script>
<style lang='less' scoped>
  .header{
    padding:20px;
    display: flex;
    justify-content: flex-end;
  }
</style>
