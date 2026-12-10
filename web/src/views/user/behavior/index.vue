<template>
  <PageWrapper contentBackground dense contentFullHeight fixedHeight>
    <div class="user_box">
      <div class="user_top_box">
        <!-- 查询方式按钮 -->
        <div class="queryTypeBtns">
          <span :class="checked?'e':''">普通查询</span>
          <a-switch v-model:checked="checked" />
          <span :class="checked?'':'e'">高级查询</span>
        </div>
        <!-- userId查询 -->
        <div v-show="!checked">
          <h2 class="user_top_h2">用户细查</h2>
          <div class="user_input_box">
            <a-input
              placeholder="请输入UserId，精确搜索用户行为记录"
              class="user_input_box_ipt"
              v-model:value="searchInfo.userId"
            />
            <a-button type="primary" size="small" class="user_input_box_button" @click="handleSelect(false)">
              <template #icon><SearchOutlined /></template>
              查询
            </a-button>
          </div>
        </div>
        <!-- 高级查询 -->
        <div class="AdvancedQuery_box">
          <AdvancedQuery v-show="checked" @query="handleSelect" :AdvancedQueryStyle="{marginTop:'50px',labelColor:'#fff'}"/>
        </div>
      </div>
      <div class="p-4 user_input_box_tab_title">
        <div class="flex1 user_input_box_tab_title_name">用户列表</div>
        <div class="user_input_box_tab_title_right_box">
          <div class="flex user_input_box_tab_title_right">
            <div class="mr-4">
              <a-date-picker v-model:value="searchInfo.beginDate" :allowClear='false' @change="onChange"  :disabled-date="disabledDate"/>
            </div>
            <div class="mr-4">
              <a-select
                v-model:value="searchInfo.time"
                :options="optionsList"
                size="default"
                option-label-prop="label"
                @change="handleChange"
                placeholder="请选择时间"
                style="width: 80px"
              />
            </div>
          </div>
        </div>
      </div>
      <div class="p-4 user_input_box_tab_title_body">
        <a-table
          :dataSource="userActionList.records"
          :pagination="false"
          :columns="getBasicColumns()"
          :loading="tabLoading"
          class="behavior-table"
          :scroll="{ x: 1500, y: 500 }"
        >
         <template #userId="{ record }">
            <span >{{ record.userId?record.userId:'-' }}</span>
          </template>
          <template #time="{ record }">
            <span >{{ record.time }}</span>
          </template>
          <template #equipment="{ record }">
            <div class="flex_center">
              <div class="android" v-if="record.os === 'android'">
                <AndroidFilled class="icon" :style="{ fontSize: '16px', color: '#39b448' }" />
              </div>
              <div class="ios" v-if="record.os === 'mac'">
                <AppleFilled class="icon" :style="{ fontSize: '16px', color: '#666666' }" />
              </div>
              <div class="window" v-if="record.os === 'win10'">
                <WindowsFilled class="icon" :style="{ color: '#3597db' }" />
              </div>
              <div class="IeOutlined" v-if="record.os === 'ie'">
                <IeOutlined class="icon" :style="{ fontSize: '16px', color: '#1FADE7' }" />
              </div>
              <div class="ChromeOutlined" v-if="record.os === 'chrome'">
                <ChromeOutlined class="icon" :style="{ fontSize: '16px', color: '#81BD43' }" />
              </div>
              <img
                class="equipment-icon"
                src="../../../assets/images/chrome.png"
                alt=""
                v-if="record.browserName === 'chrome'"
              />
            </div>
          </template>

          <template #action="{ record }">
            <a @click="handleView(record)" class="detail_text">用户细查</a>
          </template>
        </a-table>
        <a-pagination
          class="pager"
          v-model:current="pageModel.page"
          show-size-changer
          :total="pageModel.total"
          :show-total="(total) => `共 ${total} 条`"
           :pageSizeOptions="['6', '12', '16',]"
            v-model:pageSize="pageModel.size"
          @change="handlePageChange"
          @showSizeChange="handleizeChange"
        />
      </div>
    </div>
  </PageWrapper>
</template>

<script lang="ts">
import { defineComponent, ComponentPublicInstance } from 'vue';
interface IInstance extends ComponentPublicInstance {
  setPathFrom(from: string): void;
}

