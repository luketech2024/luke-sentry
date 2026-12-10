<template>
  <div v-if="appType == 'front'">
    <Menu
      v-bind="getBindValues"
      :activeName="activeName"
      :openNames="getOpenKeys"
      :class="prefixCls"
      :activeSubMenuNames="activeSubMenuNames"
      @select="handleSelect"
    >
      <template v-for="item in items" :key="item.path">
        <SimpleSubMenu
          :item="item"
          :parent="true"
          :collapsedShowTitle="collapsedShowTitle"
          :collapse="collapse"
        />
      </template>
    </Menu>
  </div>
  <div v-else>
    <div v-for="(item,i) in items[0].children" :key="item.path">
      <router-link :to="item.path">
        <div class="leftBar" :class="item.path==myPath?'ok':''" @click="leftBarClick(item.path)">
          <Icon v-if="item.icon" :icon="item.icon" :size="16" />
          <div v-show="!getCollapsed" class="text">{{item.title}}</div>  
        </div>
       </router-link>
    </div>
  </div>

</template>
<script lang="ts">
  import MenuItem from './components/MenuItem.vue';
  import type { MenuState } from './types';
  import type { Menu as MenuType } from '/@/router/types';
  import type { RouteLocationNormalizedLoaded,useRouter  } from 'vue-router';
  import { defineComponent, computed, ref, unref, reactive, toRefs, watch } from 'vue';
  import { useDesign } from '/@/hooks/web/useDesign';
  import Menu from './components/Menu.vue';
  import SimpleSubMenu from './SimpleSubMenu.vue';
  import { listenerRouteChange } from '/@/logics/mitt/routeChange';
  import { propTypes } from '/@/utils/propTypes';
  import { REDIRECT_NAME } from '/@/router/constant';
  import { useRouter } from 'vue-router';
  import { isFunction, isUrl } from '/@/utils/is';
  import { openWindow } from '/@/utils';
  import { useOpenKeys } from './useOpenKeys';
  import Icon from '/@/components/Icon/index';
  import { useAppStore } from '/@/store/modules/app';

  export default defineComponent({
    name: 'SimpleMenu',
    components: {
      Menu,
      SimpleSubMenu,
      Icon
    },
    inheritAttrs: false,
    props: {
      items: {
        type: Array as PropType<MenuType[]>,
        default: () => [],
      },
      collapse: propTypes.bool,
      mixSider: propTypes.bool,
      theme: propTypes.string,
      accordion: propTypes.bool.def(true),
      collapsedShowTitle: propTypes.bool,
      beforeClickFn: {
        type: Function as PropType<(key: string) => Promise<boolean>>,
      },
      isSplitMenu: propTypes.bool,
    },
    emits: ['menuClick'],
    setup(props, { attrs, emit }) {
      const currentActiveMenu = ref('');
      const isClickGo = ref(false);
      //-----------------------------------------------------
      // 获取侧边栏开关状态
      const appStore = useAppStore();
      const getCollapsed = computed(() => appStore.getProjectConfig.menuSetting.collapsed);

      // 获取进入状态，判断路由
      let appType = sessionStorage.getItem('appType');
      const router = useRouter();
      const index = ref('0');
      
      const myPath = ref(router.currentRoute.value.path);
      const leftBarClick = (path)=>{
        myPath.value = path;
      }

      
      router.beforeEach((to, from, next) => {
        // 获取跳转路径
        myPath.value = to.path;
        next();
      })



      

      //----------------------------------------------

      const menuState = reactive<MenuState>({
        activeName: '',
        openNames: [],
        activeSubMenuNames: [],
      });

      const { currentRoute } = useRouter();
      const { prefixCls } = useDesign('simple-menu');
      const { items, accordion, mixSider, collapse } = toRefs(props);

      const { setOpenKeys, getOpenKeys } = useOpenKeys(
        menuState,
        items,
        accordion,
        mixSider,
        collapse,
      );

      const getBindValues = computed(() => ({ ...attrs, ...props }));

      watch(
        () => props.collapse,
        (collapse) => {
          if (collapse) {
            menuState.openNames = [];
          } else {
            setOpenKeys(currentRoute.value.path);
          }
        },
        { immediate: true },
      );

      watch(
        () => props.items,
        () => {
          if (!props.isSplitMenu) {
            return;
          }
          setOpenKeys(currentRoute.value.path);
        },
        { flush: 'post' },
      );

      

      
      const getLevelClass = computed(() => {
        return [
          {
            [`${prefixCls}__parent`]: props.parent,
            [`${prefixCls}__children`]: !props.parent,
          },
        ];
      });






      listenerRouteChange((route) => {
        if (route.name === REDIRECT_NAME) return;

        currentActiveMenu.value = route.meta?.currentActiveMenu as string;
        handleMenuChange(route);

        if (unref(currentActiveMenu)) {
          menuState.activeName = unref(currentActiveMenu);
          setOpenKeys(unref(currentActiveMenu));
        }
      });

      async function handleMenuChange(route?: RouteLocationNormalizedLoaded) {
        if (unref(isClickGo)) {
          isClickGo.value = false;
          return;
        }
        const path = (route || unref(currentRoute)).path;

        menuState.activeName = path;

        setOpenKeys(path);
      }

      async function handleSelect(key: string) {
        if (isUrl(key)) {
          openWindow(key);
          return;
        }
        const { beforeClickFn } = props;
        if (beforeClickFn && isFunction(beforeClickFn)) {
          const flag = await beforeClickFn(key);
          if (!flag) return;
        }

        emit('menuClick', key);

        isClickGo.value = true;
        setOpenKeys(key);
        menuState.activeName = key;
      }

      return {
        prefixCls,
        getBindValues,
        handleSelect,
        getOpenKeys,
        appType,
        getLevelClass,
        index,
        leftBarClick,
        getCollapsed,
        myPath,
        ...toRefs(menuState),
      };
    },
  });
</script>
<style lang="less">
  @import './index.less';
  .leftBar{
    width: 100%;
    height: 50px;
    color: #B7BDC3;
    cursor:pointer;
    line-height: 50px;
    padding-left:16px;
    transition:color 0.3s;
    display: flex;
    align-items: center;
    .text{
      margin-left:8px;
      white-space:nowrap;
      overflow:hidden;
      text-overflow:ellipsis;
    }
    &:hover{
      color:  rgb(233, 230, 230);
    }
  }
  .ok{
    background-color:#FF7626;
    color: #fff;
    &:hover{
      color: #fff;
    }
  }
</style>
