<template>
  <a-modal v-model:visible="visible" @ok="handleOk" okText="保存"
           :maskClosable="false"
           :width="900" @cancel="close" :confirmLoading="confirm">
    <template #title>
      <div class="create-title">
        <span>{{ title?'创建新规则':'更改规则' }}</span>
        <a href="https://alidocs.dingtalk.com/i/nodes/Z0LYK27vwxp80j4xYQ6OVo5Olb4md9eP" target="_blank" rel="noopener noreferrer">如何配置？</a>
      </div>
    </template>
    <a-form :label-col="labelCol" :wrapper-col="wrapperCol" :rules="rules" :model="formState"
            ref="formRef" style="padding-top: 25px">
      <div class="location">
        <p style="margin-bottom: 5px;">1.变量名如果属于多层嵌套关系可通过：a.b.c 表示层级关系。</p>
        <p style="margin: 0">2.限定值如果是字符串类型需加单引号如：'1'，多个值通过逗号</p>
        &nbsp;&nbsp;&nbsp;隔开如：'1','2'，另外数字与字符串不可比较如：'1' != 1。
        <p style="margin-top: 5px;">3.正则表达式验证：<a href='https://regex101.com' target="_blank" style="color: #ff7626;">https://regex101.com</a></p>
      </div>
      <a-form-item label="规则名称:" name="ruleName">
        <a-input v-model:value="formState.ruleName" class="but" placeholder="请输入规则名称"
                 :disabled="!title"
                 allowClear autocomplete='off' style="width: 200px"/>
      </a-form-item>
      <a-form-item label="优先级:" name="priority">
        <a-input-number v-model:value="priority" :min="1" :max="999999"/>
      </a-form-item>
      <a-form-item label="接口:" name="targetKey" required v-if="route.path == '/backConfig/backConfigAlert'">
        <a-select
          v-model:value="targetKey"
          style="width: 200px"
          :disabled="!title"
          placeholder="请选择接口"
          :options="targetKeyDataList"/>
      </a-form-item>
      <a-form-item label="条件项:" required>
        <div class="nesting" style="display: flex">
          <a-form-item name="fieldName">
            <a-select
              v-model:value="formState.fieldName"
              style="width: 100px;margin-right: 10px"
              placeholder="请选择条件项"
              :options="fieldNameOptions"
            />
          </a-form-item>
          <a-form-item>
            <a-input v-model:value="formState.varName" placeholder="请输入变量名(非必填)" allowClear
                     autocomplete='off' style="width: 190px;margin-right: 10px"/>
          </a-form-item>
          <a-form-item name="operator">
            <a-select
              v-model:value="formState.operator"
              style="width: 100px;margin-right: 10px"
              placeholder="请选择判断符"
              :options="operatorOptions"
            />
          </a-form-item>
          <a-form-item name="conditionVal">
            <a-input v-model:value="formState.conditionVal" placeholder="请输入限定值" allowClear
                     autocomplete='off' style="width: 200px;margin-right: 10px"/>
            <a-button @click="increase">
              <template #icon>
                <plus-outlined/>
              </template>
            </a-button>
          </a-form-item>
        </div>
      </a-form-item>
      <div v-for="(item, index) in formState.copySelect"
           :key="index + item.fieldName">
        <template v-if="title?index>=0:index>0">
          <div style="display: flex;padding-left: 50px;">
            <a-form-item>
              <a-select
                v-model:value="item.linker"
                style="width: 60px;margin-right: 10px;margin-left: 30px"
                placeholder="请选择"
                :options="linkerOptions"/>
            </a-form-item>
            <a-form-item>
              <a-select
                v-model:value="item.fieldName"
                style="width: 100px;margin-right: 10px"
                placeholder="请选择条件项"
                :options="fieldNameOptions"/>
            </a-form-item>
            <a-form-item>
              <a-input v-model:value="item.varName" placeholder="请输入变量名(非必填)" allowClear
                       autocomplete='off' style="width: 190px;margin-right: 10px"/>
            </a-form-item>
            <a-form-item>
              <a-select
                v-model:value="item.operator"
                style="width: 100px;margin-right: 10px"
                placeholder="请选择判断符"
                :options="operatorOptions"/>
            </a-form-item>
            <a-form-item :name="['copySelect',index,'conditionVal']" :rules="rules.copyConditionVal">
              <a-input v-model:value="item.conditionVal" placeholder="请输入限定值" allowClear
                       autocomplete='off' style="width: 200px;margin-right: 10px"/>
            </a-form-item>
            <a-button @click="reduce(item,index)">
              <template #icon>
                <minus-outlined/>
              </template>
            </a-button>
          </div>
        </template>
      </div>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import {reactive, ref, UnwrapRef} from "vue";
import {backRuleField, baseRuleOpt, exepAdd, exepUpdate, pageQryApi} from "/@/api/setUp/exepRule";
import {SelectTypes} from 'ant-design-vue/es/select';
import {message} from "ant-design-vue";
import {useCurAppStore} from '/@/store/modules/curApp';
import {PlusOutlined} from '@ant-design/icons-vue';
import {MinusOutlined} from '@ant-design/icons-vue';
import {timingSafeEqual} from "crypto";
import {AddApi, updateApi} from "/@/api/setUp/giveAnAlarm/giveAnAlarm";
import {ValidateErrorEntity} from "ant-design-vue/es/form/interface";
import {useRoute} from "vue-router";
import {getAppInfoApi} from "/@/api/home/appList";

