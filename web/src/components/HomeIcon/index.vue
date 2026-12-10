<template>
  <div class="top-icon" @click="handleClick">
    <Tooltip title="返回" placement="bottom" :mouseEnterDelay="0.5">
      <HomeOutlined class="home-icon" />
    </Tooltip>
  </div>
</template>

<script lang="ts" setup>
  import { Tooltip } from 'ant-design-vue';
  import { HomeOutlined } from '@ant-design/icons-vue';
  import { useGo } from '/@/hooks/web/usePage';
  import { useRoute } from 'vue-router';
  import { useCurAppStore } from '/@/store/modules/curApp';

  const go = useGo();
  const route = useRoute();
  const curAppStore = useCurAppStore();

  const handleClick = () => {
    if (
      route.path === '/appList' ||
      route.path === '/frontAppList' ||
      route.path === '/' ||
      curAppStore.getAppType === 'backConfig'||
      curAppStore.getAppType === 'k8sMonitor'
    ) {
      go('/');
      return;
    }
    go(curAppStore.getAppType === 'back' ? '/appList' : '/frontAppList');
  };
</script>

<style lang="less">
  .top-icon {
    margin-left: 8px;
    position: relative;
    bottom: 1px;
    cursor: pointer;
    display: flex;
    align-items: center;

    .home-icon {
      font-size: 16px;

      &:hover {
        color: @primary-color;
      }
    }
  }
</style>
