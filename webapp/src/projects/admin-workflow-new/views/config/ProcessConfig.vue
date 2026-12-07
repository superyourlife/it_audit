<template>
  <page-wrapper fixedHeight contentFullHeight class="process-manage">
    <kui-layout is-block aside-width="240">
      <template #aside>
        <aside-tree
          :data="categoryList"
          labelKey="categoryName"
          valueKey="categoryId"
          @update:modelValue="handleUpdateCategory"
        />
      </template>
      <kui-tabs v-model="activeTab">
        <kui-tab-pane label="流程方案" name="solution" lazy>
          <list-page
            ref="listPageRef"
            :query-url="apiList.proSolutionPage"
            :items="listItems"
            :btns="listBtns"
            :query-params="queryParams"
            @selection-change="handleSelectionChange"
            @expand="handleExpand"
          >
            <template #toolbarRight>
              <kui-input
                placeholder="请输入方案名称"
                v-model="queryParams.solutionName"
                clearable
                @input="handleInput"
              ></kui-input>
              <kui-button
                type=""
                class="ml-8px w-32px"
                @click="queryProcessProject"
                icon="kui-icon-refresh"
              ></kui-button>
            </template>
            <template #headerTitle>
              <div class="header-title-slot">
                <span>流程方案</span>
                <kui-popover popper-class="status-popover">
                  <template #reference>
                    <span v-if="queryParams.statuses.length === 0" class="status-popover-reference">
                      <span>全部状态</span>
                      <i class="kui-icon-caret-bottom-fill"></i>
                    </span>
                    <span v-else class="status-popover-reference">
                      <kui-tag
                        v-for="status in selectedStatusTag"
                        :type="status.type"
                        :key="'selectd' + status.value"
                      >
                        {{ status.text }}
                      </kui-tag>
                      <i class="kui-icon-caret-bottom-fill"></i>
                    </span>
                  </template>
                  <div>
                    <div class="status-popover-header">
                      <span class="status-selected-count"
                        >已选择 {{ queryParams.statuses.length }} 项</span
                      >
                      <span v-if="!!queryParams.statuses.length" class="split"></span>
                      <span
                        v-if="!!queryParams.statuses.length"
                        class="clear-selected"
                        @click="handleClearStatusFilter"
                        >清除已选</span
                      >
                    </div>
                    <ul>
                      <li
                        class="status-popover-item"
                        v-for="status in processPublishStatusList"
                        :key="status + 'process-list-status'"
                        @click="handleSelectStatus(status)"
                      >
                        <span>{{ status.text }}</span>
                        <i
                          v-if="queryParams.statuses.includes(status.value)"
                          class="kui-icon-check"
                        ></i>
                      </li>
                    </ul>
                  </div>
                </kui-popover>
              </div>
            </template>
            <template #solutionKey="{ value }">
              <component :is="() => renderIdTag(value)"></component>
            </template>
            <template #solutionName="{ data }">
              <div class="custom-title">
                <span class="title-content">{{ data.solutionName }}</span>
                <ProcessStatusTag :status="data.status ?? 0" :enumObj="processPublishStatusMap" />
              </div>
            </template>
            <template #expand="{ row }">
              <kui-table
                v-if="
                  processInsMap.get(row.solutionKey)?.length || tableLoadingMap.get(row.solutionKey)
                "
                :items="versionTableItems"
                :data="processInsMap.get(row.solutionKey)"
                highlight-current-row
                :current-row-key="row.version"
                row-key="version"
                max-height="200"
                v-loading="tableLoadingMap.get(row.solutionKey)"
              ></kui-table>
            </template>
          </list-page>
        </kui-tab-pane>
        <kui-tab-pane label="流程图模板" name="template" lazy>
          <ProcessTemplate :category-id="queryParams.category" :categoryList="categoryList" />
        </kui-tab-pane>
      </kui-tabs>
    </kui-layout>
    <kui-dialog
      v-model="dialogVisible"
      :title="dialogProp.title"
      :ok-callback="handleConfirm"
      :cancel-callback="handleCancel"
      :show-close="false"
      @closed="handleCancel"
    >
      <div v-if="action === 'I'" :class="['upload-item', fileList.length && 'has-file']">
        <kui-upload
          :drag="!fileList.length"
          action="#"
          accept=".bpmn,.json"
          :on-remove="handleRemove"
          :on-exceed="handleExceed"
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
                    original
                  ></kui-svg-icon>
                </div>
                <div class="file-name">{{ fileList[0].name }}</div>
                <div class="reupload-tip">重新上传</div>
              </div>
              <div v-else>
                <kui-icon class="kui-icon-upload">
                  <!-- <upload /> -->
                </kui-icon>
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
        <template #solutionKey>
          <auto-input
            prefix="bp_"
            v-model="dialogProp.model.solutionKey"
            :disabled="action === 'U'"
            @blur="validate_solutionKey"
            autocomplete
          />
        </template>
        <template #processSolutionUserLinkValue>
          <user-selector v-model="dialogProp.model.processSolutionUserLinkValue"></user-selector>
        </template>
      </kui-form>
    </kui-dialog>
  </page-wrapper>
