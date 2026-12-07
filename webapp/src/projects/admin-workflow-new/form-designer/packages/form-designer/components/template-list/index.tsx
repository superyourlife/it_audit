import "./index.scss";

import { Close } from "@szkingdom.koca/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { defineComponent, onMounted, reactive } from "vue";

import { useAPI } from "../../../form-lib/api";

import Renderer from "../../../form-renderer/renderer";

export default defineComponent({
  props: {
    modelValue: {
      type: Object,
      default: null,
    },
    pageSize: {
      type: Number,
      default: 8,
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const api = useAPI();

    const state = reactive({
      templateList: [],
      total: 0,
      curPage: 1,
    });

    const getTemplateList = async (pageSize = props.pageSize, pageNum = state.curPage) => {
      const { data, total } = await api.getWorkflowPageTmplList(pageSize, pageNum);
      state.templateList = data;
      state.total = total || 0;
    };

    const pickTemplate = (template) => {
      if (template.id === props.modelValue?.id) {
        emit("update:modelValue", null);
      } else {
        emit("update:modelValue", template);
      }
    };

    const handlePageChange = (curPage) => {
      state.curPage = curPage;
      getTemplateList(props.pageSize, curPage);
    };

    const handleDeleteTemplate = async (template) => {
      await ElMessageBox.confirm(`是否确定删除模版「${template.tmplName}」?`, "确认", {
        type: "warning",
      });
      await api.deleteWorkflowPageTmpl(template.id);
      ElMessage.success("模版删除成功");
      if (template.id === props.modelValue?.id) {
        emit("update:modelValue", null);
      }
      getTemplateList();
    };

    onMounted(() => {
      getTemplateList();
    });

    return () => {
      return (
        <div class="wf-template-container">
          {state.total > 0 ? (
            <>
              <div class="wf-template-list">
                {state.templateList.map((template: any) => {
                  let pageStr = "";
                  try {
                    pageStr = JSON.parse(template.workflowPageMeta || "{}");
                  } catch (e) {
                    console.log(e);
                  }
                  return (
                    <div
                      class={[
                        "wf-template-list-item",
                        template.id === props.modelValue?.id && "checked",
                      ]}
                      onClick={() => pickTemplate(template)}
                      key={template.id}
                    >
                      <div class="list-item-wrapper">
                        <Renderer class="list-item-renderer" schema={pageStr} />
                      </div>
                      <div class="list-item-title">{template.tmplName}</div>
                      <kui-button
                        class="list-item-deleteBtn"
                        icon={Close}
                        circle
                        size="small"
                        type="danger"
                        onClick={() => handleDeleteTemplate(template)}
                      />
                    </div>
                  );
                })}
              </div>
              <kui-pagination
                style="margin-top: 10px"
                background
                total={state.total}
                small={true}
                layout="prev, pager, next"
                onCurrentChange={handlePageChange}
              />
            </>
          ) : (
            <kui-empty empty-text="暂无可选模版" image />
          )}

          {props.modelValue && (
            <div class="wf-template-pickInfo">
              <span style="color: darkgray">已选择模版：</span>
              <span style="font-size: 14px; color: #000;">{props.modelValue.tmplName}</span>
            </div>
          )}
        </div>
      );
    };
  },
});
