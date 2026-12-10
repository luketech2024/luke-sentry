<template>
  <div class="p-2 px-6 behaviorDetail_box">
    <div class="behaviorDetail_box_centen">
      <div class="p-4 user_input_box_tab_title user_input_box_tab_title">
        <div class="flex1 user_title"
          >用户详情
          <UpOutlined :rotate="rotate" twoToneColor="#5e6376" @click="onRotate('user_title')" />
        </div>
        <div class="user_input_box_tab_title_right_box">
          <div class="flex user_input_box_tab_title_right"> </div>
        </div>
      </div>
      <div class="behaviorDetail_collapse">
        <div class="md:flex behaviorDetail_box_centen fs-14" v-if="activeKey">
          <Card
            :title="'用户基本信息'"
            class="md:w-1/3 !md:mt-0 behaviorDetail_box_card"
            :class="{ '!md:mr-1': 1 + 1 < 4, '': 1 > 0 }"
          >
            <div class="py-2 px-2 justify-between items-center px-4 fs-12">
              <!-- <div>
                用户标签：<span> {{ userinfo.realName }} </span>
              </div> -->
              <div class="">
                设备名称：<span> {{ data.query.deviceName ? data.query.deviceName : '-' }} </span>
              </div>
              <div>
                系统版本：<span> {{ data.query.os }} </span>
              </div>
              <div>
                网络地址：<span> {{ data.query.monitorIp ? data.query.monitorIp : '-' }} </span>
              </div>
              <div>
                所在地区：<span> {{ data.query.address || '-' }} </span>
              </div>
              <div>
                userAgent：
                <a-popover>
                  <template #content>
                    <p>{{ userAgent || '-' }}</p>
                  </template>
                  <span class="check_span">点击查看</span>
                </a-popover>
              </div>
            </div>
          </Card>
          <Card
            :title="'页面平均加载时间'"
            class="md:w-1/3 w-full !md:mt-0 behaviorDetail_box_card"
            :class="{ '!md:mr-1': 1 + 1 < 4, '!mt-4': 1 > 0 }"
          >
            <div class="justify-between items-center">
              <TimeECharts
                class="md:w-1/3 w-full"
                :loading="loading"
                :List="data.list.API_LOAD_TIME_MEAN"
              />
            </div>
          </Card>
          <Card
            :title="'接口耗时区间分布'"
            class="md:w-1/3 w-full !md:mt-0 behaviorDetail_box_card"
            :class="{ '!md:mr-0': 1 + 1 < 4, '!mt-4': 1 > 0 }"
          >
            <div class="justify-between items-center">
              <TimeECharts
                class="md:w-1/3 w-full"
                :List="data.list.PAGE_DOM_MEAN"
                :loading="loading"
              />
            </div>
          </Card>
        </div>
        <div
          class="p-2 user_input_box_tab_title user_input_box_tab_title user_input_box_tab_title_borderRadius"
        >
          <div class="flex1 user_title flex">
            <div class="mr-5">行为记录列表</div>
            <a-button v-show="searchInfo.radioValue == 'API_INVOKE'" type="primary" size="small" @click="()=>{data.AdvancedQueryVisible=true}">高级查询</a-button>
          </div>
          <div class="user_input_box_tab_title_right_box flex justify-between">
            <div class="flex user_input_box_tab_title_right pt-01">
              <a-select
                v-model:value="data.query.time"
                :options="optionsList"
                size="small"
                option-label-prop="label"
                @change="handleChange"
                placeholder="请选择时间"
                class="select_box"
                style="width: 76px"
              />
              <a-radio-group
                v-model:value="searchInfo.radioValue"
                @change="onRadioChange"
                class="radio_box"
                size="small"
              >
                <a-radio-button value="all">全部</a-radio-button>
                <a-radio-button value="PV_UV">浏览</a-radio-button>
                <a-radio-button value="JS_ERROR">错误</a-radio-button>
                <a-radio-button value="USER_ACTION">用户行为</a-radio-button>
                <a-radio-button value="API_INVOKE">接口</a-radio-button>
                <a-radio-button value="PAGE_LOADER">页面加载</a-radio-button>
                <a-radio-button value="CUSTOM_EVENT">自定义事件</a-radio-button>
                <a-radio-button value="LOADER_RESOURCE" class="last_btn"
                  >资源加载错误</a-radio-button
                >
              </a-radio-group>
            </div>
          </div>
        </div>
        <a-spin :spinning="data.spinning">
          <div class="timeline_box px-4 flex" v-if="userActionDataList.length > 0">
            <div class="timeline_box_left px-3">
              <a-timeline class="px-3">
                <a-timeline-item
                  v-for="(item, index) in userActionDataList"
                  :key="item.id"
                  @click="behaviorListClick(item, index)"
                >
                  <template #dot>
                    <!-- http（API_INVOKE）
                  代码执行异常（JS_ERROR）
                  PV/UV（PV_UV）
                  页面加载（PAGE_LOADER）
                  资源加载（LOADER_RESOURCE）
                  用户行为（USER_ACTION） -->

                    <img :src="getThumb(item.uploadType)" alt="" class="timeline_box_list_img" />
                    <!-- <img src="../../../assets/images/error.png" alt="" class="timeline_box_list_img" /> -->

                    <!-- <img :src="pageIcon(item.uploadType)" alt="" class="timeline_box_list_img" /> -->
                  </template>
                  <div class="flex timeline_box_list" :class="activeClass == index ? 'active' : ''">
                    <div class="flex1 timeline_box_left_list py-1 fs-14">
                      <div v-if="item.uploadType === 'api_invoke'">
                        <!-- api_invoke接口 -->
                        <div class="py-1">{{ behaviorDetailType(item.uploadType) }}</div>
                        <div
                          >{{ item.method }} {{ item.query }} 请求地址:
                          {{ item.httpUrl ? item.httpUrl : '-' }}
                          <span class="tiem_text">{{ item.loadTime }}ms</span>
                        </div>
                      </div>

                      <div v-if="item.uploadType === 'pv_uv'">
                        <!-- 浏览 pv_uv -->
                        <div class="py-1"
                          >{{ behaviorDetailType(item.uploadType) }}
                          <span class="tiem_text">{{ item.pageTitle }}</span>
                        </div>
                        <div>{{ item.compeleteUrl }}</div>
                      </div>

                      <div v-if="item.uploadType === 'page_loader'">
                        <!-- 页面加载 page_loader -->
                        <div class="py-1">{{ behaviorDetailType(item.uploadType) }}</div>
                        <div
                          >{{ item.compeleteUrl }} <span class="tiem_text">{{ item.load }}ms</span>
                        </div>
                      </div>

                      <div v-if="item.uploadType === 'js_error'">
                        <!-- 错误 js_error -->
                        <div class="py-1">{{ behaviorDetailType(item.uploadType) }}</div>
                        <div>{{ item.message }}</div>
                      </div>

                      <div v-if="item.uploadType === 'user_action'">
                        <!-- 用户行为 user_action -->
                        <div class="py-1">{{ behaviorDetailType(item.uploadType) }}</div>
                        <div
                          >{{ item.behaviorType }} {{ item.compeleteUrl }} {{ item.innerText }}</div
                        >
                      </div>

                      <div v-if="item.uploadType === 'custom_event'">
                        <div class="py-1">{{ behaviorDetailType(item.uploadType) }}
                          <span class="tiem_text">{{ item.eventType }}</span>
                        </div>
                        <div class="bg-aff">{{ item.eventDesc }}</div>
                      </div>

                      <div v-if="item.uploadType === 'loader_resource'">
                        <!-- 资源加载 user_action -->
                        <div class="py-1">{{ behaviorDetailType(item.uploadType) }}</div>
                        <div class="bg-aff">{{ item.sourceUrl }}</div>
                      </div>
                    </div>
                    <div class="timeline_box_right_list px-4 py-3 fs-12">{{
                      funTime(item.time)
                    }}</div>
                  </div>
                </a-timeline-item>
              </a-timeline>
            </div>

            <ul
              class="timeline_box_right px-8 py-6"
              :class="activeClassItem ? 'block' : 'visibility'"
            >
              <!--元数据（metaData） -->
              <div class="metaData_div fs-14">
                <div class="flex1 user_title"
                  >元数据
                  <UpOutlined
                    :rotate="data.rotate"
                    twoToneColor="#5e6376"
                    @click="onRotate('active')"
                  />
                </div>
                <div v-if="data.activeKey">
                  <li>
                    <label>用户ID：</label> <br />
                    {{ activeClassItem.userId }}
                  </li>
                  <li>
                    <label>日志产生的时间戳：</label> <br />
                    {{ activeClassItem.hanppenTime }}
                  </li>
                  <li>
                    <label>customerKey：</label> <br />
                    {{ activeClassItem.customerKey }}
                  </li>
                  <li>
                    <label>页面的url：</label> <br />
                    {{ activeClassItem.compeleteUrl }}
                  </li>
                  <!-- <li>
                    <label>路由标识：</label> <br />
                    {{ activeClassItem.routeName }}
                  </li> -->
                  <!-- <li>
                    <label>版本号：</label> <br />
                    {{ activeClassItem.projectVersion }}
                  </li> -->
                  <li>
                    <label>设备名称：</label> <br />
                    {{ activeClassItem.deviceName }}
                  </li>
                  <li>
                    <label>浏览器名称：</label> <br />
                    {{ activeClassItem.browserName }}
                  </li>
                  <!-- <li>
                    <label>浏览器版本：</label> <br />
                    {{ activeClassItem.browserVersion }}
                  </li> -->
                </div>
              </div>

              <!--  api_invoke 接口 -->
              <div v-if="activeClassItem.uploadType === 'api_invoke'">
                <li>
                  <label>事件类型：</label> <br />
                  {{ behaviorDetailType(activeClassItem.uploadType) }}
                </li>
                <li>
                  <label>接口请求地址：</label> <br />
                  {{ activeClassItem.httpUrl }}
                </li>
                <li>
                  <label>接口请求的状态码：</label> <br />
                  {{ activeClassItem.status }}
                </li>
                <li>
                  <label>请求方法：</label> <br />
                  {{ activeClassItem.method }}
                </li>
                <li>
                  <label>请求数据：</label> <br />
                  <VNode :content="renderCode(activeClassItem.reqData)" />
                </li>
                <li>
                  <label>url 参数：</label> <br />
                  {{ activeClassItem.query }}
                </li>
                <li>
                  <label>请求状态：</label> <br />
                  {{ activeClassItem.statusText }}
                </li>
                <li v-if="activeClassItem.tid && activeClassItem.tid !== 'null'">
                  <label>tid：</label> <br />
                  {{ activeClassItem.tid }}
                  <a-button
                    class="ml-10px"
                    :loading="skywalkingLoading"
                    size="small"
                    type="primary"
                    @click="handleClickTid(activeClassItem.tid)"
                    >请求追踪</a-button
                  >
                </li>
                <li>
                  <label>响应数据：</label> <br />
                  <VNode :content="renderCode(activeClassItem.responseText)" />
                </li>
                <!-- <li>
                  <label>xhr ：</label> <br />
                  {{ activeClassItem.type }}
                </li> -->
                <li>
                  <label>接口耗时 ms：</label> <br />
                  {{ activeClassItem.loadTime }}
                </li>
              </div>
              <!-- pv_uv  浏览 -->
              <div v-if="activeClassItem.uploadType === 'pv_uv'">
                <li>
                  <label>事件类型：</label> <br />
                  {{ behaviorDetailType(activeClassItem.uploadType) }}
                </li>
                <li>
                  <label>用户类型：</label> <br />
                  {{ activeClassItem.newStatus }}
                </li>
                <li>
                  <label>页面标题：</label> <br />
                  {{ activeClassItem.pageTitle }}
                </li>
                <li>
                  <label>PV ｜ UV：</label> <br />
                  {{ activeClassItem.type }}
                </li>
                <li>
                  <label>跳转页面：</label> <br />
                  {{ activeClassItem.compeleteUrl }}
                </li>
                <!-- <li>
                  <label>跳转前路径：</label> <br />
                  {{ activeClassItem.from }}
                </li>
                <li>
                  <label>跳转后路径：</label> <br />
                  {{ activeClassItem.to }}
                </li> -->
              </div>

              <!-- page_loader  页面加载 -->
              <div v-if="activeClassItem.uploadType === 'page_loader'">
                <li>
                  <label>事件类型：</label> <br />
                  {{ behaviorDetailType(activeClassItem.uploadType) }}
                </li>
                <li>
                  <label>DNS 解析耗时ms：</label> <br />
                  {{ activeClassItem.dns }}
                </li>
                <li>
                  <label>TCP 连接耗时ms：</label> <br />
                  {{ activeClassItem.tcp }}
                </li>
                <li>
                  <label>SSL 安全连接耗时ms：</label> <br />
                  {{ activeClassItem.ssl }}
                </li>
                <li>
                  <label>网络请求耗时ms：</label> <br />
                  {{ activeClassItem.ttfb }}
                </li>
                <li>
                  <label>数据传输耗时ms：</label> <br />
                  {{ activeClassItem.trans }}
                </li>
                <li>
                  <label>DOM 解析耗时ms：</label> <br />
                  {{ activeClassItem.dom }}
                </li>
                <li>
                  <label>资源加载耗时ms：</label> <br />
                  {{ activeClassItem.res }}
                </li>
                <li>
                  <label>首包时间ms：</label> <br />
                  {{ activeClassItem.firstbyte }}
                </li>
                <li>
                  <label>白屏时间ms：</label> <br />
                  {{ activeClassItem.fpt }}
                </li>
                <li>
                  <label>首次可交互时间ms：</label> <br />
                  {{ activeClassItem.tti }}
                </li>
                <li>
                  <label>HTML 加载完成时间ms：</label> <br />
                  {{ activeClassItem.ready }}
                </li>
                <li>
                  <label>页面完全加载时间ms：</label> <br />
                  {{ activeClassItem.load }}
                </li>
                <li>
                  <label>通过什么方式加载的页面：</label> <br />
                  {{ activeClassItem.navt }}
                </li>
              </div>

              <!-- js_error  错误 -->
              <div v-if="activeClassItem.uploadType === 'js_error'">
                <li>
                  <label>事件类型：</label> <br />
                  {{ behaviorDetailType(activeClassItem.uploadType) }}
                </li>
                <li>
                  <label>错误类型：</label> <br />
                  {{ activeClassItem.infoType }}
                </li>
                <li>
                  <label>错误信息：</label> <br />
                  {{ activeClassItem.message }}
                </li>
                <li>
                  <label>错误栈：</label> <br />
                  <VNode :content="renderCode(activeClassItem.stack)" />
                </li>
                <!-- <li>
                  <label>报错地址：</label> <br />
                  {{ activeClassItem.url }}
                </li> -->
                <!-- <li>
                  <label>错误类型：</label> <br />
                  {{ activeClassItem.name }}
                </li> -->
              </div>

              <!-- user_action  用户行为 -->
              <div v-if="activeClassItem.uploadType === 'user_action'">
                <li>
                  <label>事件类型：</label> <br />
                  {{ behaviorDetailType(activeClassItem.uploadType) }}
                </li>
                <li>
                  <label>行为类型：</label> <br />
                  {{ activeClassItem.behaviorType }}
                </li>
                <li>
                  <label>元素的类名：</label> <br />
                  {{ activeClassItem.className }}
                </li>
                <li>
                  <label>元素标签：</label> <br />
                  {{ activeClassItem.tagName }}
                </li>
                <li>
                  <label>元素包含的内容：</label> <br />
                  {{ activeClassItem.innerText }}
                </li>
              </div>

              <!-- custom_event  资源加载 -->
              <div v-if="activeClassItem.uploadType === 'custom_event'">
                <li>
                  <label>事件类型：</label> <br />
                  {{ behaviorDetailType(activeClassItem.uploadType) }}
                </li>
                <li>
                  <label>自定义事件类型：</label> <br />
                  {{ activeClassItem.eventType }}
                </li>
                <li>
                  <label>事件描述：</label> <br />
                  {{ activeClassItem.eventDesc }}
                </li>
                <li>
                  <label>上报数据：</label> <br />
                  <VNode :content="renderCode(activeClassItem.eventData)" />
                </li>
              </div>

              <!-- loader_resource  资源加载 -->
              <div v-if="activeClassItem.uploadType === 'loader_resource'">
                <li>
                  <label>事件类型：</label> <br />
                  {{ behaviorDetailType(activeClassItem.uploadType) }}
                </li>
                <li>
                  <label>静态资源的请求路径：</label> <br />
                  {{ activeClassItem.sourceUrl }}
                </li>
              </div>
            </ul>
          </div>
          <div v-else class="no_data">
            <a-result title="暂无数据">
              <template #icon>
                <smile-twoTone />
              </template>
            </a-result>
          </div>
        </a-spin>
        <div class="flex justify-end mb-20px pagination_box py-2 px-2" v-if="detailList.length > 0">
          <a-pagination
            v-model:current="currentPage"
            v-model:pageSize="pageSize"
            :total="detailList.length"
            showSizeChanger
            @change="handlePageChange"
            :pageSizeOptions="['10', '20', '40', '60']"
            :showTotal="(total) => `共 ${total} 条`"
          />
        </div>

        <!-- <div class="pagination_box py-2 px-2" v-if="data.behaviorList.length > 0">
          <a-pagination
            v-model:current="current"
            v-model:pageSize="pageSize"
            @change="handlePageChange"
            :total="data.behaviorList.length"
            show-less-items
          />
        </div> -->
      </div>
    </div>
    <CodeModal :data="codeVal" v-model:visible="codeModalVisible" />
    <a-modal v-model:visible="data.AdvancedQueryVisible" title="高级查询" width="584px" :footer="null">
      <AdvancedQuery ref="AdvancedQueryRef" @query="getCondition" :AdvancedQueryStyle="{paddingBottom:'20px'}" />
    </a-modal>
    <a-modal
      v-model:visible="showSkywalking"
      title="请求追踪"
      width="70%"
      :footer="null"
      class="skywalking-dialog"
      bodyStyle="max-height: 80vh; overflow: auto"
    >
      <a-spin :spinning="skywalkingDialogLoading" :delay="500">
        <TraceDetailChartList v-if="!skywalkingDialogLoading" :traceId="tid" :data="spans" />
      </a-spin>
    </a-modal>
  </div>
