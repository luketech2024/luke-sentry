<template>
    <div ref="chartRef" :style="{ height:'400px', width:'33%',display:'inline-block',padding:'40px 0px',marginBottom:'30px' }">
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
            text: '示例2',
            left:'center',
            textStyle: { color: '#fff' },
        },
        xAxis: {
            data: ['A', 'B', 'C', 'D', 'E']
        },
        yAxis: {},
        series: [{
                data: [10, 22, 28, 43, 49],
                type: 'line',
                stack: 'x',
                areaStyle: {}
            },
            {
                data: [5, 4, 3, 5, 10],
                type: 'line',
                stack: 'x',
                areaStyle: {}
            }
        ]
    });
});
</script>
