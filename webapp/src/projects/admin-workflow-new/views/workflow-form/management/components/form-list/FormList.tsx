import { defineComponent, getCurrentInstance } from "vue";
import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
import { DEPLOY_STATUS, FORM_TYPE, STATUS_LIST, FORM_TYPE_OPTIONS } from "../../const";
import ListPage from "/@/projects/admin-workflow-new/components/list-page/index";
import { useAPI } from "/@/projects/admin-workflow-new/form-designer";
import apiList from "/@/projects/admin-workflow-new/url.config";
import { debounce, pick } from "lodash-es";
import ProcessStatusTag from "/@/projects/admin-workflow-new/components/process-status-tag/index";
export default defineComponent({
  name: "FormList",
  components: {
    ListPage,
  },
  props: {
    category: {
      type: Object,
      default: () => [],
    },
  },
  setup(props, { emit, expose }) {
    const { $http, $message, $confirm } = getCurrentInstance()?.proxy!;
    const { renderIdTag } = useDynamicComponents();
    const api = useAPI();
    const listPageRef = ref(null);

    const deployTableItems = [
      {
        prop: "deployVersion",
        label: "版本号",
      },
      {
        prop: "deployAt",
        label: "发布时间",
      },
      {
        type: "button",
        width: 250,
        btnFilter: (row, btn) => row.workflowPageType === "FROM" || btn.key === "view",
        btns: [
          {
            text: "重设计",
            click: handleReDesign,
          },
          {
            text: "复制地址",
            click: handleCopyUrl,
          },
          {
            key: "view",
            text: "查看",
            click: handleView,
          },
        ],
      },
    ];

    const action = ref("");

    const listBtns = reactive([
      {
        text: "新增",
        icon: "kui-icon-plus",
        click: handleAdd,
      },
      {
        text: "发布",
        icon: "kui-icon-promotion",
        type: "default",
        disabled: true,
        click: handleDeploy,
      },
      // {
      //   text: "删除",
      //   icon: "kui-icon-delete",
      //   type: "default",
      //   class: "delete-btn",
      //   disabled: true,
      // },
    ]);

    const listItems = reactive([
      {
        type: "select",
      },
      {
        type: "title",
        prop: "workflowPageName",
      },
      {
        type: "expand",
        label: "版本",
      },
      {
        prop: "workflowPageCode",
      },
      {
        prop: "id",
        label: "编号",
      },
      {
        prop: "workflowPageType",
        label: "表单类型",
      },
      {
        type: "button",
        btnFilter: (btn, row) => {
          if (row.workflowPageType === "URL") {
            return btn.key !== "design";
          }
          return true;
        },
        btns: [
          {
            key: "design",
            text: "设计",
            icon: "kui-icon-flow",
            click: handleDesign,
          },
          {
            key: "edit",
            text: "编辑",
            icon: "kui-icon-edit",
            click: handleUpdate,
          },
          {
            key: "deploy",
            text: "发布",
            icon: "kui-icon-promotion",
            click: handleDeploy,
          },
          {
            key: "copy",
            text: "复制",
            icon: "kui-icon-copy",
            click: handleCopy,
          },
          {
            key: "delete",
            text: "删除",
            icon: "kui-icon-delete",
            class: "delete-btn",
            click: handleDelete,
          },
          {
            key: "move",
            text: "调整类别",
            icon: "kui-icon-move",
            click: handleMigrate,
          },
        ],
      },
    ]);

    const queryParams = reactive<{
      workflowPageName: string;
      workflowPageCode: string;
      deployStatus: string;
      groupId: number | string;
    }>({
      workflowPageName: "",
      workflowPageCode: "",
      deployStatus: "",
      groupId: -1,
    });

    const dialogVisible = ref(false);

    const dialogProps = reactive({
      title: "",
      model: {
        id: "",
        groupId: -1,
        workflowPageName: "",
        workflowPageCode: "",
        workflowPageType: "FROM",
        workflowPageMeta: "",
        template: null,
      },
      items: [
        {
          mold: "tree-select",
          prop: "groupId",
          label: "所属分类",
          data: [],
        },
        {
          mold: "radio-group",
          prop: "workflowPageType",
          label: "表单类型",
          moldProps: {
            options: FORM_TYPE_OPTIONS,
            onChange: handleToggleFormItems,
          },
        },
        {
          prop: "workflowPageName",
          label: "表单名称",
          rules: [{ valid: "length[1,64]" }],
          required: true,
          width: "100%",
        },
        {
          prop: "workflowPageCode",
          label: "表单代码",
          rules: [{ valid: "length[1,64]" }],
          required: true,
          width: "100%",
        },
        {
          prop: "workflowPageMeta",
          label: "表单URL",
          required: true,
          width: "100%",
        },
      ],
    });

    const DialogFormItemMap = {
      A: {
        showFields: [
          "groupId",
          "workflowPageType",
          "workflowPageName",
          "workflowPageCode",
          "workflowPageMeta",
          "template",
        ],
      },
      U: {
        showFields: ["workflowPageName", "workflowPageCode", "workflowPageMeta"],
        disabledFields: ["workflowPageCode"],
      },
      C: {
        showFields: ["workflowPageName", "workflowPageCode", "workflowPageMeta"],
      },
      M: {
        showFields: ["groupId"],
      },
    };

    watch(
      () => props.category,
      () => {
        dialogProps.items[0].data = [
          {
            label: "全部分类",
            value: -1,
            children: props.category,
          },
        ];
      },
    );

    // const category = computed(() => {
    //   return [
    //     {
    //       label: "全部分类",
    //       value: -1,
    //       children: props.category,
    //     },
    //   ];
    // });

    /**
     * 根据不同的操作类型，显示不同的表单项
     */
    const dialogItems = computed(() => {
      return dialogProps.items.filter((item) => {
        if (DialogFormItemMap[action.value]?.showFields?.includes(item.prop)) {
          item.disabled = DialogFormItemMap[action.value].disabledFields?.includes(item.prop);
          return true;
        }
      });
    });

    async function handleReDesign(row) {
      await $confirm(`将使用选定版本元数据覆盖当前表单未发布的元数据，是否继续？`, "确认", {
        type: "warning",
      });
      const { workflowPageCode, deployVersion, id } = row;
      // 低码设计器根据pageId获取页面元数据的时候，获取的是最近一次保存的元数据，
      // 打开指定版本的时候需要先获取到指定版本的数据保存一下
      const { data } = await api.queryPageInstanceMeta(workflowPageCode, deployVersion);
      await api.savePageMeta(
        id,
        data.pageMeta || {},
        (data.globalVarList || []).map((i) => i.name),
      );
      handleDesign(row);
    }

    function handleCopyUrl(row) {
      const { workflowPageCode, deployVersion, workflowPageName } = row;
      const route = `/#/admin-workflow-new/views/workflow-form/renderer/index?pageCode=${workflowPageCode}&version=${deployVersion}&pageTitle=${workflowPageName}`;
      if (navigator.clipboard && window.isSecureContext) {
        // navigator clipboard 向剪贴板写文本
        $message({
          message: "内容已复制到剪贴板",
          type: "success",
        });
        return navigator.clipboard.writeText(route);
      } else {
        // 创建textarea
        const textArea = document.createElement("textarea");
        textArea.value = route;
        // 使textarea不在viewport，同时设置不可见
        document.body.appendChild(textArea);
        textArea.focus();
        textArea.select();
        $message({
          message: "内容已复制到剪贴板",
          type: "success",
        });
        return new Promise((res, rej) => {
          // 执行复制命令并移除文本框
          document.execCommand("copy") ? res() : rej();
          textArea.remove();
        });
      }
    }

    function handleView(row) {
      if (row.workflowPageType !== "URL") {
        viewInstance(row.workflowPageCode, row.deployVersion, row.workflowPageName);
        return;
      }
      const { workflowPageMeta, workflowPageType } = row;
      const query = [
        "formType=" + workflowPageType,
        "formURL=" + encodeURIComponent(workflowPageMeta),
      ];
      const { origin, pathname } = location;
      window.open(
        origin +
          pathname +
          "#/admin-workflow-new/views/workflow-form/renderer/index?" +
          query.join("&"),
        "_blank",
        "",
      );
    }

    function viewInstance(pageCode, version, pageTitle) {
      const query = ["pageCode=" + pageCode, "version=" + version, "pageTitle=" + pageTitle];
      const { origin, pathname } = location;
      window.open(
        origin +
          pathname +
          "#/admin-workflow-new/views/workflow-form/renderer/index?" +
          query.join("&"),
        "_blank",
        "",
      );
    }

    async function handleToggleFormItems() {
      if (dialogProps.model.workflowPageType === "FROM") {
        formRef.value?.hideFields(["workflowPageMeta"]);
        formRef.value?.showFields(["template"]);
      } else {
        formRef.value?.hideFields(["template"]);
        formRef.value?.showFields(["workflowPageMeta"]);
      }
    }

    const handleSearch = debounce(queryListPage, 300);

    function queryListPage() {
      listPageRef.value?.queryPage();
    }

    function handleSelectStatus(value) {
      queryParams.deployStatus = queryParams.deployStatus === value ? "" : value;
      queryListPage();
    }

    function handleUpdateGroupId(value: string | number) {
      queryParams.groupId = value;
      queryListPage();
    }

    function handleAdd() {
      dialogProps.title = "新增表单";
      action.value = "A";
      dialogVisible.value = true;
      nextTick(() => {
        handleToggleFormItems();
      });
    }

    function handleDelete(row) {
      $confirm(`确认删除表单【${row.workflowPageName}】？`, "提示", {
        type: "warning",
      })
        .then(async (_) => {
          await $http.post(apiList.pageDelete, { id: row.id });
          $message.success("删除成功");
          queryListPage();
        })
        .catch((_) => {});
    }

    function handleUpdate(rowData) {
      action.value = "U";
      dialogProps.title = "编辑表单";
      dialogVisible.value = true;
      nextTick(() => {
        Object.assign(dialogProps.model, pick(rowData, Object.keys(dialogProps.model)));
        handleToggleFormItems();
      });
    }

    function handleDesign(rowData) {
      const query = [
        "from=form",
        "pageId=" + rowData.id,
        "metatitle=" + encodeURIComponent(rowData.workflowPageName),
      ];
      const { origin, pathname } = location;
      window.open(
        origin +
          pathname +
          "#/admin-workflow-new/views/workflow-form/designer/index?" +
          query.join("&"),
        "_blank",
        "",
      );
    }

    async function handleDeploy(rowData) {
      const selections = rowData ? [rowData] : listPageRef.value?.getSelection();
      const flag = (rowData ? [rowData] : listPageRef.value?.getSelection()).every(
        (form) => form.deployStatus !== DEPLOY_STATUS.DEPLOYED,
      );
      if (!flag) {
        $message.warning("请选择未部署的表单");
        return;
      }
      const totalPageMetaData = await Promise.all(
        selections
          .filter((selection) => selection.workflowPageType === FORM_TYPE.FROM)
          .map((selection) => api.queryPageMeta(selection.id)),
      );
      // 存在没有任何设计过的表单，不允许发布，造成页面卡死
      if (totalPageMetaData.find((page) => !page.data.pageMeta)) {
        $message.warning("存在未设计的表单");
        return;
      }
      const tip = rowData ? `确认发布流程【${rowData.workflowPageName}】？` : "确认发布所选流程？";
      $confirm(tip, "提示", {
        type: "warning",
      })
        .then(async (_) => {
          const params = {
            idList: selections.map((selection) => selection.id),
          };
          await $http.post(apiList.pagePublish, params);
          $message.success("发布成功");
          queryListPage();
        })
        .catch((_) => {});
    }

    function handleMigrate(rowData) {
      action.value = "M";
      dialogProps.title = "调整类别";
      dialogVisible.value = true;
      nextTick(() => {
        dialogProps.model.groupId = rowData.groupId;
        dialogProps.model.id = rowData.id;
        handleToggleFormItems();
      });
    }

    function handleCopy(rowData) {
      action.value = "C";
      dialogProps.title = "复制表单";
      dialogVisible.value = true;
      nextTick(() => {
        Object.assign(dialogProps.model, pick(rowData, Object.keys(dialogProps.model)));
        dialogProps.model.workflowPageName = rowData.workflowPageName + "_副本";
        dialogProps.model.workflowPageCode = rowData.workflowPageCode + "_copy";
        handleToggleFormItems();
      });
    }

    async function handleConfirm() {
      await formRef.value.validate();
      let msg = "操作成功";
      switch (action.value) {
        case "A":
          await handleConfirmAdd();
          msg = "新增成功";
          break;
        case "U":
          await handleConfirmUpdate();
          msg = "修改成功";
          break;
        case "C":
          await handleConfirmCopy();
          msg = "复制成功";
          break;
        case "M":
          await handleConfirmMigrate();
          break;
        default:
          break;
      }
      $message.success(msg);
      handleCancel();
      queryListPage();
    }

    const formRef = ref();
    function handleCancel() {
      dialogVisible.value = false;
      formRef.value?.resetFields();
      action.value = "";
      dialogProps.title = "";
      dialogProps.model = {
        id: "",
        groupId: -1,
        workflowPageName: "",
        workflowPageCode: "",
        workflowPageType: "FROM",
        workflowPageMeta: "",
        template: null,
      };
    }

    async function handleConfirmAdd() {
      await $http.post(apiList.pageCreate, dialogProps.model);
    }

    async function handleConfirmUpdate() {
      await $http.post(apiList.pageUpdate, dialogProps.model);
    }

    async function handleConfirmCopy() {
      await $http.post(apiList.pageCopy, dialogProps.model);
    }

    async function handleConfirmMigrate() {
      await $http.post(apiList.pageMove, {
        groupId: dialogProps.model.groupId,
        id: dialogProps.model.id,
      });
    }

    function handleSelectionChange(selection) {
      listBtns[1].disabled = selection.length === 0;
    }

    function getFormDeployData(row) {
      return row.deployInfo?.map((item) => {
        return {
          ...row,
          ...item,
        };
      });
    }

    expose({
      handleUpdateGroupId,
    });

    return () => (
      <>
        <list-page
          ref={listPageRef}
          btns={listBtns}
          header-title="表单"
          query-url={apiList.pageList}
          query-params={queryParams}
          items={listItems}
          onSelectionChange={handleSelectionChange}
        >
          {{
            headerTitle: () => (
              <div class="header-title-slot">
                <span>表单</span>
                <kui-popover popper-class="status-popover">
                  {{
                    reference: () => (
                      <span class="status-popover-reference">
                        <span>全部状态</span>
                        <i class="kui-icon-caret-bottom-fill"></i>
                      </span>
                    ),
                    default: () => (
                      <div>
                        <ul>
                          {Object.keys(STATUS_LIST).map((key) => (
                            <li class="status-popover-item" onClick={() => handleSelectStatus(key)}>
                              <span>{STATUS_LIST[key].text}</span>
                              {queryParams.deployStatus === key ? (
                                <i class="kui-icon-check"></i>
                              ) : null}
                            </li>
                          ))}
                        </ul>
                      </div>
                    ),
                  }}
                </kui-popover>
              </div>
            ),
            expand: ({ row }) => (
              <kui-table items={deployTableItems} data={getFormDeployData(row)} border></kui-table>
            ),
            workflowPageCode: ({ value }) => renderIdTag(value),
            workflowPageType: ({ value }) => (
              <span>{FORM_TYPE_OPTIONS.find((item) => item.value === value)?.label}</span>
            ),
            workflowPageName: ({ data }) => (
              <div class="custom-title">
                <span class="title-content">{data.workflowPageName}</span>
                <ProcessStatusTag status={data.deployStatus} enumObj={STATUS_LIST} />
              </div>
            ),
            toolbarRight: () => (
              <>
                <kui-input
                  placeholder="请输入表单名称"
                  v-model={queryParams.workflowPageName}
                  clearable
                  onInput={handleSearch}
                ></kui-input>
                <kui-button
                  icon="kui-icon-refresh"
                  class="ml-8px w-32px"
                  type=""
                  onClick={queryListPage}
                ></kui-button>
              </>
            ),
          }}
        </list-page>
        <kui-dialog
          title={dialogProps.title}
          v-model={dialogVisible.value}
          ok-callback={handleConfirm}
          cancel-callback={handleCancel}
          show-close={false}
        >
          <kui-form
            ref={formRef}
            items={dialogItems.value}
            model={dialogProps.model}
            colNum={1}
          ></kui-form>
        </kui-dialog>
      </>
    );
  },
});
