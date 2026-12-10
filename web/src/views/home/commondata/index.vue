<template>
  <div :style="{background:'#111839',height:'100%'}">
    <Barcomponent />
    <Linecomponent />
    <Piecomponent />
    <Mapcomponent />
    <Barcomponent_2 />
  </div>
</template>

<script lang="ts" setup>
import Barcomponent from './Barcomponent.vue';
import Barcomponent_2 from './Barcomponent_2.vue';
import Linecomponent from "./Linecomponent.vue";
import Piecomponent from "./Piecomponent.vue";
import Mapcomponent from "./Mapcomponent.vue";
</script>
