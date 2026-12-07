<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-table-page
      ref="tablePageRef"
      :items="items"
      :data-obj="dataObj"
      :btns="btns"
      @selection-change="handleSelectionChange"
    />
  </page-wrapper>
</template>
<script lang="ts" setup>
  import { getCurrentInstance } from "vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { ElMessage } from "element-plus";
  import getApiList from "./url.config";

  const { t } = useI18n();
  const { proxy } = getCurrentInstance()!;

  const dataObj = ref<null | object>(null);
  const selectedList = ref([]);

  const items = [
    { type: "select" },
    {
      prop: "userNo",
      label: t("authentication.yonghu_bianhao"),
    },
    {
      prop: "userName",
      label: t("authentication.yonghu_mingcheng"),
    },
    {
      prop: "orgName",
      label: t("authentication.jigou_xinxi"),
    },
    {
      prop: "clientIp",
      label: t("authentication.denglu_IP"),
    },
    {
      prop: "loginSuccessCount",
      label: t("authentication.denglu_chenggong_cishu"),
    },
    {
      prop: "loginFailCount",
      label: t("authentication.denglu_shibai_cishu"),
    },
    {
      prop: "loginTime",
      label: t("authentication.zuihou_denglu_shijian"),
    },
    {
      type: "button",
      btns: [{ text: "下线", click: (row) => clickOffline([row.userNo]) }],
    },
  ];
  const btns = computed(() => [
    {
      text: "下线",
      disabled: selectedList.value.length === 0,
      click: (row) => {
        const userNoArr = selectedList.value.map((item) => item.userNo);
        clickOffline(userNoArr);
      },
    },
  ]);

  async function clickOffline(arr) {
    const res = await (proxy as any)?.$http.post(getApiList.kick, { userNos: arr });
    if (res.code === "0") {
      queryData();
      ElMessage.success(res.msg);
    }
  }

  const handleSelectionChange = (val) => {
    selectedList.value = val;
  };

  const queryData = async (pageNum = 1, pageSize = 10) => {
    const res = await (proxy as any)?.$http.post(getApiList.online);

    if (res.code === "0") {
      dataObj.value = {
        data: res.data,
        total: res.total,
        pageNum,
        pageSize,
      };
    }
  };

  onMounted(() => {
    queryData();
  });
</script>

<style lang="scss" scoped>
  :deep(.kframe-page-wrapper-content) {
    box-sizing: content-box;
    padding: 18px 20px 16px 20px;
    background-color: #fff;
  }
</style>
