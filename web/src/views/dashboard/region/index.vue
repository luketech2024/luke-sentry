<template>
  <PageWrapper>
    <div style="display: flex; justify-content: flex-end">
      <DatePicker
        :disabled-date="disabledDate"
        @change="dateChange"
        placeholder="今日"
        :allowClear="false"
      />
    </div>
    <div style="display: flex; justify-content: space-between; margin-top: 1%">
      <Card style="width: 76%">
        <div style="font-size: 16px">
          用户地域分布图
          <Tooltip>
            <template #title
              >城市是根据ip地址查询出来的，并不是每个ip都能查询出结果，查询出来的结果也未必准确，只作为趋势参考。</template
            >
            <QuestionCircleOutlined />
          </Tooltip>
        </div>
        <div ref="chartRef" :style="{ height, width }"></div>
      </Card>
      <Card title="访问用户城市分布TOP榜" style="width: 23%">
        <div
          style="
            display: flex;
            justify-content: space-between;
            font-size: 14px;
            line-height: 35px;
            font-weight: 700;
            padding-left: 16px;
            padding-right: 16px;
            background-color: #f8f9fb;
          "
        >
          <div style="width: 33.3%; text-align: left">排名</div>
          <div style="width: 33.3%; text-align: center">城市</div>
          <div style="width: 33.3%; text-align: right">用户数</div>
        </div>
        <div
          style="
            display: flex;
            justify-content: space-between;
            font-size: 14px;
            line-height: 35px;
            padding-left: 16px;
            padding-right: 16px;
          "
          v-for="(item, index) in data.topData"
          :key="item.name"
          :class="index % 2 == 0 ? 'fff' : 'e5'"
        >
          <div style="width: 33.3%; text-align: left">{{ index + 1 }}</div>
          <div style="width: 33.3%; text-align: center">{{ item.name }}</div>
          <div style="width: 33.3%; text-align: right">{{ item.value }}</div>
        </div>
      </Card>
    </div>
  </PageWrapper>
