<!--头部-->
<template>
  <div class="header">
    <div class="left">
      <div class="title">
        <span>{{props.res.customizeError}}</span>
        <!-- <span>webpack-internal:///./src/modules/jsError/components/OverviewPanel/index.js:287:105</span> -->
      </div>
      <div class="error">{{props.res.reason}}</div>
      <div class="error"><span>原始错误信息：</span>{{props.res.messageRaw}}</div>
      <!-- <div class="timeBox">
        <ClockCircleOutlined />
        <div class="timeDay"><a-tag color="orange">今天</a-tag></div>
        <div class="time">2022-04-08 11:52:19</div>
        <div class="shu">|</div>
        <div class="handler">处理人：柳柳</div>
      </div> -->
      <!-- <div class="btnBox">
        <a-button :disabled="false" @click="btnClick('solve')">
          <CheckCircleOutlined />解决
        </a-button>
        <a-button :disabled="false" @click="btnClick('ignore')">
          <StopOutlined />忽略
        </a-button>
        <a-button :disabled="false" @click="btnClick('trajectory')">
          <NodeIndexOutlined />轨迹行为
        </a-button> -->
        <!-- 分享 -->
        <!-- <a-button :disabled="false" @click="btnClick('share')">
          <SelectOutlined />
        </a-button>
      </div> -->
    </div>
    <div class="right">
      <div class="rightBtn">
        <!-- <div class="switchBtn">
            <LeftOutlined class="LeftOutlined"/>
            <RightOutlined class="RightOutlined"/>
        </div> -->
        <div>
          <!-- 放大按钮 -->
          <ExpandOutlined class="ExpandOutlined" @click="emit('enlargeOrNarrow')"/>
        </div>
        <div>
          <!-- 关闭按钮 -->
          <CloseOutlined class="CloseOutlined" @click="emit('close')"/>
        </div>
      </div>
    </div>
  </div>
</template>
<script lang='ts' setup>
  import {
    ClockCircleOutlined,
    ExpandOutlined,
    NodeIndexOutlined,
    RightOutlined,
    LeftOutlined,
    SelectOutlined,
    CloseOutlined,
    AndroidFilled,
    AppleFilled,
    WindowsFilled,
    CheckCircleOutlined,
    StopOutlined 
  } from '@ant-design/icons-vue';
  import {ref,computed,onMounted,watch,reactive } from 'vue';
  import { message } from 'ant-design-vue';
  import useClipboard from 'vue-clipboard3'

  const emit = defineEmits(['enlargeOrNarrow','close']);

  // 获取父传参
  const props = defineProps({
    res:{
      type: Object,
      default: () => {}
    }
  })

  const data = reactive({
  })

  const {	toClipboard } = useClipboard();
  const btnClick = async (type:String)=>{
    switch(type){
      case 'solve': //解决
        break;
      case 'ignore': //忽略
        break;
      case 'trajectory': //轨迹行为
        break;
      case 'share': //分享
        try {
          await toClipboard(window.location.href)
          message.success('分享地址已复制！');
        } catch (e) {
          message.success(e);
        }
        break;
    }
  }
  
  onMounted(()=>{
  })
</script>
<style lang='less' scoped>
 @f4D6EBE : #4D6EBE;
 @f6C6E7A:#6C6E7A;
.header{
  display: flex;
  padding-bottom:20px;
  .left{
    flex:3;
    .title{
      >span:nth-child(1){
        font-size: 20px;
        color:@f4D6EBE;
        font-weight:500;
        margin-right:10px;
      }
      >span:nth-child(2){
        font-size: 16px;
        color:@f6C6E7A;
      }
    }
    .error{
      margin:5px 0;
    }
    .timeBox{
      display: flex;
      align-items: center;
      color:@f6C6E7A;
      .timeDay{
        margin-left:5px;
      }
      .shu{
        margin:0 15px;
      }
    }
    .btnBox{
      margin-top:15px;
      >button{
        margin-right:10px;
      }
      .SelectOutlined{
        width: 16px;
        padding:0 10px;
      }
    }
  }
  .right{
    width: 100%;
    flex:1;
    .rightBtn{
      margin-top:5px;
      display: flex;
      align-items: center;
      justify-content: flex-end;
      >div{
        margin-left:30px;
      }
      .switchBtn{
        font-size: 12px;
        font-weight:700;
        cursor:pointer;
      }
      .LeftOutlined,.RightOutlined{
        font-weight:700;
        font-size: 16px;
        border:1px solid #d9d9d9;
        border-radius: 5px;
        padding:7px;
      }
      .LeftOutlined{
        border-top-right-radius: 0px;
        border-bottom-right-radius: 0px;
      }
      .RightOutlined{
        border-top-left-radius: 0px;
        border-bottom-left-radius: 0px;
        margin-left:-1px;
      }
      .ExpandOutlined,.CloseOutlined{
        font-size: 16px;
      }
      .CloseOutlined{

      }
    }
  }
}
</style>
