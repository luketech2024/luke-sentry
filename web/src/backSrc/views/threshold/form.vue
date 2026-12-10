<template>
  <a-modal v-model:visible="visible" @ok="handleOk" okText="保存"
           :maskClosable="false"
           :width="500" @cancel="close()" :confirmLoading="confirm">
    <template #title>
      <div class="create-title">
        <span>{{ title ? '创建新告警配置' : '更改告警配置' }}</span>
        <a href="https://alidocs.dingtalk.com/i/nodes/QjXmLRyz4G5VGRylz7jPWZpaD19v6NK2" target="_blank" rel="noopener noreferrer">如何配置？</a>
      </div>
    </template>
    <a-form :label-col="labelCol" :wrapper-col="wrapperCol" style="padding-top: 25px" :rules="rules"
            :model="formState" ref="formRef">
      <a-form-item label="告警名称:" name="alerterName">
        <a-input v-model:value="formState.alerterName" class="but" placeholder="请输入规则名称"
                 :disabled="!title"
                 allowClear autocomplete='off'/>
      </a-form-item>
      <a-form-item label="阈值类型:" name="thresholdType">
        <a-select
          v-model:value="formState.thresholdType"
          :disabled="!title"
          class="but"
          placeholder="请选择阈值类型"
          :options="thresholdTypeOptions"
        />
      </a-form-item>
      <a-form-item label="接口:" name="targetKey" required v-if="route.path == '/backConfig/threshold' && formState.thresholdType == 'SUCC_RATE'">
        <a-select
          v-model:value="targetKey"
          style="width: 200px"
          :disabled="!title"
          placeholder="请选择接口"
          :options="targetKeyDataList"/>
      </a-form-item>
      <a-form-item label="检查单位周期:" name="checkNumber" v-if="formState.thresholdType != 'STATUS_RATE'">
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
      <a-form-item label="阈值下限:" name="thresholdValue" v-if="formState.thresholdType != 'STATUS_RATE'">
        <a-input-number v-model:value="formState.thresholdValue" :min="1" :max="999999"/>
        <a-tooltip>
          <template #title>低于该值时触发告警</template>
          <QuestionCircleOutlined style="font-size: 18px;padding-left: 5px;color: #ff954f;"/>
        </a-tooltip>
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
import {QuestionCircleOutlined} from '@ant-design/icons-vue';
import {SelectTypes} from 'ant-design-vue/es/select';
import {
  bizMethodApi,
  dateUnitApi,
  noticeMethodApi, updateApi
} from "/@/api/setUp/giveAnAlarm/giveAnAlarm";
import {ValidateErrorEntity} from 'ant-design-vue/es/form/interface';
import {useCurAppStore} from "/@/store/modules/curApp";
import {
  alerterThresholdAddApi,
  alerterThresholdUpdateApi,
  thresholdTypeApi
} from "/@/api/threshold/threshold";
import {useRoute} from "vue-router";
import {getAppInfoApi} from "/@/api/home/appList";

const visible = ref<boolean>(false);
const title = ref<boolean>(false);
const confirm = ref<boolean>(false);
const labelCol = ref({span: 8});
const wrapperCol = ref({span: 10});
const emits = defineEmits(["FatherClick"])
const checkCycleOptions = ref<SelectTypes['options']>([]);
const thresholdTypeOptions = ref<SelectTypes['options']>([]);
const noticeMethodOptions = ref<SelectTypes['options']>([]);
const noticeUsersOptions = ref<SelectTypes['options']>([]);
const formRef = ref();
const id = ref<number | null>(null);
const route = useRoute()
const targetKeyDataList = ref<SelectTypes['options']>([]);
const targetKey = ref<string[]>([]);

interface FormState {
  alerterName: string;
  checkNumber: number | undefined;
  checkCycle: string | undefined;
  thresholdType: number | null;
  thresholdValue: number | undefined;
  noticeMethod: string | undefined;
  noticeConfig: string;
  noticeUsers: Array<any> | string | undefined;
}

