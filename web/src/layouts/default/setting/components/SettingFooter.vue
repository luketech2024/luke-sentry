<template>
  <div :class="prefixCls" class="settingFooter">
    <!-- <a-button type="primary" block @click="handleCopy">
      <CopyOutlined class="mr-2" />
      {{ t('layout.setting.copyBtn') }}
    </a-button>

    <a-button color="warning" block @click="handleResetSetting" class="my-3">
      <RedoOutlined class="mr-2" />
      {{ t('common.resetText') }}
    </a-button> -->

    <!-- <a-button color="error" block @click="handleClearAndRedo">
      <RedoOutlined class="mr-2" />
      退出登录
    </a-button> -->
    <a-button color="warning" type="primary" block @click="handleDeleteApp" class="my-3">
      <WarningOutlined class="mr-2" />
      删除应用
    </a-button>
  </div>
</template>
<script lang="ts">
  import { defineComponent, unref, createVNode } from 'vue';

  import {
    CopyOutlined,
    RedoOutlined,
    WarningOutlined,
    ExclamationCircleOutlined,
  } from '@ant-design/icons-vue';
  import { message, Modal } from 'ant-design-vue';

  import { useAppStore } from '/@/store/modules/app';
  import { usePermissionStore } from '/@/store/modules/permission';
  import { useMultipleTabStore } from '/@/store/modules/multipleTab';
  import { useUserStore } from '/@/store/modules/user';
  import { useCurAppStore } from '/@/store/modules/curApp';

  import { useDesign } from '/@/hooks/web/useDesign';
  import { useI18n } from '/@/hooks/web/useI18n';
  import { useMessage } from '/@/hooks/web/useMessage';
  import { useCopyToClipboard } from '/@/hooks/web/useCopyToClipboard';
  import { useGo } from '/@/hooks/web/usePage';

  import { updateColorWeak } from '/@/logics/theme/updateColorWeak';
  import { updateGrayMode } from '/@/logics/theme/updateGrayMode';
  import defaultSetting from '/@/settings/projectSetting';
  import { deleteApp } from '/@/api/home/appList';

  export default defineComponent({
    name: 'SettingFooter',
    components: { CopyOutlined, RedoOutlined, WarningOutlined },
    setup() {
      const permissionStore = usePermissionStore();
      const { prefixCls } = useDesign('setting-footer');
      const { t } = useI18n();
      const { createSuccessModal, createMessage } = useMessage();
      const tabStore = useMultipleTabStore();
      const userStore = useUserStore();
      const appStore = useAppStore();
      const curAppStore = useCurAppStore();
      const go = useGo();

      function handleCopy() {
        const { isSuccessRef } = useCopyToClipboard(
          JSON.stringify(unref(appStore.getProjectConfig), null, 2),
        );
        unref(isSuccessRef) &&
          createSuccessModal({
            title: t('layout.setting.operatingTitle'),
            content: t('layout.setting.operatingContent'),
          });
      }
      function handleResetSetting() {
        try {
          appStore.setProjectConfig(defaultSetting);
          const { colorWeak, grayMode } = defaultSetting;
          // updateTheme(themeColor);
          updateColorWeak(colorWeak);
          updateGrayMode(grayMode);
          createMessage.success(t('layout.setting.resetSuccess'));
        } catch (error: any) {
          createMessage.error(error);
        }
      }

      function handleClearAndRedo() {
        localStorage.clear();
        appStore.resetAllState();
        permissionStore.resetState();
        tabStore.resetState();
        userStore.resetState();
        location.reload();
      }

      function handleDeleteApp() {
        Modal.confirm({
          title: () => '确定删除当前应用吗?',
          icon: () => createVNode(ExclamationCircleOutlined),
          content: () => '删除应用数据将无法恢复，请谨慎操作',
          okText: () => '确定',
          okType: 'danger',
          cancelText: () => '取消',
          async onOk() {
            const appName = curAppStore.getAppName;
            const appType = curAppStore.getAppType;
            const res = await deleteApp(appName);
            if (res) {
              curAppStore.resetCurApp();
              const path = appType === 'front' ? '/frontAppList' : '/appList';
              go(path);

              message.success('删除成功');
            }
          },
          onCancel() {
            console.log('Cancel');
          },
        });
      }

      return {
        prefixCls,
        t,
        handleCopy,
        handleResetSetting,
        handleClearAndRedo,
        handleDeleteApp,
      };
    },
  });
</script>
<style lang="less" scoped>
  @prefix-cls: ~'@{namespace}-setting-footer';

  .@{prefix-cls} {
    display: flex;
    flex-direction: column;
    align-items: center;
  }
</style>
