<template>
  <PageWrapper class="bg-#f5f5f9" dense contentFullHeight>
    <div class="arthas-list-page">
      <div class="bg-white p-10px">
        <div class="page-header mb-20px">
          <span></span>
          <a-button type="primary" @click="refreshList" :loading="loading">刷新</a-button>
        </div>
        <a-table
          :pagination="false"
          :columns="columns"
          :data-source="tableData"
          :scroll="{ y: 550 }"
          :loading="loading"
          :rowClassName="(_, index) => (index % 2 === 1 ? 'table-striped' : null)"
        >
          <template #version="{ record }">
            <div>{{ record.arthasVersion || '-' }}</div>
          </template>
          <template #action="{ record }">
            <a style="color: #ff7626" @click="handleView(record)">查看</a>
          </template>
        </a-table>
      </div>
    </div>
  </PageWrapper>
</template>

<script setup lang="ts">
  import { onMounted, ref } from 'vue';
  import { getAgentInfo } from '/@/api/dashboard/arthas';
  import { message } from 'ant-design-vue';

  interface AgentInfo {
    agentId: string;
    arthasVersion: string;
    clientConnectHost: string;
    connectionString: string;
    host: string;
    port: number;
  }

  const tableData = ref<AgentInfo[]>([]);
  const loading = ref(false);

  const columns = ref([
    {
      title: 'Agent ID',
      dataIndex: 'agentId',
      key: 'agentId',
      width: 400,
      ellipsis: true,
    },
    {
      title: 'IP 地址',
      dataIndex: 'clientConnectHost',
      key: 'clientConnectHost',
      width: 200,
    },
    {
      title: 'Arthas 版本',
      dataIndex: 'arthasVersion',
      key: 'arthasVersion',
      width: 200,
      slots: { customRender: 'version' },
    },
    {
      title: '操作',
      key: 'operation',
      fixed: 'right',
      width: 100,
      slots: { customRender: 'action' },
    },
  ]);

  const getList = async () => {
    loading.value = true;
    try {
      // 获取Arthas代理列表
      const res = await getAgentInfo({
        app: sessionStorage.getItem('store_appName'),
      });

      tableData.value = res || [];
    } catch (error) {
      console.error('获取 Arthas 代理信息失败:', error);
      tableData.value = [];
    }
    loading.value = false;
  };

  const refreshList = () => {
    getList();
  };

  const handleView = (record: AgentInfo) => {
    if (record.connectionString) {
      // 获取当前页面的 origin
      const currentOrigin = window.location.origin;
      // 构建完整的 URL
      const url = `${currentOrigin}${record.connectionString}`;

      // 在新标签页中打开
      window.open(url, '_blank');
    } else {
      message.error('连接字符串不存在');
    }
  };

  onMounted(() => {
    getList();
  });
</script>

<style lang="less">
  .arthas-list-page {
    padding: 10px;

    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h2 {
        margin: 0;
        color: #262626;
        font-size: 18px;
        font-weight: 600;
      }
    }

    .table-striped td {
      background-color: #fafafa;
    }
  }
</style>
