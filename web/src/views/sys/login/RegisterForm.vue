<template>
  <template v-if="getShow">
    <LoginFormTitle class="enter-x" />
    <Form class="p-4 enter-x" :model="formData" :rules="getFormRules" ref="formRef">
      <FormItem name="projectKey" class="enter-x">
        <a-select
          size="large"
          v-model:value="formData.projectKey"
          placeholder="请选择项目"
        >
          <a-select-option v-for="group in projects" :key="group.value" :value="group.value">{{
            group.name
          }}</a-select-option>
        </a-select>
      </FormItem>
      <FormItem name="realName" class="enter-x">
        <Input
          class="fix-auto-fill"
          size="large"
          v-model:value="formData.realName"
          placeholder="真实姓名"
        />
      </FormItem>
      <FormItem name="userAccount" class="enter-x">
        <Input
          class="fix-auto-fill"
          size="large"
          v-model:value="formData.userAccount"
          :placeholder="t('sys.login.userName')"
        />
      </FormItem>
      <FormItem name="phoneNumber" class="enter-x">
        <Input
          size="large"
          v-model:value="formData.phoneNumber"
          placeholder="请输入手机号码"
          class="fix-auto-fill"
        />
      </FormItem>
      <!-- <FormItem name="sms" class="enter-x">
        <CountdownInput
          size="large"
          class="fix-auto-fill"
          v-model:value="formData.sms"
          :placeholder="t('sys.login.smsCode')"
        />
      </FormItem> -->
      <FormItem name="password" class="enter-x">
        <StrengthMeter
          size="large"
          v-model:value="formData.password"
          :placeholder="t('sys.login.password')"
        />
      </FormItem>
      <FormItem name="confirmPassword" class="enter-x">
        <InputPassword
          size="large"
          visibilityToggle
          v-model:value="formData.confirmPassword"
          :placeholder="t('sys.login.confirmPassword')"
        />
      </FormItem>
      <Button
        type="primary"
        class="enter-x"
        size="large"
        block
        @click="handleRegister"
        :loading="loading"
      >
        {{ t('sys.login.registerButton') }}
      </Button>
      <Button size="large" block class="mt-4 enter-x" @click="handleBackLogin">
        {{ t('sys.login.backSignIn') }}
      </Button>
    </Form>
  </template>
</template>
<script lang="ts" setup>
  import { reactive, ref, unref, computed, onMounted } from 'vue';
  import LoginFormTitle from './LoginFormTitle.vue';
  import { Form, Input, Button } from 'ant-design-vue';
  import { StrengthMeter } from '/@/components/StrengthMeter';
  // import { CountdownInput } from '/@/components/CountDown';
  import { useI18n } from '/@/hooks/web/useI18n';
  import { useLoginState, useFormRules, useFormValid, LoginStateEnum } from './useLogin';
  import { getProjects, register } from '/@/api/sys/user';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { encryptByMd5 } from '/@/utils/cipher';
  import { isObject } from '/@/utils/is';

  interface Group {
    value: string;
    name: string;
  }

  const FormItem = Form.Item;
  const InputPassword = Input.Password;
  const { t } = useI18n();
  const { handleBackLogin, getLoginState } = useLoginState();
  const { createMessage } = useMessage();

  const formRef = ref();
  const loading = ref(false);
  const projects = ref<Group[]>([]);

  const formData = reactive({
    projectKey: null,
    realName: '',
    userAccount: '',
    password: '',
    confirmPassword: '',
    phoneNumber: '',
    // sms: '',
  });

  const { getFormRules } = useFormRules(formData);
  const { validForm } = useFormValid(formRef);

  const getShow = computed(() => unref(getLoginState) === LoginStateEnum.REGISTER);

  async function handleRegister() {
    const data = await validForm();
    if (!data) return;
    console.log(data);
    const reginsterData = {
      ...data,
      password: encryptByMd5(data.password),
    };
    delete reginsterData.confirmPassword;
    const res = await register(reginsterData);
    if (res) {
      createMessage.success('注册成功~');
      handleBackLogin();
    }
  }

  async function getGroup() {
    const res = await getProjects();
    if (res && isObject(res)) {
      projects.value = Object.entries(res).map(([key, value]) => ({ value: key, name: value }));
    }
  }

  onMounted(() => {
    getGroup();
  });
</script>
