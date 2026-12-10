<template>
  <div class="circle-bar">
    <div ref="leftNode" class="circle-bar-left"></div>
    <div ref="rightNode" class="circle-bar-right"></div>
    <div class="mask">
      <span class="percent">{{ count }}分</span>
    </div>
  </div>
</template>
<script setup lang="ts">
  import { computed, ref, watchEffect } from 'vue';
  enum backgroundEnum {
    green = 'linear-gradient(180deg,#55d187,#f3fcf8)',
    warn = 'linear-gradient(180deg,#efbd47,#fffaf5)',
    danger = 'linear-gradient(180deg,#ed6f6f,#ffefef)',
  }

  type typeCheck = 'green' | 'warn' | 'danger'; // 类型

  const props = defineProps<{
    count: number; // 分数，满分100分
    countFontSize: string; // 分数字体大小，最好外部控制，默认 16px
    width: string; // 圆形宽度，目前不好计算，只能传进来
  }>();

  const leftNode = ref(null);
  const rightNode = ref(null);

  const degree = computed(() => (props.count / 100) * 360);
  const type = computed(() => {
    let type = '';
    if (props.count < 50) {
      type = 'danger';
    } else if (props.count >= 50 && props.count < 80) {
      type = 'warn';
    } else {
      type = 'green';
    }
    return type;
  });

  const baseBackGroundImage = computed(() => {
    switch (type.value) {
      case 'green':
        return backgroundEnum.green;
      case 'warn':
        return backgroundEnum.warn;
      case 'danger':
        return backgroundEnum.danger;
    }
    return null;
  });

  const countColor = computed(() => {
    switch (type.value) {
      case 'green':
        return '#55d187';
      case 'warn':
        return '#efbd47';
      case 'danger':
        return '#ed6f6f';
    }
    return '';
  });

  watchEffect(() => {
    let val = degree.value;
    if (!leftNode.value || !rightNode.value) return;
    if (val <= 180) {
      leftNode.value.style.cssText = `
        clip: rect(0, ${props.width}, auto, 0);
      `;
      rightNode.value.style.cssText = `
        background-color: #e9ecef;
        transform: rotate(${val}deg);
        clip: rect(0, auto, auto, ${props.width});
      `;
    } else {
      leftNode.value.style.cssText = `
        transform: rotate(${val - 180}deg);
         clip: rect(0, ${props.width}, auto, 0);
      `;
      rightNode.value.style.cssText = `
        background-image: ${baseBackGroundImage.value};
         clip: rect(0, auto, auto, ${props.width});
      `;
    }
  });
</script>

<style lang="less">
  .circle-bar {
    background-image: v-bind(baseBackGroundImage);
    width: 100%;
    height: 100%;
    position: relative;
  }
  .circle-bar-left {
    background-color: #e9ecef;
    width: 100%;
    height: 100%;
    // transform: rotate(170deg);
  }
  .circle-bar-right {
    background-color: #e9ecef;
    width: 100%;
    height: 100%;
  }
  .mask {
    width: 80%;
    height: 80%;
    background-color: #fff;
    position: absolute;
  }
  .mask > span {
    font-size: v-bind(countFontSize);
    display: flex;
    width: 100%;
    justify-content: center;
    align-items: center;
  }
  /*所有的后代都水平垂直居中，这样就是同心圆了*/
  .circle-bar * {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    margin: auto;
    color: v-bind(countColor);
  }
  /*自身以及子元素都是圆*/
  .circle-bar,
  .circle-bar > * {
    border-radius: 50%;
  }
</style>
