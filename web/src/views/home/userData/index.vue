<template>
  <div>
    <a-modal v-model:visible="visible" width="40%" title="个人资料" @ok="handleOk" :maskClosable="false"
             okText="保存配置"
             @cancel="close">
      <div style="height: 24px"></div>
      <a-form
        :model="formState"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 15 }"
        ref="formRef"
        :rules="rules"
      >
        <a-form-item label="登录账号">
          <a-input v-model:value="user.userAccount" disabled/>
        </a-form-item>
        <a-form-item label="项目">
          <a-input v-model:value="projectName" disabled/>
        </a-form-item>
        <a-form-item label="真实姓名" name="realName">
          <a-input v-model:value="formState.realName"/>
        </a-form-item>
        <a-form-item label="手机号码" name="phoneNumber">
          <a-input v-model:value="formState.phoneNumber"/>
        </a-form-item>
        <a-form-item label="安全设置">
          <span class="word" @click="password">修改密码</span>
        </a-form-item>
      </a-form>
    </a-modal>
    <Form ref="UserForm"/>
  </div>
</template>
<script lang="ts" setup>
import {h, reactive, ref} from 'vue';
import {getAuthCache} from "/@/utils/auth";
import {UserInfo} from "/#/store";
import {USER_INFO_KEY} from "/@/enums/cacheEnum";
import Form from './form.vue'
import {RuleObject, ValidateErrorEntity} from 'ant-design-vue/es/form/interface';
import {modifyApi} from "/@/api/userData/modify";
import {getProjects} from "/@/api/sys/user";
import {message} from "ant-design-vue";
import {useUserStore} from '/@/store/modules/user';
import {useMessage} from "/@/hooks/web/useMessage";

interface FormState {
  realName: string;
  phoneNumber: string;
}

const visible = ref<boolean>(false);
const user = ref<object>({})
const projectName = ref<string>('')
const UserForm = ref<any>(null)
const formRef = ref();
const userStore = useUserStore();
const formState = reactive<FormState>({
  realName: '',
  phoneNumber: '',
});
const validPhone = async (rule: RuleObject, value: string) => {
  if (!value) {
    return Promise.reject('请输入电话号码');
  } else if (!isvalidPhone(value)) {
    return Promise.reject('请输入正确的11位手机号码');
  } else {
    return Promise.resolve();
  }
}
const rules = {
  realName: [{required: true, message: '请输入昵称', trigger: 'blur'}],
  phoneNumber: [{required: true, validator: validPhone, trigger: 'blur'}],
};

user.value = getAuthCache<UserInfo>(USER_INFO_KEY)
projectName.value = user.value.projectKey || '未知';
getProjects()
  .then((res) => {
    if (res && user.value.projectKey && res[user.value.projectKey]) {
      projectName.value = res[user.value.projectKey];
    }
  })
  .catch(() => {});
formState.realName = user.value.realName
formState.phoneNumber = user.value.phoneNumber

// 保存配置
const handleOk = async (e: MouseEvent) => {
  formRef.value.validate().then(async () => {
    const {createConfirm} = useMessage();
    createConfirm({
      iconType: 'warning',
      title: () => h('span', '温馨提示'),
      content: () => h('span', '保存配置将会退出系统，是否退出系统'),
      onOk: async () => {
        let res = await modifyApi(formState)
        if (res) {
          message.success('保存成功')
          await userStore.logout(true);
        } else {
          console.log(res)
        }
      },
    });
  }).catch((error: ValidateErrorEntity<FormState>) => {
    console.log('error', error);
  });
};

// 关闭窗口
function close() {
  clear();
}

// 还原数据
function clear() {
  formRef.value.resetFields()
  visible.value = false
  formState.realName = user.value.realName
  formState.phoneNumber = user.value.phoneNumber
}

// 手机号校验方法
function isvalidPhone(str) {
  const reg = 11 && /^((13|14|15|16|17|18|19)[0-9]{1}\d{8})$/
  return reg.test(str)
}

// 修改密码
function password() {
  UserForm.value.visible = true
}

defineExpose({
  visible,
})
</script>

<style scoped lang="less">
.word {
  color: #317EF3;
  cursor: pointer;
}
</style>
