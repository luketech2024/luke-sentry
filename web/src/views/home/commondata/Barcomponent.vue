<template>
    <div ref="chartRef" :style="{ height:'400px', width:'33%',display:'inline-block',padding:'40px',marginBottom:'30px' }">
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
const { setOptions,getInstance } = useECharts(chartRef as Ref < HTMLDivElement > );

onMounted(() => {
    setOptions({
        title: {
            text: '示例1',
            left: 'center',
            textStyle: { color: '#fff' },
        },
        tooltip: {},
        legend: {
            data: ['销量'],
            left: 'left',
            textStyle: { color: '#fff' },
        },
        xAxis: {
            data: ['衬衫', '羊毛衫', '雪纺衫', '裤子', '高跟鞋', '袜子'],
        },
        yAxis: {},
        series: [{
            name: '销量',
            type: 'bar',
            barWidth: '40%',
            data: [5, 20, 36, 10, 10, 20],
        }],
    });
    // console.log(getInstance,'getInstancegetInstance')
});
</script>
