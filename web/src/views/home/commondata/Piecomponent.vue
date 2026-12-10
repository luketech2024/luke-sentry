<template>
    <div ref="chartRef" :style="{ height:'400px', width:'33%',display:'inline-block',padding:'40px 0px', }">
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
            text: '圆环图的例子',
            left: 'center',
            // top: 'center',
            textStyle: { color: '#fff' },
        },
        series: [{
            type: 'pie',
            data: [{
                    value: 335,
                    name: 'A'
                },
                {
                    value: 234,
                    name: 'B'
                },
                {
                    value: 1548,
                    name: 'C'
                }
            ],
            radius: ['40%', '70%']
        }]
    });
});
</script>
