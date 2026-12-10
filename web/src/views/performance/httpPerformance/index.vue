<template xmlns="">
  <div class="p-4 whole_box">
    <div class="head_box">
      <div class="body_box">
        <icon :style="{ fontSize: '16px' }">
          <template #component>
            <svg class viewBox="0 0 1024 1024" width="1em" height="1em" fill="currentColor"
                 aria-hidden="true" focusable="false">
              <path
                d="M843.264 51.769H147.513a25.998 25.998 0 01-25.941-25.885C121.572 11.207 133.689 0 147.512 0h695.752c14.677 0 25.884 12.06 25.884 25.884.854 13.824-11.207 25.885-25.884 25.885zM142.45 966.827c6.428-126.863 35.612-222.493 76.686-294.4l.853-1.707c44.943-76.8 102.742-126.862 164.864-157.127-62.122-31.061-120.832-80.213-164.864-157.07l-.853-1.707c-44.032-76.914-73.387-179.598-78.507-317.781h50.859c5.177 127.772 31.972 222.72 71.68 292.636l.853.91c50.916 88.86 107.065 136.363 180.395 158.834l2.617.853h.853c1.707.854 2.617 1.707 4.324 2.56l2.56-.853 1.706 1.707 1.764 1.706v.91c.853.854 1.707 2.56 2.617 4.324v.854c.853 1.706 1.707 4.323 1.707 6.03v8.647c0 1.707-.854 4.323-1.707 6.03v.853a18.887 18.887 0 01-2.617 4.324v.853l-1.707 1.707v.91l-1.706.854-.91.853c-1.707.853-2.56 1.707-4.324 2.617h-.853l-2.56 1.706c-74.24 23.325-129.48 69.974-180.452 157.98l-.853 1.708c-20.708 36.295-37.945 79.416-50.916 131.242-7.794 32.768-12.117 55.182-13.824 75.947 51.769-30.208 161.45-51.769 287.46-51.769V453.177c-1.707-.91-2.56-.91-3.414-1.764l-1.763-.853-6.884-2.617h-.91c-48.356-15.53-88.007-39.708-119.979-71.68-35.385-34.475-61.269-76.8-79.417-124.245-4.323-13.824 1.707-27.648 14.678-32.825 12.117-5.12 26.738 1.707 31.971 14.677 15.531 40.562 37.092 76.8 67.3 106.212 25.884 25.884 59.563 45.738 99.271 58.652l2.617.91 1.707.854 2.616.853 4.267-.853 2.617-.854.853-.91a237.682 237.682 0 0099.328-58.538c29.355-29.355 51.77-66.504 67.357-106.212v-.853a25.088 25.088 0 0132.768-13.824 24.86 24.86 0 0114.677 32.825 352.711 352.711 0 01-79.417 124.302 296.732 296.732 0 01-120.832 71.68H515.3l-6.94 2.56v.853c-1.708.853-2.56 1.707-4.324 1.707v398.79c134.656 1.764 246.897 27.649 287.46 63.887-1.708-41.415-11.208-73.387-13.825-88.007-12.914-50.972-29.298-95.004-50.915-131.243l-.854-1.706c-50.915-88.064-106.154-134.656-179.541-157.98l-3.413-1.707h-.91c-1.707-.854-3.414-1.707-4.324-2.617l-.854-.854-1.706-.853v.853l-1.707-1.706v-.854c-.91-1.706-1.763-2.617-2.617-4.323l-.853-.854-1.707-6.087v-9.5l1.707-6.03.853-.854c.854-1.706 1.707-3.413 2.56-4.323v-.854l1.707-1.706 1.707-1.707.91-.91c1.706-.853 2.617-1.707 4.323-2.56h.854l3.413-.91c72.533-22.415 128.683-69.917 178.745-158.834l.853-.853c40.562-69.917 67.357-164.864 71.68-292.637h50.916c-5.177 138.126-34.532 241.721-78.564 317.668l-.853 1.706C724.139 432.526 666.34 481.735 604.16 512.796c62.18 30.208 120.889 80.27 164.92 157.128l.854 1.706c41.927 71.908 70.258 167.481 76.63 295.254h31.288c15.531 0 28.445 12.913 28.445 28.444 0 15.588-12.914 28.501-28.445 28.501H113.778a28.729 28.729 0 01-28.445-28.444c0-15.588 12.971-28.501 28.445-28.501h28.672z"
              />
            </svg>
          </template>
        </icon>
        <span class="word">接口耗时分段</span>
        <a-tooltip>
          <template #title>如果整体看接口耗时，异常接口会被平均，无法觉察。我们按耗时分段来分析数据，更准确，更直观。</template>
          <question-circle-outlined/>
        </a-tooltip>
        <div class="check_box">
          <a-radio-group v-model:value="value" button-style="solid" size="large"
                         @change="radioClick(value)" style="width: 100%">
            <a-radio-button value="secondA" class="word">{{ '<' }}1秒</a-radio-button>
            <a-radio-button value="secondB" class="word">1-5秒</a-radio-button>
            <a-radio-button value="secondC" class="word">5-10秒</a-radio-button>
            <a-radio-button value="secondD" class="word">10-30秒</a-radio-button>
            <a-radio-button value="secondE" class="word">>30秒</a-radio-button>
          </a-radio-group>
          <div class="bottom_box" v-if="timeDate.list && timeDate.list.length">
            <div v-if="value === 'secondA'">
              <span class="word_o">{{ timeDate.list[0] }}</span><span class="word_t">数量</span><span
              class="word_o">{{ timeNum[0] }}%</span><span
              class="word_t">百分比</span><span
              class="word_o">{{ time || moment(new Date().getTime()).format('MM-DD') }}</span><span
              class="word_t">日期</span>
            </div>
            <div v-if="value === 'secondB'">
              <span class="word_o">{{ timeDate.list[1] }}</span><span class="word_t">数量</span><span
              class="word_o">{{ timeNum[1] }}%</span><span
              class="word_t">百分比</span><span
              class="word_o">{{ time || moment(new Date().getTime()).format('MM-DD') }}</span><span
              class="word_t">日期</span>
            </div>
            <div v-if="value === 'secondC'">
              <span class="word_o">{{ timeDate.list[2] }}</span><span class="word_t">数量</span><span
              class="word_o">{{ timeNum[2] }}%</span><span
              class="word_t">百分比</span><span
              class="word_o">{{ time || moment(new Date().getTime()).format('MM-DD') }}</span><span
              class="word_t">日期</span>
            </div>
            <div v-if="value === 'secondD'">
              <span class="word_o">{{ timeDate.list[3] }}</span><span class="word_t">数量</span><span
              class="word_o">{{ timeNum[3] }}%</span><span
              class="word_t">百分比</span><span
              class="word_o">{{ time || moment(new Date().getTime()).format('MM-DD') }}</span><span
              class="word_t">日期</span>
            </div>
            <div v-if="value === 'secondE'">
              <span class="word_o">{{ timeDate.list[4] }}</span><span class="word_t">数量</span><span
              class="word_o">{{ timeNum[4] }}%</span><span
              class="word_t">百分比</span><span
              class="word_o">{{ time || moment(new Date().getTime()).format('MM-DD') }}</span><span
              class="word_t">日期</span>
            </div>
          </div>
        </div>
      </div>
      <div class="echarts_box">
        <icon :style="{ fontSize: '16px' }">
          <template #component>
            <svg viewBox="64 64 896 896" focusable="false" class="" data-icon="bar-chart"
                 width="1em" height="1em" fill="currentColor" aria-hidden="true">
              <path
                d="M888 792H200V168c0-4.4-3.6-8-8-8h-56c-4.4 0-8 3.6-8 8v688c0 4.4 3.6 8 8 8h752c4.4 0 8-3.6 8-8v-56c0-4.4-3.6-8-8-8zm-600-80h56c4.4 0 8-3.6 8-8V560c0-4.4-3.6-8-8-8h-56c-4.4 0-8 3.6-8 8v144c0 4.4 3.6 8 8 8zm152 0h56c4.4 0 8-3.6 8-8V384c0-4.4-3.6-8-8-8h-56c-4.4 0-8 3.6-8 8v320c0 4.4 3.6 8 8 8zm152 0h56c4.4 0 8-3.6 8-8V462c0-4.4-3.6-8-8-8h-56c-4.4 0-8 3.6-8 8v242c0 4.4 3.6 8 8 8zm152 0h56c4.4 0 8-3.6 8-8V304c0-4.4-3.6-8-8-8h-56c-4.4 0-8 3.6-8 8v400c0 4.4 3.6 8 8 8z"/>
            </svg>
          </template>
        </icon>
        <span class="word">30天变化趋势</span><span class="word_o">（点击切换其他日期）</span>
        <echarts :dayData="dayData" @click='echartClick'/>
      </div>
    </div>
    <div class="interface_box">
      <a-tabs v-model:activeKey="activeKey">
        <a-tab-pane key="one">
          <template #tab>
            <span>
              <icon :style="{ fontSize: '16px' }">
                <template #component>
                  <svg viewBox="64 64 896 896" focusable="false" class="" data-icon="unordered-list"
                       width="1em" height="1em" fill="currentColor" aria-hidden="true">
                  <path
                    d="M912 192H328c-4.4 0-8 3.6-8 8v56c0 4.4 3.6 8 8 8h584c4.4 0 8-3.6 8-8v-56c0-4.4-3.6-8-8-8zm0 284H328c-4.4 0-8 3.6-8 8v56c0 4.4 3.6 8 8 8h584c4.4 0 8-3.6 8-8v-56c0-4.4-3.6-8-8-8zm0 284H328c-4.4 0-8 3.6-8 8v56c0 4.4 3.6 8 8 8h584c4.4 0 8-3.6 8-8v-56c0-4.4-3.6-8-8-8zM104 228a56 56 0 1 0 112 0 56 56 0 1 0-112 0zm0 284a56 56 0 1 0 112 0 56 56 0 1 0-112 0zm0 284a56 56 0 1 0 112 0 56 56 0 1 0-112 0z"/>
                 </svg>
                </template>
              </icon>
              接口列表（点击查看接口详情）
            </span>
          </template>
          <div class="interface_echarts">
            <div class="trend">
              <div class="interface_word">
                <span class="word">24小时变化趋势</span><span class="word_o">（点击查看详细）</span>
              </div>
              <hour-echarts :HOURdayData="HOURdayData" @click="HOURechartClick"/>
            </div>
            <div class="quantitative">
              <div class="interface_o">
                <span class="word">{{
                    MINUTEnum ? MINUTEnum + ':00' : String(new Date().getHours()) + ':00'
                  }}</span><span class="word_o">数量趋势</span>
              </div>
              <quantity-echarts :MINUTEdayData="MINUTEdayData" :MINUTEnum="MINUTEnum"/>
            </div>
          </div>
        </a-tab-pane>
      </a-tabs>
    </div>
    <p class="timeFrame">
      时间范围：{{ MINUTEnum ? MINUTEnum + ':00' : String(new Date().getHours()) + ':00' }}</p>
    <div class="foldBox">
      <div v-if="reactObj.list.length === 0">
        <img src="https://cdn.uviewui.com/uview/empty/data.png" style="margin-left: 500px"/>
        <span class="foldSpan">暂无数据</span>
      </div>
      <div class="foldBoxO">
        <div class="fold" v-for="item of reactObj.list" :key="item.httpUrl"
             :style="{background:item.status?'#ff7626':'',borderRadius: '5px'}"
             @click="activeClick(item)">
          <a-tooltip>
            <template #title>{{ item.httpUrl }}</template>
            <span class="fold_BoxO">{{ item.httpUrl }}</span>
          </a-tooltip>
          <TagsFilled style="margin: 0px 5px 0px 5px"/>
          {{ '(' + item.invokeNum + ')' }}
          <RightOutlined/>
        </div>
      </div>
      <div class="foldBoxT" v-if="reactObj.list.length > 0">
        <div class="fold">
          <div class="head_fold">
            <span class="head_fold_o">平均网络耗时</span>
            <span class="head_fold_t">{{ foldBoxList.meanLoad }}ms</span>
            <icon class="head_fold_s" :style="{ fontSize: '36px',color: '#a07e16', }">
              <template #component>
                <svg class viewBox="0 0 1024 1024" width="1em" height="1em" fill="currentColor"
                     aria-hidden="true" focusable="false">
                  <path
                    d="M843.264 51.769H147.513a25.998 25.998 0 01-25.941-25.885C121.572 11.207 133.689 0 147.512 0h695.752c14.677 0 25.884 12.06 25.884 25.884.854 13.824-11.207 25.885-25.884 25.885zM142.45 966.827c6.428-126.863 35.612-222.493 76.686-294.4l.853-1.707c44.943-76.8 102.742-126.862 164.864-157.127-62.122-31.061-120.832-80.213-164.864-157.07l-.853-1.707c-44.032-76.914-73.387-179.598-78.507-317.781h50.859c5.177 127.772 31.972 222.72 71.68 292.636l.853.91c50.916 88.86 107.065 136.363 180.395 158.834l2.617.853h.853c1.707.854 2.617 1.707 4.324 2.56l2.56-.853 1.706 1.707 1.764 1.706v.91c.853.854 1.707 2.56 2.617 4.324v.854c.853 1.706 1.707 4.323 1.707 6.03v8.647c0 1.707-.854 4.323-1.707 6.03v.853a18.887 18.887 0 01-2.617 4.324v.853l-1.707 1.707v.91l-1.706.854-.91.853c-1.707.853-2.56 1.707-4.324 2.617h-.853l-2.56 1.706c-74.24 23.325-129.48 69.974-180.452 157.98l-.853 1.708c-20.708 36.295-37.945 79.416-50.916 131.242-7.794 32.768-12.117 55.182-13.824 75.947 51.769-30.208 161.45-51.769 287.46-51.769V453.177c-1.707-.91-2.56-.91-3.414-1.764l-1.763-.853-6.884-2.617h-.91c-48.356-15.53-88.007-39.708-119.979-71.68-35.385-34.475-61.269-76.8-79.417-124.245-4.323-13.824 1.707-27.648 14.678-32.825 12.117-5.12 26.738 1.707 31.971 14.677 15.531 40.562 37.092 76.8 67.3 106.212 25.884 25.884 59.563 45.738 99.271 58.652l2.617.91 1.707.854 2.616.853 4.267-.853 2.617-.854.853-.91a237.682 237.682 0 0099.328-58.538c29.355-29.355 51.77-66.504 67.357-106.212v-.853a25.088 25.088 0 0132.768-13.824 24.86 24.86 0 0114.677 32.825 352.711 352.711 0 01-79.417 124.302 296.732 296.732 0 01-120.832 71.68H515.3l-6.94 2.56v.853c-1.708.853-2.56 1.707-4.324 1.707v398.79c134.656 1.764 246.897 27.649 287.46 63.887-1.708-41.415-11.208-73.387-13.825-88.007-12.914-50.972-29.298-95.004-50.915-131.243l-.854-1.706c-50.915-88.064-106.154-134.656-179.541-157.98l-3.413-1.707h-.91c-1.707-.854-3.414-1.707-4.324-2.617l-.854-.854-1.706-.853v.853l-1.707-1.706v-.854c-.91-1.706-1.763-2.617-2.617-4.323l-.853-.854-1.707-6.087v-9.5l1.707-6.03.853-.854c.854-1.706 1.707-3.413 2.56-4.323v-.854l1.707-1.706 1.707-1.707.91-.91c1.706-.853 2.617-1.707 4.323-2.56h.854l3.413-.91c72.533-22.415 128.683-69.917 178.745-158.834l.853-.853c40.562-69.917 67.357-164.864 71.68-292.637h50.916c-5.177 138.126-34.532 241.721-78.564 317.668l-.853 1.706C724.139 432.526 666.34 481.735 604.16 512.796c62.18 30.208 120.889 80.27 164.92 157.128l.854 1.706c41.927 71.908 70.258 167.481 76.63 295.254h31.288c15.531 0 28.445 12.913 28.445 28.444 0 15.588-12.914 28.501-28.445 28.501H113.778a28.729 28.729 0 01-28.445-28.444c0-15.588 12.971-28.501 28.445-28.501h28.672z"
                  />
                </svg>
              </template>
            </icon>
          </div>
          <div class="head_info">
            <span class="head_info_o">影响用户</span>
            <span class="head_info_t">{{ foldBoxList.peopleNum }}</span>
            <icon class="head_info_s" :style="{ fontSize: '48px',color: '#c3573b', }">
              <template #component>
                <svg class viewBox="0 0 1161 1024" width="1em" height="1em" fill="currentColor"
                     aria-hidden="true" focusable="false">
                  <path
                    d="M724.76 710.523c-112.856-17.689-149.852-56.912-149.901-56.912l-3.368-3.585v.058c-12.007-11.46-16.083-31.79-17.24-49.471C627.58 544.169 684.486 437.1 684.486 317.27c0-191.91-128.333-261.907-229.152-261.907-100.792 0-230.478 69.996-230.478 261.907 0 119.83 58.342 226.898 131.701 283.394-1.104 17.578-5.209 37.903-17.302 49.42l-2.615 2.81c-.385.383-37.242 39.883-150.626 57.63-15.946.546-82.556 6.825-111.281 71.614-15.787 35.643-9.365 61.703-1.186 77.237 19.394 36.915 62.065 41.596 72.642 42.26H760.02c14.877 0 64.898-3.142 83.632-44.023 7.989-17.296 12.231-45.836-12.45-83.515-31.684-48.265-80.438-62.534-106.443-63.575z"></path>
                  <path
                    d="M1010.906 679.837c-22.254-34.659-56.523-44.903-74.81-45.678-79.282-12.615-105.285-40.763-105.336-40.763l-2.318-2.538c-8.426-8.207-11.346-22.86-12.12-35.56 51.51-40.52 88.04-111.697 88.04-197.725 0-137.786-89.03-201.447-159.878-201.447-13.605 0-27.549 2.095-41.212 6.475 3.749 10.88 7.002 22.173 9.92 33.798h-8.705s49.253 161.975-9.64 300.115c-2.81-3-5.622-5.674-8.323-9.09-8.7 17.715-18.562 33.965-29.472 48.677 6.394 6.992 13.114 13.553 20.331 19.197-.771 12.642-3.693 27.244-12.232 35.51l-1.819 2.039c-.167.166-14.596 15.751-54.264 28.974 28.866 3.083 59.06 7.605 88.257 13.884.774-.771 1.432-1.545 1.982-2.095 1.602-1.654 2.868-3.416 4.356-5.18a1577.613 1577.613 0 0120.823 11.24c45.12 24.792 126.49 65.563 139.88 80.597h-2.095c14.602 17.908 27.714 38.512 37.736 60.441h64.296c10.464 0 42.146-11.569 55.31-40.822h.057c5.563-12.507 8.591-33.005-8.764-60.05z"
                  />
                </svg>
              </template>
            </icon>
          </div>
          <div class="head_box">
            <span class="head_box_o">发生页面</span>
            <span class="head_box_t">{{ foldBoxList.happenPageNum }}</span>
            <icon class="head_box_s" :style="{ fontSize: '48px',color: '#1669ab', }">
              <template #component>
                <svg class viewBox="0 0 1024 1024" width="1em" height="1em" fill="currentColor"
                     aria-hidden="true" focusable="false">
                  <path
                    d="M868.48 730.24v-563.2c0-44.416-36.224-80.64-80.64-80.64H96.64C52.224 86.4 16 122.624 16 167.04v563.2c0 44.416 36.224 80.64 80.64 80.64h691.2c44.416 0 80.64-36.096 80.64-80.64zM784 170.88V300.8H100.48V170.88H784zM100.48 726.4V385.28H784v341.248H100.48z"></path>
                  <path
                    d="M300.16 263.808h409.6c14.08 0 25.6-11.52 25.6-25.6s-11.52-25.6-25.6-25.6h-409.6c-14.08 0-25.6 11.52-25.6 25.6s11.52 25.6 25.6 25.6zM167.04 238.208a25.6 25.6 0 1051.2 0 25.6 25.6 0 10-51.2 0zM965.888 295.04c-23.296 0-42.24 18.944-42.24 42.24V854.4h-645.12c-23.296 0-42.24 18.944-42.24 42.24s18.944 42.24 42.24 42.24h648.96c44.544 0 80.64-36.096 80.64-80.64V337.28c0-23.296-18.944-42.24-42.24-42.24z"></path>
                </svg>
              </template>
            </icon>
          </div>
        </div>
        <div class="pageBox">
          <div class="page_o">
            <icon class="head_box_s" :style="{ fontSize: '16px',color: '#8c8c8c', }">
              <template #component>
                <svg class viewBox="0 0 1024 1024" width="1em" height="1em" fill="currentColor"
                     aria-hidden="true" focusable="false">
                  <path
                    d="M868.48 730.24v-563.2c0-44.416-36.224-80.64-80.64-80.64H96.64C52.224 86.4 16 122.624 16 167.04v563.2c0 44.416 36.224 80.64 80.64 80.64h691.2c44.416 0 80.64-36.096 80.64-80.64zM784 170.88V300.8H100.48V170.88H784zM100.48 726.4V385.28H784v341.248H100.48z"></path>
                  <path
                    d="M300.16 263.808h409.6c14.08 0 25.6-11.52 25.6-25.6s-11.52-25.6-25.6-25.6h-409.6c-14.08 0-25.6 11.52-25.6 25.6s11.52 25.6 25.6 25.6zM167.04 238.208a25.6 25.6 0 1051.2 0 25.6 25.6 0 10-51.2 0zM965.888 295.04c-23.296 0-42.24 18.944-42.24 42.24V854.4h-645.12c-23.296 0-42.24 18.944-42.24 42.24s18.944 42.24 42.24 42.24h648.96c44.544 0 80.64-36.096 80.64-80.64V337.28c0-23.296-18.944-42.24-42.24-42.24z"></path>
                </svg>
              </template>
            </icon>
            发生页面列表
          </div>
          <div class="page_t">
            <ul>
              <li v-for="(item,index) of foldBoxList.pageCount" :key="index" class="page_li">
                <a-tooltip>
                  <template #title>{{ item.value }}</template>
                  <div class="page_box">{{ item.value }}</div>
                </a-tooltip>
                <div class="page_box">{{ item.label }}</div>
              </li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup lang="ts">
