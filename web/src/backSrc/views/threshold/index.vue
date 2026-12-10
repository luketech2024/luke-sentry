<template>
  <div>
    <div class="p-4">
      <div class="box">
        <div>
          <a-button type="primary" @click="establish">
            创建新告警配置
            <PlusOutlined/>
          </a-button>
        </div>
        <div class="box_head" v-if="route.path =='/backConfig/threshold'">
          <div class="box_head">
            <span style="line-height: 32px">规则名称:</span>
            <a-input v-model:value="ruleName" placeholder="规则名称" class="aLeft"/>
          </div>
          <div class="box_head ml-10px">
            <span style="line-height: 32px">所属接口:</span>
            <a-select
              v-model:value="targetKey"
              placeholder="请选择判断符"
              class="aLeft"
              :options="targetKeyDataList"/>
          </div>
          <a-button type="primary" class="ml-10px" @click="queryList">
            查询
            <search-outlined/>
          </a-button>
          <a-button class="ml-10px" @click="resetFilter">
            重置
            <sync-outlined/>
          </a-button>
        </div>
      </div>
    </div>
    <a-table :columns="columns" :data-source="data.list" :pagination="false" :scroll="{ x: 2500 }"
             rowKey='id'>
      <template #action="{ record }">
        <a-button type="link" style="padding: 0" @click="edit(record)">编辑</a-button>
        |
        <a-popconfirm
          title="是否确认删除？"
          ok-text="是"
          cancel-text="否"
          @confirm="remove(record)"
          @cancel="cancel"
        >
          <a-button type="link" style="padding: 0">删除</a-button>
        </a-popconfirm>
      </template>
      <template #checkCycle="{ record }">
        {{ record.checkNumber + record.checkCycleName }}
      </template>
      <template #noticeMethod="{ record }">
        {{ record.noticeMethodName }}
      </template>
      <template #enableStatus="{ record }">
        <a-switch :loading="loadingStatus" :checked="record.enableStatus === 1"
                  @change="enableStatusMethod(record)"/>
      </template>
      <template #noticeUsers="{ record }">
        {{ record.noticeUsersName }}
      </template>
      <!-- 接口 -->
      <!-- <template #sid="{ record }">
         <span v-if="sidName[record.targetKey]">{{
             sidName[record.targetKey] ? sidName[record.targetKey] : record.targetKey
           }}</span>
        <a-tooltip placement="topLeft" v-else>
          <template #title>
            <div>
              {{ record.targetKey }}
            </div>
          </template>
          <div class="boxConfig">
            {{ record.targetKey }}
          </div>
        </a-tooltip>
      </template> -->
      <template #noticeConfig="{ record }">
        <a-tooltip placement="topLeft">
          <template #title>
            <span>{{ record.noticeConfig }}</span>
          </template>
          <div class="noticeConfig">
            {{ record.noticeConfig }}
          </div>
        </a-tooltip>
      </template>
    </a-table>
    <a-pagination
      v-if="route.path =='/backConfig/threshold'"
      class="pager"
      v-model:current="pageModel.page"
      show-size-changer
      :page-size="pageModel.size"
      :total="pageModel.total"
      :show-total="(total) => `共 ${total} 个`"
      @change="handlePageChange"
      @showSizeChange="handleizeChange"
    />
    <Form ref="box" @FatherClick="request" @GetClick="queryList"/>
  </div>
</template>

<script setup lang="ts">
import {h, reactive, ref} from "vue";
import {PlusOutlined} from '@ant-design/icons-vue';
import Form from './form.vue'
import {RuleParams} from "/@/api/setUp/model/exepRuleModel";
import {message} from "ant-design-vue";
import {
  bizMethodApi, dateUnitApi,
  noticeMethodApi
} from "/@/api/setUp/giveAnAlarm/giveAnAlarm";
import {useCurAppStore} from "/@/store/modules/curApp";
import {
  alerterThresholdChangeStateApi,
  alerterThresholdDeleteApi,
  alerterThresholdGetListApi, thresholdTypeApi
} from "/@/api/threshold/threshold";
import {useMessage} from "/@/hooks/web/useMessage";
import {useRoute} from "vue-router";
import {SelectTypes} from "ant-design-vue/es/select";
import {thresholdQryApi} from "/@/api/setUp/exepRule";
import {getAppInfoApi} from "/@/api/home/appList";
import { json } from "stream/consumers";

