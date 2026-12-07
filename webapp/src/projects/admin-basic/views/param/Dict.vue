<!-- 系统数据字典 -->
<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="page1"
      :title="t('param.dict.xitong_zidian')"
      remote-pagi
      :query-url="getApiList.queryDictInfoPage"
      :add-url="getApiList.addDictInfo"
      :upd-url="getApiList.updateDictInfo"
      :del-url="getApiList.deleteDictInfo"
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
      @query-callback="queryCallback"
    />
    <kui-drawer
      v-model="drawerVisible"
      size="600px"
      :title="'【' + curRow.dictName + '】字典项列表'"
    >
      <kui-page
        ref="page2"
        class="subContent"
        :title="t('param.dict.xitong_zidianxiang')"
        :is-block="false"
        remote-pagi
        :fixed-table-height="false"
        :query-url="getApiList.queryDictItemInfoPage"
        :upd-url="getApiList.updateDictItem"
        :del-url="getApiList.delDictItem"
        :form-prop="formProp2"
        :table-prop="tableProp2"
        :dialog-prop="dialogProp2"
        :trans-add-data="transData"
        :trans-del-data="transData"
        :trans-upd-data="transData"
        @query-callback="queryDictItemCallback"
      />
    </kui-drawer>
  </page-wrapper>
</template>

<script>
  import { PlusCircle, Search } from "@szkingdom.koca/icons-vue";
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import { useDictStoreWithOut } from "@szkingdom.koca/template/store/modules";
  import { h, resolveComponent } from "vue";

  import getApiList from "./url.config";
  const { t } = useI18n();
  export default {
    name: "Dict",
    data() {
      return {
        t,
        Search,
        getApiList,
        // PERMISSIONS : Object.freeze(PERMISSIONS),
        formProp: {
          "is-test": true,
          "test-suffix": "form",
          labelWidth: 68,
          // 查询项
          items: [
            {
              prop: "dictCode",
              label: t("param.dict.zidian_daima"),
              rules: [{ valid: "length[1,32]" }],
              labelWidth: 80,
            },
            {
              prop: "dictName",
              label: t("param.dict.zidian_mingcheng"),
              rules: [{ valid: "length[1,32]" }],
              labelWidth: 80,
            },
            {
              mold: "select",
              prop: "dictType",
              label: t("param.dict.zidian_leixing"),
              dict: "DICT_TYPE",
              clearable: true,
              labelWidth: 80,
            },
          ],
        },
        tableProp: {
          "is-test": true,
          // pagiProp: {
          //   layout: "total,sizes,prev,pager,next",
          // },
          // 表单展示项，新增，编辑输入项。
          items: [
            {
              prop: "dictCode",
              label: t("param.dict.zidian_daima"),
              sortable: true,
              editFlag: "1",
              required: true,
              rules: [{ valid: "length[1,32]" }],
            },
            {
              prop: "dictName",
              label: t("param.dict.zidian_mingcheng"),
              required: true,
              rules: { valid: "length[1,32]" },
            },
            {
              mold: "select",
              prop: "dictType",
              label: t("param.dict.zidian_leixing"),
              required: true,
              sortable: true,
              dict: "DICT_TYPE",
            },
            {
              mold: "select",
              prop: "maintainFlag",
              label: t("param.dict.weihu_biaozhi"),
              sortable: true,
              required: true,
              loadFilter: "1,2,3,@",
              dict: "MAINTAIN_FLAG",
            },
            {
              prop: "remark",
              label: t("param.dict.beizhu_xinxi"),
              mold: "textarea",
              maxlength: 128,
              showWordLimit: true,
              rules: { valid: "length[1,128]" },
            },
            {
              type: "button",
              fixed: "right",
              minWidth: 120,
              btns: [
                {
                  key: "viewDictItem",
                  text: "查看字典项",
                  click: this.rowClick,
                  // auth: PERMISSIONS['UserInfoMananger:add'],
                },
              ],
              // btnFilter: this.btnFilter
            },
          ],
        },
        dialogProp: {
          "is-test": true,
          // 新增 默认值
          addDefault: {
            dictType: "0",
            maintainFlag: "@",
          },
          form: {
            inline: false,
            colNum: 1,
          },
        },
        formProp2: {
          model: {
            dictCode: "",
            dictItemName: "",
            dictItem: ""
          },
          "is-test": true,
          "test-suffix": "form",
          labelWidth: 90,
          "enable-enter-search": true,
          // 查询项
          items: [
            {
              prop: "dictCode",
              label: t("param.dict.zidian_daima"),
              required: true,
              disabled: true,
              itemVisible: false,
            },
            {
              prop: "dictItemName",
              label: t("param.dict.zidian_xiang"),
              rules: [{ valid: "length[1,32]" }],
              itemVisible: false,
            },
            {
              prop: "dictItem",
              // label: t("param.dict.zidian_xiang_mingcheng"),
              size: "mini",
              rules: [{ valid: "length[1,32]" }],
              height: 28,
              placeholder: t("param.dict.zidian_xiang_huo_zidian_xiang_mingcheng"),
              events: {
                onKeyup: () => this.handleInput(),
              },
              slots: {
                suffix: () =>
                  h(resolveComponent("kui-button"), {
                    type: "text",
                    icon: Search,
                    onClick: () => this.$refs.page2.queryPage(),
                  }),
              },
            },
          ],
          btns: [
            {
              key: "query",
              type: "text",
              text: "",
            },
          ],
        },
        tableProp2: {
          "is-test": true,
          // 表单展示项，新增，编辑输入项。
          size: "small",
          border: true,
          tableProp: {
            size: "small",
            border: true,
          },
          items: [
            {
              prop: "dictItem",
              label: t("param.dict.zidian_xiang"),
              editFlag: "1",
              required: true,
              sortable: true,
              rules: [{ valid: "length[1,32]" }],
            },
            {
              prop: "dictItemName",
              label: t("param.dict.zidian_xiang_mingcheng"),
              required: true,
              rules: { valid: "length[1,32]" },
            },
            {
              mold: "number",
              prop: "dictOrd",
              label: t("param.dict.shun_xu"),
              min: 0,
              // 后端限制八位整数
              max: 99999,
              precision: 0,
              required: true,
              sortable: true,
            },
            {
              prop: "remark",
              label: t("param.dict.beizhu_xinxi"),
              mold: "textarea",
              maxlength: 128,
              showWordLimit: true,
              rules: { valid: "length[1,128]" },
            },
            {
              type: "button",
              fixed: "right",
              minWidth: 150,
              btnFilter: this.btnFilter,
            },
          ],
          btns: [
            {
              key: "itemadd",
              type: "text",
              icon: PlusCircle,
              size: "mini",
              text: t("param.dict.xinzeng_zidianxiang"),
              // auth: PERMISSIONS["Dict:itemadd"],
              click: this.addDictItem,
            },
          ],
          showPagi: true,
          pagiProp: { layout: "prev, pager, next, total" },
        },
        dialogProp2: {
          "is-test": true,
          labelWidth: 95,
          form: {
            inline: false,
            colNum: 1,
          },
          addDefault: {
            dictOrd: 0,
          }
        },
        drawerVisible: false,
        curRow: {},
      };
    },
    computed: {
      // getPermissions(){
      //   return {
      //     query: PERMISSIONS["Dict:query"],
      //     add: PERMISSIONS["Dict:add"],
      //     update: PERMISSIONS["Dict:update"],
      //     delete:PERMISSIONS["Dict:delete"]
      //   };
      // }
      dictStore() {
        return useDictStoreWithOut();
      },
    },
    mounted() {
      // this.$nextTick(() => {
      //   this.tablePage2 = this.$refs.page2.tablePage;
      //   this.formPage2 = this.$refs.page2.formPage;
      //   this.btnGrp2 = this.tablePage2.btnGrpEl;
      //   this.btnGrp2.disabledBtns("add");
      // });
    },
    methods: {
      addDictItem() {
        const { dialogPage, dialogProp, addType } = this.$refs.page2;
        dialogPage.showAddDialog((data) => {
          dialogProp.loading = true;
          this.transData(data);
          this.$http[addType](this.getApiList.addDictItem, data, {
            successMsg: t("param.dict.zidian_xiang_tianjia_chenggong"),
          })
            .then(async () => {
              dialogProp.loading = false;
              dialogPage.hideDialog();
              this.$refs.page2.queryPage();
            })
            .catch((err) => {
              console.log(err);
              dialogProp.loading = false;
            });
        });
      },
      handleInput() {
        this.$refs.page2.queryPage();
      },
      btnFilter(row, btn) {
        if (!this.curRow.maintainFlag || this.curRow.maintainFlag === "@") {
          return true;
        }
        if (btn.key === "update") {
          return this.curRow.maintainFlag === "1";
        }
        if (btn.key === "delete") {
          return this.curRow.maintainFlag === "2";
        }
        return true;
      },
      rowClick(row) {
        this.curRow = row;
        this.drawerVisible = true;
        this.formProp2.model.dictCode = row.dictCode;
        this.$refs.page2.queryPage();
        if (
          !this.curRow.maintainFlag ||
          this.curRow.maintainFlag === "@" ||
          this.curRow.maintainFlag === "3"
        ) {
          this.btnGrp2.enabledBtns("add");
        } else {
          this.btnGrp2.disabledBtns("add");
        }
      },
      async queryCallback(data) {
        this.curRow = {};
        await this.dictStore.initDict();
      },
      async queryDictItemCallback() {
        await this.dictStore.initDict();
      },
      transData(data) {
        if (data.dictItem.trim() === "") {
          this.$message.warning(t("param.dict.warning1"));
          return false;
        }
        data.dictCode = this.curRow.dictCode;
      },
    },
  };
