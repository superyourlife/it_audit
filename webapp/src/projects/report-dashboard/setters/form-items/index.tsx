import { defineComponent, ref, watch } from "vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { cloneDeep } from "lodash-es";
import { VueDraggable } from "vue-draggable-plus";
import { customAlphabet } from "nanoid";
import { Plus, MoreFilled, Delete } from "@szkingdom.koca/icons-vue";
import { KuiJsonEditor } from "@szkingdom.koca.pro/json-editor";
import FormProps from "./formProps";
import LinkTreeSelect from "./LinkTreeSelect";
import "@szkingdom.koca.pro/json-editor/dist/es/style.css";
import "./index.scss";

const nanoid = customAlphabet("1234567890abcdef", 6);

const createProp = () => `prop_${nanoid()}`;

export default defineComponent({
  name: "FormItems",
  props: {
    modelValue: {
      type: Array,
      default: () => [],
    },
  },
  emits: ["update:modelValue", "change"],
  setup(props, { emit }) {
    const { t } = useI18n();
    const advanced = ref(false);
    const visible = ref(false);
    const items = ref<any>([]);
    const advancedModelValue = ref("");
    const currentPickItem = ref<any>(null);
    const dropdownItems = ref([
      {
        label: t("reportDashboard.manage.rightContainer.delete"),
        value: "delete",
        icon: Delete,
      },
    ]);

    watch(
      () => props.modelValue,
      () => {
        items.value = cloneDeep(props.modelValue);
      },
      { immediate: true },
    );

    const openDialog = () => {
      visible.value = true;
      if (!items.value.length) {
        handleAddItem();
      } else if (!currentPickItem.value) {
        currentPickItem.value = items.value[0];
      }
    };

    const switchMode = () => {
      advanced.value = !advanced.value;
      if (advanced.value) {
        advancedModelValue.value = JSON.stringify(items.value, null, 2);
      }
    };

    const handleAddItem = () => {
      const item = {
        label: t("reportDashboard.setters.formItems.unnamed"),
        prop: createProp(),
        mold: "input",
        controls: {},
      };
      items.value.push(item);
      currentPickItem.value = item;
    };

    const handleSubmit = () => {
      visible.value = false;
      emit(
        "update:modelValue",
        advanced.value ? JSON.parse(advancedModelValue.value) : [...items.value],
      );
      emit("change");
    };

    const handleCommand = (cmd, prop) => {
      if (cmd === "delete") {
        const index = items.value.findIndex((i) => i.prop === prop);
        if (index > -1) {
          items.value.splice(index, 1);
        }
        if (prop === currentPickItem.value?.prop) {
          currentPickItem.value = null;
        }
      }
    };

    return () => {
      return (
        <>
          <kui-button size="small" style="width: 100%" onClick={openDialog}>
            {t("reportDashboard.setters.formItems.openDialog")}
          </kui-button>
          <kui-dialog
            class="form-setter-dialog"
            title={t("reportDashboard.setters.formItems.openDialog")}
            v-model={visible.value}
            ok-callback={handleSubmit}
            width="80%"
            v-slots={{
              footer: () => (
                <div style="width: 100%; display: flex; justify-content: center;">
                  <kui-button type="text" style="margin-right: auto" onClick={switchMode}>
                    {t("reportDashboard.setters.formItems.advancedMode")}
                  </kui-button>
                  <kui-button type="default" onClick={() => (visible.value = false)}>
                    {t("reportDashboard.manage.groupDialog.cancel")}
                  </kui-button>
                  <kui-button type="primary" onClick={handleSubmit}>
                    {t("reportDashboard.manage.groupDialog.confirm")}
                  </kui-button>
                </div>
              ),
            }}
          >
            <div class="form-setter-wrapper" v-show={!advanced.value}>
              <div class="form-setter-left">
                <div class="form-setter-header">
                  <span>{t("reportDashboard.setters.formItems.conditions")}</span>
                  <kui-icon class="add-btn" onClick={handleAddItem}>
                    <Plus />
                  </kui-icon>
                </div>
                <div class="form-setter-left-list">
                  <VueDraggable
                    v-model={items.value}
                    group="field"
                    sort={true}
                    filter=".ignore-elements"
                  >
                    {items.value.map((item) => (
                      <div
                        class={[
                          "form-setter-left-item",
                          item.prop === currentPickItem.value?.prop && "checked",
                        ]}
                        onClick={() => (currentPickItem.value = item)}
                      >
                        <span>{item.label}</span>
                        <kui-dropdown
                          items={dropdownItems.value}
                          trigger="click"
                          class="icon-wrapper"
                          onCommand={(cmd) => handleCommand(cmd, item.prop)}
                        >
                          <kui-icon style="transform: rotate(90deg)">
                            <MoreFilled />
                          </kui-icon>
                        </kui-dropdown>
                      </div>
                    ))}
                  </VueDraggable>
                </div>
              </div>
              {currentPickItem.value && (
                <>
                  <div class="form-setter-center">
                    <div class="form-setter-header">
                      <span>{t("reportDashboard.setters.formItems.linkChartAndField")}</span>
                    </div>
                    <div class="form-setter-body">
                      <LinkTreeSelect
                        key={currentPickItem.value.prop}
                        v-model={currentPickItem.value}
                      />
                    </div>
                  </div>
                  <div class="form-setter-right">
                    <div class="form-setter-header">
                      <span>{t("reportDashboard.setters.formItems.conditionConfig")}</span>
                    </div>
                    <div class="form-setter-body">
                      <FormProps v-model={currentPickItem.value} />
                    </div>
                  </div>
                </>
              )}
            </div>
            <div class="form-setter-advanced" v-show={advanced.value}>
              <KuiJsonEditor v-model={advancedModelValue.value} />
            </div>
          </kui-dialog>
        </>
      );
    };
  },
});
