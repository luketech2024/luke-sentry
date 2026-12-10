<template>
  <div>
    <a-modal v-model:visible="visible" width="30%" title="修改密码" @ok="handleOk" :maskClosable="false" @cancel="close">
      <div style="height: 24px"></div>
      <a-form
        :model="formState"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 15 }"
        ref="formRef"
        :rules="rules"
      >
        <a-form-item label="旧密码" name="oldPassword">
          <a-input-password v-model:value="formState.oldPassword" />
        </a-form-item>
        <a-form-item label="新密码" name="newPassword">
          <a-input-password v-model:value="formState.newPassword" />
        </a-form-item>
        <a-form-item label="确认密码" name="password">
          <a-input-password v-model:value="formState.password" />
        </a-form-item>
      </a-form>
    </a-modal>
  </div>
</template>
<script lang="ts" setup>
import {ref, reactive, h} from 'vue';
import {modifyApi} from "/@/api/userData/modify";
import {message} from "ant-design-vue";
import {getUserInfo} from "/@/api/sys/user";
import {ValidateErrorEntity} from "ant-design-vue/es/form/interface";
import {useMessage} from "/@/hooks/web/useMessage";
import {useUserStore} from "/@/store/modules/user";
import {getAuthCache} from "/@/utils/auth";
import {UserInfo} from "/#/store";
import {USER_INFO_KEY} from "/@/enums/cacheEnum";
import { encryptByMd5 } from '/@/utils/cipher';

const confirmPass = (rule, value, callback) => {
  if (value) {
    if (formState.newPassword !== value) {
      return Promise.reject('两次输入的密码不一致');
    } else {
      return Promise.resolve();
    }
  } else {
    return Promise.reject('请再次输入密码');
  }
}
const userStore = useUserStore();
const user = ref<object>({})

interface FormState {
  oldPassword: string;
  newPassword: string;
  password: string;
}

const visible = ref<boolean>(false);
user.value = getAuthCache<UserInfo>(USER_INFO_KEY)
const formState = reactive<FormState>({
  oldPassword: '',
  newPassword: '',
  password: '',
});
const formRef = ref();
const rules = {
  oldPassword: [{required: true, message: '请输入旧密码', trigger: 'blur'}],
  newPassword: [{required: true, message: '请输入新密码', trigger: 'blur'}],
  password: [{required: true, validator: confirmPass, trigger: 'blur'}],
};



const handleOk = (e: MouseEvent) => {
  formRef.value.validate().then(async () => {
    const {createConfirm} = useMessage();
    createConfirm({
      iconType: 'warning',
      title: () => h('span', '温馨提示'),
      content: () => h('span', '修改密码后将会退出系统，是否退出系统'),
      onOk: async () => {
        let params = {realName: user.value.realName, phoneNumber: user.value.phoneNumber,oldPwd: encryptByMd5(formState.oldPassword), newPwd: encryptByMd5(formState.password)}
        let res = await modifyApi(params)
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
}

defineExpose({
  visible,
})
</script>

<style scoped lang="less">

</style>