</template>
<script setup lang="ts">
  import { onBeforeMount, onMounted, reactive, Ref, ref, watch } from 'vue';
  import { DatePicker, Card, Tooltip } from 'ant-design-vue';
  import { QuestionCircleOutlined } from '@ant-design/icons-vue';
  import { PageWrapper } from '/@/components/Page';
  import { useECharts } from '/@/hooks/web/useECharts';
  import moment, { Moment } from 'moment';
  import { registerMap } from 'echarts';
  import { cityTop, topQuery } from '/@/api/dashboard/region/region.ts';
  import { dateUtil } from '/@/utils/dateUtil';
  import { get } from 'sortablejs';
  const disabledDate = (current: Moment) => {
    return current && current > moment().endOf('day');
  };
  const props = defineProps({
    loading: Boolean,
    width: {
      type: String as PropType<string>,
      default: '100%',
    },
    height: {
      type: String as PropType<string>,
      default: 'calc(83vh - 82px)',
    },
  });
  const chartRef = ref<HTMLDivElement | null>(null);
  const { setOptions } = useECharts(chartRef as Ref<HTMLDivElement>);
  const serchInfo = {
    appName: sessionStorage.getItem('appName'),
    date: dateUtil().startOf('day').format('YYYY-MM-DD'),
    item: 'IP_PROVINCE_TOP',
    topNum: 34, // 中国共计34个省级行政区，包括23个省、5个自治区、4个直辖市、2个特别行政区
  };
  const dateChange = (e) => {
    serchInfo.date = e.format('YYYY-MM-DD');
    // getCityTop();
    getTopQuery();
  };
  var name_title = '';
  var nameColor = 'rgb(55, 75, 113)';
  var name_fontFamily = '等线';
  var subname_fontSize = 15;
  var name_fontSize = 18;
  var mapName = 'china';
  let data = reactive({
    // data: [],
    data: [
      // { name: '北京', value: 177 },
      // { name: '天津', value: 42 },
      // { name: '河北', value: 102 },
      // { name: '山西', value: 81 },
      // { name: '内蒙古', value: 47 },
      // { name: '辽宁', value: 67 },
      // { name: '吉林', value: 82 },
      // { name: '黑龙江', value: 66 },
      // { name: '上海', value: 24 },
      // { name: '江苏', value: 92 },
      // { name: '浙江', value: 114 },
      // { name: '安徽', value: 109 },
      // { name: '福建', value: 116 },
      // { name: '江西', value: 91 },
      // { name: '山东', value: 119 },
      // { name: '河南', value: 137 },
      // { name: '湖北', value: 116 },
      // { name: '湖南', value: 114 },
      // { name: '重庆', value: 91 },
      // { name: '四川', value: 125 },
      // { name: '贵州', value: 62 },
      // { name: '云南', value: 83 },
      // { name: '西藏', value: 9 },
      // { name: '陕西', value: 80 },
      // { name: '甘肃', value: 56 },
      // { name: '青海', value: 10 },
      // { name: '宁夏', value: 18 },
      // { name: '新疆', value: 67 },
      // { name: '广东', value: 123 },
      // { name: '广西', value: 59 },
      // { name: '海南', value: 14 },
    ],
    topData: [],
    numerical: null,
  });
  var geoCoordMap = {};
  watch(
    () => data.data,
    async () => {
      const json = (await (await import('./china.json')).default) as any;
      registerMap('china', json);
      json.features.forEach(function (v) {
        // 地区名称
        var name = v.properties.name;
        // 地区经纬度
        geoCoordMap[name] = v.properties.cp;
      });
      // 气泡
      var max = 480,
        min = 9; // todo
      var maxSize4Pin = 100,
        minSize4Pin = 20;

      var convertData = function (data) {
        var res = [];
        for (var i = 0; i < data.length; i++) {
          var geoCoord = geoCoordMap[data[i].name];
          if (geoCoord) {
            res.push({
              name: data[i].name,
              value: geoCoord.concat(data[i].value),
            });
          }
        }
        return res;
      };
      setOptions({
        title: {
          text: name_title,
          // subtext: subname,
          x: 'center',
          textStyle: {
            color: nameColor,
            fontFamily: name_fontFamily,
            fontSize: name_fontSize,
          },
          subtextStyle: {
            fontSize: subname_fontSize,
            fontFamily: name_fontFamily,
          },
        },
        // 悬停显示
        tooltip: {
          trigger: 'item',
          formatter: function (params) {
            var toolTiphtml = '';
            let contains = data.data.find((item) => item.name == params.name);
            if (contains) {
              toolTiphtml += contains.name + ' : ' + contains.value;
              return toolTiphtml;
            } else {
              toolTiphtml += params.name + ' : ' + '0';
              return toolTiphtml;
            }
          },
        },
        // legend: {
        //   orient: 'vertical',
        //   y: 'bottom',
        //   x: 'right',
        //   data: ['credit_pm2.5'],
        //   textStyle: {
        //     color: '#ffffff',
        //   },
        // },
        // 颜色渐变
        visualMap: {
          show: true,
          min: 0,
          max: data.numerical ? data.numerical : 10,
          left: 'left',
          top: 'bottom',
          text: ['高', '低'], // 文本，默认为数值文本
          calculable: true,
          seriesIndex: [1],
          inRange: {
            color: ['#e9ecf0', '#3f6ed1'], // 浅蓝
          },
        },
        geo: {
          show: true,
          map: mapName,
          label: {
            normal: {
              show: false,
            },
            emphasis: {
              show: false,
            },
          },
          roam: false, // 允许放大缩小
          itemStyle: {
            normal: {
              areaColor: '#e9ecf0',
              borderColor: '#fff',
              borderWidth: 1.5,
            },
            emphasis: {
              areaColor: '#2B91B7',
            },
          },
        },
        series: [
          {
            // name: '散点',
            type: 'scatter',
            coordinateSystem: 'geo',
            data: convertData(data.data),
            symbolSize: function (val) {
              let theNumber = val[2] + '';
              let theLength = theNumber.length;
              return theLength < 2 ? 10 : (theLength + 1) * 4;
            },
            // 地图里面的中文省份
            label: {
              normal: {
                formatter: '{b}',
                position: 'right',
                show: true,
                // formatter: '{@[2]}',
              },
              emphasis: {
                show: true,
              },
            },
            tooltip: {
              show: false,
              formatter: '{@[2]}',
            },
            itemStyle: {
              normal: {
                color: '#05C3F9',
              },
            },
          },
          {
            name: '省份',
            type: 'map',
            map: mapName,
            geoIndex: 0,
            aspectScale: 0.75, //长宽比
            showLegendSymbol: false, // 存在legend时显示
            label: {
              normal: {
                show: true,
              },
              emphasis: {
                show: false,
                textStyle: {
                  color: '#fff',
                },
              },
            },
            roam: true,
            itemStyle: {
              normal: {
                areaColor: '#031525',
                borderColor: '#3B5077',
              },
              emphasis: {
                areaColor: '#2B91B7',
              },
            },
            animation: false,
            data: data.data,
          },
          {
            // name: '点',
            type: 'scatter',
            coordinateSystem: 'geo',
            symbol: 'pin', //气泡
            symbolSize: function (val) {
              let theNumber = val[2] + '';
              let theLength = theNumber.length;
              return theLength < 2 ? 30 : (theLength + 1) * 10;
            },
            tooltip: {
              show: false,
              formatter: '{b}',
            },
            label: {
              normal: {
                show: true,
                formatter: '{@[2]}',
                textStyle: {
                  color: '#fff',
                  fontSize: 9,
                },
              },
              emphasis: {
                show: true,
                textStyle: {
                  color: '#fff',
                },
              },
            },
            itemStyle: {
              normal: {
                color: '#f3884f', //标志颜色
              },
            },
            zlevel: 6,
            data: convertData(data.data),
          },
          {
            tooltip: {
              show: false,
            },
            type: 'effectScatter',
            coordinateSystem: 'geo',
            rippleEffect: {
              brushType: 'stroke',
            },
            showEffectOn: 'render',
            itemStyle: {
              normal: {
                color: {
                  type: 'radial',
                  x: 0.5,
                  y: 0.5,
                  r: 0.5,
                  colorStops: [
                    {
                      offset: 0,
                      color: '#2f9fc9',
                    },
                    {
                      offset: 0.1,
                      color: '#2f9fc9',
                    },
                    {
                      offset: 0.85,
                      color: '#2f9fc9',
                    },
                  ],
                  global: false, // 缺省为 false
                },
              },
            },
            label: {
              normal: {
                color: '#fff',
              },
            },
            symbol: 'circle',
            symbolSize: function (val) {
              let theNumber = val[2] + '';
              let theLength = theNumber.length;
              return theLength < 2 ? 8 : 16;
            },
            data: convertData(data.data),
            zlevel: 1,
          },
          // {
          //   name: 'Top 3',
          //   type: 'effectScatter',
          //   coordinateSystem: 'geo',
          //   data: convertData(
          //     data.data
          //       .sort(function (a, b) {
          //         return b.value - a.value;
          //       })
          //       .slice(0, 3),
          //   ),
          //   symbolSize: function (val) {
          //     return val[2] / 5;
          //   },
          //   showEffectOn: 'render',
          //   rippleEffect: {
          //     brushType: 'stroke',
          //   },
          //   hoverAnimation: true,
          //   label: {
          //     normal: {
          //       formatter: '{b}',
          //       position: 'right',
          //       show: true,
          //     },
          //   },
          //   itemStyle: {
          //     normal: {
          //       color: 'yellow',
          //       shadowBlur: 10,
          //       shadowColor: 'yellow',
          //     },
          //   },
          //   zlevel: 1,
          // },
        ],
      });
    },
    { deep: true },
  );
  const getCityTop = async () => {
    const list = await cityTop(serchInfo);
    if (list) {
      data.data = [];
      for (let i in list) {
        let item = {
          name: null,
          value: null,
        };
        item.name = i;
        item.value = list[i];
        data.data.push(item);
      }
      data.data.sort((a, b) => {
        return b.value - a.value;
      });
    }
  };
  const getTopQuery = async () => {
    data.data = [];
    const list = await topQuery(serchInfo);
    list.forEach((element) => {
      const item = {
        name: null,
        value: null,
      };
      item.name = element.name;
      item.value = element.val;
      data.data.push(item);
    });
    data.topData = data.data.slice(0, 18);
    data.data.sort((a, b) => {
      return b.value - a.value;
    });
    // 获取最大值变为整数（地图颜色加深要用）
    let arr = data.data.map((item) => {
      return item.value;
    });
    data.numerical = arr[0];
    for (var i = 1; i < arr.length; i++) {
      if (data.numerical < arr[i]) {
        data.numerical = arr[i];
      }
    }
    data.numerical = 10 + data.numerical + '';
    data.numerical = data.numerical.slice(0, data.numerical.length - 1) * 10;
  };
  onBeforeMount(async () => {
    // await getCityTop();
    await getTopQuery();
  });
</script>

<style>
  .e5 {
    background-color: #f8f9fb;
  }
  .fff {
    background-color: #ffffff;
  }
</style>
