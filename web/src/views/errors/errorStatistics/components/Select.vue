<!--处理人-->
<template>
  <div class="handler">
    <a-select
      v-model:value="data.handlerValue"
      label-in-value
      style="width: 120px"
      :options="options"
      @change="handleChange"
    >
    </a-select>
  </div>
</template>
<script setup lang="ts">
  import { SelectTypes } from 'ant-design-vue/es/select';
  import { reactive,onMounted,PropType,ref,watch  } from 'vue';

  // 获取父传参
  const props = defineProps({
    errorData:{
      type: Object as PropType<InterfaceErrorData>,
      default: () => {}
    }
  })
  const data = reactive({
    handlerValue:''
  })
  
  const options = ref<SelectTypes['options']>([
      {
        value: 'jack',
        label: 'Jack (100)',
      },
      {
        value: 'lucy',
        label: 'Lucy (101)',
      },
    ]);
    const handleChange = (value: Value) => {
      console.log(value); // { key: "lucy", label: "Lucy (101)" }
    };
  
  onMounted(()=>{
  })
</script>

<style lang="less" scoped>

</style>
