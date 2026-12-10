<template>
  <a-tabs v-model:activeKey="activeKey">
    <a-tab-pane key="1">
      <template #tab>
        <span>
          <tags-outlined />
          接口请求失败列表(<span style="font-weight: 500;">TOP20</span>)
        </span>
      </template>
      <div class="echarts">
        <a-list class="demo-loadmore-list" item-layout="horizontal" :data-source="errorData">
          <template #renderItem="{ item }">
            <!-- @click="listClick" -->
            <a-list-item >
              <template #actions>
                <div style="color: #1890ff;">
                  <RightOutlined />
                </div>
              </template>
              <div class="list_item">
                <div style="text-align: left;">
                  <!-- <a-button type="primary"><span :style='{ color: item.title == "500" ? "#ff0000" : "#808080" }'
                      style="font-weight: 700;padding-right: 5px;">{{ item.title }}</span>({{ item.num }})</a-button> -->
                  <span style="padding: 0 10px;"> {{ item.httpUrl }} </span>
                  <TagsFilled />({{ item.errorNum }})
                  <span class="left_icon">
                    <a-tooltip>
                      <template #title>影响用户人数</template>
                      <TeamOutlined />
                    </a-tooltip>
                  </span>({{ item.peopleNum }})
                </div>
                <!-- <div style="text-align: right;font-weight: 500;color: #666666;">{{ item.time }}</div> -->
              </div>
            </a-list-item>
          </template>
        </a-list>
      </div>
    </a-tab-pane>
    <!-- <template #tabBarExtraContent>
      <div class="tabs_right">
        <clock-circle-outlined />
        {{rightTime}}
      </div>
    </template> -->
  </a-tabs>
</template>
<script lang="ts" setup>
import { ref } from 'vue';
import { TagsOutlined, ClockCircleOutlined, RightOutlined, TagsFilled, TeamOutlined } from '@ant-design/icons-vue';
import { useGo } from '/@/hooks/web/usePage';
import { DataItem } from '../data'

const activeKey = ref('1');

// interface DataItem {
//   title: string;
//   num: number;
//   url: string;
//   userNum: number;
//   time: string;
// }
interface BasicProps {
  errorData?: Array<DataItem>,
  rightTime?:string
}
withDefaults(defineProps<BasicProps>(), {
  errorData: function () {
    return []
  }
})

const go = useGo();
const listClick = ()=>{
  go('/errors/httpErrorDetail')
}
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

