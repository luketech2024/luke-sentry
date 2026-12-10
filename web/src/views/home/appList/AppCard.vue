<template>
  <a-card
    class="back-app-card !mx-10px"
    :class="{ 'danger-warning': item.healthScore < 50 }"
    :canExpan="false"
    :bordered="false"
    @click="gotoApp"
  >
    <template #title>
      <div class="flex items-end">
        <div>
          {{ item.apiNote }}
        </div>
        <span class="flex1 text-12px pb-4px text-gray-500 ml-10px">({{ item.apiName }})</span>
      </div>
    </template>
    <div class="flex w-full items-end">
      <div class="flex w-140px text-center flex-col justify-end">
        <ScrollNumbers :count="item.requestCount" />
        <span class="des flex items-center justify-center h-15px mt-8px">今日请求量</span>
      </div>
      <div class="flex flex-1 h-43px detail-count">
        <div class="w-1/3 h-full text-center">
          <div class="leading-24px text-26px top-count" style="height: 26px"
            >{{ getTenThousand(item.successCount)
            }}<span v-if="item.successCount > 99999" class="wan">万</span></div
          >
          <span class="des">成功总数</span>
        </div>
        <div class="w-1/3 h-full text-center">
          <div class="leading-24px text-26px" style="height: 26px"
            >{{ getTenThousand(item.exceptionCount) }}
            <span v-if="item.exceptionCount > 99999" class="wan">万</span>
          </div>
          <span class="des">异常总数</span>
        </div>
        <div class="w-1/3 h-full text-center">
          <div class="leading-24px text-26px" style="height: 26px"
            >{{ getTenThousand(item.alerterCount) }}
            <span v-if="item.alerterCount > 99999" class="wan">万</span>
          </div>
          <span class="des">告警总数</span>
        </div>
      </div>
    </div>

    <div class="health w-full p-20px">
      <div class="text-13px pt-20px pb-10px font-bold">请求趋势</div>
      <TrendsChart :loading="loading" :curData="item.requestCount" />
    </div>
    <div class="health w-full p-20px">
      <div class="text-13px pt-20px pb-10px font-bold">健康总分</div>
      <div class="flex">
        <div class="mr-10px">
          <div class="w-60px h-60px">
            <CircleCount :count="item.healthScore" countFontSize="16px" width="30px" />
          </div>
        </div>
        <div class="flex flex-1 leading-24px">
          <div class="flex-1 pt-5px">
            <div class="flex flex-1 items-center justify-center">
              <div class="des">运行时异常：</div>
              <div>{{ item.runtimeExpCount }}</div>
            </div>
            <div class="flex flex-1 items-center justify-center">
              <div class="des">接口异常率：</div>
              <div>{{ item.exceptionRate }}</div>
            </div>
          </div>
          <div class="flex-1 pt-5px">
            <div class="flex flex-1 items-center justify-center">
              <div class="des">自定义异常：</div>
              <div>{{ item.customExpCount }}</div>
            </div>
            <div class="flex flex-1 items-center justify-center">
              <div class="des">接口平均耗时：</div>
              <div>{{ item.avgElpasedTime }} ms</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </a-card>
</template>
<script setup lang="ts">
  import { CircleCount } from '/@/components/CircleCount';
  import TrendsChart from '../components/TrendsChart.vue';
  import { ScrollNumbers } from '/@/components/ScrollNumbers';
  import { ApiRealTimeData } from '/@/api/home/model/apiRealTime';
  import { useGo } from '/@/hooks/web/usePage';
  import { useCurAppStore } from '/@/store/modules/curApp';
  import { getTenThousand } from '/@/utils';

  const props = defineProps<{
    item: ApiRealTimeData;
    loading: boolean;
  }>();

  const go = useGo();
  const curAppStore = useCurAppStore();

  const gotoApp = () => {
    // 将应用接口和应用名保存
    curAppStore.setCurApp({
      appName: props.item.appName,
      appType: 'back',
      targetKey: props.item.apiName,
      apiNote: props.item.apiNote,
    });
    sessionStorage.setItem('apiName', props.item.apiName);
    sessionStorage.setItem('appName', props.item.appName);
    go('/backRealTraffic');
  };
</script>
<style lang="less">
  .back-app-card {
    cursor: pointer;
    border-radius: 8px;
    width: calc((100% - 60px) / 3);
    margin-bottom: 20px;
    border: 2px solid transparent;

    &:hover {
      box-shadow: 0 0 28px 0 #ebebeb;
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

      .top-count {
        .wan {
          margin-left: 4px;
          font-size: 12px;
          position: relative;
          top: -1px;
        }
      }
    }

    .des {
      color: @text-color-help-dark;
      font-size: 12px;
    }
  }
</style>
