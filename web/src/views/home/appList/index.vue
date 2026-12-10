<template>
  <div v-loading="loadingRef" class="app-list-page w-full h-full overflow-auto">
    <div class="home-header flex justify-between">
      <a-button type="primary" @click="handleShowCreate">
        <template #icon><PlusOutlined /></template>
        新建应用
      </a-button>
      <div class="flex">
        <a-form
          class="filterForm"
          layout="inline"
          :model="appFilter"
          :labelCol="{ span: 10 }"
          :wrapper-col="{ span: 14 }"
        >
          <!-- <a-form-item label="应用类型" class="w-180px">
            <a-select
              v-model:value="appFilter.appType"
              placeholder="选择应用类型"
              @change="handleToggleAppType"
            >
              <a-select-option value="front">前端应用</a-select-option>
              <a-select-option value="back">后端应用</a-select-option>
            </a-select>
          </a-form-item> -->
          <!-- <a-form-item label="应用列表" class="w-250px">
            <a-select
              allowClear
              v-model:value="appFilter.appId"
              placeholder="选择应用"
              @change="handleSelectApp"
            >
              <a-select-option v-for="item in appList" :key="item.appId" :value="item.appId">{{
                item.appName
              }}</a-select-option>
            </a-select>
          </a-form-item> -->
          <a-form-item label="接口搜索" class="w-350px">
            <a-select
              allowClear
              show-search
              v-model:value="appFilter.apiNote"
              placeholder="选择接口"
            >
              <a-select-option
                v-for="item in apiRealTimeDataList"
                :key="item.apiName"
                :value="item.apiNote"
                >{{ item.apiNote }}</a-select-option
              >
            </a-select>
          </a-form-item>
          <a-form-item label="排序方式" class="w-200px">
            <a-select
              v-model:value="appFilter.orderBy"
              placeholder="选择排序规则"
              @change="handleSelectApp"
            >
              <a-select-option v-for="item in orderByList" :key="item.name" :value="item.value">{{
                item.name
              }}</a-select-option>
            </a-select>
          </a-form-item>
        </a-form>
        <div class="mouse">
          <Notify ref="sonRef" @click="handleClick" />
        </div>
        <HomeIcon />
        <UserDropDown theme="light" />
      </div>
    </div>

    <div class="flex m-20px flex-wrap">
      <template v-for="item in showRealtimeDataList" :key="item.apiName">
        <AppCard :loading="loading" :item="item" />
      </template>
    </div>
    <div class="flex justify-end mb-20px mr-20px">
      <a-pagination
        v-model:current="currentPage"
        v-model:pageSize="pageSize"
        :total="matchApiList.length"
        showSizeChanger
        :showTotal="(total) => `共 ${total} 个`"
        :pageSizeOptions="['6', '9', '18', '36']"
      />
    </div>
  </div>
  <CreateAppForm v-model:modelValue="createVisible" endPoint="BACK" @afterAdd="handleAfterAdd" />