import {onMounted, reactive, ref} from 'vue';
import Icon, {RightOutlined, TagsFilled} from '@ant-design/icons-vue';
import Echarts from "/@/views/performance/httpPerformance/components/echarts.vue";
import HourEcharts from "/@/views/performance/httpPerformance/components/hourEcharts.vue";
import QuantityEcharts from "/@/views/performance/httpPerformance/components/quantityEcharts.vue";
import {IndexQuery} from "/@/api/realTraffic/appList";
import moment from "moment";
import {
  apiInvokerAnalysis,
  apiTimeConsumingQuery
} from "/@/api/performance/httpPerformance/httpApi";

const value = ref<string>('secondC');
const activeKey = ref<string>('one');
let timeDate = reactive<Object>({list: [], num: 0});
let time = ref<string>('');
let reactObj = reactive<Object>({list: []});
let activeList = reactive<Object>({list: []});
let foldBoxList = reactive<Object>({
  meanLoad: '',
  peopleNum: '',
  happenPageNum: '',
  pageCount: {}
});
let dayData = ref<Array<number>>([]);
let HOURdayData = ref<Array<number>>([]);
let MINUTEdayData = ref<Array<number>>([]);
let MINUTEnum = ref<string>('');
let timeNum = ref<Array<number>>([]);

