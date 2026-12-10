<template>
  <div class="centerBox">
    <div class="left">
      <!-- 用户数据 -->
      <!-- <div class="useData">
        <div>
          <i class="userIcon"><svg class="" viewBox="0 0 1161 1024" width="1em" height="1em" fill="currentColor" aria-hidden="true" focusable="false"><path d="M724.76 710.523c-112.856-17.689-149.852-56.912-149.901-56.912l-3.368-3.585v.058c-12.007-11.46-16.083-31.79-17.24-49.471C627.58 544.169 684.486 437.1 684.486 317.27c0-191.91-128.333-261.907-229.152-261.907-100.792 0-230.478 69.996-230.478 261.907 0 119.83 58.342 226.898 131.701 283.394-1.104 17.578-5.209 37.903-17.302 49.42l-2.615 2.81c-.385.383-37.242 39.883-150.626 57.63-15.946.546-82.556 6.825-111.281 71.614-15.787 35.643-9.365 61.703-1.186 77.237 19.394 36.915 62.065 41.596 72.642 42.26H760.02c14.877 0 64.898-3.142 83.632-44.023 7.989-17.296 12.231-45.836-12.45-83.515-31.684-48.265-80.438-62.534-106.443-63.575z"></path><path d="M1010.906 679.837c-22.254-34.659-56.523-44.903-74.81-45.678-79.282-12.615-105.285-40.763-105.336-40.763l-2.318-2.538c-8.426-8.207-11.346-22.86-12.12-35.56 51.51-40.52 88.04-111.697 88.04-197.725 0-137.786-89.03-201.447-159.878-201.447-13.605 0-27.549 2.095-41.212 6.475 3.749 10.88 7.002 22.173 9.92 33.798h-8.705s49.253 161.975-9.64 300.115c-2.81-3-5.622-5.674-8.323-9.09-8.7 17.715-18.562 33.965-29.472 48.677 6.394 6.992 13.114 13.553 20.331 19.197-.771 12.642-3.693 27.244-12.232 35.51l-1.819 2.039c-.167.166-14.596 15.751-54.264 28.974 28.866 3.083 59.06 7.605 88.257 13.884.774-.771 1.432-1.545 1.982-2.095 1.602-1.654 2.868-3.416 4.356-5.18a1577.613 1577.613 0 0120.823 11.24c45.12 24.792 126.49 65.563 139.88 80.597h-2.095c14.602 17.908 27.714 38.512 37.736 60.441h64.296c10.464 0 42.146-11.569 55.31-40.822h.057c5.563-12.507 8.591-33.005-8.764-60.05z"></path></svg></i>
          <div>
            <div class="userRight">
              <a-tooltip placement="topLeft">
                <template #title>24e49820-9e08-11eb-ab97-6770c6af2b25</template>
                24e49820-9e08-11eb-ab97-6770c6af2b25
              </a-tooltip>
            </div>
            <div class="copy" @click="copy('123123')">
              <i aria-label="icon: copy" class="anticon anticon-copy"><svg viewBox="64 64 896 896" focusable="false" class="" data-icon="copy" width="1em" height="1em" fill="currentColor" aria-hidden="true"><path d="M832 64H296c-4.4 0-8 3.6-8 8v56c0 4.4 3.6 8 8 8h496v688c0 4.4 3.6 8 8 8h56c4.4 0 8-3.6 8-8V96c0-17.7-14.3-32-32-32zM704 192H192c-17.7 0-32 14.3-32 32v530.7c0 8.5 3.4 16.6 9.4 22.6l173.3 173.3c2.2 2.2 4.7 4 7.4 5.5v1.9h4.2c3.5 1.3 7.2 2 11 2H704c17.7 0 32-14.3 32-32V224c0-17.7-14.3-32-32-32zM350 856.2L263.9 770H350v86.2zM664 888H414V746c0-22.1-17.9-40-40-40H232V264h432v624z"></path></svg></i>
              复制
            </div>
          </div>
        </div>
        <div>
          <img class="browser" src="../../../../../assets/images/browser.png" alt="">
          <div>
            <div class="userRight">chrome</div>
            <div>版本: 97.0.4692.71</div>
          </div>
        </div>
        <div>
          <img class="pc" src="../../../../../assets/images/pc.png" alt="">
          <div class="userRight">pc</div>
        </div>
      </div> -->
      <!-- TAGS -->
      <!-- <div class="TAGS">
        <div class="title">TAGS</div>
        <div class="content">
          <div v-for="(item,index) of data.TAGSList" :key="index">
            <div>{{item.title}}</div>
            <div>{{item.text}}</div>
          </div>
        </div>
      </div> -->
      <!-- UserAgent -->
      <!-- <div class="UserAgent">
        <div class="title">UserAgent</div>
        <div class="centent">Mozilla/5.0 (Macintosh; Intel Mac OS X 10_13_4) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/97.0.4692.71 Safari/537.36</div>
      </div> -->
      <!-- Js错误堆栈 -->
      <div class="JSError">
        <div class="title">
          <span>Js错误堆栈</span>
        </div>
        <div class="centent">
          <!-- <div>error is not defined</div> -->
          <div class="list">
            <a-collapse v-model:activeKey="data.activeKey" :bordered="false">
              <template #expandIcon="{ isActive }">
                <caret-right-outlined :rotate="isActive ? 90 : 0" />
              </template>
              <a-collapse-panel
                :key="index + 1"
                :header="item.header"
                :style="data.customStyle"
                v-for="(item, index) of data.JSErrorList"
              >
                <p v-if="item.text"
                  >【报错函数】：{{ item.text[0] }} 【函数参数】: {{ item.text[1] }}</p
                >
                <div v-if="item.btn">
                  【源码解析位置】：
                  <a-button
                    v-show="!item.analysisText"
                    class="analysisBtn"
                    type="primary"
                    size="small"
                    :loading="item.iconLoading"
                    @click="
                      analysisBtn(
                        index,
                        '/getSourcemap?sourceMapUrl=' + item.url + '.map',
                        item.line,
                        item.column,
                      )
                    "
                  >
                    解析源码
                  </a-button>
                </div>
                <div v-if="item.detailedText">{{ item.detailedText }}</div>
                <!-- 解析代码 -->
                <div class="analysisText" v-show="item.analysisText">
                  <div v-for="(item, index) of item.analysisText" :key="index">
                    <div
                      class="errTextBox"
                      :style="item.errNum == item.lineNum ? 'color:#FE2100' : ''"
                    >
                      <div class="errTextNum"
                        >{{ item.lineNum }}
                        <div>{{ item.errNum == item.lineNum ? '->' : '' }}</div>
                      </div>
                      <span>
                        <!-- <span v-html="getSpace(item.errText)"></span>
                        <span>{{item.errText}}</span> -->
                        <div>
                          <pre :class="item.type">
                            <code>{{item.errText}}</code>
                          </pre>
                        </div>
                      </span>
                    </div>
                  </div>
                </div>
              </a-collapse-panel>
            </a-collapse>
          </div>
        </div>
      </div>
    </div>
    <div class="right">
      <!-- 数据概况 -->
      <div class="dataOverview">
        <div class="title">数据概况</div>
        <div class="top">
          <div>
            <div>{{ data.form.allOsTop }}</div>
            <div>发生总次数</div>
          </div>
          <div>
            <div>{{ data.form.influenceNum }}</div>
            <div>影响用户数</div>
          </div>
        </div>
        <div class="bottom">
          <div class="android" v-for="(item, index) in data.form.osTop" :key="index">
            <div>
              <div class="edition">版本：{{ item.name }}</div>
            </div>
            <div class="num">{{ item.val }} <span>次</span></div>
          </div>
        </div>
        <!-- 设备尺寸 -->
        <div class="bottom">
          <div class="android" v-for="(item, index) in data.form.deviceSizeTop" :key="index">
            <div>
              <div class="edition">尺寸：{{ item.name }}</div>
            </div>
            <div class="num">{{ item.val }} <span>次</span></div>
          </div>
        </div>
        <!-- 浏览器 -->
        <div class="bottom">
          <div class="android" v-for="(item, index) in data.form.deviceTop" :key="index">
            <div>
              <div class="edition">设备：{{ item.name }}</div>
            </div>
            <div class="num">{{ item.val }} <span>次</span></div>
          </div>
        </div>
      </div>
      <!-- 报错趋势 -->
      <div class="errorTrend">
        <div class="title">报错趋势</div>
        <div class="centent">
          <div>24小时内</div>
          <Echarts @setData60="setData60" :res="data.data24" />
        </div>
        <!-- <div class="centent">
          <div>14:00:00</div>
          <Echarts :res="data.data60"/>
        </div> -->
      </div>
    </div>
  </div>
