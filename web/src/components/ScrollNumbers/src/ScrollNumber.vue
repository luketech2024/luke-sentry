<template>
  <div class="numbers-box">
    <div
      class="numbers-scroll"
      :style="{ marginTop: -number * 40 + 'px' }"
      :class="isInitRender ? '' : `numbers-scroll-${number}`"
    >
      <label class="text-40px">0</label>
      <label class="text-40px">1</label>
      <label class="text-40px">2</label>
      <label class="text-40px">3</label>
      <label class="text-40px">4</label>
      <label class="text-40px">5</label>
      <label class="text-40px">6</label>
      <label class="text-40px">7</label>
      <label class="text-40px">8</label>
      <label class="text-40px">9</label>
      <label class="text-40px">0</label>
    </div>
  </div>
</template>

<script lang="ts" setup>
  import { inject } from 'vue';

  defineProps<{
    number: number | string;
  }>();
  const isInitRender = inject('isInitRender'); // 非定时器更新时，不用动画
</script>

<style lang="less">
  .numbers-box {
    width: 24px;
    height: 40px;
    overflow: hidden;

    .numbers-scroll {
      color: @primary-color;
      height: 440px;
      width: 100%;
      display: flex;
      flex-direction: column;
    }
  }

  .numbers-scroll-1 {
    margin-top: -40px;
    animation: scrollNumbers-1 1.2s linear 1 normal;
  }
  .numbers-scroll-2 {
    margin-top: -80px;
    animation: scrollNumbers-2 1.2s linear 1 normal;
  }
  .numbers-scroll-3 {
    margin-top: -120px;
    animation: scrollNumbers-3 1.2s linear 1 normal;
  }
  .numbers-scroll-4 {
    margin-top: -160px;
    animation: scrollNumbers-4 1.2s linear 1 normal;
  }
  .numbers-scroll-5 {
    margin-top: -200px;
    animation: scrollNumbers-5 1.2s linear 1 normal;
  }
  .numbers-scroll-6 {
    margin-top: -240px;
    animation: scrollNumbers-6 1.2s linear 1 normal;
  }
  .numbers-scroll-7 {
    margin-top: -280px;
    animation: scrollNumbers-7 1.2s linear 1 normal;
  }
  .numbers-scroll-8 {
    margin-top: -320px;
    animation: scrollNumbers-8 1.2s linear 1 normal;
  }
  .numbers-scroll-9 {
    margin-top: -360px;
    animation: scrollNumbers-9 1.2s linear 1 normal;
  }

  @keyframes scrollNumbers-1 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: -40px;
    }
  }
  @keyframes scrollNumbers-2 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: -80px;
    }
  }
  @keyframes scrollNumbers-3 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: -120px;
    }
  }
  @keyframes scrollNumber-4 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: -160px;
    }
  }
  @keyframes scrollNumbers-5 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: -200px;
    }
  }
  @keyframes scrollNumbers-6 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: -240px;
    }
  }
  @keyframes scrollNumbers-7 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: -280px;
    }
  }
  @keyframes scrollNumbers-8 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: -320px;
    }
  }
  @keyframes scrollNumbers-9 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: -360px;
    }
  }
  @keyframes scrollNumbers-0 {
    0% {
      margin-top: 0;
    }
    100% {
      margin-top: 0;
    }
  }
</style>
