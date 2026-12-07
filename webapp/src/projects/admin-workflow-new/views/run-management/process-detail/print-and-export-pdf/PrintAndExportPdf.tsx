import { defineComponent, h, ref, computed, getCurrentInstance } from "vue";
import { FormDetail } from "/@/projects/admin-workflow-new/form-designer";
import ApiList from "@/projects/admin-workflow-new/url.config";
import { PrintService } from "./services/PrintService";
import { useProcessLog } from "./hooks/useProcessLog";
import "./PrintAndExportPdf.scss";

export default defineComponent({
  name: "PrintAndExportPdf",
  components: {
    FormDetail,
  },
  props: {
    id: {
      type: String,
      default: "",
    },
    processInstanceId: {
      type: String,
      default: "",
    },
    starter: {
      type: String,
      default: "",
    },
    processInstanceSeq: {
      type: String,
      default: "",
    },
    processDefinitionKey: {
      type: String,
      default: "",
    },
    processDefinitionId: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    const { $http } = getCurrentInstance()?.proxy!;
    const loading = ref(false);
    const { processLog } = useProcessLog(props.processInstanceId);
    const btns = reactive([
      {
        text: "打印",
        onClick: handlePrint,
        loading: false,
      },
      {
        text: "导出",
        onClick: handleExportPDF,
        loading: false,
      },
    ]);

    const formInfo = ref({});
    const processInfo = ref({});

    async function getProcessInfo() {
      const { processInstanceId, processDefinitionKey, processDefinitionId } = props;
      loading.value = true;
      try {
        const [processDetail, _processInfo] = await Promise.all([
          $http.get(ApiList.processInstanceDetail, {
            processInstanceId,
          }),
          $http?.get(ApiList.processSysForm, {
            processInstanceId,
            processDefinitionKey,
            processDefinitionId,
          }),
        ]);

        formInfo.value = processDetail.data;
        processInfo.value = _processInfo.data;
      } catch (error) {
        console.error("获取流程信息失败:", error);
      } finally {
        loading.value = false;
      }
    }

    onMounted(async () => {
      await getProcessInfo();
    });

    const starter = computed(() => formInfo.value?.processInfo?.starterName);

    function isEmptyValue(value: any): boolean {
      if (value === undefined || value === null || value === "") {
        return true;
      }
      if (Array.isArray(value) && value.length === 0) {
        return true;
      }
      if (typeof value === "object" && value !== null && Object.keys(value).length === 0) {
        return true;
      }
      return false;
    }

    function areValuesEqual(value1: any, value2: any): boolean {
      if (isEmptyValue(value1) && isEmptyValue(value2)) {
        return true;
      }
      return value1 === value2;
    }

    const items = [
      {
        prop: "taskStartTime",
        label: "时间",
      },
      {
        prop: "taskName",
        label: "节点",
      },
      {
        prop: "assignee",
        label: "操作人",
      },
      {
        prop: "comment",
        label: "审批意见",
      },
      {
        prop: "changedVars",
        label: "修改值",
        renderCell: (row) => {
          return h(
            "ul",
            row.changedVars
              .filter((field) => !areValuesEqual(field.itemValue, field.oldValue))
              .map((field) =>
                h("li", [
                  h("span", field.itemName + ": "),
                  h("span", field.oldValue ?? "null"),
                  h("span", " -> "),
                  h("span", field.itemValue),
                ]),
              ),
          );
        },
      },
    ];

    function handleExportPDF() {
      btns[1].loading = true;
      loading.value = true;
      setTimeout(async () => {
        try {
          const element = document.getElementById("printArea");
          if (!element) return;
          await PrintService.exportPDF(element, `${props.processInstanceSeq}.pdf`);
        } catch (error) {
          console.error("导出PDF失败:", error);
        } finally {
          btns[1].loading = false;
          loading.value = false;
        }
      });
    }

    function handlePrint() {
      btns[0].loading = true;
      loading.value = true;
      setTimeout(async () => {
        try {
          const content = document.getElementById("printArea");
          if (!content) return;
          await PrintService.print(content);
        } catch (error) {
          console.error("打印失败:", error);
        } finally {
          btns[0].loading = false;
          loading.value = false;
        }
      });
    }

    return () => (
      <div class="print-container">
        <div class="button-group">
          {btns.map((btn) => (
            <kui-button {...btn}></kui-button>
          ))}
        </div>
        <div class="content-wrapper">
          <div id="printArea">
            <div class="print-title">{props.processInstanceSeq}</div>
            <div class="print-info">
              <div class="info-item">
                <span>编号：</span>
                <span style={{ fontWeight: "bold" }}>{props.processInstanceSeq}</span>
              </div>
              <div>
                <span>发起人：</span>
                <span style={{ fontWeight: "bold" }}>{props.starter}</span>
              </div>
            </div>
            <form-detail
              {...formInfo.value}
              processInfo={processInfo.value}
              form-read-only
            ></form-detail>
            <div class="approval-record">
              <div class="record-title">审批记录</div>
              <kui-table
                show-overflow-tooltip={false}
                items={items}
                data={processLog.value}
              ></kui-table>
            </div>
          </div>
          {loading.value && <div class="loading-mask" v-loading={loading.value}></div>}
        </div>
      </div>
    );
  },
});
