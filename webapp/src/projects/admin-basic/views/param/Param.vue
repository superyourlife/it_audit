<!-- 系统参数管理 -->
<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="page"
      :title="t('param.param.xitong_canshu')"
      :height="contentHeight"
      :query-url="getApiList.queryParamInfoPage"
      :add-url="getApiList.addParamInfo"
      :upd-url="getApiList.updateParamInfo"
      remote-pagi
      :form-prop="formProp"
      :table-prop="tableProp"
      :dialog-prop="dialogProp"
      :auth="getPermissions"
      @query-callback="searchCallback"
    >
      <template #parCode="{row}">
        <kui-text v-if="searchParCode" mark>{{ searchParCode }}</kui-text>
        <span v-else="searchParCode" >{{ row.parCode }}</span>
      </template>
      <template #parName="{row}">
        <span>{{ row.parName.substring(0, row.parName.indexOf(searchParName)) }}</span>
        <kui-text mark>{{ searchParName }}</kui-text>
        <span>{{ row.parName.substring(row.parName.indexOf(searchParName) + searchParName.length) }}</span>
      </template>
  </kui-page>
  </page-wrapper>
</template>
<script>
  import { useI18n, usePageContext } from "@szkingdom.koca/template/hooks";

  import getApiList from "./url.config";
  const { t } = useI18n();
  export default {
    name: "Param",
    data() {
      return {
        getApiList,
        t,
        //PERMISSIONS: Object.freeze(PERMISSIONS),
        formProp: {
          "is-test": true,
          "test-suffix": "form",
          labelWidth: 68,
          // 查询项
          items: [
            {
              prop: "parCode",
              label: t("param.param.canshu_daima"),
              rules: { valid: "length[1,32]" },
              labelWidth: 70,
            },
            {
              prop: "parName",
              label: t("param.param.canshu_mingcheng"),
              rules: { valid: "length[1,64]" },
              labelWidth: 70,
            },
            {
              mold: "select",
              prop: "parType",
              clearable: true,
              label: t("param.param.canshu_leixing"),
              dict: "PAR_TYPE",
              labelWidth: 70,
            },
            {
              mold: "select",
              prop: "parTypeSub",
              label: t("param.param.canshu_xiaolei"),
              clearable: true,
              dict: "PAR_TYPE_SUB",
              labelWidth: 70,
            },
          ],
        },
        tableProp: {
          "is-test": true,
          // 表单展示项，新增，编辑输入项。
          items: [
            {
              prop: "parCode",
              label: t("param.param.canshu_daima"),
              sortable: true,
              required: true,
              editFlag: "1",
              rules: { valid: "numEn_[1,32]" },
            },
            {
              prop: "parName",
              label: t("param.param.canshu_mingcheng"),
              required: true,
              rules: { valid: "length[1,64]" },
            },
            {
              prop: "parVal",
              label: t("param.param.canshu_zhi"),
              required: true,
              rules: { valid: "length[1,64]" },
            },
            {
              prop: "parType",
              label: t("param.param.canshu_leixing"),
              sortable: true,
              dict: "PAR_TYPE",
              mold: "select",
              renderType: 'tag',
              required: true,
            },
            {
              prop: "parTypeSub",
              label: t("param.param.canshu_xiaolei"),
              dict: "PAR_TYPE_SUB",
              mold: "select",
              required: true,
            },
            {
              prop: "maintainFlag",
              label: t("param.param.weihu_biaozhi"),
              dict: "MAINTAIN_FLAG",
              mold: "select",
              renderType: 'tag',
              renderProps: { type: 'success' },
              required: true,
              sortable: true,
              loadFilter: "1,0",
            },
            {
              prop: "remark",
              label: t("param.param.beizhu_xinxi"),
              mold: "textarea",
              maxlength: 64,
              showWordLimit: true,
              rules: { valid: "length[1,64]" },
            },
            {
              type: "button",
              btnFilter: this.btnFilter,
            },
          ],
        },
        dialogProp: {
          "is-test": true,
          form: {
            colNum: 1,
          },
          // 新增 默认值
          addDefault: {
            parType: "0",
            parTypeSub: "0",
            maintainFlag: "1",
          },
        },
        searchParCode: '',
        searchParName: '',
      };
    },
    computed: {
      contentHeight() {
        return usePageContext().contentHeight;
      },
      // getPermissions() {
      //   return {
      //     query: PERMISSIONS['Param:query'],
      //     add: PERMISSIONS['Param:add'],
      //     update: PERMISSIONS['Param:update'],
      //   };
      // },
    },
    methods: {
      // 控制行编辑按钮是否限制
      btnFilter(row, btn) {
        let flag = true;
        if (btn.key === "update") {
          flag = row.maintainFlag !== "0";
        }
        return flag;
      },
      searchCallback() {
        const formModel = this.$refs.page?.formEl?.model;
        this.searchParCode = formModel.parCode;
        this.searchParName = formModel.parName;
      },

    }
  };
</script>
<style lang="scss" scoped>
  .search-text {
    background-color: yellow;
  }
</style>