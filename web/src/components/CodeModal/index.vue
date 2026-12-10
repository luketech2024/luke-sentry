<template>
  <BasicModal
    :afterClose="handleAfterClose"
    :visible="visible"
    width="70%"
    title="详情"
    :footer="null"
  >
    <div>
      <CodeEditor readonly :value="data" />
    </div>
  </BasicModal>
</template>

<script setup lang="ts">
  import { CodeEditor } from '../CodeEditor';
  import { BasicModal } from '../Modal/index';

  defineProps<{
    visible: Boolean;
    data: String;
  }>();

  const emits = defineEmits(['update:visible']);
  const handleAfterClose = () => {
    emits('update:visible', false);
  };
</script>
