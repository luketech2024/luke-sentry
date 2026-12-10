<template>
  <div class="httpError">
    <div class="error_header">
      <div class="error_left">
        <resourceRequestEcharts :dayData='dayData' :height='"200px"' @click='echartClick' />
      </div>
      <!-- <div class="error_right">
        <error-card></error-card>
      </div> -->
    </div>
    <div class="error_list">
      <request-list :errorData="errorData"></request-list>
    </div>
    <Loading :loading="compState.loading" :absolute="compState.absolute" />
  </div>
</template>
<script lang="ts" setup>
import { onMounted, ref, reactive } from 'vue';
import resourceRequestEcharts from '../httpError/components/resourceRequestEcharts.vue';
import errorCard from './components/errorCard.vue';
import requestList from './components/requestList.vue';
import { dayListApi, ErrorListApi ,DetailListApi2} from '/@/api/error/httpError/dayData'
import { Loading } from '/@/components/Loading';
import { DataItem } from './data'
import moment from 'moment';

const compState = reactive({
  absolute: false,
  loading: false,
});

let dayData = ref<Array<number>>([]);

const getDay = async () => {
  const enddate = moment(new Date().getTime() + 1000*60*60*24).format('YYYY-MM-DD')
  const begindate = moment(new Date().getTime() - 1000*60*60*24*29).format('YYYY-MM-DD')
  const info = await dayListApi(begindate ,enddate);
  const dayList = Object.values(info) || [];
  dayData.value = dayList as number[]
}



const rightTime = ref<string>('')
// 获取当前时间 月日
const nowTime = moment(new Date().getTime()).format('MM-DD')
// 获取当前时间 年
const nowYearTime = moment(new Date().getTime()).format('YYYY')
let errorData = ref<Array<DataItem>>([])
const echartClick = async (val: string) => {
  compState.loading = true
  const yearStr = ref('')
  // 获取当前时间戳
  const nowStamp = new Date(nowTime).getTime()
  // 获取传入的时间戳
  const valStamp = new Date(val).getTime()
  // 如果当前日月时间戳小于传入的说明传入的年份比当前的小一年
  if (nowStamp < valStamp) {
    yearStr.value = String(Number(nowYearTime) - 1)
  } else {
    yearStr.value = nowYearTime
  }
  rightTime.value = nowYearTime + '-' + val
  
  const info = await DetailListApi2(nowYearTime + '-' + val)
  const dayList = info || [];
  errorData.value = dayList as any[]
  compState.loading = false
}

onMounted(async () => {
  await getDay()
  await echartClick(nowTime)
});

</script>

<style lang="less" scoped>
.httpError {
  background-color: #fff;
  width: 100%;
  height: 100%;

  .error_header {
    padding: 20px;
    // display: flex;

    // .error_left {
    //   flex: 2;
    // }

    // .error_right {
    //   flex: 1;
    // }
  }

  .error_list {
    padding: 20px;
  }
}
</style>