interface InterfaceErrorData {
  list: Array<object>;//列表数据
}

const columns = reactive([
  {
    title: '阈值告警项',
    key: 'warn',
    dataIndex: 'warn',
    width: 250,
  },
  {
    title: '规则ID',
    dataIndex: 'id',
    key: 'id',
    width: 100,
  },
  {
    title: '告警名称',
    key: 'alerterName',
    dataIndex: 'alerterName',
    width: 250,
  },
  {
    title: '应用名称',
    key: 'appName',
    dataIndex: 'appName',
  },
  {
    title: '配置参数',
    key: 'noticeConfig',
    slots: {customRender: 'noticeConfig',},
    width: 250,
  },
  {
    title: '阈值类型',
    dataIndex: 'thresholdTypeName',
    key: 'thresholdTypeName',
    width: 250,
  },
  {
    title: '阈值下限',
    key: 'thresholdValue',
    dataIndex: 'thresholdValue',
    width: 250,
  },
  {
    title: '检查单位周期',
    key: 'checkCycle',
    slots: {customRender: 'checkCycle'},
    width: 250,
  },
  {
    title: '通知方式',
    key: 'noticeMethod',
    slots: {customRender: 'noticeMethod'},
    width: 250,
  },
  {
    title: '通知的用户',
    key: 'noticeUsers',
    slots: {customRender: 'noticeUsers'},
    width: 250,
  },
  {
    title: '状态',
    key: 'enableStatus',
    slots: {customRender: 'enableStatus'},
    fixed: 'right',
  },
  {
    title: '操作',
    key: 'action',
    slots: {customRender: 'action'},
    fixed: 'right',
  },
])
const data = reactive<InterfaceErrorData>({list: [],})
const box = ref<any>(null)
const curAppStore = useCurAppStore()
const loadingStatus = ref<boolean>(false)
const route = useRoute()
const ruleName = ref<string>('')
const targetKey = ref<string>('*')
const targetKeyDataList = ref<SelectTypes['options']>([])
const sidName = ref<object>({})
const pageModel = reactive({
  page: 1,
  size: 10,
  total: 0,
});

// 重置按钮
function resetFilter() {
  ruleName.value = ''
  targetKey.value = '*'
}

// 状态控制请求
async function enableStatusMethod(record) {
  loadingStatus.value = true
  const {createConfirm} = useMessage();
  createConfirm({
    iconType: 'warning',
    title: () => h('span', '温馨提示'),
    content: () => h('span', '是否确认执行该操作'),
    onOk: async () => {
      if (record.enableStatus == 1) {
        let params = {
          id: record.id,
          enableStatus: 0
        }
        let res = await alerterThresholdChangeStateApi(params)
        loadingStatus.value = false
        if(route.path == '/backConfig/threshold'){
          await getList()
        }else {
          await request()
        }
        message.success('处理成功');
      } else {
        let params = {
          id: record.id,
          enableStatus: 1
        }
        let res = await alerterThresholdChangeStateApi(params)
        loadingStatus.value = false
        if(route.path == '/backConfig/threshold'){
          await getList()
        }else {
          await request()
        }
        message.success('处理成功');
      }
    },
    onCancel: async () => {
      loadingStatus.value = false
    }
  });
}

// 删除按钮
async function remove(record) {
  let params = record.id
  let res = await alerterThresholdDeleteApi(params)
  if (res) {
    message.success('确认删除');
  }
  if(route.path == '/backConfig/threshold'){
    await queryList()
  }else {
    await request()
  }
}

// 取消删除
const cancel = () => {
  message.error('取消删除')
};

