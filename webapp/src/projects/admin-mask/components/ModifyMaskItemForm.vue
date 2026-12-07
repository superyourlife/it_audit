<template>
  <kui-form  :colNum="1" ref="form" :model="rowData" :items="items" class="form-layout" />
</template>

<script>
  import { useI18n } from "@szkingdom.koca/template/hooks";

  const { t } = useI18n();
  export default {
    name: "ModifyMaskItemForm",
    props: {
      rowData: {
        required: false,
        type: Object,
      },
    },
    data() {
      return {
        form: {
          maskItemName: "",
          maskBegin: "",
          maskEnd: "",
          enabled: "",
          reamrk: "",
        },
        items: [
          {
            prop: "maskItemName",
            label: t("mask.item.mask_item_name"),
            rules: [{ valid: "length[1,32]" }],
            wrap: true,
            width: 250,
            disabled: false,
            clearable: false,
            required: true,
          },
          {
                      
            prop: "maskBegin",
            label: t("mask.item.mask_begin"),
            required: true,
            rules: { valid: "length[1,4]" },
            wrap: true,
            width: 250,
        
          },
          {
            wrap: true,
            width: 250,
            prop: "maskEnd",
            label: t("mask.item.mask_end"),
            required: true,
            rules: { valid: "length[1,4]" },
          },
          {
            prop: 'enabled',
            label: t("mask.item.mask_item_is_enabled"),
            required: true,
            wrap: true,
            width: 250,
            mold: "radio-group",
            options: [
              {
                value: true,
                label: t("mask.item.mask_item_enabled"),
              },
              {
                value: false,
                label: t("mask.item.mask_item_dis_enabled"),
              },
            ],
            required: true,
          },
          {
            prop: "remark",
            label: t("mask.item.mask_item_remark"),
            mold: "textarea",
            maxlength: 64,
            showWordLimit: true,
            rules: { valid: "length[1,64]" },
          },
        ],

      };
    },
  };
</script>

<style scoped></style>
