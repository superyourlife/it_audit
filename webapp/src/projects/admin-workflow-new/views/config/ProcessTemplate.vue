<template>
  <list-page
    ref="listPageRef"
    header-title="流程图模板"
    :query-url="apiList.queryProcessTemplate"
    :items="listItems"
    :btns="listBtns"
    :query-params="queryParams"
    @selection-change="handleSelectionChange"
  >
    <template #toolbarRight>
      <kui-input
        placeholder="模板名称"
        v-model="queryParams.name"
        clearable
        @input="handleInput"
      ></kui-input>
    </template>
    <template #key="{ value }">
      <component :is="() => renderIdTag(value)"></component>
    </template>
  </list-page>
  <kui-dialog
    v-model="dialogVisible"
    :title="dialogProp.title"
    :ok-callback="handleConfirm"
    :cancel-callback="handleCancel"
    :show-close="false"
  >
    <div v-if="action === 'I'" :class="['upload-item', fileList.length && 'has-file']">
      <kui-upload
        :drag="!fileList.length"
        action="#"
        accept=".bpmn,.json"
        :on-remove="handleRemove"
        :file-list="fileList"
        :show-file-list="false"
        :http-request="httpRequest"
      >
        <template #default>
          <div>
            <div v-if="fileList.length" class="file-thumbnail">
              <div class="file-pic">
                <kui-svg-icon
                  :data="thumbnailMap[fileList[0]?.name?.split('.')?.[1]]"
                  :original="true"
                ></kui-svg-icon>
              </div>
              <div class="file-name">{{ fileList[0].name }}</div>
              <div class="reupload-tip">重新上传</div>
            </div>
            <div v-else>
              <kui-icon class="kui-icon-upload"><upload /></kui-icon>
              <div class="el-upload__text"> 拖入到此区域，或 <em>点击上传</em> </div>
              <div class="el-upload__tip">仅支持bpmn、json格式</div>
            </div>
          </div>
        </template>
      </kui-upload>
    </div>
    <kui-form
      ref="formRef"
      :model="dialogProp.model"
      :items="dialogProp.items"
      v-bind="dialogProp.formProp"
    >
      <template #key>
        <auto-input prefix="template_" v-model="dialogProp.model.key" autocomplete />
      </template>
    </kui-form>
  </kui-dialog>
