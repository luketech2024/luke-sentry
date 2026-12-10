<template>
  <a-modal v-model:visible="visible" @ok="handleOk" okText="保存"
           :maskClosable="false"
           :width="500" @cancel="close()" :confirmLoading="confirm">
    <template #title>
      <div class="create-title">
        <span>{{ title ? '创建新告警配置' : '更改告警配置' }}</span>
        <a href="https://alidocs.dingtalk.com/i/nodes/6wPdlBDrQk4JY02DB60LVXKx72oEGeL5"
           target="_blank" rel="noopener noreferrer">如何配置？</a>
      </div>
    </template>
    <a-form :label-col="labelCol" :wrapper-col="wrapperCol" style="padding-top: 25px" :rules="rules"
            :model="formState" ref="formRef">
      <a-form-item label="告警名称:" name="alerterName">
        <a-input v-model:value="formState.alerterName" class="but" placeholder="请输入规则名称"
                 :disabled="!title"
                 allowClear autocomplete='off'/>
      </a-form-item>
      <a-form-item label="检查单位周期:" name="checkNumber">
        <div class="nesting">
          <a-input-number v-model:value="formState.checkNumber" :min="1" :max="999999"/>
          <a-form-item name="checkCycle">
            <a-select
              v-model:value="formState.checkCycle"
              placeholder="请选择单位周期"
              :options="checkCycleOptions"
            />
          </a-form-item>
        </div>
      </a-form-item>
      <a-form-item label="异常规则ID:" name="excepRuleId">
        <a-select v-model:value="formState.excepRuleId" @select="select">
          <a-select-option
            class="but"
            v-for="item in excepRuleIdOptions"
            :key="item.value + '___' + item.label.targetKey"
            :value="item.value"
          >{{ item.label.ruleName }}
          </a-select-option>
        </a-select>
      </a-form-item>
      <a-form-item label="命中次数:" name="hitCount">
        <a-input-number v-model:value="formState.hitCount" :min="1" :max="999999"/>
      </a-form-item>
      <a-form-item label="通知方式:" name="noticeMethod">
        <a-select
          v-model:value="formState.noticeMethod"
          class="but"
          placeholder="请选择通知方式"
          :options="noticeMethodOptions"
        />
      </a-form-item>
      <a-form-item label="配置参数:">
        <a-textarea v-model:value="formState.noticeConfig" placeholder="请输入配置参数" class="but"/>
      </a-form-item>
      <a-form-item label="通知用户ID:" name="noticeUsers">
        <a-select
          v-model:value="formState.noticeUsers"
          mode="multiple"
          style="width: 100%"
          placeholder="请选择通知用户ID"
          :options="noticeUsersOptions"
          optionFilterProp="label"
        >
        </a-select>
      </a-form-item>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import {reactive, ref, UnwrapRef,} from "vue";
import {message} from 'ant-design-vue';
import {SelectTypes} from 'ant-design-vue/es/select';
import {
  AddApi,
  bizMethodApi,
  dateUnitApi,
  noticeMethodApi, updateApi
} from "/@/api/setUp/giveAnAlarm/giveAnAlarm";
import {listApi} from "/@/api/setUp/exepRule";
import {RuleParams} from "/@/api/setUp/model/exepRuleModel";
import {ValidateErrorEntity} from 'ant-design-vue/es/form/interface';
import {useCurAppStore} from "/@/store/modules/curApp";
import {useRoute} from "vue-router";
import {getAppInfoApi} from "/@/api/home/appList";

const visible = ref<boolean>(false);
const title = ref<boolean>(false);
const confirm = ref<boolean>(false);
const labelCol = ref({span: 8});
const wrapperCol = ref({span: 10});
const emits = defineEmits(["FatherClick"])
const checkCycleOptions = ref<SelectTypes['options']>([]);
const excepRuleIdOptions = ref<SelectTypes['options']>([]);
const noticeMethodOptions = ref<SelectTypes['options']>([]);
const noticeUsersOptions = ref<SelectTypes['options']>([]);
const formRef = ref();
const id = ref<number | null>(null);
const route = useRoute();
const targetKey = ref<string>('')

interface FormState {
  alerterName: string;
  checkNumber: number | undefined;
  checkCycle: string | undefined;
  excepRuleId: number | null;
  hitCount: number | undefined;
  noticeMethod: string | undefined;
  noticeConfig: string;
  noticeUsers: Array<any> | string | undefined;
}

let formState: UnwrapRef<FormState> = reactive({
  alerterName: '',
  checkNumber: 1,
  checkCycle: undefined,
  excepRuleId: null,
  hitCount: 1,
  noticeMethod: undefined,
  noticeConfig: '',
  noticeUsers: []
});

function select(value, option) {
  targetKey.value = option.key.split('___')[1]
  formState.excepRuleId = value
}

