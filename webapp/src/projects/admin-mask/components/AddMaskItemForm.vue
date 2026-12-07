<template>
  <kui-form :colNum="1" ref="form" :model="form" :items="items" class="form-layout" />
</template>

<script>
  import { useI18n } from "@szkingdom.koca/template/hooks";

  const { t } = useI18n();
  export default {
    name: "AddMaskItemForm",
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
            mold: "input",
            prop: "maskItemName",
            label: t("mask.item.mask_item_name"),
            rules: [{ valid: "length[1,32]" }],
            wrap: true,
            width: 300,
            disabled: false,
            clearable: false,
            required: true,
          },
          {
            mold: "input",         
            prop: "maskBegin",
            label: t("mask.item.mask_begin"),
            required: true,
            rules: { valid: "length[1,4]" },
            wrap: true,
            width: 250,
        
          },
          {
            mold: "input",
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
