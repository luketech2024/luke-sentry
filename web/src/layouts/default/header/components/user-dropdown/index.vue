<template>
  <Dropdown placement="bottomLeft" :overlayClassName="`${prefixCls}-dropdown-overlay`">
    <span :class="[prefixCls, `${prefixCls}--${theme}`]" class="flex">
      <div class="avatar">{{ getUserInfo.realName[getUserInfo.realName.length - 1] }}</div>
    </span>

    <template #overlay>
      <Menu @click="handleMenuClick">
        <MenuItem
          v-if="showBack && !isMainHeader"
          key="back"
          text="返回上一级"
          icon="mdi:exit-to-app"
        />
        <MenuItem key="userData" text="个人资料" icon="ep:avatar" />
        <MenuItem
          key="doc"
          :text="t('layout.header.dropdownItemDoc')"
          icon="ion:document-text-outline"
          v-if="getShowDoc"
        />
        <MenuDivider v-if="getShowDoc" />
        <MenuItem
          v-if="getUseLockPage"
          key="lock"
          :text="t('layout.header.tooltipLock')"
          icon="ion:lock-closed-outline"
        />
        <MenuItem
          key="logout"
          :text="t('layout.header.dropdownItemLoginOut')"
          icon="ion:power-outline"
        />
      </Menu>
    </template>
  </Dropdown>
  <LockAction @register="register" />
  <UserData ref="UserData" />
</template>
<script lang="ts">
  // components
  import { Dropdown, Menu } from 'ant-design-vue';

  import { defineComponent, computed, ref } from 'vue';

  import { DOC_URL } from '/@/settings/siteSetting';

  import { useUserStore } from '/@/store/modules/user';
  import { useHeaderSetting } from '/@/hooks/setting/useHeaderSetting';
  import { useI18n } from '/@/hooks/web/useI18n';
  import { useDesign } from '/@/hooks/web/useDesign';
  import { useModal } from '/@/components/Modal';

  import headerImg from '/@/assets/images/header.jpg';
  import { propTypes } from '/@/utils/propTypes';
  import { openWindow } from '/@/utils';
  import { useGo } from '/@/hooks/web/usePage';
  import { useRoute } from 'vue-router';

  import { createAsyncComponent } from '/@/utils/factory/createAsyncComponent';
  import { useCurAppStore } from '/@/store/modules/curApp';

  type MenuEvent = 'back' | 'logout' | 'doc' | 'lock' | 'userData';
  const UserData = ref<any>(null);
  export default defineComponent({
    name: 'UserDropdown',
    components: {
      Dropdown,
      Menu,
      MenuItem: createAsyncComponent(() => import('./DropMenuItem.vue')),
      MenuDivider: Menu.Divider,
      LockAction: createAsyncComponent(() => import('../lock/LockModal.vue')),
      UserData: createAsyncComponent(() => import('/@/views/home/userData/index.vue')),
    },
    props: {
      theme: propTypes.oneOf(['dark', 'light']),
      showBack: {
        type: Boolean,
        default: () => true,
      },
      isMainHeader: Boolean,
    },
    setup() {
      const { prefixCls } = useDesign('header-user-dropdown');
      const { t } = useI18n();
      const { getShowDoc, getUseLockPage } = useHeaderSetting();
      const userStore = useUserStore();
      const curAppStore = useCurAppStore();
      const go = useGo();
      const route = useRoute();

      const getUserInfo = computed(() => {
        const { realName = '', avatar, desc } = userStore.getUserInfo || {};
        return { realName, avatar: avatar || headerImg, desc };
      });

      const [register, { openModal }] = useModal();

      function handleBack() {
        if (route.path === '/appList' || route.path === '/frontAppList' || route.path === '/') {
          go('/');
          return;
        }
        go({
          // @ts-ignore
          path:
            curAppStore.getAppType === 'back' || curAppStore.getAppType === 'backConfig' || curAppStore.getAppType === 'k8sMonitor'
              ? `/appList`
              : '/frontAppList',
          query: {
            appName: curAppStore.getAppName,
          },
        });
      }

      function userDataBack() {
        UserData.value.visible = true;
      }

      function handleLock() {
        openModal(true);
      }

      //  login out
      function handleLoginOut() {
        userStore.confirmLoginOut();
      }

      // open doc
      function openDoc() {
        openWindow(DOC_URL);
      }

      function handleMenuClick(e: { key: MenuEvent }) {
        switch (e.key) {
          case 'back':
            handleBack();
            break;
          case 'logout':
            handleLoginOut();
            break;
          case 'doc':
            openDoc();
            break;
          case 'lock':
            handleLock();
            break;
          case 'userData':
            userDataBack();
            break;
        }
      }

      return {
        UserData,
        prefixCls,
        t,
        getUserInfo,
        handleMenuClick,
        getShowDoc,
        register,
        getUseLockPage,
      };
    },
  });
</script>
<style lang="less">
  @prefix-cls: ~'@{namespace}-header-user-dropdown';

  .avatar {
    width: 30px;
    height: 30px;
    border-radius: 50%;
    line-height: 30px;
    text-align: center;
    font-size: 14px;
    background-color: @primary-color;
    color: #fff;
  }

  .@{prefix-cls} {
    height: @header-height;
    padding: 0 0 0 10px;
    padding-right: 10px;
    overflow: hidden;
    font-size: 12px;
    cursor: pointer;
    align-items: center;

    img {
      width: 24px;
      height: 24px;
      margin-right: 12px;
    }

    &__header {
      border-radius: 50%;
    }

    &__name {
      font-size: 14px;
    }

    &--dark {
      &:hover {
        background-color: @header-dark-bg-hover-color;
      }
    }

    &--light {
      &:hover {
        background-color: @header-light-bg-hover-color;
      }

      .@{prefix-cls}__name {
        color: @text-color-base;
      }

      .@{prefix-cls}__desc {
        color: @header-light-desc-color;
      }
    }

    &-dropdown-overlay {
      .ant-dropdown-menu-item {
        min-width: 160px;
      }
    }
  }
</style>
