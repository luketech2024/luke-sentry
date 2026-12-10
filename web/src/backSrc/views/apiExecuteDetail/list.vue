<template>
  <PageWrapper class="bg-#f5f5f9" dense contentFullHeight>
    <div class="execute-list-page">
      <div class="bg-white px-20px pt-20px filter-form">
        <a-form :model="listFilter" ref="listFilterForm">
          <a-row justify="space-between">
            <a-col :span="6">
              <a-form-item name="args" label="请求参数">
                <a-input allowClear v-model:value="listFilter.args" placeholder="请输入请求参数" />
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item name="failureReason" label="失败原因" class="mb-10px">
                <a-input
                  allowClear
                  v-model:value="listFilter.failureReason"
                  placeholder="请输入失败原因"
                />
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item name="ruleId" label="异常类型">
                <a-select allowClear v-model:value="listFilter.ruleId" placeholder="选择异常类型">
                  <a-select-option v-for="item in ruleList" :key="item.id" :value="item.id">{{
                    item.ruleName
                  }}</a-select-option>
                </a-select>
              </a-form-item>
            </a-col>
          </a-row>
          <a-row justify="space-between">
            <a-col :span="6">
              <a-form-item name="successed" label="请求状态">
                <a-select
                  allowClear
                  v-model:value="listFilter.successed"
                  placeholder="选择请求状态"
                >
                  <a-select-option :value="true">成功</a-select-option>
                  <a-select-option :value="false">失败</a-select-option>
                </a-select>
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item name="traceID" label="TraceID">
                <a-input
                  allowClear
                  v-model:value="listFilter.traceID"
                  placeholder="请输入TraceID"
                />
              </a-form-item>
            </a-col>
            <a-col :span="6">
              <a-form-item name="timeRange" label="请求时间">
                <a-range-picker
                  allowClear
                  v-model:value="listFilter.timeRange"
                  :show-time="{ format: 'HH:mm' }"
                  format="YYYY-MM-DD HH:mm"
                  :placeholder="['开始时间', '结束时间']"
                  :ranges="ranges"
                />
              </a-form-item>
            </a-col>
          </a-row>
        </a-form>
        <div class="search-btns">
          <a-button type="primary" @click="getList(1)">查询</a-button>
          <a-button class="ml-10px" @click="resetFilter">重置</a-button>
        </div>
      </div>
      <div class="bg-white p-10px mt-10px">
        <a-table
          :pagination="false"
          :columns="columns"
          :data-source="tableData"
          :scroll="{ y: 550, x: 2000 }"
          :loading="loading"
          :components="components"
          :rowClassName="(_, index) => (index % 2 === 1 ? 'table-striped' : null)"
        >
          <template #time="{ record }">
            <div>{{ moment(record.time).format('YYYY-MM-DD HH:mm:ss') }}</div>
          </template>
          <template #outTime="{ record }">
            <div>{{ moment(record.outTime).format('YYYY-MM-DD HH:mm:ss') }}</div>
          </template>
          <template #successed="{ record }">
            <div>{{ record.successed ? '成功' : '失败' }}</div>
          </template>
          <template #ruleId="{ record }">
            <div>{{
              record.successed ? '-' : ruleList?.find((item) => item.id === record.ruleId)?.ruleName
            }}</div>
          </template>
          <template #action="{ record }">
            <a style="color: #ff7626" @click="gotoDetail(record)">详情</a>
          </template>
        </a-table>
        <a-pagination
          class="pager"
          v-model:current="pageModel.page"
          show-size-changer
          :page-size="pageModel.size"
          :total="pageModel.total"
          :show-total="(total) => `共 ${total} 个`"
          @change="handlePageChange"
          @showSizeChange="handleizeChange"
        />
      </div>
    </div>
  </PageWrapper>
</template>

