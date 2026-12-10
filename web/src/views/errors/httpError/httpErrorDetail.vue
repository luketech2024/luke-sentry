<template>
  <div class="p-4">
    <BasicTable @register="registerTable">
      <template #form-custom> custom-slot </template>
      <template #action="{ record }">
        <TableAction :actions="[
          {
            label: '查看足迹',
            onClick: handleView.bind(null, record),
          },
        ]" />
      </template>
    </BasicTable>
  </div>
</template>

<script lang="ts" setup>
import { BasicTable, useTable, TableAction } from '/@/components/Table';
import { getBasicColumns, getFormConfig } from './data';
import { DetailListApi } from '/@/api/error/httpError/dayData';
import { useGo } from '/@/hooks/web/usePage';

const [registerTable] = useTable({
  title: '',
  api: DetailListApi,
  columns: getBasicColumns(),
  useSearchForm: false,
  formConfig: getFormConfig(),
  showTableSetting: false,
  tableSetting: { fullScreen: false },
  showIndexColumn: false,
  rowKey: 'id',
  actionColumn: {
    width: 80,
    title: '操作',
    dataIndex: 'action',
    slots: { customRender: 'action' },
    fixed: undefined,
  },
  pagination: { pageSize: 10 },
});

const go = useGo();
const handleView = (record: Recordable)=>{
  go('/user/behavior_detail/' + record.id);
}
</script>