</template>

<script lang="ts" setup name="ProcessConfig">
  import { getCurrentInstance, onMounted, ref } from "vue";
  import apiList from "/@/projects/admin-workflow-new/url.config";
  import AsideTree from "/@/projects/admin-workflow-new/components/aside-tree/index";
  import ListPage from "/@/projects/admin-workflow-new/components/list-page/index";
  import { thumbnailMap } from "./constants/index";
  import ProcessTemplate from "./ProcessTemplate.vue";
  import autoInput from "/@/projects/admin-workflow-new/flow-designer/components/auto-input.vue";
  import { debounce, pick } from "lodash-es";
  import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
  import UserSelector from "/@/projects/admin-workflow-new/flow-designer/components/user-selector";
  import { useProcessVersion, useHandleDesign } from "./hooks";
  import { customAlphabet } from "nanoid";
  import {
    processPublishStatusMap,
    processPublishStatusList,
  } from "/@/projects/admin-workflow-new/components/process-status-tag/enum.ts";
  import ProcessStatusTag from "/@/projects/admin-workflow-new/components/process-status-tag/index";
  import { ElCheckbox } from "element-plus";

  const { $http, $message, $confirm, $messageBox } = getCurrentInstance()?.proxy!;
  const { renderIdTag } = useDynamicComponents();
  const {
    tableItems: versionTableItems,
    handleExpand,
    tableLoadingMap,
    processInsMap,
    refreshProcessIns,
    handleExport,
  } = useProcessVersion({
    queryProcessProject,
  });

  const listPageRef = ref();
  const { handleDesign } = useHandleDesign();
  const formRef = ref();

  const activeTab = ref("solution");
  const queryParams = reactive({
    category: "",
    solutionName: "",
    statuses: [],
  });

  const handleInput = debounce(queryProcessProject, 300);

  const listBtns = reactive([
    {
      text: "新增",
      icon: "kui-icon-plus",
      click: handleAdd,
    },
    {
      text: "导入",
      icon: "kui-icon-import",
      type: "default",
      click: handleImport,
    },
    {
      text: "批量操作",
      type: "default",
      isDropdown: true,
      items: [
        {
          text: "批量发布",
          icon: "kui-icon-promotion",
          disabled: true,
          click: handlePublish,
        },
        {
          text: "批量撤回发布",
          icon: "kui-icon-return",
          disabled: true,
          click: handleRevoke,
        },
        {
          text: "批量删除",
          icon: "kui-icon-delete",
          class: "delete-btn",
          disabled: true,
          click: () => handledelete(),
        },
      ],
    },
  ]);

  const listItems = reactive([
    {
      type: "select",
    },
    {
      type: "title",
      prop: "solutionName",
    },
    {
      type: "expand",
      render: (row) => {
        return h("span", `主版本 · ${row.currentVaildVersion}`);
      },
      visible: (row) => !!row.currentVaildVersion,
    },
    {
      prop: "solutionKey",
    },
    {
      prop: "createTime",
      label: "创建时间",
    },
    {
      prop: "updateTime",
      label: "最后修改时间",
    },
    {
      type: "button",
      // width: 360,
      btnFilter: (btn, row) => {
        if (row.status === 1) {
          return btn.key !== "publish";
        } else {
          return btn.key !== "revoke";
        }
      },
      btns: [
        {
          text: "设计",
          click: handleDesign,
          icon: "kui-icon-flow",
        },
        {
          text: "编辑",
          click: handleUpdate,
          icon: "kui-icon-edit",
        },
        {
          text: "查看",
          click: (row) => handleDesign(row, true),
          icon: "kui-icon-view",
        },

        {
          text: "发布",
          key: "publish",
          click: handlePublish,
          icon: "kui-icon-promotion",
        },
        {
          text: "复制",
          key: "copy",
          click: handleCopy,
          icon: "kui-icon-copy",
        },
        {
          text: "撤回发布",
          key: "revoke",
          click: handleRevoke,
          icon: "kui-icon-arrow-left-partcircle",
        },
        {
          text: "导出为bpmn",
          icon: "kui-icon-export",
          click: (row) => handleExport(row, "bpmn"),
        },
        {
          text: "导出为json",
          icon: "kui-icon-export",
          click: (row) => handleExport(row, "json"),
        },
        {
          text: "删除",
          icon: "kui-icon-delete",
          click: handledelete,
          class: "delete-btn",
        },
      ],
    },
  ]);

  const dialogVisible = ref(false);
  const action = ref("");

  const selectedStatusTag = computed(() => {
    return processPublishStatusList.filter((item) => {
      return queryParams.statuses.includes(item.value);
    });
  });
  const dialogProp = reactive({
    title: "",
    formProp: {
      labelWidth: 100,
      colNum: 1,
    },
    model: {
      deployedId: "",
      solutionName: "",
      solutionKey: "",
      category: "",
      description: "",
      paintTool: "antvx6",
      solutionId: "",
      exportFileType: "bpmn",
      processSolutionUserLinkValue: [],
    },
    items: [
      // {
      //   mold: "select",
      //   prop: "deployedId",
      //   label: "绑定流程模板",
      //   moldProps: {
      //     options: processTemplateList.value,
      //     labelKey: "name",
      //     valueKey: "key",
      //   },
      //   clearable: true,
      // },
      {
        prop: "solutionName",
        label: "名称",
        required: true,
        rules: [{ valid: "length[1,64]", trigger: "blur" }],
        clearable: true,
      },
      {
        prop: "solutionKey",
        label: "标识",
        required: true,
        rules: [
          { validator: validate_solutionKey, trigger: "blur" },
          { valid: "length[1,20]", trigger: "blur" },
        ],
        clearable: true,
      },
      {
        mold: "kui-tree-select",
        prop: "category",
        label: "所属分类",
        moldProps: {
          data: [],
          nodeKey: "categoryId",
          defaultExpandAll: true,
          props: {
            label: "categoryName",
          },
          clearable: true,
        },
      },
      {
        prop: "processSolutionUserLinkValue",
        label: "可发起人",
      },
      {
        mold: "textarea",
        prop: "description",
        label: "说明",
      },
    ],
  });

  function queryProcessProject(reset = true) {
    listPageRef.value?.queryPage();
    if (reset) {
      processInsMap.clear();
      tableLoadingMap.value.clear();
    }
  }

  // 方案标识输入校验
  function validate_solutionKey(rule, value, callback) {
    if (!value) {
      if (rule.required == true) {
        return callback(new Error(rule.error));
      } else {
        return callback();
      }
    }
    const reg = /^[a-zA-Z][a-zA-Z0-9_]*$/;
    if (value == "" || value == undefined || value == null) {
      callback();
    } else {
      if (!reg.test(value) || value.length > 20) {
        callback(new Error("以英文字母开头，只能包含英文字母、数字、下划线, 长度不超过20位"));
      } else {
        callback();
      }
    }
  }

  function handleUpdateCategory(id) {
    queryParams.category = id;
    queryProcessProject();
  }

  async function handleConfirm() {
    await formRef.value.validate();
    let msg = "";
    switch (action.value) {
      case "A":
        await handleConfirmAdd();
        msg = "新增成功";
        break;
      case "U":
        await handleConfirmUpdate();
        msg = "修改成功";
        break;
      case "I":
        await handleConfirmImport();
        msg = "导入成功";
      default:
        break;
    }
    $message.success(msg);
    queryProcessProject();
    handleCancel();
  }

  function handleCancel() {
    formRef.value?.resetFields();
    dialogVisible.value = false;
    action.value = "";
    fileList.value = [];
  }

  async function handleConfirmAdd() {
    await $http.post(apiList.createSolution, dialogProp.model);
  }

  async function handleConfirmUpdate() {
    await $http.post(apiList.updateSolution, dialogProp.model);
  }



  function handleAdd() {
    action.value = "A";
    dialogVisible.value = true;
    dialogProp.model.solutionName = "流程方案";
    dialogProp.title = "新增流程方案";
  }

  function handledelete(row = null) {
    const tip = row ? `确认删除【${row.solutionName}】？` : "确认删除选中的方案？";
    const params = row
      ? [row.solutionId]
      : listPageRef.value?.getSelection().map((select) => select.solutionId);
    $confirm(tip, "提示", {
      type: "warning",
    })
      .then(async (_) => {
        await $http.post(apiList.deleteProSolution, params);
        $message.success("删除成功");
        queryProcessProject();
      })
      .catch((_) => {});
  }

  function handleUpdate(row) {
    action.value = "U";
    dialogVisible.value = true;
    dialogProp.title = "编辑流程方案";
    nextTick(() => {
      Object.assign(dialogProp.model, pick(row, Object.keys(dialogProp.model)));
    });
  }

  function handlePublish(row = null) {
    if (!row) {
      const flag = listPageRef.value?.getSelection()?.every((item) => item.status !== 1);
      if (!flag) {
        $message.warning("已发布的流程不能再次发布");
        return;
      }
    }
    const tip = row ? `确认发布流程【${row.solutionName}】？` : "确认发布所有选中的流程方案？";
    const params = row
      ? [row.solutionId]
      : listPageRef.value?.getSelection()?.map((item) => item.solutionId);
    const setVersionMain = ref(false);
    const confirmP =
      row && row.status !== 0
        ? $messageBox({
            type: "warning",
            title: "发布提示",
            message: () =>
              h("div", [
                h(
                  ElCheckbox,
                  {
                    modelValue: setVersionMain.value,
                    onChange: (val) => {
                      setVersionMain.value = val;
                    },
                    checked: setVersionMain.value,
                  },
                  ["是否设置为主版本?"],
                ),
                h(
                  "p",
                  {
                    style: {
                      fontSize: "12px",
                      color: "#666",
                    },
                  },
                  ["未勾选时，以前设置或最新的发布版本为主版本"],
                ),
              ]),
            showCancelButton: true,
            confirmButtonText: "确定",
            cancelButtonText: "取消",
          })
        : $confirm(tip, "提示", {
            type: "warning",
          });
    confirmP
      .then(async (_) => {
        const res = await $http.post(apiList.publishProSolution, params);
        if (res.response?.status === 200 && setVersionMain.value) {
          await $http.post(apiList.setValidStatus, {
            processDefinitionId: res.data[0],
            validStatus: 1,
          });
        }
        $message.success("发布成功");
        queryProcessProject();
        refreshProcessIns(row);
      })
      .catch((_) => {});
  }

  async function handleCopy(row = null) {
    const genId = customAlphabet(
      "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ_abcdefghijklmnopqrstuvwxyz",
      6,
    );
    await $http.post(apiList.copySolution, {
      solutionId: row?.solutionId,
      solutionKey: "bp_" + genId(),
      solutionName: row?.solutionName + "副本",
    });
    $message.success("复制成功");
    queryProcessProject();
  }

  function handleRevoke(row = null) {
    if (!row) {
      const flag = listPageRef.value?.getSelection()?.every((item) => item.status === 1);
      if (!flag) {
        $message.warning("未发布的流程不需要撤回");
        return;
      }
    }
    const tip = row ? `确认撤回流程【${row.solutionName}】？` : "确认撤回所有选中的流程方案？";
    const params = row
      ? [row.solutionId]
      : listPageRef.value?.getSelection()?.map((item) => item.solutionId);
    $confirm(tip, "提示", {
      type: "warning",
    })
      .then(async (_) => {
        await $http.post(apiList.unDeployProSolution, params);
        $message.success("撤回成功");
        queryProcessProject();
      })
      .catch((_) => {});
  }

  function handleClearStatusFilter() {
    queryParams.statuses = [];
    queryProcessProject();
  }

  function handleSelectStatus({ value }) {
    const index = queryParams.statuses.indexOf(value);
    if (index === -1) {
      queryParams.statuses.push(value);
    } else {
      queryParams.statuses.splice(index, 1);
    }
    queryProcessProject();
  }

  async function queryProcessTemplate() {
    const { data } = await $http.post(apiList.queryProcessTemplate, {
      pageNum: 1,
      pageSize: 0,
    });
    return data.map((item) => {
      // 旧版流程图模版不可选
      return {
        ...item,
        disabled: item.paintTool !== "antvx6",
      };
    });
  }

  // 导入

  function handleImport() {
    action.value = "I";
    dialogVisible.value = true;
    dialogProp.title = "导入流程方案";
    nextTick(() => {
      dialogProp.model.category = queryParams.category;
    });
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
    const valueArr = file.file.name.split(".");
    if (valueArr.length > 2) {
      $message.warning("文件名不能包含.字符");
      return false;
    } else if (valueArr.length < 2) {
      $message.warning("仅支持bpmn, json 文件");
      return false;
    } else {
      dialogProp.model.solutionName = valueArr[0];
      dialogProp.model.exportFileType = valueArr[1];
    }
    return true;
  }

  async function handleConfirmImport() {
    if (!fileList.value.length) {
      $message.warning("没有选择上传文件");
      return false;
    }
    const formData = new FormData();
    const {
      solutionName,
      solutionKey,
      category,
      description,
      processSolutionUserLinkValue,
      exportFileType,
    } = dialogProp.model;
    formData.append(
      "solutionParam",
      JSON.stringify({
        solutionName,
        solutionKey,
        category,
        description,
        processSolutionUserLinkValue,
        exportFileType,
      }),
    );
    formData.append("file", fileList.value[0]);
    await $http.post(apiList.importSolution, formData);
  }

  function handleSelectionChange(selection) {
    listBtns[2].items?.forEach((item) => {
      item.disabled = !selection.length;
    });
  }

  const categoryList = ref([]);
  async function handleQueryCategoryList() {
    const { data } = await $http.post(apiList.categoryList, { type: "workflow" });
    categoryList.value = data;
    dialogProp.items[2].moldProps!.data = data;
  }

  onMounted(async () => {
    handleQueryCategoryList();
    // 查询流程模板
    // dialogProp.items[0].moldProps!.options = await queryProcessTemplate();
    // 挂载刷新方法到window，用于提供子窗口触发刷新父窗口list数据
    window["__refreshPageList_config"] = () => {
      queryProcessProject();
    };
  });
