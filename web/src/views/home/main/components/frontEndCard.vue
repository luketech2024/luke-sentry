<template>
  <a-card :canExpan="false" :bordered="false" class="front-entry-card">
    <template #title>
      <div class="flex items-end">
        <div>前端应用</div>
      </div>
    </template>
    <div class="front-content">
      <div class="top-box">
        <div class="amount-chart-container">
          <div ref="itemAmountRef" class="item-amount-chart"></div>
        </div>
        <div class="app-type">
          <div class="app-type-item" v-for="item in appTypeList" :key="item.name">
            <div class="name">{{ item.name }}项目数</div>
            <div class="count">{{ item.count }}</div>
          </div>
        </div>
      </div>
      <div class="bottom-box">
        <div class="left">
          <span class="title"> 实时日志量 </span>
          <div class="real-count">
            <div class="number-container">{{
              parseInt(bannerData.appTotal * 100 * Math.random())
            }}</div>
            <div class="unit">/分钟</div>
          </div>
        </div>
        <div class="mt-30px flex-1">
          <TrendsChart
            :curData="1"
            :loading="false"
            height="50px"
            :setDefault="bannerData.appTotal > 0"
          />
        </div>
      </div>
    </div>
  </a-card>
</template>

<script lang="ts" setup>
  import { computed } from '@vue/reactivity';
  import { reactive, Ref, ref } from 'vue';
  import { getFrontAppBanner } from '/@/api/home/main';
  import { IFrontBanner } from '/@/api/home/model/mainApp';
  import { useECharts } from '/@/hooks/web/useECharts';
  import TrendsChart from '/@/views/home/components/TrendsChart.vue';

  interface IAppType {
    name: string;
    count: number;
  }

  let bannerData: IFrontBanner = reactive({
    appTotal: 0,
    h5AppTotal: 0,
    healthScoreHigh: 0,
    healthScoreLow: 0,
    healthScoreMid: 0,
    minAppTotal: 0,
    androidAppTotal: 0,
  });

  const itemAmountRef = ref<HTMLDivElement | null>(null);
  const amountChart = useECharts(itemAmountRef as Ref<HTMLDivElement>);
  const appTypeList = computed((): IAppType[] => {
    return [
      { name: 'H5', count: bannerData.h5AppTotal },
      { name: '小程序', count: bannerData.minAppTotal },
      { name: 'Android', count: bannerData.androidAppTotal },
    ];
  });

  const getAppInitData = async () => {
    const data = await getFrontAppBanner();
    if (data) {
      bannerData.appTotal = data.appTotal;
      bannerData.h5AppTotal = data.h5AppTotal;
      bannerData.healthScoreHigh = data.healthScoreHigh;
      bannerData.healthScoreLow = data.healthScoreLow;
      bannerData.healthScoreMid = data.healthScoreMid;
      bannerData.minAppTotal = data.minAppTotal;
      bannerData.androidAppTotal = data.androidAppTotal;
    }
  };

  const initAmountChart = () => {
    amountChart.setOptions({
      series: [
        {
          type: 'gauge',
          startAngle: 90,
          endAngle: -270,
          radius: '100%',
          pointer: {
            show: false,
          },
          progress: {
            show: true,
            overlap: false,
            roundCap: true,
            clip: false,
          },
          axisLine: {
            lineStyle: {
              width: 10,
              // color: [[0.1, 'rgb(252, 52, 74)']],
            },
          },
          splitLine: {
            show: false,
            distance: 0,
            length: 10,
          },
          axisTick: {
            show: false,
          },
          axisLabel: {
            show: false,
            distance: 50,
          },
          data: [
            {
              value: bannerData.appTotal,
              name: '应用总数',
              detail: {
                valueAnimation: true,
                offsetCenter: ['0%', '0%'],
              },
              itemStyle: {
                color: '#ff7626',
              },
            },
          ],
          title: {
            show: true,
            offsetCenter: ['0%', '50%'],
            fontSize: 12,
          },
          detail: {
            width: 50,
            height: 20,
            fontSize: 36,
            color: 'auto',
          },
        },
      ],
    });
  };

  const initData = async () => {
    await getAppInitData();
    initAmountChart();
  };

  defineExpose({
    initData,
  });
</script>

<style lang="less" scoped>
  .front-entry-card {
    background-image: url('../../../../assets/images/cardbg1.png');
    background-position: top;
    background-size: contain;
    background-repeat: no-repeat;
    cursor: pointer;
    border-radius: 8px;
    width: calc((100% - 60px) / 3);
    margin: 10px;
    background-color: #fff;
    box-shadow: 0 7px 30px 0 hsl(0deg 0% 89% / 30%);
    border-radius: 10px;
    border: 1px solid #f0f0f0;

    &:hover {
      box-shadow: 0 0 28px 0 #ebebeb;
    }

    :deep(.ant-card-head) {
      border-bottom: none;
    }

    :deep(.ant-card-body) {
      padding: 0 24px 24px;
    }

    .front-content {
      flex-shrink: 0;
      justify-content: space-between;
      width: 100%;
      height: 360px;
      padding: 0;

      .top-box {
        display: flex;
        box-shadow: 0 7px 30rem 0 hsl(0deg 0% 89% / 30%);
        border-radius: 8px;
        padding: 10px;

        .amount-chart-container {
          flex: 2;
          display: flex;
          justify-content: center;
          margin-top: 5px;
        }

        .item-amount-chart {
          width: 150px;
          height: 150px;
        }

        .app-type {
          flex: 1;
          .app-type-item {
            display: flex;
            justify-content: space-between;
            width: 100%;
            background: linear-gradient(1turn, #fdfdfd, #f7f7f7);
            border-radius: 8px;
            margin-bottom: 10px;
            padding: 13px 17px;

            .count {
              font-size: 22px;
              font-weight: 800;
              color: #333;
            }
          }
        }
      }

      .bottom-box {
        display: flex;
        flex-shrink: 0;
        justify-content: space-between;
        margin-top: 20px;
        padding: 20px;

        .title {
          font-size: 14px;
          font-weight: 500;
          color: #363b52;
          line-height: 20px;
        }

        .left {
          width: 200px;
          margin-top: 20px;
          .real-count {
            display: flex;
            align-items: flex-end;
            line-height: 14px;

            .number-container {
              height: 50px;
              line-height: 50px;
              font-size: 32px;
              margin-right: 5px;
            }

            .unit {
              line-height: 40px;
            }
          }
        }
      }
    }
  }

  @media screen and (max-width: 1600px) {
    .front-entry-card {
      width: calc((100% - 40px) / 2);
    }
  }
</style>