</template>
<script lang="ts" setup>
  import { getCurrentInstance, onMounted, ref, reactive, nextTick, watch } from "vue";
  import apiList from "/@/projects/admin-workflow-new/url.config";
  import { useSort } from "./useSort";
  import { bpmnIcon, xmlIcon } from "../../assets/icons";
  import ListPage from "/@/projects/admin-workflow-new/components/list-page/index";
  import { useRootSetting } from "@szkingdom.koca/template/hooks/setting/useRootSetting";
  import { AutoInput } from "../../flow-designer/components";
  import { debounce, omit, pick } from "lodash-es";
  import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
  const { getApiPrefix } = useRootSetting();
  const { renderIdTag } = useDynamicComponents();
  const moduleName = getApiPrefix.value.WORKFLOW_URL_PREFIX || "workflow/";
  const listPageRef = ref();
  const formRef = ref();
  const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;
  const thumbnailMap = {
    bpmn: bpmnIcon,
    xml: xmlIcon,
  };

  const props = defineProps({
    categoryId: {
      type: String,
      default: "",
    },
    categoryList: {
      type: Array,
      default: [],
    },
  });
  const action = ref("");

  const listBtns = reactive([
    {
      text: "新增",
      icon: "kui-icon-plus",
      click: handleAddTemplate,
    },
    {
      text: "导入",
      type: "default",
      icon: "kui-icon-import",
      click: handleImportTemplate,
    },
    // {
    //   text: "导出",
    //   type: "default",
    //   icon: "kui-icon-export",
    //   click: handleExportTemplateMultiple,
    //   disabled: true,
    // },
    {
      text: "删除",
      type: "danger",
      outline: true,
      icon: "kui-icon-delete",
      click: handleDeleteTemplateMultiple,
      disabled: true,
    },
  ]);

  const listItems = [
    {
      type: "select",
    },
    {
      type: "title",
      prop: "name",
    },
    {
      prop: "key",
    },
    {
      label: "创建时间",
      prop: "createTime",
      format: "date-time",
    },
    {
      label: "最后修改时间",
      prop: "lastUpdateTime",
      format: "date-time",
    },
    {
      type: "button",
      btns: [
        {
          text: "设计",
          icon: "kui-icon-flow",
          click: handleDesignTemplate,
        },
        {
          text: "编辑",
          icon: "kui-icon-edit",
          click: handleUpdateTemplate,
        },
        {
          text: "复制",
          icon: "kui-icon-copy",
          click: handleCopyTemplate,
        },
        {
          text: "导出",
          icon: "kui-icon-export",
          click: handleExportTemplate,
        },
        {
          text: "删除",
          icon: "kui-icon-delete",
          class: "delete-btn",
          click: handleDeleteTemplate,
        },
      ],
    },
  ];
  const dialogVisible = ref(false);
  // table点击按钮选中的行

  const queryParams = reactive({
    category: props.categoryId,
    name: "",
  });

  const dialogProp = reactive({
    title: "",
    model: {
      id: "",
      key: "",
      name: "",
      category: "",
      desc: "",
      paintTool: "antvx6",
    },
    items: [
      {
        prop: "name",
        label: "名称",
        moldProps: {
          placeholder: "请输入流程图模板名称",
        },
        required: true,
      },
      {
        prop: "key",
        label: "标识",
        required: true,
        moldProps: {
          placeholder: "≤64位字符，如HR0001",
        },
      },

      {
        prop: "id",
        editFlag: "4",
        visible: false,
      },
      {
        mold: "treeSelect",
        prop: "category",
        label: "所属分类",
        data: props.categoryList,
        moldProps: {
          placeholder: "请选择流程分类",
          nodeKey: "categoryId",
          checkStrictly: true,
          props: {
            label: "categoryName",
          },
          clearable: true,
          defaultExpandAll: true,
        },
      },
      {
        mold: "textarea",
        label: "说明",
        moldProps: {
          placeholder: "请输入流程图模板的说明",
        },
        prop: "desc",
        resize: true,
        rows: 2,
      },
    ],
    formProp: {
      colNum: 1,
      labelWidth: 120,
    },
  });

  const { sortChange, addSortCondition } = useSort(null, () => {
    queryTemplate(1);
  });

  const handleInput = debounce(() => queryTemplate(), 300);

  async function queryTemplate(pageNum?, pageSize?) {
    listPageRef.value?.queryPage(pageNum, pageSize);
  }

  async function handleConfirm() {
    await formRef.value.validate();
    let msg = "";
    switch (action.value) {
      case "A":
        await handleConfirmAddTemplate();
        msg = "新增成功";
        break;
      case "U":
        await handleConfirmUpdateTemplate();
        msg = "修改成功";
        break;
      case "C":
        await handleConfirmCopyTemplate();
        msg = "复制成功";
        break;
      case "I":
        const res = await handleConfirmImportTemplte();
        if (res === false) {
          return;
        }
        msg = "导入成功";
        break;
    }
    $message.success(msg);
    queryTemplate(1);
    handleCancel();
  }

  async function handleConfirmAddTemplate() {
    await $http.post(apiList.addProcessTemplate, omit(dialogProp.model, ["id"]));
  }

  async function handleConfirmUpdateTemplate() {
    await $http.post(apiList.updateProcessTemplate, dialogProp.model);
  }

  async function handleConfirmCopyTemplate() {
    await $http.post(apiList.copyProcessTemplate, dialogProp.model);
  }

  function handleCancel() {
    formRef.value?.resetFields();
    dialogVisible.value = false;
    action.value = "";
    fileList.value = [];
  }

  /**
   * 新增流程图模板
   */
  function handleAddTemplate() {
    action.value = "A";
    dialogVisible.value = true;
    dialogProp.title = "新增流程图模板";
    nextTick(() => {
      dialogProp.model.category = queryParams.category;
    });
  }

  /**
   * 删除流程模板
   * @param row 所在行数据
   */
  function handleDeleteTemplate(row) {
    $confirm(`是否删除模板【${row.name}】`, "提示", {
      type: "warning",
    })
      .then(async (_) => {
        const params = [row.id];
        await $http.post(apiList.deleteProcessTemplate, params);
        queryTemplate(1);
        $message.success("删除成功");
      })
      .catch((_) => {});
  }

  function handleUpdateTemplate(row) {
    action.value = "U";
    dialogVisible.value = true;
    dialogProp.title = "编辑流程图模板";
    nextTick(() => {
      Object.assign(dialogProp.model, pick(row, Object.keys(dialogProp.model)));
    });
  }

  async function handleCopyTemplate(row) {
    action.value = "C";
    dialogVisible.value = true;
    dialogProp.title = "复制流程图模板";
    nextTick(() => {
      Object.assign(dialogProp.model, pick(row, Object.keys(dialogProp.model)));
    });
  }

  function handleDesignTemplate(row) {
    const { paintTool, id } = row;
    const query = [
      "showPropertiesPanel=false",
      "showStencil=true",
      "readonly=false",
      "solutionId=" + row.id,
      "solutionName=" + row.name,
      "from=template",
    ];
    if (paintTool === "antvx6") {
      const { origin, pathname } = location;
      window.open(
        origin + pathname + "#/admin-workflow-new/views/config/ProcessPanel?" + query.join("&"),
        "_blank",
        "",
      );
    } else {
      // 旧版流程图
      window.open(
        `./wfapp/modeler.html?modelId=${id}`,
        "ProcessTemplate",
        `width=${window.screen.width}, height=${
          window.screen.availHeight - 60
        }, top=0, left=-10, toolbar=no, menubar=no, location=no, status=no`,
      );
    }
  }

  async function handleExportTemplate(row) {
    const params = {
      modelId: row.id,
      modelName: encodeURI(row.name),
    };
    const { data } = await $http.get(apiList.exportProcessTemplate, params, { downloadFile: true });
    if (data.size === 0) {
      $message.warning("没有设计数据");
      return;
    }
    $message.success("导出成功");
  }

  async function handleImportTemplate() {
    action.value = "I";
    dialogVisible.value = true;
    dialogProp.title = "导入流程图模板";
    nextTick(() => {
      dialogProp.model.category = queryParams.category;
    });
  }

  async function handleDeleteTemplateMultiple() {
    $confirm("确定删除选中的流程模板吗", "提示", {
      type: "warning",
    })
      .then(async (_) => {
        const params = listPageRef.value?.getSelection()?.map((row) => {
          return row.id;
        });
        await $http.post(apiList.deleteProcessTemplate, params);
        queryTemplate(1);
        $message.success("删除成功");
        listBtns[2].disabled = true;
      })
      .catch((_) => {});
  }

  const fileList = ref([]);

  const handleRemove = (file, uploadFiles) => {
    fileList.value = uploadFiles;
  };

  function httpRequest(file) {
    if (fileList.value.length) {
      fileList.value[0] = file.file;
    } else {
      fileList.value.push(file.file);
    }
    dialogProp.model.name = file.file.name.split(".")[0];
    return true;
  }

  async function handleConfirmImportTemplte() {
    if (!fileList.value.length) {
      $message.warning("没有选择上传文件");
      return false;
    }
    const formData = new FormData();
    const { key, name, category, desc } = dialogProp.model;
    formData.append("modelParam", JSON.stringify({ key, name, category, desc }));
    formData.append("file", fileList.value[0]);
    await $http.post(apiList.importProcessTemplate, formData);
  }





  watch(
    () => props.categoryId,
    (id) => {
      queryParams.category = id;
      handleUpdateCategory(id);
    },
  );

  function handleUpdateCategory(id) {
    queryParams.category = id;
    queryTemplate(1);
  }

  /**
   * 列表选项改变
   * @param selection 已选项
   */
  function handleSelectionChange(selection) {
    listBtns[2].disabled = !selection.length;
  }

  onMounted(() => {});