</template>
<script lang="ts" setup>
  import { ref, computed, onMounted, watch, reactive } from 'vue';
  import { CaretRightOutlined } from '@ant-design/icons-vue';
  import Icon from '@ant-design/icons-vue';
  import { useECharts } from '/@/hooks/web/useECharts';
  import Echarts from './Echarts.vue';
  import { message } from 'ant-design-vue';
  import useClipboard from 'vue-clipboard3';
  import { AndroidFilled, AppleFilled, WindowsFilled } from '@ant-design/icons-vue';
  import { analysis } from '/@/utils/analysis';

  // 获取父传参
  const props = defineProps({
    res: {
      type: Object,
      default: () => {},
    },
  });

  const data = reactive({
    JSErrorList: [], //Js错误堆栈列表
    activeKey: [], //Js错误堆栈打开的列表
    customStyle:
      'background: #f7f7f7;border-radius: 4px;margin-bottom: 10px;border: 0;overflow: hidden;',
    TAGSList: [
      {
        title: '版本号',
        text: 'webfunny-version-flag',
      },
      {
        title: '内置ID',
        text: '6ea5a2b8-8e6b-43b5-8d57-6f92c308004e-202112122007',
      },
      {
        title: 'IP地址',
        text: '::1',
      },
      {
        title: '设备',
        text: 'PC',
      },
      {
        title: '设备尺寸',
        text: '1440×900',
      },
      {
        title: '浏览器',
        text: 'chrome 97.0.4692.71',
      },
      {
        title: '页面地址',
        text: 'http://localhost:9000/jsError.html',
      },
    ],
    data24: {
      //报错趋势
      type: 'hour', //状态
      dataRes: [], //数据
    },
    data60: {
      //报错趋势
      type: 'minute', //状态
      dataRes: [], //数据
      date: '', //选中的小时
    },
    form: {}, //详情
  });
  // 监听传递的详情
  watch(
    () => props.res,
    () => {
      let res = props.res;
      data.form.deviceSizeTop = res.deviceSizeTop || []; //设备尺寸
      data.form.deviceTop = res.deviceTop || []; //浏览器
      data.form.osTop = res.osTop || []; //版本
      data.form.interval = res.interval || {}; //柱状图数据
      data.form.stack = res.stack ? JSON.parse(res.stack) : []; //错误列表
      data.form.allOsTop = 0;
      for (let k in props.res.osTops) {
        //计算发生总数
        data.form.allOsTop += props.res.osTops[k];
      }
      data.form.influenceNum = res.influenceNum || 0; //影响用户
      // 将返回的key值和value格式化
      for (var k in res.interval) {
        // 拆分value值
        let value = res.interval[k].split('.')[0];
        data.data24.dataRes.push(value);
      }
      // js错误堆栈
      data.form.stack.forEach((item) => {
        data.JSErrorList.push({
          iconLoading: false, //源码解析加载动画
          url: item.url, //URL
          line: item.line,
          column: item.column || item.col,
          header: item.url + ':' + item.line + ':' + (item.column || item.col),
          text: [item.func, item.stack],
          btn: true,
        });
      });
    },
    { deep: true },
  );

  const { toClipboard } = useClipboard();
  const copy = async (val) => {
    try {
      await toClipboard(val);
      message.success('userId 已复制！');
    } catch (e) {
      message.success(e);
    }
  };

  const setData60 = (params) => {
    data.data60.date = params;
  };

  // 源码解析
  const analysisBtn = (index, mapUrl, line, column) => {
    //开启加载动画
    data.JSErrorList[index].iconLoading = true;
    analysis(mapUrl, line, column, (errText, err) => {
      if (errText == 'err') {
        //报错了
        //关闭加载动画
        data.JSErrorList[index].iconLoading = false;
        message.error('解析错误：' + err);
        return;
      }
      setTimeout(() => {
        data.JSErrorList[index].analysisText = errText;
        //关闭加载动画
        data.JSErrorList[index].iconLoading = false;
        // 开启代码高亮插件 hljs在index.html文件中引入可直接用
        setTimeout(() => {
          hljs.highlightAll();
        });
      }, 1000);
    });
  };

  // 计算缩进
  function getSpace(str) {
    if (!str) return '';
    var nbsp = '';
    for (var i = 0; i < str.length; i++) {
      if (str[i] == ' ') {
        nbsp += '&nbsp;';
      } else {
        return nbsp;
      }
    }
    return nbsp;
  }

  onMounted(() => {
    // setTimeout(()=>{
    // data.JSErrorList.push({
    //   header:'堆栈明细',
    //   detailedText:'UncaughtInPromiseError: ReferenceError: error is not defined at _callee$ (webpack-internal:///./src/modules/jsError/components/OverviewPanel/index.js:287:105) at tryCatch (webpack-internal:///./node_modules/@babel/runtime/node_modules/regenerator-runtime/runtime.js:45:40) at Generator.invoke [as _invoke] (webpack-internal:///./node_modules/@babel/runtime/node_modules/regenerator-runtime/runtime.js:271:22) at Generator.prototype.<computed> [as next] (webpack-internal:///./node_modules/@babel/runtime/node_modules/regenerator-runtime/runtime.js:97:21) at asyncGeneratorStep (webpack-internal:///./node_modules/@babel/runtime/helpers/asyncToGenerator.js:3:24) at _next (webpack-internal:///./node_modules/@babel/runtime/helpers/asyncToGenerator.js:25:9) at eval (webpack-internal:///./node_modules/@babel/runtime/helpers/asyncToGenerator.js:32:7) at new Promise (<anonymous>) at eval (webpack-internal:///./node_modules/@babel/runtime/helpers/asyncToGenerator.js:21:12) at eval (webpack-internal:///./src/modules/jsError/components/OverviewPanel/index.js:317:25)',
    // })
    // },100)
    // setTimeout(()=>{
    //   for(var i = 0; i < 60; i ++){
    //     data.data60.dataRes.push(i+1)
    //   }
    // },1000);
  });
