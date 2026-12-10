<template>
  <div class="time-charts scroll_hide">
    <div>
      <span
        class="time-charts-item mr-10px"
        v-for="(i, index) in list"
        :key="i"
        :style="`color:${computedScale(index)}`"
      >
        <div class="circle"></div>
        <span>{{ i }}</span>
      </span>
    </div>
    <div class="trace-list" id="trace-list-identify">
      <div ref="traceList"></div>
    </div>
  </div>
  <a-drawer
    title="跨度信息"
    placement="left"
    width="50%"
    :visible="showDetail"
    @close="showDetail = false"
  >
    <div class="rk-trace-detail">
      <h5 class="mb-15px">标记.</h5>
      <div class="mb-10px flex"
        ><span class="g-sm-4 grey">端点:</span
        ><span class="g-sm-8 wba">{{ currentSpan.label }}</span></div
      >
      <div class="mb-10px flex"
        ><span class="g-sm-4 grey">跨度类型:</span
        ><span class="g-sm-8 wba">{{ currentSpan.type }}</span></div
      >
      <div class="mb-10px flex"
        ><span class="g-sm-4 grey">组件:</span
        ><span class="g-sm-8 wba">{{ currentSpan.component }}</span></div
      >
      <div class="mb-10px flex"
        ><span class="g-sm-4 grey">Peer:</span
        ><span class="g-sm-8 wba">{{ currentSpan.peer || 'No Peer' }}</span></div
      >
      <div class="mb-10px flex"
        ><span class="g-sm-4 grey">失败:</span
        ><span class="g-sm-8 wba">{{ currentSpan.isError }}</span></div
      >
      <div class="mb-10px flex" v-for="i in currentSpan.tags" :key="i.key">
        <span class="g-sm-4 grey">{{ i.key }}:</span>
        <span class="g-sm-8 wba">
          {{ i.value }}
        </span>
      </div>
      <h5 class="mb-10px" v-if="currentSpan.logs" v-show="currentSpan.logs.length">日志.</h5>
      <div v-for="(i, index) in currentSpan.logs" :key="index">
        <div class="mb-10px sm"
          ><span class="mr-10">时间:</span
          ><span class="grey">{{ formatToDateTime(i.time) }}</span></div
        >
        <div class="mb-15 flex" v-for="(_i, _index) in i.data" :key="_index">
          <pre class="pl-15 mt-0 mb-0 sm oa">{{ _i.value }}</pre>
        </div>
      </div>
    </div>
  </a-drawer>