// 创建新规则按钮
function establish() {
  box.value.visible = true
  box.value.title = true
}

// 编辑规则按钮
function edit(record) {
  console.log(record)
  box.value.visible = true
  box.value.formState.alerterName = record.alerterName
  box.value.formState.checkNumber = record.checkNumber
  box.value.formState.checkCycle = record.checkCycle
  box.value.formState.thresholdType = record.thresholdType
  box.value.formState.thresholdValue = record.thresholdValue
  box.value.formState.noticeMethod = record.noticeMethod
  box.value.formState.noticeConfig = record.noticeConfig
  box.value.formState.noticeUsers = record.noticeUsers.split(',')
  box.value.targetKey = route.path == '/backConfig/threshold'? record.targetKey:[]
  box.value.id = record.id
}

async function request() {
  let params: RuleParams = {appName: curAppStore.getAppName, targetKey: curAppStore.getTargetKey}
  data.list = await alerterThresholdGetListApi(params);
  await common()
}

// 分页查询
async function getList() {
  let params: any = {
    appName: curAppStore.getAppName,
    targetKey: targetKey.value,
    ruleName: ruleName.value,
    pageSize: pageModel.size,
    page: pageModel.page
  }
  let res = await thresholdQryApi(params)
  console.log('请求', res)
  if (res && res.records) {
    data.list = res.records;
    pageModel.total = res.total;
  }
  await common()
}

// 查询按钮
async function queryList() {
  let params: any = {
    appName: curAppStore.getAppName,
    targetKey: targetKey.value,
    ruleName: ruleName.value,
    pageSize: pageModel.size,
    page: 1
  }
  let res = await thresholdQryApi(params)
  console.log('请求', res)
  if (res && res.records) {
    data.list = res.records;
    pageModel.total = res.total;
    pageModel.page = res.page;
  }
  await common()
}

const handlePageChange = () => {
  getList();
};

const handleizeChange = (_, size) => {
  pageModel.page = 1;
  pageModel.size = size;
  getList();
};

if (route.path != '/backConfig/threshold') {
  request()
  columns.splice(0, 1)
} else {
  columns.splice(1, 1)
  getAppInfoApi(curAppStore.getAppName).then(res => {
    sidName.value = JSON.parse(JSON.stringify(res))
    targetKeyDataList.value = Object.entries(res).map(([value, label]) => {
      return {value, label};
    })
    targetKeyDataList.value.unshift({value: '*', label: '全部'})
    queryList()
  }).catch(err => {
    console.log(err)
  })
}
async function common(){
  // 获取(通知用户,通知方式,时间单位)转义
  let resA = await bizMethodApi()
  let method = await noticeMethodApi()
  let time = await dateUnitApi()
  let threshold = await thresholdTypeApi()
  for (let listElement of data.list) {
    let user = listElement.noticeUsers.split(',');
    let notice = ''
    user.forEach((el, index) => {
      let numName = resA[el] + (index != user.length - 1 ? ',' : '')
      notice += numName
    })
    listElement.noticeUsersName = notice;
    listElement.noticeMethodName = method[listElement.noticeMethod]
    listElement.checkCycleName = time[listElement.checkCycle]
    listElement.thresholdTypeName = threshold[listElement.thresholdType]
    listElement.warn = listElement.thresholdType == 'SUCC_RATE' ? sidName.value[listElement.targetKey] : threshold[listElement.thresholdType]+' '+ listElement.appName
  }
}
</script>

<style scoped lang="less">
.box{
  display: flex;
  justify-content: space-between;
  .box_head{
    display: flex;
  }
}
.aLeft {
  width: 260px;
  margin-left: 5px;
}

.left {
  padding-left: 5%;
}

.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.noticeConfig{
  width: 200px;
  // div超出隐藏显示省略号
  overflow: hidden;
  text-overflow:ellipsis;
  white-space: nowrap;
}

.boxConfig {
  width: 200px;
  // div超出隐藏显示省略号
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