</script>
<style lang="scss">
  .kui-layout {
    position: relative;
  }
  .DictContain {
    .page-btns {
      margin-bottom: 10px;
    }
    .page-pagi {
      margin-top: 15px;
    }
    .sub-table-wrapper {
      padding: 0px 0px 16px 16px !important;
    }
  }
  .subContent {
    .kui-header {
      position: absolute;
      right: 0px;
      border-bottom: none !important;
      margin: 0;
      z-index: 1;
      top: -8px;
      .el-form-item {
        margin-right: 0px;
        .el-form-item__content {
          justify-content: end;
        }
      }
      .el-input {
        width: 198px !important;
        .el-input__inner {
          height: 28px;
        }
      }
      .el-input__suffix {
        right: 32px !important;
      }
    }
    .form-left {
      margin-right: 0px !important;
      text-align: right;
      .kui-form.el-form--inline {
        margin: 0 auto;
      }
      .kui-form--tight.el-form--inline .el-form-item,
      .kui-form--easy.el-form--inline .el-form-item {
        margin-bottom: 11px;
        margin-top: 11px;
      }
    }
    .form-right {
      position: absolute;
      right: 10px;
      bottom: 12px;
      height: 100%;
      align-items: center !important;
      .el-button--text {
        color: #8e9095;
        padding: 7px 0px 7px 0;
      }
      .el-button-mini {
        padding: 7px 0px;
      }
    }
    .kui-table-btns {
      margin: 10px 0px;
      height: 32px;
      .kui-button {
        color: #111111;
        & > i {
          color: var(--kui-color-primary);
          font-size: 14px;
        }
      }
    }
  }
</style>