</script>

<style scoped lang="scss">
  .process-manage {
    :deep(.kui-layout.is-block)
      > .kui-main
      > .kui-main-content.use-scrollbar
      > .el-scrollbar
      > .el-scrollbar__wrap
      > .el-scrollbar__view {
      padding-top: 0;
      // padding-bottom: 0;
    }
    .kui-tabs {
      height: 100%;
      // display: flex;
      // flex-direction: column;
      .el-tabs__content {
        flex: 1;
        > [role="tabpanel"] {
          height: 100%;
        }
      }
    }
  }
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

  .batch-btns {
    border-color: #d8d8d8;
    color: #364358;
  }

  :deep(.kui-process-config .kui-table-page .kui-table-wrapper .delete-btn) {
    color: #f04730 !important;
  }

  .header-title-slot {
    .status-popover-reference {
      position: relative;
      font-weight: normal;
      font-size: 14px;
      margin-left: 16px;
      padding: 0 16px;

      .kui-tag + .kui-tag {
        margin-left: 8px;
      }

      &:hover {
        .kui-icon-caret-bottom-fill {
          transform: rotate(180deg);
        }
      }

      .kui-icon-caret-bottom-fill {
        margin-left: 8px;
        color: #a4a9b1;
        transition: transform 0.3s;
      }

      &::before {
        content: "";
        position: absolute;
        width: 1px;
        height: 24px;
        background-color: #c9ccd0;
        left: 0;
        top: -4px;
      }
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
</style>
<style lang="scss">
  .el-popover.el-popper.status-popover {
    width: 188px !important;
    padding-left: 0;
    padding-right: 0;

    .status-popover-header {
      line-height: 14px;
      padding: 0 16px 12px 16px;
      border-bottom: 1px solid #e6e6e6;
      display: flex;
      align-items: center;

      .status-selected-count {
        color: #6c7481;
      }

      .split {
        display: inline-block;
        margin: 0 8px;
        width: 1px;
        height: 14px;
        background-color: #e6e6e6;
      }

      .clear-selected {
        color: var(--kui-color-primary);
        cursor: pointer;
      }
    }

    .status-popover-item {
      height: 36px;
      padding: 0 16px;
      cursor: pointer;
      display: flex;
      justify-content: space-between;
      align-items: center;

      .kui-icon-check {
        color: var(--kui-color-primary);
      }
    }
  }
</style>
