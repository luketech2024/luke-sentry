<template>
  <Layout v-loading="loadingRef" class="main-page w-full h-full overflow-auto">
    <LayoutHeader isMainHeader fixed @onHeaderAdd="handleShowCreate" />
    <div class="content">
      <FrontEndCard ref="frontEndCard" @click="hanleFrontClick" />
      <BackEndCard
        @click="handleBackClick(item)"
        v-for="item in backAppList"
        :key="item.appName"
        :item="item"
      />
    </div>
  </Layout>
  <CreateAppForm v-model:modelValue="createVisible" @afterAdd="handleAfterAdd" />
</template>

<script lang="ts" setup>
  import { Layout } from 'ant-design-vue';
  import LayoutHeader from '/@/layouts/default/header/index.vue';
  import FrontEndCard from './components/frontEndCard.vue';
  import BackEndCard from './components/backEndCard.vue';
  import CreateAppForm from '../components/CreateAppForm.vue';
  import { useGo } from '/@/hooks/web/usePage';
  import { onMounted, ref } from 'vue';
  import { IBackBanner } from '/@/api/home/model/mainApp';
  import { getBackAppBanner } from '/@/api/home/main';

  const go = useGo();
  const backAppList = ref<IBackBanner[]>([]);
  const loadingRef = ref(false);
  const createVisible = ref(false);
  const frontEndCard = ref<InstanceType<typeof FrontEndCard> | null>(null);

  const hanleFrontClick = () => {
    go('/frontAppList');
  };

  const getBackAppList = async () => {
    backAppList.value = await getBackAppBanner();
  };

  const handleBackClick = (item) => {
    go({
      // @ts-ignore
      path: '/appList',
      query: { appName: item.appName },
    });
  };

  // 新建应用
  const handleShowCreate = () => {
    createVisible.value = true;
  };

  const handleAfterAdd = () => {
    initData();
  };

  const initData = async () => {
    try {
      loadingRef.value = true;
      // @ts-ignore
      await Promise.all([frontEndCard.value.initData(), getBackAppList()]);
    } catch (error) {
      console.error('Error initializing:', error);
    } finally {
      loadingRef.value = false;
    }
  };

  onMounted(() => {
    initData();
  });
</script>

<style lang="less">
  .main-page {
    background-color: #f8f8f9;

    .content {
      display: flex;
      flex-wrap: wrap;
      padding: 58px 10px 10px;
    }
  }
</style>
