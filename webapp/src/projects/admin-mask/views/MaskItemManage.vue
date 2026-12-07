<!-- 脱敏项管理 -->
<template>
  <page-wrapper fixedHeight contentFullHeight>
    <kui-page
      ref="maskItemPage"
      :title="t('mask.item.mask_item_info')"
      remote-pagi
      :query-url="getApiList.queryMaskItem"
      :del-url="getApiList.removeMaskItem"
      delete-key="id"
      :table-prop="tableProp"
    >

    </kui-page>
    <kui-dialog
      v-model="showAddDialog"
      :title="t('mask.item.mask_item_add')"
      :ok-callback="addOk"
      width="580px"
    >
      <add-mask-item-form ref="addForm" />
    </kui-dialog>
    <kui-dialog
      v-model="showEditDialog"
      :title="t('mask.item.mask_item_modify')"
      :ok-callback="editOk"
      width="580px"
    >
      <modify-mask-item-form ref="editForm" :row-data="curRow" />
    </kui-dialog>
   
    <kui-drawer
    ref="drawer"
    v-model="drawerVisible"
    :title="drawerTitle"
    size="380"
  >
      <kui-page
      ref="maskFieldsPage"
      :title="t('mask.item.mask_item_field')"
      :is-block="false"
      remote-pagi
      :query-url="getApiList.queryMaskItemField"
      :del-url="getApiList.removeMaskItemFiled"
      :add-url="getApiList.addMaskItemFiled"
      :trans-add-data="transAddData"
      :trans-query-data="transQueryData"
      delete-key="fieldName"
      :table-prop="tableProp1"
      :dialog-prop="dialogProp1"
    ></kui-page>
  </kui-drawer>
  </page-wrapper>
</template>

<script>
  import { useI18n } from "@szkingdom.koca/template/hooks";
  import ModifyMaskItemForm from "../components/ModifyMaskItemForm.vue"
  import AddMaskItemForm from "../components/AddMaskItemForm.vue"
  import getApiList from "./url.config";

  const { t } = useI18n();

  export default {
    name: "MaskItemManage",
    components: { AddMaskItemForm, ModifyMaskItemForm },
    data() {
      return {
        t,
        getApiList,
        showAddDialog: false,
        showEditDialog: false,
        curRow: {},
        // formProp: {
        //   "is-test": true,
        //   "test-suffix": "form",
        //   labelWidth: 68,
          // 查询项
          // items: [
          // //   {
          // //     prop: "dictCode",
          // //     label: t("param.dict.zidian_daima"),
          // //     rules: [{ valid: "length[1,32]" }],
          // //     labelWidth: 80,
          // //   },
          // //   {
          // //     prop: "dictName",
          // //     label: t("param.dict.zidian_mingcheng"),
          // //     rules: [{ valid: "length[1,32]" }],
          // //     labelWidth: 80,
          // //   },
          // //   {
          // //     mold: "select",
          // //     prop: "dictType",
          // //     label: t("param.dict.zidian_leixing"),
          // //     dict: "DICT_TYPE",
          // //     clearable: true,
          // //     labelWidth: 80,
          // //   },
          // ],
        // },
        tableProp: {
          "is-test": true,
          btns: [
            {
              key: "add",
              text: t("mask.general.add"),
              icon: "kui-icon-plus",
              click: this.add,
            },
          ],
          // 表单展示项
          items: [
            {
              prop: "maskItemName",
              label: t("mask.item.mask_item_name"),
            },
            {
              prop: "maskBegin",
              label: t("mask.item.mask_begin"),
     
            },
            {
              prop: "maskEnd",
              label: t("mask.item.mask_end"),
            },
      
            {
              prop: 'enabled',
              label: t("mask.item.mask_item_is_enabled"),
              options: [

                {
                  value: 'true',
                  label: t("mask.item.mask_item_enabled"),
                },
                {
                  value: 'false',
                  label: t("mask.item.mask_item_dis_enabled"),
                },
              ],
            
            },
            // {
            //   prop: 'maskFields',
            //   label: t("mask.item.mask_item_field"),
            //   width: 200,
            // },
            {
              prop: "remark",
              label: t("mask.item.mask_item_remark"),
            },
   
            {
              type: "button",
              btns: [
                {
                  key: "edit",
                  text: t("mask.general.modify"),
                  click: this.edit,
                },
                {
                  key: "maskItemFieldsSettings",
                  text: t("mask.item.mask_item_fields_setting"),
                  click: this.showMaskFieldsSetting,
                },
              ],
            },
          ],
        },

        tableProp1: {
          "is-test": true,
          showPagi: false,
          showSmallPagi: false,
          items: [
            {
              prop: "fieldName",
              label: t("mask.item.mask_item_field"),
            },
          ]

        },
        dialogProp1: {
          "is-test": true,
          items: [
            {
              prop: "fieldName",
              label: t("mask.item.mask_item_field"),
              rules: [{ valid: "length[1,32]" }],
              wrap: true,
              clearable: false,
              required: true,
            },
          ],
        },

        drawerVisible: false,
        drawerTitle: "",

      };
    },
    computed: {
    },

    mounted() {

    },

    methods: {
      add() {
        this.showAddDialog = true;
        this.$refs.addForm?.$refs.form.resetFields();
      },
      addOk() {
        this.$refs.addForm.$refs.form.valid((data) => {
          this.$http.post(getApiList.addMaskItem, data).then(() => {
            this.$message.success(t("mask.general.add_success"));
            this.showAddDialog = false;
            this.$refs.maskItemPage.formQueryPage();
          });
        });
      },
      edit(data) {
        this.curRow = { ...data };
        this.showEditDialog = true;
        this.$refs.editForm?.$refs.form.resetFields();
      },
      editOk() {
        this.$refs.editForm.$refs.form.valid((data) => {
          console.log(data);
          const {id, maskItemName, maskBegin, maskEnd, enabled, remark} = data;
          this.$http
            .post(getApiList.modifyMaskItem, {
              id,
              maskItemName,
              maskBegin,
              maskEnd,
              enabled,
              remark
            })
            .then(() => {
              this.$message.success(t("mask.general.modify_success"));
              this.showEditDialog = false;
              this.$refs.maskItemPage.formQueryPage();
            });
        });
      },
      showMaskFieldsSetting (row) {
        this.curRow = row;
        this.drawerVisible = true;
        this.drawerTitle = t("mask.item.mask_item") + "【" + this.curRow.maskItemName + "】" + t("mask.item.mask_item_field");
         
        this.$refs.maskFieldsPage.formQueryPage();

      },

      transQueryData(data) {
        data.maskItemId = this.curRow.id;
      },

      transAddData(data) {
        data.maskItemId = this.curRow.id;
      },
   
    },
  };

</script>

<style lang="scss">
 
</style>