export default defineComponent({
  beforeRouteEnter(to, from, next) {
    next((vm) => {
      console.log('beforeRouteEnter', from);
      const { path, params } = from;
      console.log(path,'path');
      if (path.indexOf("/user/behavior_detail") != -1 ) {
        let searchInfo=JSON.parse(decodeURIComponent(params.id));
        const instance = vm as IInstance;
        console.log('instance = ', instance.searchInfo.userId);
        instance.searchInfo.userId=searchInfo.userId
        instance.searchInfo.beginDate=searchInfo.beginDate
        instance.searchInfo.beginDateTime=searchInfo.beginDateTime
        instance.searchInfo.endDateTime=searchInfo.endDateTime
        instance.searchInfo.time=searchInfo.time
        
        instance.pageModel.page = 1;  //变量调用
        // instance.getDemoListApi(searchInfo);   // 函数调用
      }
    });
  },
});

</script>

<script lang="ts" setup>
  import { ref, reactive, onMounted, nextTick } from 'vue';
  import {SearchOutlined,AndroidFilled,AppleFilled,WindowsFilled,IeOutlined ,ChromeOutlined  } from '@ant-design/icons-vue';
  import { getBasicColumns, optionsList } from './data';
  import { useGo } from '/@/hooks/web/usePage';
  import { demoListApi, getuserActionListApi,advancedSearch } from '/@/api/user/table';
  import { dateUtil } from '/@/utils/dateUtil';
  import { PageWrapper } from '/@/components/Page';
  import {useCurAppStore} from '/@/store/modules/curApp';
  import moment, { Moment } from 'moment';
  import AdvancedQuery from './components/AdvancedQuery.vue'
  // 查询方式
  const checked = ref<boolean>(false);



  // 不可选日期
  const disabledDate = (current: Moment) => {
    return current && current > moment().endOf('day');
  };
  const pageModel = reactive({
    page: 1,
    size: 6,
    total: 0,
  });
  const curAppStore = useCurAppStore();
  const searchInfo = reactive({
    appName: curAppStore.getAppName,
    beginDate: dateUtil().startOf('day').format('YYYY-MM-DD'),
    beginDateTime: dateUtil().startOf('day').format('YYYY-MM-DD'),
    time: 'day',
    endDateTime: dateUtil().subtract('-1', 'days').format('YYYY-MM-DD'),
  });
  const userActionList = ref<Array<null | string>>([null, null, null]);
  const go = useGo();
  const loading = ref(true);
  const tabLoading = ref(false);
  setTimeout(() => {
    loading.value = false;
  }, 15000);
  const handleView = (record) => {
    console.log(record, 'record',searchInfo);
    // go('/user/behavior_detail/' + record.id); //跳转
    // searchInfo.customerKey=record.customerKey
    const userAgent = record.userAgent
    delete record.userAgent
    delete record.compeleteUrl
    delete record.userId
    delete record.time
    const newObj = Object.assign(searchInfo, record);

    go('/user/behavior_detail/' + encodeURIComponent(JSON.stringify(newObj))); //跳转
    sessionStorage.setItem('userDetailUA', userAgent);
  };

  let listFilter = {};//用于记录上次点击的是什么搜索 false-userid  true-高级
  const handleSelect = async (data) => {
    listFilter = data || {};
    tabLoading.value = true;
    pageModel.page = 1;
    // go('/user/behavior_detail/' + JSON.stringify(searchInfo)); //跳转
    getDemoListApi(searchInfo);
  };
  // 获取 列表
  const getDemoListApi = async (searchInfo) => {
    // 判断是userID还是高级
    // let listFilter = checkedBool ? checkedBool : {};
    console.log('searchInfo回来的参数',listFilter);
    
    if (searchInfo.userId == '') {
      delete searchInfo.userId;
    }
     
    let res = {}
    // 高级搜索
    if(JSON.stringify(listFilter) != '{}'){
      const params: any = {
        searchByType:"API_INVOKE",
        condition:{
          ...listFilter,
          pageSize: pageModel.size,
          page: pageModel.page,
          ...searchInfo,
        }
      };
      delete params.condition.userId
      userActionList.value = await advancedSearch(params);
      res = await advancedSearch(params);
    }else{
      const params: any = {
        pageSize: pageModel.size,
        page: pageModel.page,
        ...searchInfo,
      };
      userActionList.value = await getuserActionListApi(params);
      res = await getuserActionListApi(params);
    }
    
    // loading.value = false;
    if (res && res.records) {
      // tableData.value = res.records;
      pageModel.total = res.total;
    }

    // searchInfo.beginDateTime = dateUtil().startOf('day').format('YYYY-MM-DD');
    setTimeout(() => {
      tabLoading.value = false;
    }, 1500);
  };
  const onChange = (value: Moment[], dateString: string[]) => {
    tabLoading.value = true;
    pageModel.page = 1;
    console.log('Formatted Selected Time=====: ', dateString);
    searchInfo.beginDateTime = dateString;
    searchInfo.beginDate = dateString;
    searchInfo.time = 'day';
    searchInfo.endDateTime = dateUtil(searchInfo.beginDate).subtract(-1, 'days').format('YYYY-MM-DD');
    console.log(searchInfo, 'searchInfo');
    getDemoListApi(searchInfo);
  };
  const handleChange = (value: string) => {
    tabLoading.value = true;
    pageModel.page = 1;
    if (value === 'day') {
      searchInfo.beginDateTime = dateUtil(searchInfo.beginDate).startOf('day').format('YYYY-MM-DD');
      searchInfo.endDateTime = dateUtil(searchInfo.beginDate).subtract('-1', 'days').format('YYYY-MM-DD');
      getDemoListApi(searchInfo);
    } else {
      searchInfo.beginDateTime = searchInfo.beginDate + ' ' + `${value}` + ':00';
      (searchInfo.endDateTime = dateUtil(
        new Date(searchInfo.beginDateTime).getTime() + 3600000,
      ).format('YYYY-MM-DD HH:mm:ss')),
        console.log(new Date(searchInfo.beginDateTime).getTime() + 3600000);
    }
    getDemoListApi(searchInfo);
  };
  const handlePageChange = () => {
    console.log('查看====handlePageChange=');
    
    tabLoading.value = true;
    getDemoListApi(searchInfo);
  };

  const handleizeChange = (_, size) => {
    console.log('handleizeChange====handleizeChange=');

    tabLoading.value = true;
    pageModel.page = 1;
    pageModel.size = size;
     getDemoListApi(searchInfo);
  };

  onMounted(async () => {
    await nextTick();
    await getDemoListApi(searchInfo);
    console.log(pageModel,'pageModelpageModelpageModel');
    
  });
  defineExpose({ searchInfo,pageModel, getDemoListApi });
