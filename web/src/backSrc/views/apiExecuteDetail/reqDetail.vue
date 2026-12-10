<template>
  <div class="req-detail-page px-20px">
    <Description v-loading="loadingRef" @register="register1" class="mt-4" />
    <div class="flex mt-10px">
      <div class="flex-1 width-100% mr-10px">
        <CollapseContainer canExpan title="请求参数">
          <json-viewer :value="reqVal" copyable boxed sort theme="dark" :expandDepth="2" />
        </CollapseContainer>
      </div>

      <div class="flex-1">
        <CollapseContainer canExpan title="响应参数">
          <json-viewer :value="returnVal" copyable boxed sort theme="dark" :expandDepth="2" />
        </CollapseContainer>
      </div>
    </div>
    <CollapseContainer class="mt-10px mb-20px trace-box" canExpan>
      <template #title>
        <div class="flex align-center">
          <div class="flex align-center">
            <div>请求追踪</div>
            <div class="flex trace-tips"
              >（
              <div class="flex">
                <span class="color-gray">起始点：</span>
                <span>{{ formatToDateTime(record.time) }}，</span>
              </div>
              <div class="flex font-12px">
                <span class="color-gray">持续时间：</span>
                <span>{{ record.elpasedTime }}ms，</span>
              </div>
              <div class="flex">
                <span class="color-gray">跨度：</span>
                <span>{{ spans.length }}</span> </div
              >）</div
            >
          </div>
          <a-button
            @click="handleReFetchTrace"
            class="ml-10px"
            type="primary"
            size="small"
            v-if="ifShowRetry"
            >重新获取</a-button
          >
        </div>
      </template>
      <TraceDetailChartList :traceId="record.traceID" :data="spans" />
    </CollapseContainer>
    <CodeModal :data="record.failureReason" v-model:visible="codeModalVisible" />
  </div>
</template>
<script setup lang="ts">
  import { h, onMounted, ref } from 'vue';
  import { useRoute } from 'vue-router';
  import { DescItem, Description, useDescription } from '/@/components/Description';
  import { CollapseContainer } from '/@/components/Container';
  import TraceDetailChartList from './components/trace-detail-chart-list.vue';
  import 'vue3-json-viewer/dist/index.css';
  import { useCurAppStore } from '/@/store/modules/curApp';
  import { getSwkDetail, getSwkTrace } from '/@/api/backApiDetail/backApiDetail';
  import { listApi } from '/@/api/setUp/exepRule';
  import { exepResultModel } from '/@/api/setUp/model/exepRuleModel';
  import { formatToDateTime } from '/@/utils/dateUtil';
  import CodeModal from '/@/components/CodeModal/index.vue';

  const { query } = useRoute();
  const record = ref<any>({});
  const returnVal = ref({});
  const reqVal = ref({});

  const spans = ref<any[]>([]);
  const ifShowRetry = ref(false);
  const codeModalVisible = ref(false);

  const schema: DescItem[] = [
    {
      field: 'apiNote',
      label: '接口说明',
    },
    {
      field: 'elpasedTime',
      label: '请求耗时(ms)',
    },
    {
      field: 'instanceName',
      label: '服务实例',
    },
    {
      field: 'ruleId',
      label: '异常类型',
      render: (curVal, record) => {
        return record.successed
          ? '-'
          : ruleList.value?.find((item) => item.id === curVal)?.ruleName;
      },
    },
    {
      field: 'successed',
      label: '请求状态',
      render: (curVal) => {
        return curVal ? '成功' : '失败';
      },
    },
    {
      field: 'traceID',
      label: 'traceID',
    },
    {
      field: 'outTime',
      label: '返回时间',
      render: (curVal) => {
        return formatToDateTime(curVal);
      },
    },
    {
      field: 'failureReason',
      label: '失败原因',
      render: (curVal: string) => {
        let displayContent = '';
        if (curVal && curVal.length && curVal.length > 100) {
          displayContent = curVal.substr(0, 30) + '...';
          return h('div', [
            displayContent,
            h(
              'span',
              { class: 'cursor-pointer', style: 'color: #ff7626', onClick: handleShowCodeModal },
              '查看更多',
            ),
          ]);
        }
        return h('div', curVal);
      },
    },
  ];
  const [register1] = useDescription({
    title: '基本信息',
    bordered: false,
    data: record,
    schema: schema,
  });
  const curAppStore = useCurAppStore();
  const ruleList = ref<exepResultModel[]>();
  const loadingRef = ref(false);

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

  const fetchSwkTrace = async () => {
    const { item } = query;
    let res;
    if (item) {
      res = JSON.parse(item as string);
    } else {
      const params = {
        apiName: curAppStore.getTargetKey,
        appName: curAppStore.getAppName,
        traceID: query.traceID,
        date: query.date,
      };
      res = await getSwkTrace(params as any);
    }

    record.value = res;
    reqVal.value = JSON.parse(res.args || '{}');
    returnVal.value = JSON.parse(res.returnVal || '{}');
    return Promise.resolve(res);
  };

  const fetchSwkDetail = async () => {
    try {
      if (!record.value.instanceName || !query.traceID) {
        return;
      }

      const params = {
        instanceName: record.value.instanceName,
        traceID: query.traceID,
      };

      ifShowRetry.value = false;

      const data = await getSwkDetail(params as any);
      if (data) {
        let skwData = JSON.parse(data);
        spans.value = skwData?.data?.trace?.spans;
        // spans.value = mockData.data.trace.spans;
      }
      // 超时，网络异常
    } catch (e) {
      ifShowRetry.value = true;
    }
  };

  const handleReFetchTrace = () => {
    fetchSwkDetail();
  };

  const init = async () => {
    loadingRef.value = true;
    await Promise.all([getRuleList(), fetchSwkTrace()]);
    fetchSwkDetail();
    loadingRef.value = false;
  };

  var handleShowCodeModal = () => {
    codeModalVisible.value = true;
  };

  onMounted(() => {
    init();
  });
</script>

<style lang="less">
  .trace-box {
    .trace-tips {
      font-size: 12px;
      color: #333;
      font-weight: normal;
    }
    .vben-collapse-container__body {
      position: relative;
      max-height: 500px;
      overflow: auto;
    }
  }
</style>
