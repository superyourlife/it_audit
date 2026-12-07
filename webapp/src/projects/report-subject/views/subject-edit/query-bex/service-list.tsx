import { defineComponent, ref, onMounted, computed } from "vue";
import { ElMessage, ElMessageBox } from "element-plus";
import { Delete, Edit, Plus } from "@szkingdom.koca/icons-vue";
import {
  queryBexServiceList,
  createBexService,
  updateBexService,
  deleteBexService,
} from "/@/projects/report-subject/service";
import { Tooltip } from "/@/projects/report-subject/components";
import { urlWithNoEscape } from "@/projects/report-subject/utils";
import { usePageContext } from "@szkingdom.koca/template/hooks/component/usePageContext";
import { useI18n } from "@szkingdom.koca/template/hooks";

export default defineComponent({
  name: "ServiceList",
  props: {
    modelValue: {
      type: String,
      default: "",
    },
  },
  emits: ["update:modelValue"],
  setup(props, { emit }) {
    const { t } = useI18n();
    usePageContext();
    const listRef = ref<any>(null);
    const formRef = ref();
    const list = ref<any[]>([]);
    const createEditVisible = ref(false);
    const isCreate = ref(false);
    const createEditModel = ref<Record<string, any>>({});


    const selectServiceCode = computed({
      get() {
        return props.modelValue;
      },
      set(val) {
        emit("update:modelValue", val);
      },
    });

    const formItems = computed(() => {
      return [
        {
          label: t("reportSubject.queryBex.serviceList.serviceName"),
          prop: "serviceName",
          required: true,
          rules: [{ valid: "length[1,32]" }],
        },
        {
          label: t("reportSubject.queryBex.serviceList.serviceCode"),
          prop: "serviceCode",
          required: true,
          disabled: !isCreate.value,
          rules: [
            { valid: "length[1,32]" },
            { validator: urlWithNoEscape(), trigger: "blur" },
          ],
        },
        {
          label: t("reportSubject.queryBex.serviceList.contextPath"),
          prop: "contextPath",
          required: false,
          rules: [{ valid: "length[0,128]" }],
        },
      ];
    });

    const queryServiceList = async () => {
      const data = await queryBexServiceList();
      list.value = data;

      if (!selectServiceCode.value) {
        const localService = list.value.find((i) => i.isLocal);

        listRef.value?.setCurrentKey?.(localService?.serviceCode);
        selectServiceCode.value = localService?.serviceCode;
      }
    };

    const btnsToolbar = computed(() => {
      return [
        {
          type: "default",
          text: "",
          icon: Plus,
          class: "add-btn",
          click() {
            startCreate();
          },
        },
      ];
    });

    onMounted(() => {
      queryServiceList();
    });

    const onNodeClick = (data) => {
      selectServiceCode.value = data.serviceCode;
    };

    const startCreate = () => {
      createEditVisible.value = true;
      isCreate.value = true;
      createEditModel.value = {};
    };

    const startEdit = (data = {}) => {
      createEditVisible.value = true;
      isCreate.value = false;
      createEditModel.value = { ...data };
    };

    const confirmAddEdit = async () => {
      await formRef.value?.validate();

      const apiMethod = isCreate.value ? createBexService : updateBexService;
      await apiMethod(createEditModel.value);
      ElMessage.success(
        isCreate.value
          ? t("reportSubject.queryBex.serviceList.addSuccess")
          : t("reportSubject.queryBex.serviceList.editSuccess")
      );
      createEditVisible.value = false;
      queryServiceList();
    };

    const deleteApp = async (data) => {
      await ElMessageBox.confirm(
        t("reportSubject.queryBex.serviceList.confirmDeleteContent", {
          name: data.serviceName,
          code: data.serviceCode,
        }),
        t("reportSubject.queryBex.serviceList.confirmDeleteTitle"),
        {
          confirmButtonText: t("reportSubject.common.confirm"),
          cancelButtonText: t("reportSubject.common.cancel"),
          type: "warning",
        }
      );
      await deleteBexService({ id: data.id });
      ElMessage.success(t("reportSubject.queryBex.serviceList.deleteSuccess"));
      queryServiceList();
    };

    return () => {
      return (
        <kui-field title={t("reportSubject.queryBex.serviceList.listTitle")} hairline={false} height="100%">
          <kui-list
            ref={listRef}
            style={{
              height: "100%",
            }}
            data={list.value}
            row-height={60}
            row-gap={0}
            filterable={true}
            filter-key={["serviceName", "serviceCode"]}
            value-key="serviceCode"
            showOverflowTooltip={false}
            showWithHtml={false}
            placeholder={t("reportSubject.queryBex.serviceList.placeholder")}
            onNodeClick={onNodeClick}
            btns-toolbar={btnsToolbar.value}
            btns-toolbar-float="right"
          >
            {{
              label: (row) => {
                return (
                  <>
                    <Tooltip class="service-name" content={row.isLocal ? t("reportSubject.queryBex.serviceList.localServiceName") : row.serviceName} />
                    {row.isLocal && <kui-tag type="default">{t("reportSubject.queryBex.serviceList.defaultTag")}</kui-tag>}

                    <Tooltip content={row.serviceCode} />
                  </>
                );
              },
              "label-right": (data) =>
                !data.isLocal && (
                  <div class="node-label-right">
                    <kui-tooltip content={t("reportSubject.queryBex.serviceList.edit")}>
                      <kui-icon
                        size={14}
                        icon={Edit}
                        onClick={() => startEdit(data)}
                      />
                    </kui-tooltip>
                    <kui-tooltip content={t("reportSubject.queryBex.serviceList.delete")}>
                      <kui-icon
                        size={14}
                        color="#f45e6c"
                        icon={Delete}
                        onClick={() => deleteApp(data)}
                      />
                    </kui-tooltip>
                  </div>
                ),
            }}
          </kui-list>
          <kui-dialog
            v-model={createEditVisible.value}
            width="570px"
            title={`${isCreate.value ? t("reportSubject.queryBex.serviceList.dialogTitleCreate") : t("reportSubject.queryBex.serviceList.dialogTitleEdit")}`}
            ok-callback={confirmAddEdit}
            destroy-on-close
          >
            <kui-form
              ref={formRef}
              model={createEditModel.value}
              items={formItems.value}
              width="100%"
              col-num={1}
            />
          </kui-dialog>
        </kui-field>
      );
    };
  },
});
