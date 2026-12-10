<template>
  <a-tabs v-model:activeKey="activeKey">
    <a-tab-pane key="1">
      <template #tab>
        <span>
          <tags-outlined />
          资源加载失败列表(<span style="font-weight: 500;">TOP15</span>)
        </span>
      </template>
      <div class="echarts">
        <a-list class="demo-loadmore-list" item-layout="horizontal" :data-source="errorData">
          <template #renderItem="{ item }">
            <a-list-item>
              <div class="list_item">
                <div style="text-align: left;">
                  <span style="padding: 0 10px;"> {{ item.sourceUrl }} </span>
                  <span>【总共:{{item.errorNum}}次 | 发生页面:{{item.pageNum}}个】</span>
                  <span class="left_icon">
                    <a-tooltip>
                      <template #title>影响用户人数</template>
                      <TeamOutlined />
                    </a-tooltip>
                  </span>({{ item.peopleNum }})
                </div>
                <div style="text-align: right;font-weight: 500;color: #666666;">{{ item.time }}</div>
              </div>
            </a-list-item>
          </template>
        </a-list>
      </div>
    </a-tab-pane>
  </a-tabs>
</template>
<script lang="ts" setup>
import { ref } from 'vue';
import { TagsOutlined, TeamOutlined } from '@ant-design/icons-vue';
import { DataItem } from '../data'

const activeKey = ref('1');

interface BasicProps {
  errorData?: Array<DataItem>,
  rightTime?:string
}
const props = withDefaults(defineProps<BasicProps>(), {
  errorData: function () {
    return []
  }
})

console.log(props.rightTime,'errorData');
</script>

<style lang="less" scoped>
:deep(.ant-tabs-tab-active) {
  color: #5d5cb6;

  .echarts {
    height: 300px;
  }
}

:deep(.ant-tabs-ink-bar) {
  background-color: #5d5cb6;
}

:deep(.ant-list-item) {
  height: 50px;
  box-sizing: border-box;
  line-height: 50px;
  color: #808080;
}

:deep(.ant-list-item:nth-child(odd)) {
  background-color: #f6f6f6;
}

.list_item {
  display: flex;
  width: 100%;
  justify-content: space-between;
  padding: 0 20px;

  :deep(.ant-btn-primary) {
    background: #e1e1e1;
    border-color: #e1e1e1;
    color: #808080;
  }

  .left_icon {
    color: #f0937b;
    padding: 0 10px;
  }
}

.tabs_right {
  color: #5d5cb6;
  padding-right: 80px;
  font-weight: 700;
}
</style>

