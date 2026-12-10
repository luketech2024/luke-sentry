<template>
    <div ref="chartRef" :style="{ height:'400px', width:'50%',display:'inline-block',paddingRight:'40px' }">
    </div>
</template>

<script lang="ts" setup>
import { onMounted, ref, Ref } from 'vue';
import { useECharts } from '/@/hooks/web/useECharts';
import { basicProps } from './props';
import chinaJson from './china.json';

defineProps({
    ...basicProps,
});
const chartRef = ref < HTMLDivElement | null > (null);
const { setOptions, echarts } = useECharts(chartRef as Ref < HTMLDivElement > );

onMounted(() => {
    echarts.registerMap('China', chinaJson, {});

    function randomData() {
        return Math.round(Math.random() * 500);
    }

    setOptions({
        title: {
            text: '活跃客户地域分布图',
            left: 'center',
            textStyle: { color: '#fff' },
        },
        tooltip: {
            trigger: 'item',
            showDelay: 0,
            transitionDuration: 0.2
        },
        visualMap: {
            show: true,
            type: 'piecewise',
            calculable: true,
            showLabel: true,
            itemSymbol: 'rect',
            left: 80,
            bottom: 0,
            itemWidth: 20,
            itemHeight: 6,
            inRange: {
                color: ['#FEE5Da', '#FCBAA0', '#F66B4A', '#DE2D27', '#A60F14']
            },
            padding: 0,
            pieces: [
                { min: 400, label: '400以上', symbol: 'rect' }, // 不指定 max，表示 max 为无限大（Infinity）。
                { min: 300, max: 399, label: '300~399', symbol: 'rect' }, // 不指定 max，表示 max 为无限大（Infinity）。
                { min: 200, max: 299, label: '200~299', symbol: 'rect' },      
                { min: 100, max: 199, label: '100~199', symbol: 'rect' },      
                { min: 0, max: 99, label: '0~100', symbol: 'rect' }    
            ],
            align: "left",
            itemGap: 5,
            textStyle: { color: '#fff' },
        },
        // toolbox: {
        //     show: true,
        //     left: 'left',
        //     top: 'top',
        //     feature: {
        //         dataView: { readOnly: false },
        //         restore: {},
        //         saveAsImage: {}
        //     }
        // },
        series: [{
            name: '省份人数',
            type: 'map',
            map: 'China',
            data: [
                { name: '北京市', value: 100 },
                { name: '天津市', value: randomData() },
                { name: '上海市', value: randomData() },
                { name: '重庆市', value: randomData() },
                { name: '河北省', value: randomData() },
                { name: '河南省', value: randomData() },    
                { name: '云南省', value: randomData() },
                { name: '辽宁省', value: randomData() },      
                { name: '黑龙江省', value: randomData() },
                { name: '湖南省', value: randomData() },      
                { name: '安徽省', value: randomData() },
                { name: '山东省', value: randomData() },      
                { name: '新疆维吾尔自治区', value: randomData() },
                { name: '江苏省', value: randomData() },      
                { name: '浙江省', value: randomData() },
                { name: '江西省', value: randomData() },      
                { name: '湖北省', value: randomData() },
                { name: '广西壮族自治区', value: randomData() },      
                { name: '甘肃省', value: randomData() },
                { name: '山西省', value: randomData() },      
                { name: '内蒙古自治区', value: randomData() },
                { name: '陕西省', value: randomData() },      
                { name: '吉林省', value: randomData() },
                { name: '福建省', value: randomData() },      
                { name: '贵州省', value: randomData() },
                { name: '广东省', value: randomData() },      
                { name: '青海省', value: randomData() },
                { name: '西藏自治区', value: randomData() },      
                { name: '四川省', value: randomData() },
                { name: '宁夏回族自治区', value: randomData() },      
                { name: '海南省', value: randomData() },
                { name: '台湾省', value: randomData() },      
                { name: '香港省', value: randomData() },
                { name: '澳门省', value: randomData() }
            ]
        }]
    })
});
</script>