</template>
<script lang="ts">
  import { PlusOutlined } from '@ant-design/icons-vue';
  import {
    defineComponent,
    reactive,
    UnwrapRef,
    ref,
    onMounted,
    onBeforeUnmount,
    computed,
    provide,
  } from 'vue';
  import { getAppListApi, getRealTimeDataApi } from '/@/api/home/appList';
  import AppCard from './AppCard.vue';
  import CreateAppForm from '../components/CreateAppForm.vue';
  import { ApiRealTimeData } from '/@/api/home/model/apiRealTime';
  import { useGo } from '/@/hooks/web/usePage';
  import { isObject } from '/@/utils/is';
  import { usePermissionStore } from '/@/store/modules/permission';
  import { UserDropDown, Notify } from '/@/layouts/default/header/components';
  import HomeIcon from '/@/components/HomeIcon/index.vue';
  import { useRoute } from 'vue-router';

  interface AppFilter {
    appType: string | null;
    appId: string | null;
    apiNote: string | null;
    orderBy: string | null;
  }

  interface IRealTimeParams {
    appName: string;
    orderBy: string | null;
  }

  const appFilter: UnwrapRef<AppFilter> = reactive({
    appType: 'back',
    appId: null,
    apiNote: null,
    orderBy: 'requestCount',
  });

  export default defineComponent({
    components: {
      PlusOutlined,
      AppCard,
      CreateAppForm,
      UserDropDown,
      Notify,
      HomeIcon,
    },
    setup() {
      const route = useRoute();
      const { appName } = route.query;
      if (appName) appFilter.appId = appName as string;
      appFilter.appType = 'back';

      const go = useGo();
      const permissionStore = usePermissionStore();
      const appList = ref<any[]>([]);
      const apiRealTimeDataList = ref<Array<ApiRealTimeData>>([]);
      const loading = ref(true);
      const createVisible = ref(false);
      const sonRef = ref();
      const currentPage = ref(1);
      const pageSize = ref(6);
      const loadingRef = ref(false);
      const isInitRender = ref(true);
      const orderByList = [
        { value: 'requestCount', name: '请求总数' },
        { value: 'healthScore', name: '健康分' },
        { value: 'successCount', name: '成功请求' },
        { value: 'exceptionCount', name: '异常请求' },
      ];
      provide('isInitRender', isInitRender); // 非定时器更新时，不用动画

      const matchApiList = computed(() => {
        return apiRealTimeDataList.value.filter(
          (item) => item.apiNote.indexOf(appFilter.apiNote || '') > -1,
        );
      });

      const showRealtimeDataList = computed(() => {
        const startIndex = (currentPage.value - 1) * pageSize.value;
        const endTemp = currentPage.value * pageSize.value;
        const endIndex =
          endTemp > matchApiList.value.length ? matchApiList.value.length - 1 : endTemp - 1;

        let index = startIndex;
        const appArr: ApiRealTimeData[] = [];
        while (index <= endIndex) {
          appArr.push(matchApiList.value[index]);
          index++;
        }
        return appArr;
      });

      // 点击appList页面的铃铛将请求更新数据
      const handleClick = () => {
        sonRef.value.getMsgRequest();
      };

      let timeoutTimer;

      // 获取应用列表
      const getAppList = async () => {
        const appData = await getAppListApi();
        if (isObject(appData)) {
          appList.value = Object.entries(appData).map(([key, value]) => ({
            appName: value,
            appId: key,
          }));
        }
        loading.value = false;
      };

      // 获取实时数据
      // isCircle 是否定时循环获取
      const getRealTimeData = async (isCircle?: boolean) => {
        try {
          const appId = appFilter.appId || '*';
          const params: IRealTimeParams = {
            appName: appId,
            orderBy: appFilter.orderBy,
          };

          loading.value = true;
          const info = await getRealTimeDataApi(params);
          const realTimeData = info || [];
          apiRealTimeDataList.value = realTimeData;
        } catch (e) {
          console.log(e);
        }
        loading.value = false;

        if (isCircle) {
          timeoutTimer = setTimeout(() => {
            isInitRender.value = false;
            getRealTimeData(true);
          }, 5000);
        }
      };

      // 切换后端应用
      const handleSelectApp = async () => {
        loadingRef.value = true;
        await initData();
        loadingRef.value = false;
      };

      const resetPage = () => {
        currentPage.value = 1;
        pageSize.value = 6;
      };

      // 初始化数据和计时器
      const initData = async () => {
        isInitRender.value = true;
        resetPage();
        if (timeoutTimer) clearTimeout(timeoutTimer);
        await getRealTimeData(true);
      };

      // 切换前后端应用
      const handleToggleAppType = (appType) => {
        sessionStorage.setItem('appType', appType); //用于判断前后端路由
        permissionStore.buildRoutesAction();
        if (appType === 'front') {
          go('/frontAppList');
        }
      };

      // 新建应用
      const handleShowCreate = () => {
        createVisible.value = true;
      };

      const handleAfterAdd = async () => {
        loadingRef.value = true;
        await Promise.all([getAppList(), initData()]);
        loadingRef.value = false;
      };

      onMounted(async () => {
        sessionStorage.setItem('appType', 'back'); // 用于判断前后端路由
        permissionStore.buildRoutesAction();
        loadingRef.value = true;
        await Promise.all([getAppList(), initData()]);
        loadingRef.value = false;
      });

      onBeforeUnmount(() => {
        if (timeoutTimer) clearTimeout(timeoutTimer);
      });

      return {
        appFilter,
        appList,
        apiRealTimeDataList,
        matchApiList,
        loading,
        createVisible,
        sonRef,
        currentPage,
        pageSize,
        loadingRef,
        isInitRender,
        showRealtimeDataList,
        orderByList,
        handleClick,
        handleSelectApp,
        handleToggleAppType,
        handleShowCreate,
        handleAfterAdd,
      };
    },
  });
</script>

<style lang="less">
  .app-list-page {
    background-color: #f8f8f9;

    .home-header {
      margin: 10px 20px 0 30px;
      align-items: center;
      .mouse {
        cursor: pointer;
        width: 20px;
        display: flex;
        align-items: center;
      }
    }

    .filterForm.ant-form-inline {
      align-items: center;
    }
  }
</style>
