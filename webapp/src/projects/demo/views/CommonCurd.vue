<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="pageRef"
      :title="t('demo.layout.yemian_biaoti')"
      remote-pagi
      :query-url="queryTableData"
      :add-url="addTableItem"
      :upd-url="updateTableItem"
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
      :auth="getPermissions"
    />
    <kui-drawer
      ref="drawerRef"
      v-model="drawerVisible"
      :title="drawerTitle"
      :btns="drawerBtns"
      :size="380"
    >
      this is drawer content!
    </kui-drawer>
  </page-wrapper>
</template>

<script>
  import { useI18n } from "@szkingdom.koca/template/hooks";

  import { PERMISSIONS } from "../utils/permissions";
  import getApiList from "../utils/url.config";

  const { t } = useI18n();

  export default {
    name: "CommonCurd",
    data() {
      return {
        PERMISSIONS: Object.freeze(PERMISSIONS),
        getApiList,
        t,
        queryTableData: "",
        addTableItem: "",
        updateTableItem: "",
        formProp: {
          "is-test": true,
          "test-suffix": "form",
          labelWidth: 70,
          items: [
            {
              prop: "roleNo",
              label: t("demo.layout.suoshu_jigou"),
              rules: { valid: "num[1,8]" },
              labelWidth: 70,
            },
            {
              prop: "parentOrg",
              label: t("demo.layout.gonghao"),
              rules: [{ valid: "chEnNum[1,32]" }],
              labelWidth: 70,
            },
          ],
        },
        tableProp: {
          "is-test": true,
          items: [
            {
              prop: "roleName",
              label: t("demo.layout.chengyuan"),
              sortable: true,
              required: true,
              editFlag: "1",
              minWidth: 120,
              labelWidth: 108,
            },
            {
              prop: "roleNo",
              label: t("demo.layout.gonghao"),
              required: true,
              minWidth: 120,
              // itemWidth: "280px",
              labelWidth: 108,
            },
            {
              mold: "select",
              prop: "roleStatus",
              label: t("demo.layout.zhanghao_zhuangtai"),
              required: true,
              minWidth: 120,
              labelWidth: 108,
              badgeObj: {
                0: { status: "success", text: "正常" },
                1: { status: "warning", text: "冻结" },
                2: { status: "danger", text: "注销" },
                3: { status: "warning", text: "锁定" },
              },
              dict: "ROLE_STATUS",
            },
            {
              mold: "date",
              prop: "createDate",
              label: t("demo.layout.kaihu_riqi"),
              minWidth: 120,
              // itemWidth: "280px",
              labelWidth: 108,
            },
            {
              prop: "parentOrg",
              label: t("demo.layout.suoshu_jigou"),
              minWidth: 200,
              labelWidth: 108,
              maxlength: 64,
            },
            {
              prop: "remark",
              label: t("demo.layout.beizhu"),
              minWidth: 200,
              mold: "textarea",
              colspan: 2,
              // itemWidth: "280px",
              labelWidth: 108,
              maxlength: 64,
              showWordLimit: true,
              rules: { valid: "length[1,64]" },
            },
            {
              type: "button",
              fixed: "left",
              minWidth: 240,
              btns: [
                {
                  key: "update",
                  text: t("demo.layout.xiugai_chengyuan"),
                },
                {
                  key: "menuAuth",
                  text: t("demo.layout.caidan_quanxian"),
                  click: this.showDrawer,
                },
                {
                  key: "lockPwd",
                  text: t("demo.layout.mima_suoding"),
                  click: this.clickBtn,
                  auth: PERMISSIONS["CommonCurdDemo:lockPwd"],
                },
                {
                  key: "resetPwd",
                  text: t("demo.layout.mima_chongzhi"),
                  click: this.clickBtn,
                  auth: PERMISSIONS["CommonCurdDemo:resetPwd"],
                },
              ],
            },
          ],
        },
        dialogProp: {
          "is-test": true,
          "btn-close-test-id": "close-dialog",
          width: 750,
          addDefault: {
            roleType: "1",
            roleStatus: "0",
          },
        },
        drawerVisible: false,
        drawerTitle: "",
        drawerBtns: [
          {
            key: "cancel",
            text: t("demo.layout.qu_xiao"),
            type: "default",
            click: this.cancelDrawer,
            "is-test": true,
            "test-id": "cancel-drawer",
          },
          {
            key: "ok",
            text: t("demo.layout.que_ren"),
            click: this.okDrawer,
            "is-test": true,
            "test-id": "ok-drawer",
          },
        ],
      };
    },
    computed: {
      contentHeight() {
        return unref(usePageContext().contentHeight);
      },
      getPermissions() {
        return {
          query: PERMISSIONS["CommonCurdDemo:query"],
          add: PERMISSIONS["CommonCurdDemo:add"],
          update: PERMISSIONS["CommonCurdDemo:update"],
        };
      },
    },
    created() {
      this.queryTableData = this.getApiList.queryRoleInfo;
      this.addTableItem = this.getApiList.addRoleInfo;
      this.updateTableItem = this.getApiList.updateRoleInfo;
      // this.querySystem();
    },
    methods: {
      // async querySystem() {
      //   const { data } = await this.$http.get(getApiList.test, {});
      //   console.log('xxxx', data);
      // },
      clickBtn(row) {
        console.log(row);
      },
      showDrawer(row) {
        this.drawerVisible = true;
        this.drawerTitle = `This is drawer title of [${row.roleName}]`;
      },
      okDrawer() {
        // ...do someting
        this.cancelDrawer();
      },
      cancelDrawer() {
        this.drawerVisible = false;
      },
    },
  };
</script>
