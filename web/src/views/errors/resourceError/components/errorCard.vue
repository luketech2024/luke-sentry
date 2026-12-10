<template>
  <a-tabs v-model:activeKey="activeKey">
    <a-tab-pane key="1">
      <template #tab>
        <span>
          <file-text-outlined />
          今日概况
        </span>
      </template>
      <div class="echarts">
        <a-list :grid="{ gutter: 16, column: 2 }" :data-source="data">
          <template #renderItem="{ item }">
            <a-list-item>
              <div class="listDiv">
                <span class="listTitle">{{ item.title }}
                </span>
                <p>发生次数<br><span>{{ item.num }}</span></p>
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
import { FileTextOutlined } from '@ant-design/icons-vue';

const activeKey = ref('1');
interface DataItem {
  title: string;
  num: number;
}
const data: DataItem[] = [
  {
    title: '400',
    num: 2
  },
  {
    title: '404',
    num: 38
  },
  {
    title: '500',
    num: 4
  }
];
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

.listDiv {
  text-align: center;

  .listTitle {
    font-size: 40px;
    color: #595959;
  }
}
</style>

