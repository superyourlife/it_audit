<template>
  <page-wrapper fixedHeight contentFullHeight contentBackground>
    <kui-layout is-block>
      <template #header>
        <kui-alert
          title="定高场景使用"
          show-icon
          type="warning"
          description="单独使用table时，如何使表格固定高度撑满页面剩余高度"
        />
      </template>
      <kui-table-page
        ref="page"
        :btns="btns"
        :items="items"
        :data-obj="dataObj"
        :table-prop="tableProp"
        export-table
      />
    </kui-layout>
  </page-wrapper>
</template>

<script lang="ts" setup name="FixedHeight">
  import { useGo, useTableScroll } from "@szkingdom.koca/template/hooks";
  import { ref } from "vue";
  const btns = [
    {
      text: "其他按钮",
    },
  ];
  const page = ref("");

  // onMounted(() =>{
  //   useTableScroll(page )

  // })
  useTableScroll(page);
  const tableProp = {
    stripe: true,
    border: false,
  };
  const dataObj = {
    data: [
      {
        userCode: "11000001",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000002",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "2",
      },
      {
        userCode: "11000003",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "1",
      },
      {
        userCode: "11000004",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "default",
      },
      {
        userCode: "11000005",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000006",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000007",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000008",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000009",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000010",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000011",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000012",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000013",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000014",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000015",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000016",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000017",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000018",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000019",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "0",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
      {
        userCode: "11000020",
        userName: "张XXX",
        idType: "00",
        idCode: "123456789123456789123123",
        sex: "1",
        address: "深圳市南山区高新南五道金证科技大楼8楼证券软件总部",
        userState: "0",
      },
    ],
  };
  useGo();

  const items = [
    {
      type: "select",
    },
    {
      prop: "userCode",
      label: "用户代码",
      sortable: true,
      minWidth: 120,
      precision: 3,
    },
    {
      prop: "userState",
      label: "用户状态",
      width: 120,
      badgeObj: {
        "0": { status: "success", text: "正常" },
        "1": { status: "warning", text: "冻结" },
        "2": { status: "danger", text: "注销" },
        default: { status: "info", text: "其他" }, // 没有找到匹配值时的默认值
      },
    },
    {
      prop: "userName",
      label: "用户姓名",
      width: 120,
    },
    {
      prop: "idType",
      label: "证件类型",
      options: [{ value: "00", label: "身份证" }],
      width: 100,
    },
    {
      prop: "idCode",
      label: "证件号码",
      width: 250,
    },
    {
      prop: "sex",
      label: "性别",
      options: [
        { value: "0", label: "男" },
        { value: "1", label: "女" },
      ],
      width: 100,
      filterable: true,
    },
    {
      prop: "address",
      label: "地址",
      width: 400,
    },
    {
      type: "button",
      width: 200,
      fixed: "right",
      btns: [
        {
          text: "按钮1",
        },
        {
          text: "按钮2",
        },
      ],
    },
  ];
</script>
