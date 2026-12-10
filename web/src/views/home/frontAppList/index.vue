<template>
  <div v-loading="loadingRef" class="app-list-page w-full h-full overflow-auto">
    <div class="home-header flex m-20px justify-between">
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
          <a-form-item label="排序方式" class="w-200px">
            <a-select
              v-model:value="appFilter.orderBy"
              placeholder="选择排序规则"
              @change="initData"
            >
              <a-select-option v-for="item in orderByList" :key="item.name" :value="item.value">{{
                item.name
              }}</a-select-option>
            </a-select>
          </a-form-item>
        </a-form>
        <HomeIcon />
        <UserDropDown theme="light" />
      </div>
    </div>

    <div class="flex m-20px flex-wrap">
      <AppCard
        v-for="(item, index) in apiRealTimeDataList"
        :key="item.appName"
        :loading="loading"
        :item="item"
        :rightGap="(index + 1) % 3 ? '!mr-20px' : ''"
        @click="gotoApp(item)"
      />
    </div>
  </div>

  <CreateAppForm v-model:modelValue="createVisible" endPoint="FRONT" @afterAdd="handleAfterAdd" />
</template>
<script setup lang="ts">
  import { PlusOutlined } from '@ant-design/icons-vue';
  import { reactive, UnwrapRef, ref, onMounted, onBeforeUnmount, provide } from 'vue';
  import { getRealTimeDataApi } from '/@/api/home/frontAppList';
  import AppCard from './AppCard.vue';
  import CreateAppForm from '../components/CreateAppForm.vue';
  import { frontAppRealTimeData } from '/@/api/home/model/apiRealTime';
  import { useGo } from '/@/hooks/web/usePage';
  import { usePermissionStore } from '/@/store/modules/permission';
  import { useCurAppStore } from '/@/store/modules/curApp';
  import { UserDropDown } from '/@/layouts/default/header/components';
  import HomeIcon from '/@/components/HomeIcon/index.vue';

  const permissionStore = usePermissionStore();
  const curAppStore = useCurAppStore();

  const go = useGo();
  const gotoApp = (item) => {
    curAppStore.setCurApp({
      appName: item.appName,
      appType: 'front',
      appNote: item.appNote,
      tags: item.tags || 'H5',
    });
    sessionStorage.setItem('appName', item.appName);
    go('/dashboard/analysis');
  };

  interface AppFilter {
    appType: string | null;
    orderBy: string | null;
  }

  const appFilter: UnwrapRef<AppFilter> = reactive({
    appType: 'front',
    orderBy: 'curPv',
  });

  const apiRealTimeDataList = ref<Array<frontAppRealTimeData>>([]);
  const loading = ref(true);
  const createVisible = ref(false);
  const loadingRef = ref(false);
  const isInitRender = ref(true);
  const orderByList = [
    { value: 'curPv', name: 'PV总数' },
    { value: 'totalUv', name: '用户总数' },
    { value: 'healthScore', name: '健康分' },
    { value: 'jsErrorRate', name: 'JS报错率' },
    { value: 'apiErrorRate', name: '接口报错率' },
    { value: 'resourceErrorRate', name: '静态资源报错率' },
  ];

  provide('isInitRender', isInitRender); // 非定时器更新时，不用动画

  let timer;

  // 获取实时数据
  // isCircle 是否定时循环获取
  const getRealTimeData = async (isCircle?: boolean) => {
    try {
      loading.value = true;
      const params = {
        appName: '*',
        orderBy: appFilter.orderBy,
      };
      const info = await getRealTimeDataApi(params);
      const realTimeData = info || [];
      apiRealTimeDataList.value = realTimeData;
      loading.value = false;
    } catch (e) {
      loading.value = false;
    }

    if (isCircle) {
      timer = setTimeout(() => {
        isInitRender.value = false;
        getRealTimeData(true);
      }, 5000);
    }
  };

  // 初始化数据和计时器
  const initData = async () => {
    isInitRender.value = true;
    if (timer) clearTimeout(timer);
    loadingRef.value = true;
    await getRealTimeData(true);
    loadingRef.value = false;
  };

  // // 切换前后端应用
  // const handleToggleAppType = (appType) => {
  //   sessionStorage.setItem('appType', appType); //用于判断前后端路由
  //   permissionStore.buildRoutesAction();
  //   if (appType === 'back') {
  //     go('/appList');
  //   }
  // };

  // 新建应用
  const handleShowCreate = () => {
    createVisible.value = true;
  };

  const handleAfterAdd = () => {
    initData();
  };

  onMounted(async () => {
    sessionStorage.setItem('appType', 'front'); //用于判断前后端路由
    permissionStore.buildRoutesAction();
    initData();
  });

  onBeforeUnmount(() => {
    if (timer) clearTimeout(timer);
  });
</script>

<style lang="less">
  .app-list-page {
    background-color: #f8f8f9;

    .home-header {
      margin: 10px 20px 0;
      align-items: center;
    }

    .filterForm.ant-form-inline {
      align-items: center;
    }
  }
</style>
