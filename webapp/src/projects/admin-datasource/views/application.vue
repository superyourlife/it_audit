<template>
  <page-wrapper fixed-height content-full-height>
    <ui-com-page
      v-show="!visible"
      ref="tableRef"
      :btns="tablebtns"
      :columns="tableClums"
      :auto-query="false"
      :formItems="queryItems"
      :formModel="queryform"
      :queryUrl="queryUrl"
      :data-process-callback="dataProcessCallback"
    />
    <ui-com-form
      ref="addStrategy"
      :visible="visible"
      :title="handleTitle"
      :form-model="{}"
      :form-items="[]"
      :is-dialog="false"
      :is-group="false"
      :is-show-anchor="false"
      :is-show-button="true"
      action="A"
      @on-submit="handleStrategy"
      @on-cancel="visible = false"
    >
      <template #otherSlot>
        <div class="form-custom-style">
          <kui-form
            ref="formRef"
            :model="formData"
            :items="items"
            :inline="false"
            label-width="120"
            item-width="500"
          >
            <template #icon>
              <kui-icon-picker
                ref="iconPicker"
                v-model="formData.icon"
                style="width: 300px"
                :paged="false"
              />
            </template>
          </kui-form>
        </div>
      </template>
    </ui-com-form>
    <!-- <ui-com-dialog
      ref="addStrategy"
      v-model="visible"
      fullscreen
      :title="handleTitle"
      :modal-type="false"
      :ok-callback="handleStrategy"
    /> -->
  </page-wrapper>
</template>

