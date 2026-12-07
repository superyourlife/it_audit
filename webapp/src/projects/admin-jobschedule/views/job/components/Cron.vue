<template>
  <div>
    <kui-divider content-position="left">Cron表达式预览</kui-divider>
    <div class="cn-bar">
        {{ cronValue }}
      </div>
    <kui-table size="small" :data="tableData" :items="tableItems"></kui-table>
    <kui-divider content-position="left">Cron表达式设置</kui-divider>
    <kui-tabs v-model="activeName" :panes="panes">
      <template #s>
        <second-and-minute v-model="sValue" mode="second" />
      </template>
      <template #m>
        <second-and-minute v-model="mValue" mode="minute" />
      </template>
      <template #h>
        <second-and-minute v-model="hValue" mode="hour" />
      </template>
      <template #d>
        <day v-model="dValue" label="日" />
      </template>
      <template #month>
        <second-and-minute v-model="monthValue" mode="month" />
      </template>
      <template #week>
        <week v-model="weekValue" label="周" />
      </template>
      <template #year>
        <year v-model="yearValue" label="年"></year>
      </template>
    </kui-tabs>
  </div>
</template>
<script setup name="Cron" lang="ts">
  import { ref } from "vue";
  import SecondAndMinute from "./cron/SecondAndMinute.vue";
  import Day from "./cron/Day.vue";
  import Week from "./cron/Week.vue";
  import Year from "./cron/Year.vue";
  import { useCronValue } from './cron/useModeModel';

  const activeName = ref("s");
  const model = defineModel()
  const { 
    cronValue, 
    resetCron, 
    tableData, 
    setData,
    sValue,
    mValue,
    hValue,
    dValue,
    monthValue,
    weekValue,
    yearValue,
  } = useCronValue(model)
  const tableItems = [
    {
      prop: "sVal",
      label: "秒",
    },
    {
      prop: "mVal",
      label: "分钟",
    },
    {
      prop: "hVal",
      label: "时",
    },
    {
      prop: "dVal",
      label: "日",
    },
    {
      prop: "monthVal",
      label: "月",
    },
    {
      prop: "weekVal",
      label: "周",
    },
    {
      prop: "yearVal",
      label: "年",
    },
    {
      type: "button",
      btns: [
        {
          text: "重置",
          type: "text",
          click: resetCron,
        },
      ],
    },
  ];
  const panes = [
    {
      name: "s",
      label: "秒",
    },
    {
      name: "m",
      label: "分钟",
    },
    {
      name: "h",
      label: "时",
    },
    {
      name: "d",
      label: "日",
    },
    {
      name: "month",
      label: "月",
    },
    {
      name: "week",
      label: "周",
    },
    {
      name: "year",
      label: "年",
    },
  ];
  //
  
  defineExpose({
    setData,
  });

  

  

  
  
</script>

<style lang="scss" scoped>
  .cron-preview{
    background: linear-gradient( 180deg, #FFFFFF 0%, #FBFCFE 100%);
    border-radius: 2px;
    border: 1px solid #F2F3F4;
    padding: 12px;
    position: relative;
    .preview-txt{
      color: var(--kui-color-info-l8);
      font-size: 16px;
      margin-bottom: 8px;
    }
    
  }
  .cn-bar{
    font-size: 16px;
    color: var(--kui-color-warning);
    margin-bottom: 12px;
    font-weight: bold;
  }
  .cron {
    text-align: left;
    padding: 10px;
    // background: #fff;
    background: none;
    border: 1px solid #dcdfe6;
    box-shadow: 0 2px 4px 0 rgba(0, 0, 0, 0.12), 0 0 6px 0 rgba(0, 0, 0, 0.04);
    .el-divider__text.is-left {
      left: 10px;
    }
    .el-divider__text {
      padding: 0 10px;
    }
    .el-checkbox__label {
      width: 30px;
    }
  }
</style>
