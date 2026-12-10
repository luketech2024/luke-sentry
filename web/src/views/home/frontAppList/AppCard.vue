<template>
  <a-card
    class="front-app-card"
    :class="{ [rightGap]: true, 'danger-warning': item.healthScore < 50 }"
    :canExpan="false"
    :bordered="false"
  >
    <template #title>
      <div class="flex items-center justify-between">
        <div class="flex items-center">
          <IconMap class="app-icon" />
          <div>
            {{ item.appNote }}
          </div>
        </div>
        <div class="set"><SettingOutlined style="fontSize:20px" @click.stop="setBtn"/></div>
      </div>
    </template>
    <div class="flex w-full items-end">
      <div class="flex w-140px text-center flex-col justify-end">
        <ScrollNumbers :count="item.curPv" />
        <span class="des flex items-center justify-center h-15px mt-8px">PV总数</span>
      </div>
      <div class="flex flex-1 h-43px detail-count">
        <div class="w-1/3 h-full text-center">
          <div class="leading-24px text-26px" style="height: 26px"
            >{{ getTenThousand(item.totalUv) }}
            <span v-if="item.totalUv > 99999" class="wan">万</span>
          </div>
          <span class="des">用户总数</span>
        </div>
        <div class="w-1/3 h-full text-center">
          <div class="leading-24px text-26px" style="height: 26px"
            >{{ getTenThousand(item.oldUv) }}
            <span v-if="item.oldUv > 99999" class="wan">万</span>
          </div>
          <span class="des">老用户数</span>
        </div>
        <div class="w-1/3 h-full text-center">
          <div class="leading-24px text-26px" style="height: 26px"
            >{{ getTenThousand(item.newUv) }}
            <span v-if="item.newUv > 99999" class="wan">万</span>
          </div>
          <span class="des">新用户数</span>
        </div>
      </div>
    </div>

    <div class="health w-full p-20px">
      <div class="text-13px pt-20px pb-10px font-bold">PV趋势</div>
      <TrendsChart :loading="loading" ref="trendsChart" :curData="item.curPv" />
    </div>

    <div class="health w-full p-20px">
      <div class="text-13px pb-10px font-bold">健康总分</div>
      <div class="flex">
        <div class="mr-10px">
          <div class="w-60px h-60px">
            <CircleCount
              :loading="loading"
              :count="item.healthScore"
              countFontSize="16px"
              width="30px"
            />
          </div>
        </div>
        <div class="flex flex-1 leading-24px">
          <div class="flex-1 pt-5px">
            <div class="flex flex-1 items-center justify-center">
              <div class="des">代码执行异常率：</div>
              <div>{{ filterRate(item.jsErrorRate) }}</div>
            </div>
            <div class="flex flex-1 items-center justify-center">
              <div class="des">自定义异常率：</div>
              <div>{{ filterRate(item.customErrorRate) }}</div>
            </div>
          </div>
          <div class="flex-1 pt-5px">
            <div class="flex flex-1 justify-center items-center">
              <div class="des">接口报错率：</div>
              <div>{{ filterRate(item.apiErrorRate) }}</div>
            </div>
            <div class="flex flex-1 items-center justify-center">
              <div class="des">静态资源报错率：</div>
              <div>{{ filterRate(item.resourceErrorRate) }}</div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <SetApplicationModal ref="setApplicationModalRef" :appName="props.item.appName" :appNote="item.appNote"/>
  </a-card>
</template>
<script setup lang="ts">
  import { CircleCount } from '/@/components/CircleCount';
  import { ScrollNumbers } from '/@/components/ScrollNumbers';
  import SetApplicationModal from '../components/SetApplicationModal.vue';
  import TrendsChart from '../components/TrendsChart.vue';
  import { frontAppRealTimeData } from '/@/api/home/model/apiRealTime';
  import { getTenThousand } from '/@/utils';
  import { Html5Outlined, AndroidOutlined, AppleOutlined,SettingOutlined } from '@ant-design/icons-vue';
  import { computed,ref } from 'vue';

  const props = defineProps<{
    item: frontAppRealTimeData;
    rightGap: string;
    loading: boolean;
  }>();

  const filterRate = (val) => val + '%';

  const IconMap = computed(() => {
    const { tags } = props.item;
    if (tags?.includes('Android')) {
      return AndroidOutlined;
    }

    if (tags?.includes('IOS')) {
      return AppleOutlined;
    }

    return Html5Outlined;
  });

  const setApplicationModalRef = ref();
  const setBtn = ()=>{
    setApplicationModalRef.value.showModal();
  }
</script>
<style lang="less">
  .front-app-card {
    cursor: pointer;
    border-radius: 8px;
    width: calc((100% - 50px) / 3);
    margin-bottom: 20px;
    border: 2px solid transparent;

    &:hover {
      box-shadow: 0 0 28px 0 #ebebeb;
    }

    .app-icon {
      margin-right: 5px;
      color: #ff7626;
      font-size: 18px;
      transform: translateY(-1px);
    }

    .ant-card-head {
      border-bottom: 0;
    }

    .ant-card-body {
      padding: 0;
    }

    &.danger-warning {
      background: #fff5f5 !important;
      border: 2px solid #fe6975;
    }

    &.ant-card-small > .ant-card-head > .ant-card-head-wrapper > .ant-card-head-title {
      padding: 24px 0;
      font-size: 18px;
    }

    .detail-count {
      border-left: 1px solid #ebebeb;

      .wan {
        // margin-left: 1px;
        font-size: 12px;
        position: relative;
        top: -1px;
      }
    }

    .des {
      color: @text-color-help-dark;
      font-size: 12px;
    }
  }
</style>
