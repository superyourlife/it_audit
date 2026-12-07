import { defineComponent, getCurrentInstance, onMounted } from "vue";
import { Renderer } from "/@/projects/admin-workflow-new/form-designer";
import apiList from "/@/projects/admin-workflow-new/url.config";
import { Tooltip } from "@szkingdom.koca/ui";
import { pick } from "lodash-es";
import "./FormTemplate.scss";
export default defineComponent({
  name: "FormTemplate",
  directives: { Tooltip },
  components: {
    Renderer,
  },
  setup() {
    const { $http, $confirm, $message } = getCurrentInstance()?.proxy!;
    const templateList = ref([]);
    const total = ref(0);

    const dialogFormRef = ref(null);
    const dialogFormProp = reactive({
      model: {
        tmplName: "",
        id: "",
      },
      items: [
        {
          type: "input",
          prop: "tmplName",
          label: "模板名称",
          model: "tmplName",
          itemWidth: "100%",
          colspan: 1,
          rules: [
            { required: true, message: "请输入模板名称", trigger: "blur" },
            { valid: "length[1, 64]", trigger: "blur" },
          ],
        },
      ],
    });

    function handleAdd() {
      dialogFormRef.value?.showAddDialog(
        async (model) => {
          const { data } = await $http.post(apiList.saveWorkflowPageTmpl, {
            tmplName: model.tmplName,
            workflowPageMeta: JSON.stringify({}),
            metaCompJson: "",
            metaItemJson: "",
          });
          dialogFormRef.value?.hideDialog();
          handleQuery(true);
          handleDesign({ id: data, tmplName: model.tmplName });
        },
        (_) => {
          dialogFormRef.value?.hideDialog();
        },
      );
      return;
    }

    function handleDesign(template) {
      const { id, tmplName } = template;
      const query = ["from=template", "pageId=" + id, "metatitle=" + tmplName];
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

    const pageNum = ref(1);
    const pageSize = ref(10);
    async function handleQuery(reset = false) {
      if (reset) {
        pageNum.value = 1;
      }
      const { data, total: _total } = await $http.post("/workflow/page/tmpl/list", {
        pageNum: pageNum.value,
        pageSize: pageSize.value,
      });
      templateList.value = data.map((item) => {
        if (!item.workflowPageMeta) {
          item.workflowPageMeta = JSON.stringify({});
        }
        return item;
      });
      total.value = _total;
    }

    function handleSizeChange() {
      pageNum.value = 1;
      handleQuery();
    }

    function handleCurrentChange() {
      handleQuery();
    }


    function handleEdit(template) {
      dialogFormRef.value?.showUpdateDialog(template, async (data) => {
        const params = Object.assign({}, pick(template, ["tmplName", "id"]), data);
        await $http.post(apiList.updateWorkflowPageTmpl, params);
        handleQuery(true);
        dialogFormRef.value?.hideDialog();
        $message.success("修改成功");
      });
    }

    function handleDelete(template) {
      $confirm(`确定删除模板【${template.tmplName}】吗？`, "提示", {
        type: "warning",
      })
        .then(async (_) => {
          await $http.post(apiList.deleteWorkflowPageTmpl, { id: template.id });
          handleQuery(true);
          $message.success("已删除");
        })
        .catch((_) => {});
    }

    async function handleRefresh() {
      await handleQuery(true);
      $message.success("刷新成功");
    }

    onMounted(() => {
      handleQuery();
    });

    return () => (
      <>
        <div class="form-template">
          <div>
            <kui-button icon="kui-icon-plus" onClick={handleAdd}>
              新增
            </kui-button>
            <kui-button type="default" icon="kui-icon-refresh" onClick={handleRefresh}>
              刷新
            </kui-button>
          </div>
          <div class="template-list">
            {templateList.value.length ? (
              <kui-scrollbar>
                {templateList.value.map((templ) => {
                  let metaStr = {};
                  try {
                    metaStr = JSON.parse(templ.workflowPageMeta);
                  } catch (e) {
                    console.log(e);
                  }
                  return (
                    <div class="template-item">
                      <div class="template-preview">
                        <Renderer class="template-renderer" schema={metaStr} />
                        <div class="template-operation">
                          {/* <kui-button type="" onClick={() => handlePreview(templ)}>
                            查看
                          </kui-button> */}
                          <kui-button type="" onClick={() => handleDesign(templ)}>
                            设计
                          </kui-button>
                          <kui-button type="" onClick={() => handleEdit(templ)}>
                            编辑
                          </kui-button>
                          <kui-button type="" onClick={() => handleDelete(templ)}>
                            删除
                          </kui-button>
                        </div>
                      </div>
                      <div class="template-info">
                        <div class="template-name" v-tooltip={{ content: templ.tmplName }}>
                          {templ.tmplName}
                        </div>
                      </div>
                    </div>
                  );
                })}
              </kui-scrollbar>
            ) : (
              <kui-common-empty />
            )}
          </div>
          <kui-pagination
            v-model:current-page={pageNum.value}
            v-model:page-size={pageSize.value}
            layout="prev, pager, next, sizes"
            total={total.value}
            onSize-change={handleSizeChange}
            onCurrent-change={handleCurrentChange}
          ></kui-pagination>
        </div>
        <kui-dialog-page ref={dialogFormRef} title="表单模板" {...dialogFormProp}></kui-dialog-page>
      </>
    );
  },
});