</script>

<style lang="less">
  .AdvancedQuery_box{
    display: flex;
    justify-content: center;
    align-items: center;
  } 
  .queryTypeBtns{
    position: absolute;
    right:0px;
    display: flex;
    align-items: center;
    color:#fff;
    padding:20px 50px;
    .e{
      color:#a29e9e;
    }
  }
  .ant-switch{
    background-color: rgba(143, 142, 142, 0.5);
    margin:0 5px;
  }
  .ant-switch::after{
    background-color: #ff7626;
  }
  .behavior-table {
    font-size: 13px;
  }
  .pager {
      display: flex;
      justify-content: flex-end;
      margin-top: 20px;
    }
  .detail_text {
    color: #ff7626;
  }
  .flex_center {
    display: flex;
  }
  .equipment-icon {
    width: 15px;
    height: 15px;
    margin-top: 5px;
    margin-left: 8px;
  }
  .user_box {
    background: #f5f5f9;
    position: relative;
    .user_top_box {
      height: 260px;
      background: url(../../../assets/images/user_top_bg.png);
      background-repeat: no-repeat;
      background-size: 100% 100%;
      .user_top_h2 {
        color: #fff;
        text-align: center;
        padding-top: 76px;
        // line-height: 260px;
        font-size: 30px;
      }
      .user_input_box {
        text-align: center;
        .user_input_box_ipt {
          width: 38%;
          height: 50px;
          border: 0;
          border-radius: 8px;
          font-size: 16px;
          line-height: 22px;
          margin-right: 10px;
          text-indent: 15px;
          outline: none;
        }
        .user_input_box_button {
          width: 120px;
          height: 50px;
          line-height: 50px;
          color: #fff;
          border-radius: 8px;
          font-size: 16px;
          padding: 0;
          margin: 0;
          border: 0;
          outline: none;
          cursor: pointer;
          .anticon-search {
            margin-top: 16px;
          }
        }
      }
    }
    .user_input_box_tab_title {
      margin-top: 12px;
      background: #fff;
      margin-left: 16px;
      padding-right: 0;
      // margin-right: 16px;
      display: flex;
      .user_input_box_tab_title_name {
        padding-top: 6px;
      }
      .flex1 {
        flex: 1;
      }
      .flex {
        display: flex;
      }
      .user_input_box_tab_title_right_box {
        text-align: right;
      }
    }
    .user_input_box_tab_title_body {
      padding-bottom: 20px;
    }
  }
</style>