</script>
<style lang="less" scoped>
  @f6C6E7A: #6c6e7a;
  .centerBox {
    display: flex;
    .left {
      overflow: auto;
      flex: 2.5;
      padding: 20px 20px 0 0;
      .useData {
        color: @f6C6E7A;
        display: flex;
        > div {
          display: flex;
          margin-right: 50px;
          .userIcon {
            font-size: 50px;
            margin-right: 10px;
          }
          .browser,
          .pc {
            width: 50px;
            height: 50px;
            margin-right: 10px;
          }
          .userRight {
            width: 70px;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            font-weight: 700;
          }
          .copy {
            display: flex;
            align-items: center;
            cursor: pointer;
          }
        }
      }
      .TAGS {
        .title {
          font-size: 16px;
          font-weight: 500;
          margin: 20px 0 10px 0;
        }
        .content {
          display: flex;
          flex-wrap: wrap;
          font-size: 12px;
          > div {
            display: flex;
            border: 1px solid #d9d9d9;
            margin: 0 10px 10px 0;
            border-radius: 3px;
            > div {
              padding: 2px 5px;
            }
            > div:nth-child(1) {
              border-right: 1px solid #d9d9d9;
            }
            > div:nth-child(2) {
              color: #4d6ebe;
              background-color: #fafafa;
            }
          }
        }
      }
      .UserAgent {
        .title {
          font-size: 16px;
          font-weight: 500;
          margin: 20px 0 10px 0;
        }
      }
      .JSError {
        .title {
          font-size: 16px;
          font-weight: 500;
          margin: 20px 0 10px 0;
          a {
            font-size: 12px;
            margin-left: 15px;
          }
        }
        .list {
          margin-top: 10px;
          .ant-collapse > .ant-collapse-item > .ant-collapse-header {
            font-weight: 500;
          }
          .analysisBtn {
            font-size: 12px;
          }
          .analysisText {
            width: 100%;
            overflow: auto;
            background-color: #282c34;
            border-radius: 10px;
            padding: 10px;
            color: #ebe9ea;
            font-size: 16px;
            margin-top: 10px;
          }
          .errTextBox {
            display: flex;
            /* height: 30px; */
            .errTextNum {
              position: relative;
              margin-right: 15px;
              > div {
                position: absolute;
                top: -54%;
                right: -20px;
                transform: translate(0%, 50%);
              }
            }
          }
          .hljs {
            padding: 0;
            display: inline-block;
          }
          pre {
            /* height: 30px; */
            overflow: inherit;
            margin-bottom: 0px;
            display: flex;
          }
        }
      }
    }
    .right {
      width: 340px;
      border-left: 1px solid #d9d9d9;
      padding: 20px 0 0 20px;
      .dataOverview {
        .title {
          font-size: 16px;
          font-weight: 500;
          margin: 0 0 10px 0;
        }
        .top {
          display: flex;
          justify-content: space-between;
          > div {
            width: 150px;
            height: 92px;
            padding: 16px 20px;
            background-color: #f7f7f7;
            > div:nth-child(1) {
              font-size: 25px;
              font-weight: 500;
            }
            > div:nth-child(2) {
              color: @f6C6E7A;
            }
          }
        }
        .bottom {
          /* display: flex; */
          background-color: #f7f7f7;
          justify-content: space-between;
          padding: 0 10px;
          margin-top: 20px;
          > div {
            display: flex;
            justify-content: space-between;
            align-items: center;
            font-size: 20px;
            padding: 5px 0;
            > div:first-child {
              display: flex;
              align-items: center;
              > span {
                margin-right: 10px;
              }
            }
            &:not(:last-child) {
              border-bottom: 1px solid #eee;
            }
            .edition {
              font-size: 14px;
              max-width: 200px;
            }
            .num {
              font-weight: 500;
              margin-top: -3px;
              margin-left: 5px;
              span {
                font-size: 12px;
              }
            }
          }
          .android {
            .icon {
              color: #81bd43;
            }
          }
          .ios {
            .icon {
              color: #666666;
            }
          }
          .window {
            .icon {
              color: #1fade7;
            }
          }
        }
      }
      .errorTrend {
        .title {
          font-size: 16px;
          font-weight: 500;
          margin: 20px 0 10px 0;
        }
        .centent {
          color: @f6C6E7A;
          font-size: 14px;
          margin-bottom: 20px;
        }
      }
    }
  }
</style>