</template>
<script>
  import * as d3 from 'd3';
  // import '/@/assets/svg/issue-open-m.svg';
  import Trace from './d3-trace';
  import _ from 'lodash';
  import { formatToDateTime } from '/@/utils/dateUtil';
  export default {
    props: ['data', 'traceId'],
    data() {
      return {
        segmentId: [],
        list: [],
        currentSpan: [],
        showDetail: false,
        loading: true,
      };
    },
    watch: {
      data() {
        if (!this.data.length) {
          return;
        }
        this.loading = true;
        this.changeTree();
        this.tree.init({ label: 'TRACE_ROOT', children: this.segmentId }, this.data);
        this.tree.draw(() => {
          setTimeout(() => {
            this.loading = false;
          }, 200);
        });
      },
    },
    beforeUnmount() {
      d3.selectAll('.d3-tip').remove();
    },
    mounted() {
      this.changeTree();
      this.tree = new Trace(this.$refs.traceList, this);
      this.tree.init({ label: 'TRACE_ROOT', children: this.segmentId }, this.data);
      this.tree.draw();
      this.loading = false;
    },
    methods: {
      formatToDateTime,
      traverseTree(node, spanId, segmentId, data) {
        if (!node) {
          return;
        }
        if (node.spanId === spanId && node.segmentId === segmentId) {
          node.children.push(data);
          return;
        }
        if (node.children && node.children.length > 0) {
          node.children.forEach((nodeItem) => {
            this.traverseTree(nodeItem, spanId, segmentId, data);
          });
        }
      },
      computedScale(i) {
        // Rainbow map
        const sequentialScale = d3
          .scaleSequential()
          .domain([0, this.list.length + 1])
          .interpolator(d3.interpolateCool);
        return sequentialScale(i);
      },
      changeTree() {
        if (this.data.length === 0) {
          return [];
        }
        this.list = Array.from(new Set(this.data.map((i) => i.serviceCode)));
        this.segmentId = [];
        const segmentGroup = {};
        const segmentIdGroup = [];
        const fixSpans = [];
        const segmentHeaders = [];
        this.data.forEach((span) => {
          if (span.parentSpanId === -1) {
            segmentHeaders.push(span);
          } else {
            const index = this.data.findIndex(
              (i) => i.segmentId === span.segmentId && i.spanId === span.spanId - 1,
            );
            const fixSpanKeyContent = {
              traceId: span.traceId,
              segmentId: span.segmentId,
              spanId: span.spanId - 1,
              parentSpanId: span.spanId - 2,
            };
            if (index === -1 && !_.find(fixSpans, fixSpanKeyContent)) {
              fixSpans.push({
                ...fixSpanKeyContent,
                refs: [],
                endpointName: `VNode: ${span.segmentId}`,
                serviceCode: 'VirtualNode',
                type: `[Broken] ${span.type}`,
                peer: '',
                component: `VirtualNode: #${span.spanId - 1}`,
                isError: true,
                isBroken: true,
                layer: 'Broken',
                tags: [],
                logs: [],
              });
            }
          }
        });
        segmentHeaders.forEach((span) => {
          if (span.refs.length) {
            span.refs.forEach((ref) => {
              const index = this.data.findIndex(
                (i) => ref.parentSegmentId === i.segmentId && ref.parentSpanId === i.spanId,
              );
              if (index === -1) {
                // create a known broken node.
                const i = ref.parentSpanId;
                const fixSpanKeyContent = {
                  traceId: ref.traceId,
                  segmentId: ref.parentSegmentId,
                  spanId: i,
                  parentSpanId: i > -1 ? 0 : -1,
                };
                if (!_.find(fixSpans, fixSpanKeyContent)) {
                  fixSpans.push({
                    ...fixSpanKeyContent,
                    refs: [],
                    endpointName: `VNode: ${ref.parentSegmentId}`,
                    serviceCode: 'VirtualNode',
                    type: `[Broken] ${ref.type}`,
                    peer: '',
                    component: `VirtualNode: #${i}`,
                    isError: true,
                    isBroken: true,
                    layer: 'Broken',
                    tags: [],
                    logs: [],
                  });
                }
                // if root broken node is not exist, create a root broken node.
                if (fixSpanKeyContent.parentSpanId > -1) {
                  const fixRootSpanKeyContent = {
                    traceId: ref.traceId,
                    segmentId: ref.parentSegmentId,
                    spanId: 0,
                    parentSpanId: -1,
                  };
                  if (!_.find(fixSpans, fixRootSpanKeyContent)) {
                    fixSpans.push({
                      ...fixRootSpanKeyContent,
                      refs: [],
                      endpointName: `VNode: ${ref.parentSegmentId}`,
                      serviceCode: 'VirtualNode',
                      type: `[Broken] ${ref.type}`,
                      peer: '',
                      component: `VirtualNode: #0`,
                      isError: true,
                      isBroken: true,
                      layer: 'Broken',
                      tags: [],
                      logs: [],
                    });
                  }
                }
              }
            });
          }
        });
        [...fixSpans, ...this.data].forEach((i) => {
          i.label = i.endpointName || 'no operation name';
          i.children = [];
          if (segmentGroup[i.segmentId] === undefined) {
            segmentIdGroup.push(i.segmentId);
            segmentGroup[i.segmentId] = [];
            segmentGroup[i.segmentId].push(i);
          } else {
            segmentGroup[i.segmentId].push(i);
          }
        });
        segmentIdGroup.forEach((id) => {
          const currentSegment = segmentGroup[id].sort((a, b) => b.parentSpanId - a.parentSpanId);
          currentSegment.forEach((s) => {
            const index = currentSegment.findIndex((i) => i.spanId === s.parentSpanId);
            if (index !== -1) {
              if (
                (currentSegment[index].isBroken && currentSegment[index].parentSpanId === -1) ||
                !currentSegment[index].isBroken
              ) {
                currentSegment[index].children.push(s);
                currentSegment[index].children.sort((a, b) => a.spanId - b.spanId);
              }
            }
            if (s.isBroken) {
              const children = _.filter(this.data, (span) => {
                return _.find(span.refs, {
                  traceId: s.traceId,
                  parentSegmentId: s.segmentId,
                  parentSpanId: s.spanId,
                });
              });
              if (children.length > 0) {
                s.children.push(...children);
              }
            }
          });
          segmentGroup[id] = currentSegment[currentSegment.length - 1];
        });
        segmentIdGroup.forEach((id) => {
          segmentGroup[id].refs.forEach((ref) => {
            if (ref.traceId === this.traceId) {
              this.traverseTree(
                segmentGroup[ref.parentSegmentId],
                ref.parentSpanId,
                ref.parentSegmentId,
                segmentGroup[id],
              );
            }
          });
        });
        for (const i in segmentGroup) {
          if (segmentGroup[i].refs.length === 0) {
            this.segmentId.push(segmentGroup[i]);
          }
        }
        this.segmentId.forEach((i) => {
          this.collapse(i);
        });
      },
      collapse(d) {
        if (d.children) {
          let dur = d.endTime - d.startTime;
          d.children.forEach((i) => {
            dur -= i.endTime - i.startTime;
          });
          d.dur = dur < 0 ? 0 : dur;
          d.children.forEach((i) => this.collapse(i));
        }
      },
      handleSelectSpan(i) {
        this.currentSpan = i.data;
        this.showDetail = true;
      },
    },
  };