</template>
<script lang="ts" setup>
  import AdvancedQuery from './components/AdvancedQuery.vue'
  import { reactive, ref, onMounted, unref, computed, h } from 'vue';
  import { optionsList } from './data';
  import { IndexQuery } from '/@/api/realTraffic/appList';
  import { getSwkDetail } from '/@/api/backApiDetail/backApiDetail';
  import { getuserActiongDetail, advancedDetail } from '/@/api/user/table';
  import { Card } from 'ant-design-vue';
  import TimeECharts from './components/TimeECharts.vue';
  import { UpOutlined } from '@ant-design/icons-vue';
  import { dateUtil } from '/@/utils/dateUtil';
  import { behaviorDetailType } from '/@/utils';
  import { useRouter } from 'vue-router';
  import { useCurAppStore } from '/@/store/modules/curApp';
  import CodeModal from '/@/components/CodeModal/index.vue';
  import VNode from '/@/components/VNode';
  // import { useMessage } from '/@/hooks/web/useMessage';
  import TraceDetailChartList from '/@/backSrc/views/apiExecuteDetail/components/trace-detail-chart-list.vue';

  const { currentRoute } = useRouter();

  const { params, query } = unref(currentRoute);
  const curAppStore = useCurAppStore();

  const data = reactive({
    spinning: true,
    query: {},
    listObj: {},
    bottomData: [],
    list: {},
    behaviorList: [],
    Listarr: [],
    activeKey: false,
    rotate: 0,
    AdvancedQueryVisible: false,
  });
  const searchInfo = reactive({
    appName: curAppStore.getAppName,
    duration: {
      beginDate: '2022-05-06',
      endDate: '2022-05-07',
      num: 1,
      unit: 'HOUR',
      time: '',
    },
    indexItem: 'PAGE_LOAD_MEAN',
  });
  const loading = ref(true);
  const rotate = ref<number>(180);
  const currentPage = ref(1);
  const pageSize = ref(10);
  const activeKey = ref(true);
  const activeClass = ref<number>(-1);
  const activeClassItem = ref<string>('');
  const codeModalVisible = ref(false);
  const codeVal = ref('');
  const userAgent = sessionStorage.getItem('userDetailUA');
  const showSkywalking = ref(false);
  const tid = ref('');
  const spans = ref<any[]>([]);
  const skywalkingLoading = ref(false);
  const skywalkingDialogLoading = ref(true);


  setTimeout(() => {
    loading.value = false;
  }, 15000);

  const detailList = computed(() => {
    return data.behaviorList;
  });

  const userActionDataList = computed(() => {
    const startIndex = (currentPage.value - 1) * pageSize.value;
    const endTemp = currentPage.value * pageSize.value;
    const endIndex = endTemp > detailList.value.length ? detailList.value.length - 1 : endTemp - 1;
    activeClassItem.value = detailList.value.length ? detailList.value[0] : '';
    activeClass.value = 0;
    let index = startIndex;
    const detaiArr = [];
    while (index <= endIndex) {
      detaiArr.push(detailList.value[index]);
      // activeClassItem.value =detaiArr.value[0];
      index++;
    }
    return detaiArr;
  });

  // 获取 列表
  const getDemoListApi = async (type) => {
    searchInfo.indexItem = type;
    data.list[type] = await IndexQuery(searchInfo);
    console.log(data.list[type], 'behaviorList');
    console.log(data.list[type].length, 'behaviorListlength');
  };
  const onRotate = (type) => {
    if (type === 'active') {
      data.activeKey = !data.activeKey;
      data.rotate = data.rotate ? 0 : 180;
    } else {
      activeKey.value = !activeKey.value;
      rotate.value = activeKey.value ? 180 : 0;
    }
    console.log('点击了', activeKey.value);
  };
  const behaviorListClick = (item, index) => {
    console.log('点击了', item, index);
    activeClass.value = index;
    activeClassItem.value = item;
  };

  // 高级查询
  const getCondition = (condition)=>{
    onRadioChange({target:''},0,condition)
  }

  
  const AdvancedQueryRef = ref();
  const onRadioChange = async (item, index,condition={}) => {
    data.spinning = true;
    currentPage.value = 1;
    console.log('点击了11', data.query);
    if (item.target.value == 'all') {
      data.query.agentType = '*';
      await getuserAction(data.query);
    } else {
      if(JSON.stringify(condition) == '{}'){
        // 清除高级搜索条件
        AdvancedQueryRef?.value?.resetFilter();
        data.query.agentType = searchInfo.radioValue;
        await getuserAction(data.query);
      }else{//高级查询
        // 将高级查询参数合并到原来的参数中
        let obj = {
          searchByType:searchInfo.radioValue,
          condition:{
            ...data.query,
            ...condition
          }
        }
        await getuserAction(obj,true);
      }
      
    }
    // activeClassItem.value=''
    setTimeout(() => {
      data.spinning = false;
    }, 1000);
    //
  };

  const handlePageChange = (page: number) => {
    console.log('点击了=======', page, userActionDataList.value[0]);
    activeClassItem.value = userActionDataList.value[0];
  };

  const getThumb = (icon) => {
    return new URL(`/src/assets/images/${icon}.png`, import.meta.url).href; //本地文件路径
  };
  const funTime = (time) => {
    return dateUtil(time).format('LTS'); // 15:21:44
  };
  const handleChange = async (value: string) => {
    data.spinning = true;
    currentPage.value = 1;
    if (value === 'day') {
      data.query = JSON.parse(decodeURIComponent(params.id));
      // data.query.beginDate = query.beginDate;
      data.query.endDateTime = query.endDateTime;
      // data.query.endDateTime = dateUtil().endOf('day').format('YYYY-MM-DD');
    } else {
      data.query.beginDateTime = data.query.beginDate + ' ' + `${value}` + ':00';
      data.query.endDateTime = dateUtil(
        new Date(data.query.beginDateTime).getTime() + 3600000,
      ).format('YYYY-MM-DD HH:mm:ss');
    }
    console.log(searchInfo.radioValue, 'searchInfo.radioValue');
    if (searchInfo.radioValue === 'all') {
      data.query.agentType = '*';
      await getuserAction(data.query);
    } else {
      console.log('从数据过滤', data.query, searchInfo.radioValue);
      data.query.agentType = searchInfo.radioValue;
      // data.query.agentType='PV_UV'
      await getuserAction(data.query);
      // data.behaviorList = data.Listarr.filter((items) => items.uploadType === item.target.value);
    }
    // await getuserAction(data.query);
    // searchInfo.radioValue='all'
  };

  // 获取 列表详情
  const getuserAction = async (searchInfo,isSenior=false) => { //isSenior 是否为高级查询
    data.spinning = true;
    // delete searchInfo.beginDate
    if(isSenior){
      data.behaviorList = await advancedDetail(searchInfo);
    }else{
      data.behaviorList = await getuserActiongDetail(searchInfo);
    }
    data.spinning = false;
    data.Listarr = data.behaviorList;
    // data.behaviorList = [
    //   {
    //     uploadType: 'custom_event',
    //     eventDesc: 'la卡拉',
    //     eventType: 'LKL_SDK',
    //     eventData: "{'sdd': 'wfw'}"
    //   }
    // ]
  };

  const renderCode = (curVal: string) => {
    let displayContent = '';
    if (curVal && curVal.length && curVal.length > 100) {
      displayContent = curVal.substr(0, 120) + '...';
      return h('div', [
        displayContent,
        h(
          'span',
          {
            class: 'cursor-pointer',
            style: 'color: #ff7626',
            onClick: () => handleShowCodeModal(curVal),
          },
          '查看更多',
        ),
      ]);
    }
    return h('div', curVal);
  };

  var handleShowCodeModal = (curVal) => {
    codeVal.value = curVal;
    codeModalVisible.value = true;
  };

  const handleClickTid = async (id) => {
    tid.value = id;
    await fetchSwkDetail();
    showSkywalking.value = true;
  };

  const fetchSwkDetail = async () => {
    try {
      skywalkingLoading.value = true;
      skywalkingDialogLoading.value = true;
      const params = {
        instanceName: '1',
        traceID: tid.value,
      };

      const data = await getSwkDetail(params as any);
      if (data) {
        let skwData = JSON.parse(data);
        spans.value = skwData?.data?.trace?.spans;
      }
      // 超时，网络异常
    } catch (e) {
      // createMessage.error('')
      console.log(e);
    } finally {
      skywalkingLoading.value = false;
      setTimeout(() => {
        skywalkingDialogLoading.value = false;
      }, 1000);
    }
  };

  onMounted(async () => {
    let query = JSON.parse(params.id);
    data.query = JSON.parse(params.id);
    searchInfo.appName = query.appName;
    searchInfo.duration.beginDate = query.beginDate;
    searchInfo.duration.endDate = query.endDateTime;
    searchInfo.duration.time = query.time;
    searchInfo.radioValue = 'all';
    data.query.beginDateTime = query.beginDate;
    data.query.time = 'day';
    data.query.agentType = '*';

    getDemoListApi('PAGE_DOM_MEAN');
    getDemoListApi('API_LOAD_TIME_MEAN');
    getuserAction(data.query);
  });