// 前端数字精确计算
function amend(num1, num2, symbol) {
  var str1 = num1.toString(), str2 = num2.toString(), result, str1Length, str2Length
  //解决整数没有小数点方法
  try {
    str1Length = str1.split('.')[1].length
  } catch (error) {
    str1Length = 0
  }
  try {
    str2Length = str2.split('.')[1].length
  } catch (error) {
    str2Length = 0
  }
  var step = Math.pow(10, Math.max(str1Length, str2Length))
  switch (symbol) {
    case "+":
      result = (num1 * step + num2 * step) / step
      break;
    case "-":
      result = (num1 * step - num2 * step) / step
      break;
    case "*":
      result = ((num1 * step) * (num2 * step)) / step / step
      break;
    case "/":
      result = (num1 * step) / (num2 * step)
      break;
    default:
      break;
  }
  result = isNaN(result) ? 0 : parseFloat((result * 100).toFixed(2))
  // result = result === Infinity?'...':result
  return result
}

// 30天变化趋势相关方法
const rightTime = ref<string>('')
// 获取当前时间 月日
const nowTime = moment(new Date().getTime()).format('MM-DD')
// 获取当前时间 年
const nowYearTime = moment(new Date().getTime()).format('YYYY')
// 柱状点击
const echartClick = async (val: string) => {
  value.value = 'secondC'
  timeDate.num = 0
  time.value = val
  MINUTEnum.value = ''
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
  let beginDate = nowYearTime + '-' + val + ' 00:00:00'; //进入页面获取传值的开始时间
  let endDate = nowYearTime + '-' + val + ' 23:59:59'; //进入页面传值的结束时间
  let searchInfo = {
    appName: sessionStorage.getItem('appName'),
    duration: {
      beginDate,
      endDate,
      num: 1,
      unit: 'HOUR',
    },
    realTime: false,
    indexItem: 'API_INVOKE_COUNT',
  };
  let res = await IndexQuery(searchInfo)
  let dayList = Object.values(res) || [];
  HOURdayData.value = dayList as number[]
  // 每分钟图表
  let beginDateHOUR = moment(new Date()).format(`${rightTime.value} HH:00:00`) //进入页面获取传值的开始时间
  let endDateHOUR = moment(new Date()).format(`${rightTime.value} HH:59:59`) //进入页面传值的结束时间
  let searchInfoHOUR = {
    appName: sessionStorage.getItem('appName'),
    duration: {
      beginDate: beginDateHOUR,
      endDate: endDateHOUR,
      num: 1,
      unit: 'MINUTE',
    },
    realTime: false,
    indexItem: 'API_INVOKE_COUNT',
  };
  let resHOUR = await IndexQuery(searchInfoHOUR)
  let dayListHOUR = Object.values(resHOUR) || [];
  MINUTEdayData.value = dayListHOUR as number[]
  // apiInvokerAnalysis接口交互
  let beginDateTime = moment(new Date()).format(`${rightTime.value} HH:00:00`)
  let endDateTime = moment(new Date()).format(`${rightTime.value} HH:59:59`)
  let searchInfoInvokerAnalysis = {
    appName: sessionStorage.getItem('appName'),// 应用名
    beginDateTime,// 指定开始日期：yyyy-MM-dd HH:mm:ss
    endDateTime,// 指定结束日期：yyyy-MM-dd HH:mm:ss
  };
  reactObj.list = await apiInvokerAnalysis(searchInfoInvokerAnalysis)
  reactObj.list = reactObj.list.filter((item, index) => {
    return index < 20
  })
  // 处理页面展示数据
  if (reactObj.list.length > 0) {
    foldBoxList.meanLoad = reactObj.list[0].meanLoad
    foldBoxList.peopleNum = reactObj.list[0].peopleNum
    foldBoxList.happenPageNum = reactObj.list[0].happenPageNum
    foldBoxList.pageCount = Object.entries(reactObj.list[0].pageCount).map(([value, label]) => {
      return {value, label};
    })
  }
  // 给请求回来的数据第一个加上status
  reactObj.list.forEach((item, index) => {
    item.status = index === 0
  });
  // radio交互
  let date = moment(new Date()).format(`YYYY-${val}`)
  let radio = {
    appName: sessionStorage.getItem('appName'),   // 应用名
    date,                                // 指定日期：yyyy-MM-dd
    timeSegments: [  // 时间区间, left <= x < right, 不可同时为空
      {
        "right": 1000
      }, {
        "left": 1000,
        "right": 5000
      }, {
        "left": 5000,
        "right": 10000
      }, {
        "left": 10000,
        "right": 30000
      },
      {
        "left": 30000
      }
    ],
  };
  timeDate.list = await apiTimeConsumingQuery(radio)
  timeDate.list.forEach(itme => {
    timeDate.num += itme
  })
  for (let i = 0; i < 5; i++) {
    timeNum.value[i] = amend(timeDate.list[i], timeDate.num, '/')
  }
}
// 24小时变化趋势 柱状点击
const HOURechartClick = async (val: string) => {
  let num = val.substring(0, 2)
  num = num.toString()
  let beginDate = moment(new Date()).format(`${rightTime.value || 'YYYY-MM-DD'} ${num}:00:00`) //进入页面获取传值的开始时间
  let endDate = moment(new Date()).format(`${rightTime.value || 'YYYY-MM-DD'} ${num}:59:59`) //进入页面传值的结束时间
  let searchInfo = {
    appName: sessionStorage.getItem('appName'),
    duration: {
      beginDate,
      endDate,
      num: 1,
      unit: 'MINUTE',
    },
    realTime: false,
    indexItem: 'API_INVOKE_COUNT',
  };
  let res = await IndexQuery(searchInfo)
  let dayList = Object.values(res) || [];
  MINUTEdayData.value = dayList as number[]
  MINUTEnum.value = num
  // apiInvokerAnalysis接口交互
  let beginDateTime = moment(new Date()).format(`${rightTime.value || 'YYYY-MM-DD'} ${num}:00:00`)
  let endDateTime = moment(new Date()).format(`${rightTime.value || 'YYYY-MM-DD'} ${num}:59:59`)
  let searchInfoInvokerAnalysis = {
    appName: sessionStorage.getItem('appName'),// 应用名
    beginDateTime,// 指定开始日期：yyyy-MM-dd HH:mm:ss
    endDateTime,// 指定结束日期：yyyy-MM-dd HH:mm:ss
  };
  reactObj.list = await apiInvokerAnalysis(searchInfoInvokerAnalysis)
  reactObj.list = reactObj.list.filter((item, index) => {
    return index < 20
  })
  // 处理页面展示数据
  if (reactObj.list.length > 0) {
    foldBoxList.meanLoad = reactObj.list[0].meanLoad
    foldBoxList.peopleNum = reactObj.list[0].peopleNum
    foldBoxList.happenPageNum = reactObj.list[0].happenPageNum
    foldBoxList.pageCount = Object.entries(reactObj.list[0].pageCount).map(([value, label]) => {
      return {value, label};
    })
  }
  // 给请求回来的数据第一个加上status
  reactObj.list.forEach((item, index) => {
    item.status = index === 0
  });
}
// 左下角链接点击事件
const activeClick = (item) => {
  reactObj.list.forEach(item => {
    item.status = false;
  });
  item.status = true
  // 处理对应页面展示数据
  foldBoxList.meanLoad = item.meanLoad
  foldBoxList.peopleNum = item.peopleNum
  foldBoxList.happenPageNum = item.happenPageNum
  foldBoxList.pageCount = Object.entries(item.pageCount).map(([value, label]) => {
    return {value, label};
  })
}
// 页面耗时接口封装
const getDay = (beginDate, endDate, unit, indexItem) => {
  const searchInfo = {
    appName: sessionStorage.getItem('appName'),
    duration: {
      beginDate,
      endDate,
      num: '1',
      unit,
    },
    realTime: true, // 如果要查询今天的实时数据传入true
    indexItem,
  };
  IndexQuery(searchInfo).then((res) => {
    if (res) {
      let dayList = Object.values(res) || [];
      dayData.value = dayList as number[]
    }
  }).catch((error) => {
    console.log('error', error);
  });
};
const HOURgetDay = (HourBeginDate, HourEndDate, unit, indexItem) => {
  const searchInfo = {
    appName: sessionStorage.getItem('appName'),
    duration: {
      beginDate: HourBeginDate,
      endDate: HourEndDate,
      num: '1',
      unit,
    },
    realTime: true, // 如果要查询今天的实时数据传入true
    indexItem,
  };
  IndexQuery(searchInfo).then((res) => {
    if (res) {
      let dayList = Object.values(res) || [];
      HOURdayData.value = dayList as number[]
    }
  }).catch((error) => {
    console.log('error', error);
  });
};
const MINUTEgetDay = (MinuteBeginDate, MinuteEndDate, unit, indexItem) => {
  const searchInfo = {
    appName: sessionStorage.getItem('appName'),
    duration: {
      beginDate: MinuteBeginDate,
      endDate: MinuteEndDate,
      num: '1',
      unit,
    },
    realTime: true, // 如果要查询今天的实时数据传入true
    indexItem,
  };
  IndexQuery(searchInfo).then((res) => {
    if (res) {
      let dayList = Object.values(res) || [];
      MINUTEdayData.value = dayList as number[]
    }
  }).catch((error) => {
    console.log('error', error);
  });
};
const timeRequest = (date) => {
  const searchInfo = {
    appName: sessionStorage.getItem('appName'),   // 应用名
    date,                                // 指定日期：yyyy-MM-dd
    timeSegments: [  // 时间区间, left <= x < right, 不可同时为空
      {
        "right": 1000
      }, {
        "left": 1000,
        "right": 5000
      }, {
        "left": 5000,
        "right": 10000
      }, {
        "left": 10000,
        "right": 30000
      },
      {
        "left": 30000
      }
    ],
  };
  apiTimeConsumingQuery(searchInfo).then((res) => {
    if (res) {
      timeDate.list = res
      timeDate.list.forEach(itme => {
        timeDate.num += itme
      })
      for (let i = 0; i < 5; i++) {
        timeNum.value[i] = amend(timeDate.list[i], timeDate.num, '/')
      }
    }
  }).catch((error) => {
    console.log('error', error);
  });
};
const apiInvoker = (beginDateTime, endDateTime) => {
  const searchInfo = {
    appName: sessionStorage.getItem('appName'),// 应用名
    beginDateTime,// 指定开始日期：yyyy-MM-dd HH:mm:ss
    endDateTime,// 指定结束日期：yyyy-MM-dd HH:mm:ss
  };
  apiInvokerAnalysis(searchInfo).then((res) => {
    if (res) {
      reactObj.list = res
      reactObj.list = reactObj.list.filter((item, index) => {
        return index < 20
      })
      // 处理页面展示数据
      foldBoxList.meanLoad = reactObj.list[0].meanLoad
      foldBoxList.peopleNum = reactObj.list[0].peopleNum
      foldBoxList.happenPageNum = reactObj.list[0].happenPageNum
      foldBoxList.pageCount = Object.entries(reactObj.list[0].pageCount).map(([value, label]) => {
        return {value, label};
      })
      // 给请求回来的数据第一个加上status
      reactObj.list.forEach((item, index) => {
        item.status = index === 0
      });
    }
  }).catch((error) => {
    console.log('error', error);
  });
};