const curAppStore = useCurAppStore();
const visible = ref<boolean>(false);
const title = ref<boolean>(false);
const confirm = ref<boolean>(false);
const linker = ref<string[]>([]);
const linkerOptions = ref<SelectTypes['options']>([]);
const fieldNameOptions = ref<SelectTypes['options']>([]);
const operatorOptions = ref<SelectTypes['options']>([]);
const priority = ref<number>(1);
const id = ref<number | null>(null);
const emits = defineEmits(["FatherClick"]);
const labelCol = ref({span: 4});
const wrapperCol = ref({span: 20});
const formRef = ref();
const route = useRoute();
const targetKeyDataList = ref<SelectTypes['options']>([]);
const targetKey = ref<string[]>([]);

interface FormState {
  ruleName: string;
  fieldName: Array<any>;
  operator: Array<any>;
  conditionVal: string;
  copySelect: Array<any>;
  varName: string;
}

let formState: UnwrapRef<FormState> = reactive({
  ruleName: '',
  fieldName: [],
  operator: [],
  conditionVal: '',
  copySelect:[],
  varName: ''
});

const targetKeyValid = (rule, value, callback) => {
  if (targetKey.value.length == 0) {
    return new Promise((resolve, reject) => {
      reject('请选择接口')
    })
  } else {
    return Promise.resolve()
  }
}

const priorityValid = (rule, value, callback) => {
  if (!priority.value) {
    return new Promise((resolve, reject) => {
      reject('请输入优先级')
    })
  } else {
    return Promise.resolve()
  }
}
const rules = {
  ruleName: [{required: true, message: '请输入规则名称', trigger: 'change'}],
  targetKey: [{required: true, validator: targetKeyValid, trigger: 'change'}],
  fieldName: [{required: true, message: '请选择条件项', trigger: 'change'}],
  operator: [{required: true, message: '请选择判断符', trigger: 'change'}],
  conditionVal: [{required: true, message: '请选择限定值', trigger: 'change'}],
  copyConditionVal:[{required: true,  message: '请选择限定值', trigger: ['blur','change']}],
  priority:[{required: true, validator: priorityValid, trigger: 'blur'},],
};

// 减少
function reduce(item, index) {
  formState.copySelect.splice(index, 1)
}

// 增加
function increase() {
  let obj = {
    linker: 'AND',
    varName: '',
    conditionVal: '',
    fieldName: 'args',
    operator: '<='
  }
  formState.copySelect.push(obj)
}

// 确认按钮
const handleOk = async () => {
  formRef.value.validate().then(async () => {
    if (title.value) {
      let params = {
        ruleName: formState.ruleName, // 规则名称
        appName: curAppStore.getAppName, // 应用名称
        targetKey: targetKey.value.length==0?curAppStore.getTargetKey:targetKey.value, // 接口api
        priority: priority.value, // 优先级
        items: [{
          fieldName: formState.fieldName,
          conditionVal: formState.conditionVal,
          varName: formState.varName,
          operator: formState.operator,
        }, ...formState.copySelect],
      }
      confirm.value = false
      let res = await exepAdd(params)
      if (res) {
        message.success('创建成功');
        if(route.path == '/backConfig/backConfigAlert'){
          emits('GetClick')
        }else {
          emits('FatherClick');
        }
        close();
      } else {
        confirm.value = false
      }
    } else {
      let params = {
        id: id.value,
        ruleName: formState.ruleName, // 规则名称
        appName: curAppStore.getAppName, // 应用名称
        targetKey: targetKey.value.length==0?curAppStore.getTargetKey:targetKey.value, // 接口api
        priority: priority.value, // 优先级
        items: [{
          fieldName: formState.fieldName,
          conditionVal: formState.conditionVal,
          varName: formState.varName,
          operator: formState.operator,
        }, ...formState.copySelect.slice(1)],
      }
      confirm.value = false
      let res = await exepUpdate(params)
      if (res) {
        message.success('更改成功');
        if(route.path == '/backConfig/backConfigAlert'){
          emits('GetClick')
        }else {
          emits('FatherClick');
        }
        close();
      }
      confirm.value = false
    }

  }).catch((error: ValidateErrorEntity<FormState>) => {
    confirm.value = false
    console.log('error', error);
  });
  confirm.value = true
}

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
  formState.ruleName = ''
  formState.fieldName = []
  formState.operator = []
  formState.conditionVal = ''
  formState.varName = ''
  priority.value = 1
  formState.copySelect = []
  targetKey.value = []
}

// 请求
(async () => {
  // 接口下拉框
  let infoApi = await getAppInfoApi(curAppStore.getAppName)
  targetKeyDataList.value = Object.entries(infoApi).map(([value, label]) => {
    return {value, label};
  })
  // 或者并且
  let linker = {AND: "并且", OR: "或者"}
  linkerOptions.value = Object.entries(linker).map(([value, label]) => {
    return {value, label};
  })
  // 请求条件项
  let condition = await backRuleField()
  fieldNameOptions.value = Object.entries(condition).map(([value, label]) => {
    return {value, label};
  })
  // 请求判断符
  let res = await baseRuleOpt()
  operatorOptions.value = Object.entries(res).map(([value, label]) => {
    return {value, label};
  })
})()

defineExpose({
  visible,
  title,
  id,
  formState,
  priority,
  targetKey,
})
</script>

<style scoped lang="less">
::v-deep(.ant-modal-body){
  position: relative!important;
}
.location{
  color: #bfbfbf;
  width: 400px;
  position: absolute;
  right: 100px;
}
.but_box {
  display: flex;
  justify-content: space-between;
  align-items: center;

  .but {
    width: 260px;
  }
}
</style>
