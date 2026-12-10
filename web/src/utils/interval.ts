import {
  DingdingOutlined,
  ExclamationCircleOutlined,
  MessageOutlined,
  PhoneOutlined,
} from '@ant-design/icons-vue';
import { notification, Button } from 'ant-design-vue';
import { h } from 'vue';
import { RealTimeNoticeModel } from '../api/notify/model/model';
import { getRealTimeNotice, isReadApi } from '../api/notify/notify';
import { useUserStoreWithOut } from '/@/store/modules/user';

let timer;
const userStore = useUserStoreWithOut();
let offSet = '0';

async function getNotice() {
  const { offSet: newOffset, msgList = [] } = await getRealTimeNotice(offSet);
  offSet = newOffset;
  showNotice(msgList);
}

async function setNoticeIsRead(msgId: string) {
  isReadApi(msgId);
}

const close = () => {};

const iconMap = {
  DING_TALK: DingdingOutlined,
  VOICE: PhoneOutlined,
  SMS: MessageOutlined,
};

function renderIcon(type) {
  const component = iconMap[type] || ExclamationCircleOutlined;
  return h(component, { style: 'color: #ff7626' });
}

async function showNotice(msgList: RealTimeNoticeModel[]) {
  for (let i = 0; i < msgList.length; i++) {
    const notice = msgList[i];
    notification.info({
      message: notice.title,
      duration: 8,
      description: notice.msgInfo,
      icon: renderIcon(notice.noticeMethod),
      btn: h(
        Button,
        {
          type: 'primary',
          size: 'small',
          onClick: () => {
            setNoticeIsRead(notice.msgId); // 标记为已读
            notification.close(notice.msgId);
          },
        },
        '已读',
      ),
      key: notice.msgId,
      onClose: close,
    });

    await sleep(100); // 为了避免多个 notice 叠加在一起
  }
}

function sleep(delay = 200) {
  return new Promise((resolve) => {
    setTimeout(() => {
      resolve(null);
    }, delay);
  });
}

export function intervalGetNotice() {
  // 刚进去获取一次
  userStore.getToken && setTimeout(() => getNotice(), 5000);

  if (timer) return;
  timer = setInterval(() => {
    if (!userStore.getToken) {
      return;
    }

    getNotice();
  }, 30000);
}