const init = (beginDate, endDate, HourBeginDate, HourEndDate, MinuteBeginDate, MinuteEndDate, date, beginDateTime, endDateTime) => {
  Promise.all([
    getDay(beginDate, endDate, 'DAY', 'API_INVOKE_COUNT'),
    HOURgetDay(HourBeginDate, HourEndDate, 'HOUR', 'API_INVOKE_COUNT'),
    MINUTEgetDay(MinuteBeginDate, MinuteEndDate, 'MINUTE', 'API_INVOKE_COUNT'),
    timeRequest(date),
    apiInvoker(beginDateTime, endDateTime),
  ]);
};
onMounted(async () => {
  let beginDate = moment(new Date().getTime() - 60 * 60 * 24 * 30000).format('YYYY-MM-DD') + ' 00:00:00'; //进入页面获取传值的开始时间
  let endDate = moment(new Date()).format('YYYY-MM-DD') + ' 23:59:59'; //进入页面传值的结束时间
  let HourBeginDate = moment(new Date()).format('YYYY-MM-DD') + ' 00:00:00'; //进入页面获取传值的开始时间传值的开始时间
  let HourEndDate = moment(new Date()).format('YYYY-MM-DD') + ' 23:59:59'; //进入页面传值的结束时间
  let MinuteBeginDate = moment(new Date()).format('YYYY-MM-DD HH:00:00') //进入页面获取传值的开始时间
  let MinuteEndDate = moment(new Date()).format('YYYY-MM-DD HH:59:59') //进入页面传值的结束时间
  let date = moment(new Date()).format(`YYYY-MM-DD`)
  let beginDateTime = moment(new Date()).format(`YYYY-MM-DD HH:00:00`)
  let endDateTime = moment(new Date()).format(`YYYY-MM-DD HH:59:59`)
  init(beginDate, endDate, HourBeginDate, HourEndDate, MinuteBeginDate, MinuteEndDate, date, beginDateTime, endDateTime)
});

