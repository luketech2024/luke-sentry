<template>
  <a-list :class="prefixCls" bordered :pagination="getPagination" :style="{ height: getData.length>3?'692px':''}" style="overflow: auto;
  position: relative;">
    <template v-for="(item,index) in getData" :key="item.id">
      <a-list-item class="list-item" @click="onNoticeClick(item)">
        <a-list-item-meta>
          <template #title>
            <div class="title">
              <a-typography-paragraph
                @click="handleTitleClick(item)"
                style="width: 100%; margin-bottom: 0 !important;"
                :style="{ cursor: isTitleClickable ? 'pointer' : '' }"
                :delete="!!item.titleDelete"
                :ellipsis="$props.titleRows && $props.titleRows > 0
                    ? { rows: $props.titleRows, tooltip: !!item.title }
                    : false"
                :content="item.title"
              />
              <div class="extra" v-if="item.extra">
                <a-tag class="tag" :color="item.color">
                  {{ item.extra }}
                </a-tag>
              </div>
            </div>
          </template>

          <template #avatar>
            <component :is="item.avatar" class="notice-icon" />
          </template>

          <template #description>
            <div class="ellipsis-box" v-show="!item.status" :ref="ellipsisDom">
              {{ item.description }}
            </div>
            <div v-show="item.status">
              <div class="description">
                {{ item.description }}
              </div>
            </div>
            <a-button type="link" @click="toggle(!item.status,index)" v-if="showArr[index]" style="margin-left: 135px">
              {{ item.status ? "收起" : "展开" }}
            </a-button>
            <div class="datetime">
              {{ item.datetime }}
            </div>
          </template>
        </a-list-item-meta>
      </a-list-item>
    </template>
  </a-list>
</template>
<script lang="ts">
import {
  computed,
  defineComponent,
  PropType,
  ref,
  watch,
  unref,
  onMounted,
  onUpdated,
  onBeforeUpdate
} from 'vue';
import {ListItem} from './data';
import {useDesign} from '/@/hooks/web/useDesign';
import {List, Avatar, Tag, Typography} from 'ant-design-vue';
import {isReadApi} from "/@/api/notify/notify";
import {isElementCollision} from '/@/utils/check-line/line';

export default defineComponent({
  components: {
    [Avatar.name]: Avatar,
    [List.name]: List,
    [List.Item.name]: List.Item,
    AListItemMeta: List.Item.Meta,
    ATypographyParagraph: Typography.Paragraph,
    [Tag.name]: Tag
  },

  props: {
    list: {
      type: Array as PropType<ListItem[]>,
      default: () => [],
    },
    pageSize: {
      type: [Boolean, Number] as PropType<Boolean | Number>,
      default: 5,
    },
    currentPage: {
      type: Number,
      default: 1,
    },
    titleRows: {
      type: Number,
      default: 1,
    },
    descRows: {
      type: Number,
      default: 2,
    },
    onTitleClick: {
      type: Function as PropType<(Recordable) => void>,
    },
    total: {
      type: Number,
      default: 0
    }
  },
  emits: ['update:currentPage', 'pageChange', 'statusChange'],
  setup(props, {emit}) {
    const {prefixCls} = useDesign('header-notify-list');
    const current = ref(props.currentPage || 1);
    const getData = computed(() => {
      const {pageSize, list} = props;
      if (pageSize === false) return [];
      // let size = isNumber(pageSize) ? pageSize : 5;
      // return list.slice(size * (unref(current) - 1), size * unref(current));
      return list;
    });
    let showArr = ref([]);
    let boxDom = ref<HTMLElement>([]);
    let lastBoxDom = ref<HTMLElement>([]);
    const ellipsisDom = (el)=>{
      // let status = lastBoxDom.value.some(item=>item==el);
      if(el){
        boxDom.value.push(el);
      }
    }
    watch(
      () => props.currentPage,
      (v) => {
        current.value = v;
      },
    );
    const isTitleClickable = computed(() => !!props.onTitleClick);
    const getPagination = computed(() => {
      const {total, pageSize, list} = props;
      if (pageSize > 0 && list && total > pageSize) {
        return {
          total,
          pageSize,
          size: 'small',
          current: unref(current),
          simple:true,
          onChange(page) {
            current.value = page;
            emit('update:currentPage', page);
            emit('pageChange', page)
          },
        };
      } else {
        return false;
      }
    });

    function handleTitleClick(item: ListItem) {
      props.onTitleClick && props.onTitleClick(item);
    }

    async function onNoticeClick(item) {
      if(item.clickClose){
        console.log(item.clickClose,'item')
      }else {
        let params = item.id
        await isReadApi(params)
      }
    }

    function toggle(status, index) {
      emit('statusChange', {status, index});
    }
    onMounted(()=>{
      setBtnStatus();
    });
    onBeforeUpdate(()=>{
      boxDom.value = [];
      showArr.value = [];
    });
    onUpdated(() => {
      setBtnStatus();
    });
    function  setBtnStatus(){
      let dom = Array.from(new Set(boxDom.value));
      dom.forEach(item => {
        let isBeyond = isElementCollision(item, 1, {fontSize: '14px'}, true);
        showArr.value.push(isBeyond);
      });
    }
    return {
      prefixCls,
      getPagination,
      getData,
      handleTitleClick,
      isTitleClickable,
      onNoticeClick,
      toggle,
      showArr,
      ellipsisDom
    };

  },
});
</script>
<style lang="less" scoped>
::v-deep .ant-list-pagination{
  text-align: left!important;
  margin: 16px 0px!important;
}
.ellipsis-box {
  width: 180px;
  overflow: hidden;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.mybox-leave-active,
.mybox-enter-active {
  transition: all 0.5s ease;
}

.mybox-leave-active,
.mybox-enter {
  height: 0px !important;
}

.mybox-leave,
.mybox-enter-active {
  height: auto;
}

@prefix-cls: ~'@{namespace}-header-notify-list';

:deep(.list-item:nth-child(odd)):hover {
  background-color: #f6f6f6;
}
:deep(.list-item) {
  padding-left: 10px!important;
}
:deep(.list-item:nth-child(even)):hover {
  background-color: #f6f6f6;
}

.@{prefix-cls} {
  &::-webkit-scrollbar {
    display: none;
  }

  ::v-deep(.ant-pagination-disabled) {
    display: inline-block !important;
  }

  ::v-deep(.ant-list-item-meta-avatar) {
    line-height: 92px;

    .notice-icon {
      color: #ff7626;
      font-size: 24px;
    }
  }

  &-item {
    padding: 6px;
    overflow: hidden;
    cursor: pointer;
    transition: all 0.3s;

    .title {
      margin-bottom: 8px;
      font-weight: normal;

      .extra {
        float: right;
        margin-top: -1.5px;
        margin-right: 0;
        font-weight: normal;

        .tag {
          margin-right: 0;
        }
      }

      .description {
        font-size: 12px;
        line-height: 18px;
      }

      .datetime {
        margin-top: 4px;
        font-size: 12px;
        line-height: 18px;
      }
    }
  }
}
</style>