let formState: UnwrapRef<FormState> = reactive({
  alerterName: '',
  checkNumber: 1,
  checkCycle: undefined,
  thresholdType: null,
  thresholdValue: 1,
  noticeMethod: undefined,
  noticeConfig: '',
  noticeUsers: []
});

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
      reject('请选择阈值类型')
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
const thresholdValid = (rule, value, callback) => {
  if (!value) {
    return new Promise((resolve, reject) => {
      reject('请输入阈值下限')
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
const targetKeyValid = (rule, value, callback) => {
  if (targetKey.value.length == 0) {
    return new Promise((resolve, reject) => {
      reject('请选择接口')
    })
  } else {
    return Promise.resolve()
  }
}
const rules = {
  alerterName: [{required: true, message: '请输入告警名称', trigger: 'blur'},],
  checkCycle: [{required: true, validator: cycleValid, trigger: 'change'},],
  targetKey: [{required: true, validator: targetKeyValid, trigger: 'change'}],
  thresholdType: [{required: true, validator: ruleIdValid, trigger: 'change'},],
  noticeMethod: [{required: true, message: '请选择告警方式', trigger: 'change'},],
  noticeUsers: [{required: true, validator: userValid, trigger: 'change'},],
  thresholdValue: [{required: true, validator: thresholdValid, trigger: 'blur'},],
  checkNumber: [{required: true, validator: checkValid, trigger: 'change'},],
};


// 确认按钮
const handleOk = async () => {
  confirm.value = true
  formRef.value.validate().then(async () => {
    console.log(title.value)
    let params = {
        alerterName: formState.alerterName, // 规则名称
        appName: curAppStore.getAppName, // 应用名称
        checkNumber: formState.checkNumber, // 单位数
        checkCycle: formState.checkCycle, // 检查单位周期：MINUTE-分钟 HOUR-小时 DAY-天
        thresholdType: formState.thresholdType, // 阈值类型
        thresholdValue: formState.thresholdValue, // 阈值，小于该值告警
        noticeConfig: formState.noticeConfig, // 配置参数：非必填
        noticeMethod: formState.noticeMethod, // 通知方式：DING_TALK - 钉钉，SMS - 短信，VOICE - 电话语音
        noticeUsers: formState.noticeUsers.join(','), // 通知用户id，通过','隔开
        targetKey: route.path == '/threshold'?curAppStore.getTargetKey:targetKey.value, // 接口api
      }
      if (formState.thresholdType == 'STATUS_RATE') {
        params.checkCycle = 'MINUTE'
        params.checkNumber = 1
        params.thresholdValue = 1
        params.targetKey = 'status.' + curAppStore.getAppName + '.collect'
      }else if (formState.thresholdType == 'JVM_RATE' || formState.thresholdType == 'CPU_RATE') {
        params.targetKey = 'jvm.' + curAppStore.getAppName + '.collect'
      }else if (formState.thresholdType == 'GC_RATE') {
        params.targetKey = 'gc.' + curAppStore.getAppName + '.collect'
      }
    if (title.value) {
      let res = await alerterThresholdAddApi(params)
      console.log(res)
      if (res) {
        message.success('创建成功');
        if(route.path == '/backConfig/threshold'){
          emits('GetClick')
        }else {
          emits('FatherClick');
        }
        close()
        confirm.value = false
      }
    } else {
      params.id = id.value
      let res = await alerterThresholdUpdateApi(params)
      console.log(res)
      if (res) {
        message.success('编辑成功');
        if(route.path == '/backConfig/threshold'){
          emits('GetClick')
        }else {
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
  formState.thresholdType = null
  formState.thresholdValue = 1
  formState.noticeMethod = undefined
  formState.noticeConfig = ''
  formState.noticeUsers = []
  targetKey.value = []
}

// 请求
(async () => {
  // 接口下拉框
  let infoApi = await getAppInfoApi(curAppStore.getAppName)
  targetKeyDataList.value = Object.entries(infoApi).map(([value, label]) => {
    return {value, label};
  })
  // 请求基础信息-时间单位
  let time = await dateUnitApi()
  checkCycleOptions.value = Object.entries(time).map(([value, label]) => {
    return {value, label};
  })
  // 请求基础信息-通知方式、
  let notice = await noticeMethodApi()
  noticeMethodOptions.value = Object.entries(notice).map(([value, label]) => {
    return {value, label};
  })
  // 请求阈值类型
  let list = await thresholdTypeApi()
  thresholdTypeOptions.value = Object.entries(list).map(([value, label]) => {
    return {value, label};
  })
  if (route.path == '/threshold') {
    thresholdTypeOptions.value = thresholdTypeOptions.value?.filter((item)=>{
      return item.value == 'SUCC_RATE'
    })
  }
  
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
.nesting{
  display: flex;
  height: 32px;
}
</style>
