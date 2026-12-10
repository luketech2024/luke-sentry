<template>
  <div>
    <div class="p-4">
      <div class="box">
        <div>
          <a-button type="primary" @click="establish">
            创建新规则
            <PlusOutlined/>
          </a-button>
        </div>
        <div class="box_head" v-if="route.path =='/backConfig/backConfigAlert'">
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
    <a-table :columns="columns" :data-source="data.list" :pagination="false" :scroll="{ x: 1500 }"
             rowKey='id'>
      <template #items="{ record }">
        <a-tooltip placement="topLeft" :overlayStyle=" { maxWidth: '502px' }">
          <template #title>
            <div v-for="item in record.items">
              {{
                '字段名：' + item.fieldName + '，' + (record.items[0].varName ? `变量名：${record.items[0].varName}，` : '') + '运算符：' + item.operator + '，' + '限定值：' + item.conditionVal
              }}
            </div>
          </template>
          <div class="noticeConfig">
            {{
              '字段名：' + record.items[0].fieldName + '，' + (record.items[0].varName ? `变量名：${record.items[0].varName}，` : '') + '运算符：' + record.items[0].operator + '，' + '限定值：' + record.items[0].conditionVal
            }}
          </div>
        </a-tooltip>
      </template>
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
      <template #enableStatus="{ record }">
        <a-switch :loading="loadingStatus" :checked="record.enableStatus == 0"
                  @change="enableStatusMethod(record)"/>
      </template>
      <template #name="{ record }">
        忽略该异常
        <a-tooltip>
          <template #title>如若开启则将该异常的请求视为成功</template>
          <QuestionCircleOutlined/>
        </a-tooltip>
      </template>
      <template #sid="{ record }">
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
      </template>
    </a-table>
    <a-pagination
      v-if="route.path =='/backConfig/backConfigAlert'"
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
import {
  SearchOutlined,
  SyncOutlined,
  PlusOutlined,
  QuestionCircleOutlined
} from '@ant-design/icons-vue';
import Form from './form.vue'
import {
  backRuleField,
  baseRuleOpt,
  changeState,
  exepDelete,
  listApi,
  pageQryApi
} from "/@/api/setUp/exepRule";
import {RuleParams} from "/@/api/setUp/model/exepRuleModel";
import {message} from "ant-design-vue";
import {useCurAppStore} from "/@/store/modules/curApp";
import {useMessage} from "/@/hooks/web/useMessage";
import {useRoute} from "vue-router";
import {SelectTypes} from "ant-design-vue/es/select";
import {getAppInfoApi} from "/@/api/home/appList";

interface InterfaceErrorData {
  list: Array<object>;//列表数据
}

const columns = reactive([
  {
    title: '接口',
    key: 'sid',
    slots: {customRender: 'sid',},
    width: 250,
  },
  {
    title: '条件ID',
    dataIndex: 'id',
    key: 'id',
    width: 100,
  },
  {
    title: '规则名称',
    key: 'ruleName',
    dataIndex: 'ruleName',
    width: 250,
  },
  {
    title: '条件项',
    key: 'items',
    slots: {customRender: 'items'},
    width: 550,
  },
  {
    title: '优先级',
    key: 'priority',
    dataIndex: 'priority',
  },
  {
    key: 'enableStatus',
    slots: {customRender: 'enableStatus', title: 'name'},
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
const box = ref(null)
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
        let res = await changeState(params)
        loadingStatus.value = false
        if (route.path == '/backConfig/backConfigAlert') {
          await getList()
        } else {
          await request()
        }
        message.success('处理成功');
      } else {
        let params = {
          id: record.id,
          enableStatus: 1
        }
        let res = await changeState(params)
        loadingStatus.value = false
        if (route.path == '/backConfig/backConfigAlert') {
          await getList()
        } else {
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
  let res = await exepDelete(params)
  if (res) {
    message.success('确认删除');
  }
  if (route.path == '/backConfig/backConfigAlert') {
    await queryList()
  } else {
    await request()
  }
}

// 取消删除
const cancel = () => {
  message.error('取消删除')
}

// 创建新规则按钮
function establish() {
  box.value.visible = true
  box.value.title = true
}

const handlePageChange = () => {
  getList();
};

const handleizeChange = (_, size) => {
  pageModel.page = 1;
  pageModel.size = size;
  getList();
};

// 分页查询
async function getList() {
  let params: any = {
    appName: curAppStore.getAppName,
    targetKey: targetKey.value,
    ruleName: ruleName.value,
    pageSize: pageModel.size,
    page: pageModel.page
  }
  let res = await pageQryApi(params)
  console.log('请求', res)
  if (res && res.records) {
    data.list = res.records;
    pageModel.total = res.total;
  }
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
  let res = await pageQryApi(params)
  console.log('请求', res)
  if (res && res.records) {
    data.list = res.records;
    pageModel.total = res.total;
    pageModel.page = res.page;
  }
}

// 重置按钮
function resetFilter() {
  ruleName.value = ''
  targetKey.value = '*'
}

// 编辑规则按钮
function edit(record) {
  console.log(record.targetKey)
  box.value.visible = true
  box.value.id = record.id
  box.value.formState.ruleName = record.ruleName
  box.value.formState.fieldName = record.items[0].fieldName
  box.value.formState.operator = record.items[0].operator
  box.value.formState.conditionVal = record.items[0].conditionVal
  box.value.formState.varName = record.items[0].varName
  box.value.priority = record.priority
  box.value.targetKey = route.path == '/backConfig/backConfigAlert' ? record.targetKey : []
  box.value.formState.copySelect = JSON.parse(JSON.stringify(record.items)) // 深拷贝 防止数据污染
}

async function request() {
  let params: RuleParams = {appName: curAppStore.getAppName, targetKey: curAppStore.getTargetKey}
  data.list = await listApi(params)
}

if (route.path != '/backConfig/backConfigAlert') {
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


</script>

<style scoped lang="less">
.box {
  display: flex;
  justify-content: space-between;

  .box_head {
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

.noticeConfig {
  width: 550px;
  // div超出隐藏显示省略号
  overflow: hidden;
  text-overflow: ellipsis;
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