const curAppStore = useCurAppStore();
const userValid = (rule, value, callback) => {
  if (!value.length) {
    return new Promise((resolve, reject) => {
      reject('请选择用户')
    })
  } else {
    return Promise.resolve()
  }
}
const ruleIdValid = (rule, value, callback) => {
  if (!value) {
    return new Promise((resolve, reject) => {
      reject('请选择异常规则ID')
    })
  } else {
    return Promise.resolve()
  }
}
const cycleValid = (rule, value, callback) => {
  if (!value) {
    return new Promise((resolve, reject) => {
      reject('请选择单位周期')
    })
  } else {
    return Promise.resolve()
  }
}
const checkValid = (rule, value, callback) => {
  if (!value) {
    return new Promise((resolve, reject) => {
      reject('请输入')
    })
  } else {
    return Promise.resolve()
  }
}
const hitValid = (rule, value, callback) => {
  if (!value) {
    return new Promise((resolve, reject) => {
      reject('请输入命中次数')
    })
  } else {
    return Promise.resolve()
  }
}
const rules = {
  alerterName: [{required: true, message: '请输入告警名称', trigger: 'change'},],
  checkCycle: [{required: true, validator: cycleValid, trigger: 'change'},],
  excepRuleId: [{required: true, validator: ruleIdValid, trigger: 'change'},],
  noticeMethod: [{required: true, message: '请选择告警方式', trigger: 'change'},],
  noticeUsers: [{required: true, validator: userValid, trigger: 'change'},],
  checkNumber: [{required: true, validator: checkValid, trigger: 'change'},],
  hitCount: [{required: true, validator: hitValid, trigger: 'blur'},],
};

// 确认按钮
const handleOk = async () => {
  confirm.value = true
  formRef.value.validate().then(async () => {
    if (title.value) {
      let params = {
        alerterName: formState.alerterName, // 告警名称
        checkNumber: formState.checkNumber, // 单位数
        checkCycle: formState.checkCycle, // 检查单位周期：MINUTE-分钟 HOUR-小时 DAY-天
        excepRuleId: formState.excepRuleId, // 异常规则ID
        hitCount: formState.hitCount, // 命中次数
        noticeConfig: formState.noticeConfig, // 配置参数：非必填
        noticeMethod: formState.noticeMethod, // 通知方式：DING_TALK - 钉钉，SMS - 短信，VOICE - 电话语音
        noticeUsers: formState.noticeUsers.join(','), // 通知用户id，通过','隔开
        appName: curAppStore.getAppName, // 应用名称
        targetKey: route.path == '/backConfig/backGiveAnAlarm' ? targetKey.value : curAppStore.getTargetKey, // 接口api
      }
      let res = await AddApi(params)
      console.log(res)
      if (res) {
        message.success('创建成功');
        if (route.path == '/backConfig/backGiveAnAlarm') {
          emits('GetClick')
        } else {
          emits('FatherClick');
        }
        close()
        confirm.value = false
      }
    } else {
      let params = {
        id: id.value, // 告警id
        alerterName: formState.alerterName, // 告警名称
        checkNumber: formState.checkNumber, // 单位数
        checkCycle: formState.checkCycle, // 检查单位周期：MINUTE-分钟 HOUR-小时 DAY-天
        excepRuleId: formState.excepRuleId, // 异常规则ID
        hitCount: formState.hitCount, // 命中次数
        noticeConfig: formState.noticeConfig, // 配置参数：非必填
        noticeMethod: formState.noticeMethod, // 通知方式：DING_TALK - 钉钉，SMS - 短信，VOICE - 电话语音
        noticeUsers: formState.noticeUsers.join(','), // 通知用户id，通过','隔开
        appName: curAppStore.getAppName, // 应用名称
        targetKey: route.path == '/backConfig/backGiveAnAlarm' ? targetKey.value : curAppStore.getTargetKey, // 接口Api
      }
      let res = await updateApi(params)
      console.log(res)
      if (res) {
        message.success('编辑成功');
        if (route.path == '/backConfig/backGiveAnAlarm') {
          emits('GetClick')
        } else {
          emits('FatherClick');
        }
        close()
        confirm.value = false
      }
    }
  })
    .catch((error: ValidateErrorEntity<FormState>) => {
      confirm.value = false
      console.log('error', error);
    });
};

// 关闭窗口
function close() {
  clear();
}

// 还原数据
function clear() {
  formRef.value.resetFields();
  visible.value = false
  title.value = false
  confirm.value = false
  formState.alerterName = ''
  formState.checkNumber = 1
  formState.checkCycle = undefined
  formState.excepRuleId = null
  formState.hitCount = 1
  formState.noticeMethod = undefined
  formState.noticeConfig = ''
  formState.noticeUsers = []
}

// 请求
(async () => {
  // 请求基础信息-时间单位
  let time = await dateUnitApi()
  checkCycleOptions.value = Object.entries(time).map(([value, label]) => {
    return {value, label};
  })
  // 请求基础信息-通知方式
  let notice = await noticeMethodApi()
  noticeMethodOptions.value = Object.entries(notice).map(([value, label]) => {
    return {value, label};
  })
  // 请求异常规则-查询异常规则列表
  let params: RuleParams = {
    appName: curAppStore.getAppName,
    targetKey: route.path == '/backConfig/backGiveAnAlarm' ? '*' : curAppStore.getTargetKey
  }
  let list = await listApi(params)
  excepRuleIdOptions.value = Object.entries(list).map(([value, label]) => {
    value = label.id
    label = {
      ruleName: label.ruleName,
      targetKey: label.targetKey
    }
    return {value, label};
  })
  console.log('数据```', excepRuleIdOptions.value)
  // 请求基础信息-获取项目用户
  let biz = await bizMethodApi()
  noticeUsersOptions.value = Object.entries(biz).map(([value, label]) => {
    return {value, label};
  })
})()

defineExpose({
  visible,
  title,
  formState,
  id,
  targetKey,
})
</script>

<style scoped lang="less">
.nesting {
  display: flex;
  height: 32px;
}
</style>
