<!--抽屉弹窗-->
<template>
  <a-drawer
    placement="right"
    :closable="false"
    v-model:visible="data.visible"
    :width="data.width"
  >
  <!-- :after-visible-change="afterVisibleChange" -->
    <div v-if="data.visible">
      <Header @enlargeOrNarrow='enlargeOrNarrow' :res="data.res" @close="close"/>
      <a-divider style="height: 10px; background-color: #fafafa; margin: 0;" />
      <Center :res="data.res"/>
    </div>
  </a-drawer>
</template>
<script lang="ts" setup>
  import {ref,computed,onMounted,watch,reactive } from 'vue';
  import { useErrorLogStoreWithOut } from '/@/store/modules/errorLog';
  import {errorDetails} from '/@/api/error/errorStatistics/errorStatistics.ts'
  import Header from './Header.vue'
  import Center from './Center.vue'
  const data = reactive({
    visible:false,// 是否显示
    width:'90%',//抽屉宽度
    res:{},//详情数据
  })
  const errorLogStore = useErrorLogStoreWithOut();
  // 监听vuex中的errorLogIsShowDrawer变化
  watch(()=>errorLogStore.errorLogIsShowDrawer,()=>{
    var errData = errorLogStore.errorLogIsShowDrawer;
    data.visible = errData.type;
    // 获取详细
    errorDetails({
      appName:sessionStorage.getItem('appName'),
      date:errData.errorData.date,
      message:errData.errorData.reason
    }).then(res=>{
      data.res = {
        ...res,
        osTops: errData.errorData.osTop,//全部发生错误设备
        influenceNum: errData.errorData.influenceNum,//影响人数
        customizeError:errData.errorData.customizeError, //错误
        reason:errData.errorData.reason,
      }
    });
  });
  // 发生变化时调用
  // const afterVisibleChange = (bool: boolean) => {
  //   if(!bool){
  //     errorLogStore.setErrorLogIsShowDrawer(bool);
  //   }
  // };
  // 放大缩小
  const enlargeOrNarrow = ()=>{
    data.width = data.width == '90%' ? '100%' : '90%'
  }
  // 关闭按钮
  const close = ()=>{
    data.visible = false;
  }

  onMounted(()=>{
  })
</script>

<style lang="less" scoped>
.ant-divider{
  border:0;
} 
</style>
