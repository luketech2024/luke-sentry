<template>
  <div :class="prefixCls">
    <Popover title="" trigger="click" :overlayClassName="`${prefixCls}__overlay`">
      <Badge :count="count" dot :numberStyle="numberStyle">
        <BellOutlined/>
      </Badge>
      <template #content>
        <Tabs @change="getMsgRequest">
          <template v-for="item in listData" :key="item.key">
            <TabPane>
              <template #tab>
                  {{ item.name }}
                  <span v-if="item.list.length !== 0">({{ item.total }})</span>
              </template>
              <!-- 绑定title-click事件的通知列表中标题是“可点击”的-->
              <NoticeList :list="item.list"
                          v-if="item.key === '1'"
                          style="cursor: pointer"
                          :total="item.total"
                          @pageChange="(e)=>notifyPageChange(item.key,e)"
                          @statusChange="(e)=>notifyStatusChange(item.key,e)"/>
              <NoticeList :list="item.list"
                          v-else
                          :total="item.total"
                          @pageChange="(e)=>notifyPageChange(item.key,e)"
                          @statusChange="(e)=>notifyStatusChange(item.key,e)"/>
            </TabPane>
          </template>
        </Tabs>
      </template>
    </Popover>
  </div>
</template>
<script lang="ts">
import {computed, defineComponent, ref} from 'vue';
import {Popover, Tabs, Badge} from 'ant-design-vue';
import {
  BellOutlined,
  DingdingOutlined,
  PhoneOutlined,
  MessageOutlined,
  ExclamationCircleOutlined,
  MailOutlined,
  SoundOutlined,
  WechatOutlined,
} from '@ant-design/icons-vue';
import {tabListData,} from './data';
import NoticeList from './NoticeList.vue';
import {useDesign} from '/@/hooks/web/useDesign';
import {altMsgApi} from "/@/api/notify/notify";
import {altMsgItemModel, altMsgModel} from "/@/api/notify/model/model";
import {defHttp} from "/@/utils/http/axios";

const iconMap = {
  DING_TALK: DingdingOutlined,
  VOICE: PhoneOutlined,
  SMS: MessageOutlined,
  WEB_SITE: ExclamationCircleOutlined,
  EMAIL: MailOutlined,
  WEBHOOK: SoundOutlined,
  WECHAT: WechatOutlined,
};

export default defineComponent({
  components: {Popover, BellOutlined, Tabs, TabPane: Tabs.TabPane, Badge, NoticeList},
  setup() {
    const count = ref<number>(0)
    try {
      const {prefixCls} = useDesign('header-notify');
      let listData = ref(tabListData); //数据来源
      let unreadForm = ref({
        page: 1, // 当前页
        pageSize: 5, // 每页条数
        readFlag: 0 // 读取标识：0-未读，1-已读
      });
      let readForm = ref({
        page: 1, // 当前页
        pageSize: 5, // 每页条数
        readFlag: 1 // 读取标识：0-未读，1-已读
      });
      // 页面加载的时候请求数据
      getMsgRequest()
      // 请求未读消息
      async function getMsgOne() {
        let {records, total} = await altMsgApi(unreadForm.value);
        count.value = total
        listData.value[0].total = total;
        listData.value[0].list = records.map(item => {
          let {msgId, msgInfo, noticeTime, noticeMethod, title} = item;
          return {
            status: false,
            id: msgId,
            description: msgInfo,
            datetime: noticeTime,
            type: '1',
            title: title,
            avatar: iconMap[noticeMethod],
          }
        });
      }
      // 请求已读消息
      async function getMsgTwo() {
        let {records, total} = await altMsgApi(readForm.value);
        listData.value[1].total = total;
        listData.value[1].list = records.map(item => {
          let {msgId, msgInfo, noticeTime, noticeMethod, title} = item;
          return {
            status: false,
            id: msgId,
            description: msgInfo,
            datetime: noticeTime,
            type: '2',
            clickClose: true,
            title: title,
            avatar: iconMap[noticeMethod],
          }
        });
      }
      // 同事请求未读已读消息
      async function getMsgRequest() {
        await getMsgOne();
        await getMsgTwo();
      }
      // 分页器未读已读点击上下页处理
      async function notifyPageChange(key, page) {  //分页变更
        switch (key) {
          case '1':
            unreadForm.value.page = page;
            await getMsgOne();
            break;
          case '2':
            readForm.value.page = page;
            await getMsgTwo();
            break;
        }
      }
      // 展开收起状态变更
      function notifyStatusChange(key, {status, index}) {
        switch (key) {
          case '1':
            listData.value[0].list[index].status = status;
            break;
          case '2':
            listData.value[1].list[index].status = status;
            break;
        }
        console.log(listData.value[index].list, 'listData.value')
      }

      return {
        prefixCls,
        listData,
        unreadForm,
        readForm,
        count,
        altMsgApi,
        getMsgOne,
        getMsgTwo,
        numberStyle: {},
        notifyPageChange,
        notifyStatusChange,
        getMsgRequest
      };
    } catch (e) {
      console.log(e);
    }
  },
});
</script>
<style lang="less">

@prefix-cls: ~'@{namespace}-header-notify';

.@{prefix-cls} {
  padding-top: 2px;

  &__overlay {
    min-width: 300px;
  }
  ::v-deep .ant-tabs-tab{
    padding: 0!important;
  }
  .ant-tabs-content {
    width: 300px;
  }

  .ant-badge {
    font-size: 18px;

    .ant-badge-multiple-words {
      padding: 0 4px;
    }

    svg {
      width: 0.9em;
    }
  }
}
</style>
