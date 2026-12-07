<template>
  <page-wrapper fixedHeight contentFullHeight>
    <div class="online-wrap">
      <kui-field ref="filterPanelRef" is-block>
        <kui-form-page
          :model="queryModel"
          :items="queryItems"
          :auth="getPermissions"
          @query="queryCallback"
        />
      </kui-field>
      <kui-field ref="wrapRef" is-block>
        <kui-table-page
          ref="tablePage"
          :loading="loading"
          :items="tableItems"
          :btns="btns"
          @query-page="queryPage"
          @select="selectRow"
          @size-change="sizeChange"
          @current-hange="sizeChange"
        />
      </kui-field>
    </div>
  </page-wrapper>
</template>
<script lang="ts" setup name="OnlineUser">
  import { Delete } from "@szkingdom.koca/icons-vue";
  import { useTableScroll } from "@szkingdom.koca/template/hooks";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { dateFormat } from "@szkingdom.koca/template/utils/date";
  import { computed, getCurrentInstance, nextTick, onMounted, reactive, ref, unref } from "vue";

  import getApiUserList from "./url.config";

  const { t } = useI18n();
  const { proxy } = getCurrentInstance()!;

  const tablePage = ref();
  const loading = ref(false);
  const pageSize = ref(10);
  const total = ref(0);
  const totalData = ref<any[]>([]);
  const selectData = ref<any[]>([]);
  const filterPanelRef = ref(null);
  const wrapRef = ref<null | HTMLElement>(null);
  const queryModel = reactive({
    userNo: "",
    userName: "",
  });
  const queryItems = [
    {
      mold: "input",
      prop: "userNo",
      labelWidth: 70,
      label: t("setting.onlineUser.renyuan_bianhao"),
      maxlength: 64,
    },
    {
      mold: "input",
      prop: "userName",
      labelWidth: 70,
      label: t("setting.onlineUser.renyuan_mingcheng"),
      maxlength: 64,
    },
  ];
  const tableItems = [
    { type: "select" },
    {
      prop: "userNo",
      label: t("setting.onlineUser.renyuan_bianhao"),
    },
    {
      prop: "userName",
      label: t("setting.onlineUser.renyuan_mingcheng"),
    },
    {
      prop: "orgCode",
      label: t("setting.onlineUser.jigou_daima"),
    },
    {
      prop: "orgName",
      label: t("setting.onlineUser.jigou_mingcheng"),
    },
    {
      prop: "loginTime",
      label: t("setting.onlineUser.denglu_shijian"),
      width: "210px",
      formatter: formatterDatetime,
    },
    {
      type: "button",
      width: "120px",
      btns: [
        {
          text: t("setting.onlineUser.qiangzhi_xiaxian"),
          click: editTable,
          // auth: PERMISSIONS['OnlineUser:offline-force'],
        },
      ],
    },
  ];
  const apiList = computed(() => getApiUserList);
  const btns = computed(() => [
    {
      text: t("setting.onlineUser.piliang_xiaxian"),
      disabled: !selectData.value.length,
      icon: Delete,
      click: batchTable,
      // auth: PERMISSIONS['OnlineUser:offline'],
      type: null,
    },
    {
      text: `${t("setting.onlineUser.gong")}
      ${total.value}${t("setting.onlineUser.wei")}
      ${t("setting.onlineUser.zaixian_yonghu")}`,
      type: "text",
      color: "#111111",
    },
  ]);
  const getPermissions = computed(() => ({
    // query: PERMISSIONS['OnlineUser:query'],
  }));
  useTableScroll(tablePage, unref(wrapRef)?.$el);
  onMounted(() => {
    getData();
  });
  // 获取表格数据
  async function getData(num = 1, size = 10) {
    // loading.value = true;
    const { data, total: _total } = await proxy!.$http.post(apiList.value.getUser, {
      pageNum: num,
      pageSize: size,
      ...queryModel,
    });

    total.value = _total!;
    totalData.value = data;
    selectData.value = [];
    tablePage.value.loadData(data, total, num, size);
    loading.value = false;
  }
  // 查询按钮，前端分页
  function queryCallback() {
    const { userNo, userName } = queryModel;
    const number = userNo.trim();
    const name = userName.trim();
    const filter = totalData.value.filter((item) => {
      if (number && !name) {
        return item.userNo.includes(number);
      } else if (!number && name) {
        return item.userName.includes(name);
      } else if (number && name) {
        return item.userNo.includes(number) && item.userName.includes(name);
      }
    });
    if (number || name) {
      total.value = filter.length;
      tablePage.value.loadData(filter, filter.length, 1, pageSize.value);
    } else {
      getData(1, pageSize.value);
    }
    selectData.value = [];
  }
  // 批量下线按钮
  function batchTable() {
    const data = tablePage.value.tableEl.getSelectionRows();
    const tips: any[] = [];
    const userNos: any[] = [];

    data.forEach((item) => {
      tips.push(item.userNo);
      userNos.push(item.userNo);
    });
    if (!tips.length) {
      proxy?.$message({
        type: "warning",
        message: t("setting.onlineUser.xiaxian_yonghu"),
      });
      return;
    }
    confirm(tips, userNos);
  }
  // 强制下线按钮
  function editTable(row) {
    confirm([row.userNo], [row.userNo]);
  }
  function confirm(tips, userNos) {
    const title: any = t("setting.onlineUser.piliang_xiaxian");
    const cancelText: any = t("setting.onlineUser.quexiao");
    const confirmText: any = t("setting.onlineUser.queding");
    proxy
      ?.$confirm(`${t("setting.onlineUser.shifou_xiaxian")}[${tips.join("、")}]?`, title, {
        confirmButtonText: confirmText,
        cancelButtonText: cancelText,
        type: "warning",
      })
      .then(() => {
        save(apiList.value.updateUser, { userNos }, "");
      })
      .catch(() => {});
  }
  // 保存数据
  async function save(url, param, message) {
    await proxy?.$http.post(url, param, {
      successMsg: message || t("setting.onlineUser.xiaxian_chenggong"),
    });
    getData(1, pageSize.value);
  }
  // 分页查询
  function queryPage(num, size) {
    pageSize.value = size;
    getData(num, size);
  }
  function selectRow() {
    nextTick(() => {
      selectData.value = tablePage.value.tableEl.getSelectionRows();
    });
  }
  function sizeChange(num, size) {
    console.log(num);
    pageSize.value = size;
    selectData.value = [];
  }
  // 日期时间格式化
  function formatterDatetime(row) {
    let val = row.loginTime;
    if (!val || val === undefined) {
      return "";
    }
    if ((val.indexOf("-") === -1 || val.indexOf("/") === -1) && val.length === 15) {
      val =
        val.substring(0, 4) +
        "/" +
        val.substring(4, 6) +
        "/" +
        val.substring(6, 11) +
        ":" +
        val.substring(11, 13) +
        ":" +
        val.substring(13, 15);
    }
    const re = dateFormat(val, t("setting.onlineUser.riqi_geshi"));
    return re;
  }
</script>
