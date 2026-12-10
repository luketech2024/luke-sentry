<template>
  <div>
    <a-modal v-model:visible="open" title="应用设置" @ok="handleOk">
      <a-form class="form" :model="data.formState" :label-col="data.labelCol" :wrapper-col="data.wrapperCol">
        <a-form-item label="应用名称：">
          <a-input id="inputNumber" v-model:value="props.appName" disabled/>
        </a-form-item>
        <a-form-item label="应用描述：">
          <a-input id="inputNumber" v-model:value="props.appNote" disabled/> 
        </a-form-item>
        <a-form-item label="数据保留期限：">
          <a-input-number id="inputNumber" v-model:value="data.formState.retentionDays" :min="1" :max="31" :precision="0"/> 天
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>
<script lang="ts" setup>
import { reactive, ref } from 'vue';
import { GetAppInfo,SetRetention } from '/@/api/home/main';
import {message} from 'ant-design-vue'
import { object } from 'vue-types';

const props = defineProps<{
  appName:string,
  appNote:string
}>()

const data = reactive({
  formState:{
    retentionDays:1
  },
  labelCol: { style: { width: '150px' } },
  wrapperCol: { span: 14 },
})



const open = ref<boolean>(false);
// 打开弹窗
const showModal = () => {
  open.value = true;
  GetAppInfo(props.appName).then((res)=>{
    data.formState.retentionDays = res.data.retentionDays
  }).catch(err=>{
    message.error('查询失败');
  })
};
// 确认
const handleOk = (e: MouseEvent) => {
  let obj = {
    retentionDays:data.formState.retentionDays,
    appName:props.appName
  }
  SetRetention(obj).then(res=>{
    open.value = false;
  }).catch(err=>{
    message.error('保存失败');
  });
};
defineExpose({showModal})

</script>
<style lang="less" scoped>
.form{
  padding:10px 0;
}
</style>