</script>
<style scoped lang="less">
:deep(.fold:nth-child(odd)) {
  margin: 0px 0px 14px;
  padding: 10px 5px 10px 0px;
}

:deep(.fold:nth-child(even)) {
  background-color: #f6f6f6;
  margin: 0px 0px 14px;
  padding: 10px 5px 10px 0px;
}

.whole_box {
  background: #ffffff;

  .foldBox {
    display: flex;

    .foldSpan {
      display: inline-block;
      font-size: 24px;
      color: #9d9d9d;
      margin-left: 600px;
      font-weight: bold;
    }

    .foldBoxO {
      width: 38%;

      .fold {
        display: flex;
        cursor: pointer;
        align-items: center;
      }

      .fold_BoxO {
        margin-left: 20px;
        display: block;
        overflow: hidden; //超出的文本隐藏
        text-overflow: ellipsis; //溢出用省略号显示
        max-width: 100%;
        white-space: nowrap;
      }
    }

    .foldBoxT {
      width: 62%;

      .pageBox {
        padding: 20px 50px;

        .page_o {
          font-size: 16px;
          color: #666666;
          padding-bottom: 5px;
          border-bottom: 1px solid #e8e8e8;
        }

        .page_t {
          .page_li {
            display: flex;
            justify-content: space-between;

            .page_box {
              padding-top: 15px;
              width: 350px;
              white-space: nowrap;
              text-overflow: ellipsis;
              -o-text-overflow: ellipsis;
              overflow: hidden;
            }
          }
        }
      }

      .fold {
        display: flex;
        margin: 0px 0px 30px;
        padding: 0px 50px;

        .head_fold {
          width: 230px;
          height: 112px;
          background: #e0b226;
          border-radius: 10px;
          padding: 16px;
          position: relative;

          .head_fold_o {
            font-size: 18px;
            color: #ffffff;
            position: absolute;
            top: 16px;
            left: 16px;
          }

          .head_fold_t {
            font-size: 18px;
            color: #ffffff;
            position: absolute;
            bottom: 16px;
            left: 16px;
          }

          .head_fold_s {
            position: absolute;
            right: 19px;
            top: 35px;
          }
        }

        .head_info {
          width: 230px;
          height: 112px;
          background: #ff7956;
          border-radius: 10px;
          padding: 16px;
          margin-left: 30px;
          position: relative;

          .head_info_o {
            font-size: 18px;
            color: #ffffff;
            position: absolute;
            top: 16px;
            left: 16px;
          }

          .head_info_t {
            font-size: 18px;
            color: #ffffff;
            position: absolute;
            bottom: 16px;
            left: 16px;
          }

          .head_info_s {
            position: absolute;
            right: 19px;
            top: 30px;
          }
        }

        .head_box {
          width: 230px;
          height: 112px;
          background: #2196f3;
          border-radius: 10px;
          padding: 16px;
          margin-left: 30px;
          position: relative;

          .head_box_o {
            font-size: 18px;
            color: #ffffff;
            position: absolute;
            top: 16px;
            left: 16px;
          }

          .head_box_t {
            font-size: 18px;
            color: #ffffff;
            position: absolute;
            bottom: 16px;
            left: 16px;
          }

          .head_box_s {
            position: absolute;
            right: 19px;
            top: 30px;
          }
        }
      }
    }
  }

  .timeFrame {
    padding-top: 40px;
  }

  .interface_box {
    .interface_echarts {
      display: flex;

      .trend {
        width: 38%;

        .interface_word {
          padding-left: 20px;
          padding-bottom: 20px;

          .word {
            font-size: 14px;
            color: #666666;
          }

          .word_o {
            font-size: 12px;
            color: #666666;
          }
        }
      }

      .quantitative {
        width: 62%;
        padding-left: 50px;

        .interface_o {
          padding-bottom: 20px;

          .word {
            font-size: 14px;

            color: #666666;
          }

          .word_o {
            font-size: 12px;
            color: #666666;
          }
        }
      }
    }
  }

  .head_box {
    display: flex;
    width: 100%;

    .body_box {
      width: 38%;

      .word {
        font-size: 16px;
        padding: 0 5px;
        color: #666;
      }

      .check_box {
        padding-top: 10px;

        .bottom_box {
          padding-top: 30px;
          display: flex;
          justify-content: center;

          .word_o {
            font-size: 20px;
            color: #888;
            padding-left: 20px;
          }

          .word_t {
            font-size: 12px;
            color: #999;
            padding-left: 5px;
          }
        }

        .word {
          width: 20%;
          height: 50px;
          line-height: 50px;
          text-align: center;
          font-size: 14px;
        }
      }
    }

    .echarts_box {
      width: 62%;
      padding-left: 30px;

      .word {
        font-size: 16px;
        padding-left: 5px;
        color: #666;
        font-weight: 500;
      }

      .word_o {
        font-size: 12px;
        color: #666;
      }
    }
  }
}
</style>