<script lang="ts">
  import { defineComponent, onMounted, reactive, ref, UnwrapRef } from 'vue';
  import { getReqList } from '/@/api/backApiDetail/backApiDetail';
  import { ReqDetail } from '/@/api/backApiDetail/model/reqModel';
  import { listApi } from '/@/api/setUp/exepRule';
  import { PageWrapper } from '/@/components/Page';
  import { useCurAppStore } from '/@/store/modules/curApp';
  import { formatToDateTime } from '/@/utils/dateUtil';
  import { isBoolean } from '/@/utils/is';
  import { useGo } from '/@/hooks/web/usePage';
  import { exepResultModel } from '/@/api/setUp/model/exepRuleModel';
  import moment from 'moment';
  import { useTableHeadResizable } from '/@/hooks/component/useTableHeadResizable';

  interface ListFilter {
    args: string | null;
    beginTime: string | null;
    endTime: string | null;
    failureReason: string | null;
    ruleId: string | null;
    successed: boolean | null;
    traceID: string | null;
    timeRange: any;
  }

  // 路由参数
  let routeQuery = null as any;

  export default defineComponent({
    components: {
      PageWrapper,
    },
    beforeRouteEnter(_, from) {
      routeQuery = null;
      const { path, query } = from;
      if (path === '/back/apiExecuteDetail' && query.listFilter) {
        routeQuery = query;
      }
    },
    setup() {
      const listFilter: UnwrapRef<ListFilter> = reactive({
        args: null,
        beginTime: null,
        endTime: null,
        failureReason: null,
        ruleId: null,
        successed: null,
        traceID: null,
        timeRange: [moment().add(-7, 'd').startOf('date'), moment().endOf('date')],
      });
      const curAppStore = useCurAppStore();
      const tableData = ref<ReqDetail[]>();
      const pageModel = reactive({
        page: 1,
        size: 10,
        total: 0,
      });
      const loading = ref(false);
      const listFilterForm = ref();
      const go = useGo();
      const ruleList = ref<exepResultModel[]>();

      const defaultColumns = [
        {
          title: '接口说明',
          dataIndex: 'apiNote',
          key: 'apiNote',
          width: 150,
        },
        {
          title: '服务实例',
          dataIndex: 'instanceName',
          key: 'instanceName',
          width: 200,
        },
        {
          title: '请求时间',
          dataIndex: 'time',
          key: 'time',
          width: 200,
          slots: { customRender: 'time' },
        },
        {
          title: '请求参数',
          dataIndex: 'args',
          key: 'args',
          ellipsis: true,
          width: 200,
        },
        {
          title: '请求耗时(ms)',
          dataIndex: 'elpasedTime',
          key: 'elpasedTime',
          width: 150,
        },
        {
          title: '返回时间',
          dataIndex: 'outTime',
          key: 'outTime',
          width: 200,
          slots: { customRender: 'outTime' },
        },
        {
          title: '响应结果',
          dataIndex: 'returnVal',
          key: 'returnVal',
          ellipsis: true,
          width: 200,
        },
        {
          title: '请求状态',
          dataIndex: 'successed',
          key: 'successed',
          width: 100,
          slots: { customRender: 'successed' },
        },
        {
          title: 'traceID',
          dataIndex: 'traceID',
          key: 'traceID',
          width: 200,
        },
        {
          title: '失败原因',
          dataIndex: 'failureReason',
          key: 'failureReason',
          width: 250,
          ellipsis: true,
        },
        {
          title: '异常类型',
          dataIndex: 'ruleId',
          key: 'ruleId',
          width: 200,
          slots: { customRender: 'ruleId' },
        },
        {
          title: '操作',
          key: 'operation',
          fixed: 'right',
          width: 100,
          slots: { customRender: 'action' },
        },
      ];
      const columns = ref(defaultColumns);

      const ranges = {
        今天: [moment().startOf('date'), moment().endOf('date')],
        本周: [moment().startOf('week'), moment().endOf('week')],
      };

      // 获取异常规则列表
      const getRuleList = async () => {
        const params = {
          appName: curAppStore.getAppName,
          targetKey: curAppStore.getTargetKey,
        };
        const res = await listApi(params);
        let temp = [
          {
            id: 0,
            appName: '',
            conditionVal: '',
            fieldName: '',
            operator: '',
            priority: '',
            ruleName: '运行时异常',
            targetKey: '',
          },
        ].concat(res as any);

        ruleList.value = temp as any;
      };
      const getList = async (page?: number) => {
        const params: any = {
          pageSize: pageModel.size,
          page: page || pageModel.page,
          appName: curAppStore.getAppName,
          apiName: curAppStore.getTargetKey,
        };

        if (listFilter.timeRange.length) {
          params.beginTime = formatToDateTime(listFilter.timeRange[0]);
          params.endTime = formatToDateTime(listFilter.timeRange[1]);
        }
        if (listFilter.args) {
          params.args = listFilter.args;
        }
        if (listFilter.failureReason) {
          params.failureReason = listFilter.failureReason;
        }
        if (listFilter.ruleId !== null) {
          params.ruleId = listFilter.ruleId;
        }
        if (isBoolean(listFilter.successed)) {
          params.successed = listFilter.successed;
        }
        if (listFilter.traceID) {
          params.traceID = listFilter.traceID;
        }
        loading.value = true;
        const res = await getReqList(params);
        loading.value = false;
        if (res && res.records) {
          tableData.value = res.records;
          pageModel.total = res.total;
        }
      };

      const init = async () => {
        await getRuleList();
        getList();
      };

      const resetFilter = () => {
        listFilterForm.value.resetFields();
        pageModel.page = 1;
        getList();
      };

      const handlePageChange = () => {
        getList();
      };

      const handleizeChange = (_, size) => {
        pageModel.page = 1;
        pageModel.size = size;
        getList();
      };

      const gotoDetail = (item) => {
        go({
          // @ts-ignore
          path: '/back/apiExecuteDetail',
          query: {
            traceID: item.traceID,
            listFilter: JSON.stringify(listFilter),
            pageModel: JSON.stringify(pageModel),
            item: JSON.stringify(item),
          },
        });
      };

      const initPageParams = (query) => {
        try {
          const { listFilter: listFilterStr, pageModel: pageModelStr } = query;
          const transferListFilter: ListFilter = JSON.parse(listFilterStr);
          const transferPageModel = JSON.parse(pageModelStr);

          if (transferListFilter.args) {
            listFilter.args = transferListFilter.args;
          }

          if (transferListFilter.failureReason) {
            listFilter.failureReason = transferListFilter.failureReason;
          }

          if (transferListFilter.ruleId) {
            listFilter.ruleId = transferListFilter.ruleId;
          }

          if (isBoolean(transferListFilter.successed)) {
            listFilter.successed = transferListFilter.successed;
          }

          if (transferListFilter.traceID) {
            listFilter.traceID = transferListFilter.traceID;
          }

          if (transferListFilter.timeRange) {
            listFilter.timeRange = transferListFilter.timeRange;
          }

          if (transferPageModel.page) {
            pageModel.page = transferPageModel.page;
          }
          if (transferPageModel.size) {
            pageModel.size = transferPageModel.size;
          }
        } catch (e) {
          console.log(e);
        }
      };

      onMounted(() => {
        console.log('routeQuery', routeQuery);
        if (routeQuery) initPageParams(routeQuery);
        init();
      });

      return {
        listFilter,
        resetFilter,
        handlePageChange,
        handleizeChange,
        gotoDetail,
        columns,
        moment,
        ruleList,
        getList,
        tableData,
        pageModel,
        loading,
        listFilterForm,
        ranges,
        components: {
          header: {
            cell: (columnAttrs, props) => useTableHeadResizable(columnAttrs, props, columns),
          },
        },
      };
    },
  });
</script>
<style lang="less">
  .execute-list-page {
    padding: 10px;

    .filter-form {
      overflow: auto;
      .ant-row.ant-form-item {
        .ant-form-item-label {
          width: 70px;
        }

        .ant-calendar-picker {
          width: 100% !important;
        }
      }

      .search-btns {
        margin-bottom: 20px;
        display: flex;
        justify-content: flex-end;
      }
    }

    .table-striped td {
      background-color: #fafafa;
    }

    .pager {
      display: flex;
      justify-content: flex-end;
      margin-top: 20px;
    }
  }
</style>
