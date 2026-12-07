<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-layout is-block aside-width="232">
      <template #aside>
        <kui-input
          v-model="filterVal"
          width="100%"
          :placeholder="t('demo.layout3.shuru_guanjianzi_guolv')"
        >
          <template #append><kui-button :icon="Search" /></template>
        </kui-input>
        <kui-tree
          ref="treeRef"
          style="margin-top: 12px"
          :loading="loading"
          :data="data"
          :label-width="160"
          :props="{ label: 'orgName' }"
          value-key="orgCode"
          label-key="orgName"
          node-key="orgCode"
          :filter-node-method="filterNode"
          @node-click="nodeClick"
        />
      </template>
      <div>
        <kui-table-page
          ref="tablePageRef"
          :table-height="tableHeight"
          :loading="tableLoading"
          :items="tableItems"
          :btns="tableBtns"
          :data-obj="dataObj"
        />
      </div>
    </kui-layout>
  </page-wrapper>
</template>
<script>
  import { Edit, Plus, Search } from "@szkingdom.koca/icons-vue";
  import { useI18n, usePageContext } from "@szkingdom.koca/template/hooks";

  import getApiList from "../utils/url.config";

  const { t } = useI18n();

  export default {
    name: "TreeTable",
    data() {
      return {
        // PERMISSIONS: Object.freeze(PERMISSIONS),
        Search,
        Plus,
        Edit,
        t,
        getApiList,
        filterVal: "",
        loading: false,
        tableLoading: false,
        data: [],
        dataObj: {},
        tableBtns: [{ text: t("demo.layout3.xin_zeng"), click: this.addClick }],
        tableItems: [
          {
            prop: "orgCode",
            label: t("demo.layout3.jigou_daima"),
          },
          {
            prop: "orgName",
            label: t("demo.layout3.jigou_mingcheng"),
          },
          {
            prop: "parentOrg",
            label: t("demo.layout3.fuji_jigou"),
          },
          {
            prop: "remark",
            label: t("demo.layout3.bei_zhu"),
          },
          {
            prop: "orgName",
            label: t("demo.layout3.jigou_mingcheng"),
          },
          {
            prop: "parentOrg",
            label: t("demo.layout3.fuji_jigou"),
          },
          {
            prop: "remark",
            label: t("demo.layout3.bei_zhu"),
          },
          {
            prop: "orgName",
            label: t("demo.layout3.jigou_mingcheng"),
          },
          {
            prop: "parentOrg",
            label: t("demo.layout3.fuji_jigou"),
          },
          {
            prop: "remark",
            label: t("demo.layout3.bei_zhu"),
          },
          {
            prop: "orgName",
            label: t("demo.layout3.jigou_mingcheng"),
          },
          {
            prop: "parentOrg",
            label: t("demo.layout3.fuji_jigou"),
          },
          {
            prop: "remark",
            label: t("demo.layout3.bei_zhu"),
          },
          {
            type: "button",
            width: "120px",
            btns: [
              {
                text: t("demo.layout3.bian_ji"),
                click: this.editTableItem,
                // auth: PERMISSIONS['OnlineUser:offline-force'],
              },
            ],
          },
        ],
        editFlag: false,
        curNode: null,
        showEditBtn: true,
      };
    },
    computed: {
      tableHeight() {
        const { contentHeight } = usePageContext();
        return contentHeight.value - 132;
      },
      // getPermissions(){
      //   return {
      //     query: PERMISSIONS["Dict:query"],
      //     add: PERMISSIONS["Dict:add"],
      //     update: PERMISSIONS["Dict:update"],
      //   };
      // }
    },
    watch: {
      filterVal(val) {
        this.$refs.treeRef.filter(val);
      },
    },
    created() {},
    mounted() {
      this.$nextTick(() => {
        this.queryTreeData();
      });
    },
    methods: {
      async queryTreeData(orgCode) {
        this.filterVal = "";
        this.loading = true;
        const res = await this.$http.post(this.getApiList.queryOrgTreeUrl, {});
        this.loading = false;
        if (Array.isArray(res.data)) {
          const curOrgCode = orgCode || res.data[0].orgCode;
          this.data = res.data;
          this.$nextTick(() => {
            this.$refs.treeRef.setCurrentKey(curOrgCode);
            this.curNode = this.$refs.treeRef.getCurrentNode();
            this.getTableData(this.curNode);
          });
        }
      },
      getTableData(data) {
        if (data.orgCode) {
          this.tableLoading = true;
          this.$http.post(this.getApiList.queryOrgDetail, { orgCode: data.orgCode }).then((res) => {
            this.tableLoading = false;
            this.dataObj = { data: [res.data], total: 1, pageNum: 1, pageSize: 5 };
          });
        }
      },
      filterNode(value, data) {
        if (!value) return true;
        return data.orgName.indexOf(value) !== -1;
      },
      addSonItem(data) {
        this.editFlag = false;
        this.showEditBtn = false;
        this.fieldTitle = `${t("demo.layout2.ji_gou")}【${data.orgName}】-${t(
          "user.org.tianjia_zijigou",
        )}`;
        this.$refs.formRef.resetFields();
        this.$refs.formRef.enabledFields([
          "orgCode",
          "orgStatus",
          "orgType",
          "orgName",
          "orgFullName",
          "address",
          "zipCode",
          "tel",
          "remark",
        ]);
        this.model.parentOrg = data.orgCode;
      },
      goOrgEdit() {
        this.editFlag = true;
        this.showEditBtn = false;
        this.fieldTitle = `${t("demo.layout2.ji_gou")}【${this.curNode.orgName}】${t(
          "user.org.xin_xi",
        )}-${t("demo.layout2.xiu_gai")}`;
        this.$refs.formRef.enabledFields([
          "orgStatus",
          "orgType",
          "orgName",
          "orgFullName",
          "address",
          "zipCode",
          "tel",
          "remark",
        ]);
      },
      nodeClick(data) {
        this.curNode = data;
        this.getTableData(data);
      },
      addClick() {
        console.log("新增");
      },
      editTableItem(row) {
        console.log("编辑", row);
      },
    },
  };
</script>
