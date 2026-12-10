<template>
  <a-modal
    v-model:visible="showMoal"
    @ok="handleCreateApp"
    :confirmLoading="createLoading"
    :afterClose="handleCloseModal"
    class="create-app-modal"
  >
    <template #title>
      <div class="create-title">
        <span>新建应用</span>
        <a :href="newDocUrl" target="_blank" rel="noopener noreferrer">如何创建？</a>
      </div>
    </template>
    <a-form
      ref="createFormRef"
      :model="createFormState"
      :label-col="{ span: 6 }"
      :wrapper-col="{ span: 14 }"
      :rules="rules"
    >
      <a-form-item label="应用类型" name="appType" v-if="!endPoint">
        <a-select v-model:value="createFormState.appType" placeholder="选择应用类型">
          <a-select-option value="FRONT">前端应用</a-select-option>
          <a-select-option value="BACK">后端应用</a-select-option>
        </a-select>
      </a-form-item>
      <a-form-item label="应用名称" name="appName">
        <a-input v-model:value.trim="createFormState.appName" placeholder="如：pay-h5" />
      </a-form-item>
      <a-form-item label="应用描述" name="appNote">
        <a-input v-model:value.trim="createFormState.appNote" placeholder="如：H5钱包" />
      </a-form-item>
      <a-form-item label="应用标签" name="tags">
        <a-input
          v-model:value.trim="createFormState.tags"
          placeholder="如：H5，Android，多个逗号隔开"
        />
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
  import { message } from 'ant-design-vue';
  import { createApp } from '/@/api/home/frontAppList';
  import { reactive, UnwrapRef, toRaw, ref, watch, computed } from 'vue';
  import { ResultEnum } from '/@/enums/httpEnum';

  const frontDocURL = 'https://alidocs.dingtalk.com/i/nodes/2X3LRMZdxkAJpNQK64ALWGgrBYeOq5Ew';
  const backDocURL = 'https://alidocs.dingtalk.com/i/nodes/mM3zoYAw1Rr8DmbL9w1yWnZ07y9NpXxD';

  interface CreateFormState {
    appType: string | undefined;
    appNote: string | undefined;
    appName: string | undefined;
    tags: string | undefined;
  }

  const emit = defineEmits<{
    (e: 'afterAdd'): void;
    (e: 'update:modelValue', showCreate: boolean): void;
  }>();
  const props = defineProps<{
    modelValue: boolean;
    endPoint?: string;
  }>();

  const showMoal = ref(false);
  const createFormRef = ref();
  const createFormState: UnwrapRef<CreateFormState> = reactive({
    appType: undefined,
    appNote: undefined,
    appName: undefined,
    tags: undefined,
  });
  const rules = {
    appType: [{ required: true, message: '请选择应用类型', trigger: 'change' }],
    appNote: [{ required: true, message: '请输入应用描述', trigger: 'blur' }],
    appName: [{ required: true, message: '请输入应用名称', trigger: 'blur' }],
  };
  const createLoading = ref(false);
  const newDocUrl = computed(() => (props.endPoint === 'FRONT' ? frontDocURL : backDocURL));

  const handleCreateApp = async () => {
    await createFormRef.value.validate();
    const formData = toRaw(createFormState);
    const params = {
      ...formData,
      endPoint: props.endPoint || formData.appType,
    };
    createLoading.value = true;
    const { code, message: msg } = await createApp(params);
    createLoading.value = false;
    if (code === ResultEnum.SUCCESS) {
      emit('update:modelValue', false);
      message.success('创建成功');
      emit('afterAdd');
    } else {
      message.error(msg);
    }
  };

  const handleCloseModal = () => {
    emit('update:modelValue', false);
    createFormRef.value.resetFields();
  };

  watch(
    () => props.modelValue,
    (val) => {
      showMoal.value = val;
    },
  );
</script>

<style lang="less">
  .create-app-modal {
    .ant-modal-body {
      padding-top: 20px !important;
    }
  }
</style>
