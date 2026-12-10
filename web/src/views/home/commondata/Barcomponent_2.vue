<template>
    <div ref="chartRef" :style="{ height:'400px', width:'50%',display:'inline-block',marginBottom:'30px' }">
    </div>
</template>

<script lang="ts" setup>
import { onMounted, ref, Ref } from 'vue';
import { useECharts } from '/@/hooks/web/useECharts';
import { basicProps } from './props';

defineProps({
    ...basicProps,
});
const chartRef = ref < HTMLDivElement | null > (null);
const { setOptions } = useECharts(chartRef as Ref < HTMLDivElement > );

onMounted(() => {
    setOptions({
        title: {
            text: '混合示例',
            left: 'center',
            textStyle: { color: '#fff' },
        },
        xAxis: {
            data: ['衬衫', '羊毛衫', '雪纺衫', '裤子', '高跟鞋', '袜子', '靴子', '高跟鞋', '袜子', '靴子', '高跟鞋', '袜子'],
        },
        yAxis: [{
            type: 'value',
            name: '温度',
            position: 'left',
            alignTicks: true,
            axisLine: {
                show: true,
                lineStyle: {
                    color: '#91CC75'
                }
            },
            axisLabel: {
                formatter: '{value} °C'
            }
        }],
        series: [{
                name: 'Evaporation',
                type: 'bar',
                barWidth: '40%',
                color: '#91CC75',
                data: [
                    2.0, 4.9, 7.0, 23.2, 25.6, 76.7, 135.6, 162.2, 32.6, 20.0, 6.4, 3.3
                ]
            },
            {
                name: 'Temperature',
                type: 'line',
                data: [2.0, 2.2, 3.3, 4.5, 6.3, 10.2, 20.3, 23.4, 23.0, 16.5, 12.0, 6.2]
            }
        ],
    });
});
</script>