<script setup name="application" lang="ts">
  import { computed, onMounted, ref, resolveComponent, nextTick } from "vue";
  import { usePermission, useI18n } from "@szkingdom.koca/template/hooks";
  import { httpClient } from "@szkingdom.koca/template/utils/http/request";
  import { ElMessage, ElMessageBox } from "element-plus";
  import { SYS_PAGE_CONST } from "@/projects/admin-datasource/config/system_const";
  import * as api from "@/projects/admin-datasource/api/api.js";
  import permission from "@/projects/admin-datasource/config/permission";
  import { formatDate } from "@/projects/admin-datasource/utils/utils";
  import { cloneDeep } from "lodash-es";

  const tableRef = ref();
  const formRef = ref();
  const addStrategy = ref();
  const { t } = useI18n();
  const queryUrl = api.dapDataSourceApplicationQueryAll;
  const queryform = ref({ name: "" });
  const queryItems = ref([
    {
      prop: "name",
      label: t("datasource.application.systemName"),
      placeholder: t("datasource.application.pleaseInputSystemName"),
      width: "100%",
      labelEllipsis: true,
      labelTooltip: true,
      event: {
        "search-handle": (val: string) => {
          queryform.value.name = val;
          (tableRef as any).handleQuery();
        },
      },
    },
  ]);

  const visible = ref(false);
  const type = ref("add");
  const formData = ref({
    name: "",
    type: "",
    icon: "",
    describe: "",
    showOrder: "",
  });
  const baseForm = { name: "", type: "", icon: "", describe: "" };
  const items = ref([
    {
      label: t("datasource.application.systemName"),
      prop: "name",
      required: true,
    },
    {
      mold: "select",
      label: t("datasource.application.systemType"),
      prop: "type",
      dict: "DATASOURCEGROUP",
      required: true,
    },
    {
      mold: "icon",
      label: t("datasource.application.displayIcon"),
      prop: "icon",
    },
    {
      label: t("datasource.application.description"),
      prop: "describe",
      type: "textarea",
      maxlength: 40,
    },
  ]);

  const tableData = ref([]);

  // handleTitle
  const handleTitle = computed(() => {
    return type.value === "add"
      ? t("datasource.application.addApplication")
      : t("datasource.application.editApplication");
  });

  // actionOperate
  const actionOperate = computed(() => {
    const $permission = usePermission();

    return (
      $permission.isAuth(permission.application.edit) ||
      $permission.isAuth(permission.application.del) ||
      $permission.isAuth(permission.application.moveUp) ||
      $permission.isAuth(permission.application.moveDown)
    );
  });

  const tableLength = computed(() => {
    return tableData.value.length;
  });

  // const tableHeight = computed(() => {
  //   return CONTENT_HEIGHT() - 120;
  // });

  const handleStrategy = async () => {
    const url =
      type.value === "add" ? api.dapDataSourceApplicationAdd : api.dapDataSourceApplicationModify;
    (formRef.value as any).validate(async (valid: boolean) => {
      if (!valid) return;
      const showOrder = Number(tableData.value[tableLength.value - 1]?.showOrder || 0) + 1;
      const param = {
        ...formData.value,
        showOrder:
          type.value === "add" ? showOrder || tableLength.value + 1 : formData.value.showOrder,
      };
      await httpClient.post(url, param).then((res: any) => {
        ElMessage({ message: res.msg, type: "success" });
        queryTableData();
        visible.value = false;
      });
    });
  };

  const handleMove = async (data: any, flag: number) => {
    const _tableData = tableData.value;
    const startIndex = _tableData.findIndex((item: any) => item.id === data.id);
    const targetData = _tableData[startIndex + flag];
    await httpClient
      .post(api.dapDataSourceApplicationUpdateBatch, {
        ids: [data.id, targetData.id],
      })
      .then((res: any) => {
        ElMessage({ message: res.msg, type: "success" });
        queryTableData();
      });
  };

  const renderAction = (h: any, { row, index }: any) => {
    return h("p", [
      h(resolveComponent("kui-button"), {
        type: SYS_PAGE_CONST.TABLE.UPD_TYPE,
        tip: SYS_PAGE_CONST.TABLE.UPD_TEXT,
        icon: SYS_PAGE_CONST.TABLE.UPD_ICON,
        auth: permission.application.edit,
        style: {
          class: "operate-icon",
          marginRight: "5px",
          padding: "0",
          height: "100%",
        },
        directives: [
          {
            name: "permission",
            value: permission.application.edit,
          },
        ],

        onClick: () => {
          addApplication(row);
        },
      }),
      h(resolveComponent("kui-button"), {
        type: SYS_PAGE_CONST.TABLE.DEL_TYPE,
        tip: SYS_PAGE_CONST.TABLE.DEL_TEXT,
        icon: SYS_PAGE_CONST.TABLE.DEL_ICON,
        auth: permission.application.del,
        style: {
          class: "operate-icon",
          marginRight: "5px",
          padding: "0",
          height: "100%",
        },
        directives: [
          {
            name: "permission",
            value: permission.application.del,
          },
        ],

        onClick: () => {
          handleDelete(row);
        },
      }),
      h(resolveComponent("kui-button"), {
        type: "text",
        tip: t("datasource.application.moveUp"),
        disabled: index === 0,
        icon: "kui-icon-arrow-up",
        auth: permission.application.moveUp,
        style: {
          class: "operate-icon",
          marginRight: "5px",
          height: "100%",
          padding: "0",
        },
        directives: [
          {
            name: "permission",
            value: permission.application.moveUp,
          },
        ],

        onClick: () => {
          handleMove(row, -1);
        },
      }),
      h(resolveComponent("kui-button"), {
        type: "text",
        tip: t("datasource.application.moveDown"),
        disabled: index === tableData.value.length - 1,
        icon: "kui-icon-arrow-down",
        // disabled: row.serverType==="taskserver"
        auth: permission.application.moveDown,
        directives: [
          {
            name: "permission",
            value: permission.application.moveDown,
          },
        ],
        style: {
          class: "operate-icon",
          marginRight: "5px",
          height: "100%",
          padding: "0",
        },
        onClick: () => {
          handleMove(row, 1);
        },
      }),
    ]);
  };

  const dataProcessCallback = (res: any) => {
    tableData.value = JSON.parse(JSON.stringify(res.data));
    return res;
  };

  const renderIcon = (h: any, { row }: any) => {
    return h("i", {
      class: `${row.icon}`,
    });
  };

  const addApplication = (data?: any) => {
    console.log("handleAddApplication");
    if (data) {
      formData.value = data;
      type.value = "edit";
    } else {
      type.value = "add";
      nextTick(() => {
        formData.value = cloneDeep(baseForm);
      });
    }
    visible.value = true;
  };

  const queryTableData = async () => {
    (tableRef.value as any).handleQuery();
  };

  const dateFormat = (date) => {
    if (date.updateTime) {
      date.updateTime = formatDate(new Date(date.updateTime), "fullData", "-", ":");
      return date.updateTime;
    } else {
      return "";
    }
  };

  const handleDelete = (data) => {
    console.log(data);
    // 删除应用
    ElMessageBox.confirm(t("datasource.common.confirmDelete"), t("datasource.common.prompt"), {
      confirmButtonText: t("datasource.common.confirm"),
      cancelButtonText: t("datasource.common.cancel"),
      type: "warning",
    }).then(() => {
      httpClient.post(api.dapDataSourceApplicationRemove, { id: data.id }).then((res) => {
        ElMessage({ message: res.msg, type: "success" });
        queryTableData();
      });
    });
  };

  const tablebtns = [
    {
      label: t("datasource.common.add"),
      type: "primary",
      icon: "kui-icon-plus",
      //auth: permission.application.add,
      click: () => {
        addApplication();
      },
    },
  ];

  const tableClums = ref([
    {
      type: "index",
      label: t("datasource.tag.serialNumber"),
      align: "center",
      width: 100,
      index: (idx: number) => {
        return idx + 1;
      },
    },
    { prop: "name", label: t("datasource.application.systemName"), minWidth: 120, align: "left" },
    {
      prop: "type",
      label: t("datasource.application.systemType"),
      minWidth: 120,
      dict: "DATASOURCEGROUP",
      align: "center",
    },
    {
      prop: "icon",
      label: t("datasource.application.icon"),
      minWidth: 120,
      align: "center",
      render: renderIcon,
    },
    { prop: "describe", label: t("datasource.application.description"), minWidth: 120 },
    {
      prop: "updateTime",
      label: t("datasource.application.updateTime"),
      minWidth: 180,
      align: "center",
      formatter: dateFormat,
    },
    {
      prop: "operate",
      width: 150,
      label: t("datasource.common.operation"),
      visible: actionOperate,
      fixed: "left",
      align: "center",
      showOverflowTooltip: false,
      render: renderAction,
    },
  ]);

  onMounted(() => {
    queryTableData();
  });
</script>

<style lang="scss" scoped>
  .form-custom-style {
    :deep(.kui-input) {
      width: 100% !important;
    }
    :deep(.el-select) {
      width: 100% !important;
    }
  }
</style>
