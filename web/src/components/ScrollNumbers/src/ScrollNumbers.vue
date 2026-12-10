<template>
  <div class="numbers-wrapper">
    <div class="numbers-container">
      <template v-for="(num, index) in countStr" :key="index">
        <ScrollNumber :number="num" />
      </template>
    </div>
    <span v-if="count > 99999" class="ml-5px">万</span>
  </div>
</template>

<script setup lang="ts">
  import { computed } from 'vue';
  import ScrollNumber from './ScrollNumber.vue';
  const props = defineProps<{
    count: number;
  }>();

  const countStr = computed(() => {
    let count = props.count;
    if (count > 99999) {
      count = parseInt(count / 10000);
    } else {
    }
    return (count + '').split('');
  });
</script>

<style lang="less">
  .numbers-wrapper {
    display: flex;
    justify-content: center;
    align-items: flex-end;
  }
  .numbers-container {
    height: 40px;
    line-height: 40px;
    margin-top: 0.06rem;
    display: flex;
    justify-content: center;
  }
</style>