</script>
<style lang="less" scoped>
  .behaviorDetail_box {
    height: 100%;
    .behaviorDetail_collapse {
      .ant-collapse-header {
        display: none;
      }
      .ant-collapse-content {
        border: none;
      }
      .ant-collapse {
        border: none;
      }
    }
    .user_input_box_tab_title {
      background: #fff;
      // margin-right: 10px;
      // margin-bottom: 10px
      border-radius: 8px;
      border-bottom: 1px solid #e8e8e8;
      display: flex;
      .flex1 {
        flex: 1;
      }
      .user_title {
        padding-top: 4px;
        font-size: 16px;
      }
      .user_title .anticon {
        margin-right: 6px;
        font-size: 12px;
        margin-left: 4px;
      }
      .flex {
        display: flex;
      }
      .user_input_box_tab_title_right_box {
        text-align: right;
        .user_input_box_tab_title_right {
          .ant-radio-button-wrapper {
            margin-right: 16px;
            min-width: 68px;
            text-align: center;
            border-radius: 4px;
            border-left: 1px solid #d9d9d9;
          }
        }
        .ant-radio-button-wrapper-checked:not(.ant-radio-button-wrapper-disabled) {
          border-left-color: #ff7626;
        }
        .ant-radio-button-wrapper:not(:first-child)::before {
          width: 0;
        }
      }
    }
    .user_input_box_tab_title_borderRadius {
      border-radius: 8px 8px 4px 0;
      padding-bottom: 14px;
      padding-top: 12px;
    }
    .behaviorDetail_box_centen {
      height: 220px;
      border-radius: 2px;
      margin-bottom: 7px;
      margin-top: 8px;
    }
    .ant-card-body {
      padding: 0;
    }
    .behaviorDetail_box_progress {
      .ant-progress-inner {
        border-radius: 2px !important;
        background: none;
      }
      .ant-progress-bg {
        border-radius: 0 !important;
      }
    }
    // .behaviorDetail_box_progress :hover {
    //   .ant-progress-inner {
    //     background: red !important;
    //   }
    // }
    .check_span {
      cursor: pointer;
      color: #ff8639;
    }
    .timeline_box {
      background: #fff;
      height: 450px;
      padding-top: 30px;
    }
    .timeline_box_list {
      background: #f7f7f7;
      border-radius: 8px !important;
      cursor: pointer;
      // height: 70px;
      min-height: 70px;
      // margin-bottom: 6px;
      padding-top: 2px;
      padding-left: 20px;
      margin-left: 10px;
      margin-bottom: 16px;
      overflow: hidden;
    }
    .active {
      background: #fff4ee;
    }
    .timeline_box_left {
      flex: 1;
      overflow-y: auto;
      .ant-timeline {
        margin-top: 10px;
      }
      .timeline_box_list_img {
        width: 24px;
        // border-radius: 50%;
      }
      .ant-timeline-item-head-custom {
        top: 26.5px;
      }
      .ant-timeline-item-tail {
        top: 28px;
      }
      .ant-timeline-item {
        padding: 0;
      }
      .timeline_box_left_list {
        flex: 1;
        .tiem_text {
          color: #52c41a;
          font-size: 12px;
        }
      }
      .timeline_box_right_list {
        display: flex;
        justify-content: center;
        align-items: center;
        font-size: 13px;
      }
    }
    .timeline_box_right {
      width: 450px;
      height: calc(100% - 0.36rem);
      float: left;
      margin: 0;
      overflow-y: auto;
      border: 1px solid #ebebeb;
      margin-left: 15px;
      border-radius: 8px;

      li {
        list-style: none;
        margin: 0;
        margin-top: 15px;
        padding: 0;
        font-size: 13px;
        color: #6c6e7a;
        line-height: 20px;
        overflow-wrap: break-word;
        label {
          font-size: 14px;
          color: #363b52;
          font-weight: 500;
          margin-bottom: 5px;
        }
      }
    }
    .pagination_box {
      // margin-top: 10px;
      background: #fff;
      text-align: right;
      border-radius: 0 0 8px 8px;
    }
  }
  .ant-popover-title {
    display: none;
  }
  .visibility {
    visibility: hidden;
  }
  .radio_box {
    padding-left: 20px;
    .last_btn {
      margin-right: 20px !important;
    }
  }
  .no_data {
    background: #fff;
    padding-top: 100px;
    padding-bottom: 100px;
    border-radius: 10px;
  }
  .justify-between {
    font-size: 12px;
    line-height: 26px;
  }

  .skywalking-dialog {

    .ant-modal-body {
      height: 80vh;
      overflow: auto;
    }
  }
</style>
