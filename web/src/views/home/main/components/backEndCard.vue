<template>
  <a-card :canExpan="false" :bordered="false" class="back-entry-card">
    <template #title>
      <div class="flex items-end justify-between">
        <div class="flex items-end">
          <div>{{ item.appNote }}</div>
          <span class="flex1 text-12px pb-5px text-gray-500 ml-10px">{{ item.appName }}</span>
        </div>
        <div class="set"><SettingOutlined style="fontSize:20px" @click.stop="setBtn"/></div>
      </div>
    </template>
    <div class="back-content">
      <div class="top-box">
        <div class="amount-chart-container">
          <div ref="itemAmountRef" class="item-amount-chart"></div>
        </div>
        <div class="app-type">
          <div
            :class="{ 'app-type-item': true, link: appType.isLink }"
            v-for="appType in appTypeList"
            :key="appType.name"
            @click.stop="handleConfigClick(appType)"
          >
            <div class="name">{{ appType.name }}</div>
            <div class="count">{{ appType.count }}</div>
          </div>
        </div>
      </div>
      <div class="bottom-box">
        <div class="left">
          <span class="title"> 实时日志量 </span>
          <div class="real-count">
            <div class="number-container">{{ parseInt(item.apiTotal * 100 * Math.random()) }}</div>
            <div class="unit">/分钟</div>
          </div>
        </div>
        <div class="mt-30px flex-1">
          <TrendsChart
            :curData="1"
            :loading="false"
            height="50px"
            :setDefault="item.apiTotal > 0"
          />
        </div>
      </div>
    </div>
    <SetApplicationModal ref="setApplicationModalRef" :appName="props.item.appName" :appNote="item.appNote"/>
  </a-card>
</template>

<script lang="ts" setup>
  import { onMounted, Ref, ref, computed } from 'vue';
  import { IBackBanner } from '/@/api/home/model/mainApp';
  import { useECharts } from '/@/hooks/web/useECharts';
  import TrendsChart from '/@/views/home/components/TrendsChart.vue';
  import { useGo } from '/@/hooks/web/usePage';
  import { useCurAppStore } from '/@/store/modules/curApp';
  import { usePermissionStore } from '/@/store/modules/permission';
  import { SettingOutlined } from '@ant-design/icons-vue';
  import SetApplicationModal from '../../components/SetApplicationModal.vue';


  const setApplicationModalRef = ref();
  const setBtn = ()=>{
    setApplicationModalRef.value.showModal();
  }


  interface IAppType {
    key: 'activeInstance' | 'alterRuleTotal' | 'expRuleTotal';
    name: string;
    count: number;
    isLink?: boolean;
  }

  const props = defineProps<{
    item: IBackBanner;
  }>();

  const itemAmountRef = ref<HTMLDivElement | null>(null);
  const amountChart = useECharts(itemAmountRef as Ref<HTMLDivElement>);
  const appTypeList = computed((): IAppType[] => {
    return [
      { key: 'activeInstance', name: '活跃实例数', count: props.item.activeInstance, isLink: true },
      { key: 'alterRuleTotal', name: '告警配置数', count: props.item.alterRuleTotal, isLink: true },
      { key: 'expRuleTotal', name: '异常规则数', count: props.item.expRuleTotal, isLink: true },
    ];
  });
  const go = useGo();
  const curAppStore = useCurAppStore();
  const permissionStore = usePermissionStore();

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
              value: props.item.apiTotal,
              name: '接口总数',
              detail: {
                valueAnimation: true,
                offsetCenter: ['0%', '0%'],
              },
              itemStyle: {
                color: '#4f89fc',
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

  const handleConfigClick = async (appTypeItem: IAppType) => {
    const { key } = appTypeItem;
    // if (key === 'activeInstance') return;
    let appType = 'backConfig'
    if (key === 'activeInstance') {
      appType = 'k8sMonitor';
    }

    sessionStorage.setItem('appType', appType);
    curAppStore.setCurApp({
      appType:appType,
      appName: props.item.appName,
      appNote: props.item.appNote,
      apiNote: '',
      targetKey: '',
    });

    // 构建路由
    await permissionStore.buildRoutesAction();

    let path = '';
    if (key === 'alterRuleTotal') {
      path = '/backConfig/backGiveAnAlarm';
    } else if (key === 'expRuleTotal') {
      path = '/backConfig/backConfigAlert';
    } else if (key === 'activeInstance') {
      path = '/k8sMonitor';
    }

    go(path);
  };

  onMounted(async () => {
    initAmountChart();
  });
</script>

<style lang="less" scoped>
  .back-entry-card {
    background-image: url('../../../../assets/images/cardbg2.png');
    background-position: top;
    background-size: contain;
    background-repeat: no-repeat;
    cursor: pointer;
    border-radius: 8px;
    width: calc((100% - 60px) / 3);
    margin: 10px;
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

    .back-content {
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
        margin-right: 10px;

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

            &.link {
              color: @primary-color;
              &:hover {
                transition: all 0.5s;
                background: linear-gradient(1turn, #fdfdfd, #e6ebf8);
              }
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
    .back-entry-card {
      width: calc((100% - 40px) / 2);
    }
  }
</style>