</script>
<style lang="less">
  .wba {
    word-break: break-all;
  }
  .g-sm-4 {
    display: block;
    width: 33.3%;
  }
  .g-sm-8 {
    display: block;
    width: 66.6%;
  }
  .grey {
    color: #a7aebb;
  }

  .time-charts {
    overflow: auto;
    padding: 10px 30px;
    position: relative;
    min-height: 150px;
  }
  .trace-node .group {
    cursor: pointer;
    fill-opacity: 0;
  }
  .trace-node-container {
    fill: rgba(0, 0, 0, 0);
    stroke-width: 5px;
    cursor: pointer;
    &:hover {
      fill: rgba(0, 0, 0, 0.05);
    }
  }
  .trace-node .node-text {
    font: 12.5px sans-serif;
    pointer-events: none;
  }
  .domain {
    display: none;
  }
  .time-charts-item {
    display: inline-flex;
    align-items: center;
    padding: 2px 8px;
    border: 1px solid;
    font-size: 11px;
    border-radius: 4px;
    cursor: pointer;

    .circle {
      display: inline-block;
      width: 10px;
      height: 10px;
      border-radius: 50%;
      border: 2px solid currentColor;
      margin-right: 5px;
    }
  }
  .trace-list {
    fill: rgba(0, 0, 0, 0);
  }
  .trace-list .trace-node rect {
    &:hover {
      fill: rgba(0, 0, 0, 0.05);
    }
  }

  .d3-tip,
  .d3-tip-grey {
    line-height: 1;
    padding: 8px;
    color: #eee;
    border-radius: 4px;
    font-size: 12px;
  }
  .d3-tip {
    background: #252a2f;
    z-index: 2000;
  }
  .d3-tip-grey {
    background: #252a2fcc;
  }

  .d3-tip-grey:after,
  .d3-tip:after {
    box-sizing: border-box;
    display: block;
    font-size: 10px;
    width: 100%;
    line-height: 0.8;
    color: #252a2f;
    content: '\25BC';
    position: absolute;
    text-align: center;
  }

  .d3-tip-grey:after {
    color: #252a2fcc;
  }
</style>
