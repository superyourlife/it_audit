<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-field is-block height="100%">
      <kui-tabs v-model="activePanName" :panes="panes">
        <template #first>
          <kui-page
            ref="rolePage"
            :title="t('user.role.juese_xinxi')"
            :is-block="false"
            remote-pagi
            :query-url="queryRoleInfo"
            :add-url="addRoleInfo"
            :upd-url="updateRoleInfo"
            :form-prop="formProp"
            :table-prop="tableProp"
            :dialog-prop="dialogProp"
            :auth="getPermissions"
            @selection-change="handleSelectionChange"
          />
        </template>
        <template #second>
          <kui-collapse>
            <kui-collapse-item
              v-for="item in collapseData"
              :key="item.userNo"
              :title="item.userName"
            >
              <kui-sform :model="item" :inline="true" label-suffix=":" :items="sformItems" />
            </kui-collapse-item>
          </kui-collapse>
        </template>
      </kui-tabs>
    </kui-field>
  </page-wrapper>
</template>
<script>
  import { useI18n } from "@szkingdom.koca/template/hooks";

  import getApiList from "../utils/url.config";

  const { t } = useI18n();
  const PANS_LIST = [
    { name: "first", label: "角色管理" },
    { name: "second", label: "人员信息" },
  ];

  export default {
    name: "TabsPage",
    data() {
      return {
        t,
        getApiList,
        activePanName: "first",
        panes: PANS_LIST,
        updateRoleInfo: "",
        queryRoleInfo: "",
        addRoleInfo: "",
        formProp: {
          labelWidth: 70,
          items: [
            {
              prop: "roleNo",
              label: t("user.role.juese_bianhao"),
              rules: { valid: "num[1,8]" },
              labelWidth: 70,
            },
            {
              prop: "roleName",
              label: t("user.role.juese_mingcheng"),
              rules: [{ valid: "chEnNum[1,32]" }],
              labelWidth: 70,
            },
            {
              prop: "roleStatus",
              mold: "select",
              label: t("user.role.juese_zhuangtai"),
              labelWidth: 70,
              dict: "USER_STATUS",
            },
          ],
        },
        tableProp: {
          exportTable: true,
          tableProp: {
            exportUrl: "admin/export",
            rowKey: "userCode",
            exportFileName: "导出文件",
            bexRequestParam: {
              serviceName: "admin",
              apiUrl: "/api/queryUserInfoList",
              param: {},
            },
          },
          btns: [
            {
              key: "batchHandle",
              text: t("demo.layout4.piliang_chuli"),
              disabled: true,
              click: () => ({}),
            },
          ],
          items: [
            { type: "select" },
            {
              prop: "roleNo",
              label: t("user.role.juese_bianhao"),
              sortable: true,
              required: true,
              editFlag: "1",
              minWidth: 120,
              labelWidth: 108,
              // itemWidth: "280px",
              rules: { valid: "num[1,8]" },
            },
            {
              prop: "roleName",
              label: t("user.role.juese_mingcheng"),
              required: true,
              minWidth: 120,
              // itemWidth: "280px",
              labelWidth: 108,
              rules: [{ valid: "chEnNum[1,32]" }],
            },
            {
              mold: "select",
              prop: "roleType",
              label: t("user.role.juese_leixing"),
              required: true,
              minWidth: 120,
              // itemWidth: "280px",
              labelWidth: 108,
              dict: "ROLE_TYPE",
            },
            {
              mold: "select",
              prop: "roleStatus",
              label: t("user.role.juese_zhuangtai"),
              required: true,
              sortable: true,
              minWidth: 120,
              // itemWidth: "280px",
              labelWidth: 108,
              dict: "ROLE_STATUS",
            },
            {
              prop: "remark",
              label: t("user.role.beizhu_xinxi"),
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
              minWidth: 200,
              btns: [
                {
                  key: "menuAuth",
                  text: t("user.role.caidan_quanxian"),
                  click: this.showRoleAuth,
                  // auth: PERMISSIONS['RoleInfoManager:menuAuth'],
                },
                {
                  key: "roleUser",
                  text: t("user.role.juese_renyuan"),
                  click: this.showRoleUser,
                  // auth: PERMISSIONS['RoleInfoManager:roleUser'],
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
        multipleSelection: [],
        activeCollapse: [],
        collapseData: [],
        sformItems: [
          { prop: "userName", label: t("demo.layout4.yonghuming") },
          { prop: "email", label: t("demo.layout4.youxiang") },
          {
            prop: "userStatus",
            label: t("demo.layout4.zhuangtai"),
            options: [
              { value: 1, label: t("demo.layout4.dongjie") },
              { value: 0, label: t("demo.layout4.zhengchang") },
            ],
          },
          { prop: "createDate", label: t("demo.layout4.chuangjian_riqi") },
        ],
      };
    },
    created() {
      this.updateRoleInfo = this.getApiList.updateRoleInfo;
      this.queryRoleInfo = this.getApiList.queryRoleInfo;
      this.addRoleInfo = this.getApiList.addRoleInfo;
      this.queryRoleUserInfo = this.getApiList.queryRoleUserInfo;
      this.saveRoleUserInfo = this.getApiList.saveRoleUserInfo;
    },
    mounted() {
      this.$nextTick(() => {
        this.queryCollapseData();
      });
    },
    methods: {
      handleSelectionChange(val) {
        this.multipleSelection = val;
        // 批量处理按钮，表格没选中时候disabled，此处设置key=='batchHandle'值查找
        this.tableProp.btns = this.tableProp.btns.map((item) => {
          if (item.key === "batchHandle") {
            return { ...item, disabled: val.length === 0 };
          }
          return item;
        });
        // dosomething...
        console.log(val);
      },
      async queryCollapseData() {
        this.filterVal = "";
        this.loading = true;
        const res = await this.$http.post(this.getApiList.queryUserInfoAll, {});
        this.collapseData = res.data;
      },
    },
  };
</script>
