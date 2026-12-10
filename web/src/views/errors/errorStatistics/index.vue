<template>
  <div>
    <div class="bg-light-50 m-2">
      <a-tabs v-model:activeKey="activeKey" @change="tabsChange">
        <a-tab-pane key="1" tab="概览">
          <Overview v-if="activeKey == '1'" />
        </a-tab-pane>
        <!-- <a-tab-pane key="2" tab="错误列表" force-render>
          <ErrorList v-if="activeKey=='2'"/>
        </a-tab-pane> -->
        <!-- <a-tab-pane key="3" tab="版本分析">
          <VersionAnalysis v-if="activeKey=='3'"/>
        </a-tab-pane>
        <a-tab-pane key="4" tab="待处理错误">
          <PendingError v-if="activeKey=='4'"/>
        </a-tab-pane> -->
      </a-tabs>
    </div>
    <!-- 抽屉 -->
    <Drawer />
  </div>
</template>
<script setup lang="ts">
  import { ref, inject } from 'vue';
  import Overview from './components/Overview.vue';
  import ErrorList from './components/ErrorList.vue';
  import VersionAnalysis from './components/VersionAnalysis.vue';
  import PendingError from './components/PendingError.vue';
  import Drawer from './components/Drawer/index.vue';
  // 选中表头
  const activeKey = ref<string>('1');
  // 表头发生变化
  const tabsChange = () => {};
</script>