</script>
<style lang="scss" scoped>
  .process-key {
    display: flex;
    width: 100%;
    position: relative;
    padding-right: 12px;
    &::after {
      position: absolute;
      right: 0;
      top: 0;
      height: 100%;
      width: 1px;
      background: #e6e9f0;
      content: "";
    }
    > img {
      margin-right: 6px;
    }
    > span {
      font-size: 12px;
      color: #a4a9b1;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
      max-width: 200px;
      display: inline-block;
    }
  }

  .upload-item {
    height: 166px;
    padding: 20px;
    background-color: #f9fafc;
    margin-bottom: 18px;
    display: flex;
    &.has-file {
      :deep(.el-upload) {
        display: flex;
        width: 100%;
        height: 100%;
        cursor: default;
        pointer-events: none;
        .file-thumbnail {
          text-align: center;
          img {
            margin: auto;
          }
          .file-name {
            line-height: 30px;
            color: #000;
          }
          .reupload-tip {
            cursor: pointer;
            line-height: 12px;
            color: var(--kui-color-primary);
            pointer-events: all;
          }
        }
      }
    }
    :deep(.el-upload-dragger) {
      padding: 24px 0;
      height: 126px;
    }
    :deep(.kui-icon-upload) {
      font-size: 32px;
      color: #9096a0;
    }
    .el-upload__text {
      font-size: 14px;
      line-height: 30px;
    }
    .el-upload__tip {
      font-size: 12px;
      line-height: 16px;
      color: #a4a9b1;
      margin-top: 0;
    }
    :deep(.kui-upload) {
      background: #fff;
      flex: 1;
    }
  }

  /*** start:流程图弹窗样式 */
  ::v-deep(._graph-dialog_ > .el-dialog__body) {
    padding: 0;
  }
  ::v-deep(
      ._graph-dialog_ > .el-dialog__body > .el-scrollbar > .el-scrollbar__wrap > .el-scrollbar__view
    ) {
    padding: 0;
  }
  ::v-deep(._graph-dialog_.kui-dialog > .el-dialog__header) {
    overflow: visible;
  }
  /*** end:流程图弹窗样式 */
</style>
