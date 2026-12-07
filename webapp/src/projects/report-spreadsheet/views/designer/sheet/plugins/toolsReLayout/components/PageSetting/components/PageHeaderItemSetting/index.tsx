import { defineComponent, ref } from "vue";
import { merge } from "lodash-es";
import { useI18n } from "@szkingdom.koca/template/hooks";
import { FontBaseSetter } from "/@/projects/report-spreadsheet/views/designer/setting-panel/setters";
import { dateFormatOptions } from "/@/projects/report-spreadsheet/constant/setting";
import ExpressionInput from "/@/projects/report-spreadsheet/views/designer/components/expression-input";

const defaultElementFactory = () => ({
  type: "",
  v: "",
  f: "",
  s: {
    color: "#000",
    bl: false,
  },
});

const typeToSettingPane = {
  text: "basic",
  formula: "basic",
  cur_page: "text",
  total_page: "text",
  date: "basic",
  time: "basic",
  vars: "basic",
};

const timeFormatOptions = ["HH:mm:ss", "HH:mm"].map((i) => ({ label: i, value: i }));

export default defineComponent({
  props: {},
  emits: ["submit"],
  setup(_props, { emit, expose }) {
    const { t } = useI18n();
    const visible = ref(false);
    const curTab = ref("basic");
    const model = ref(defaultElementFactory());

    const open = (data) => {
      model.value = merge(defaultElementFactory(), data);
      curTab.value = typeToSettingPane[data.type];
      visible.value = true;
    };

    const onConfirm = () => {
      emit("submit", JSON.parse(JSON.stringify(model.value)));
      visible.value = false;
    };

    expose({
      open,
    });

    return () => {
      return (
        <kui-dialog
          v-model={visible.value}
          title={t("menu.page.pageHeader.dialog.title")}
          ok-callback={onConfirm}
          width="560"
          destroy-on-close={true}
        >
          <kui-tabs v-model={curTab.value}>
            {!["cur_page", "total_page"].includes(model.value.type) && (
              <kui-tab-pane name="basic" label={t("menu.page.pageHeader.dialog.basicTab")}>
                <kui-form itemWidth="95%">
                  {model.value.type === "text" ? (
                    <kui-form-item label={t("menu.page.pageHeader.dialog.form.text")}>
                      <kui-input v-model={model.value.v} key="text" size="small" width="100%" />
                    </kui-form-item>
                  ) : model.value.type === "date" ? (
                    <kui-form-item label={t("menu.page.pageHeader.dialog.form.format")}>
                      <kui-select
                        v-model={model.value.v}
                        options={dateFormatOptions}
                        key="date"
                        size="small"
                        width="100%"
                      />
                    </kui-form-item>
                  ) : model.value.type === "time" ? (
                    <kui-form-item label={t("menu.page.pageHeader.dialog.form.format")}>
                      <kui-select
                        v-model={model.value.v}
                        options={timeFormatOptions}
                        key="time"
                        size="small"
                        width="100%"
                      />
                    </kui-form-item>
                  ) : model.value.type === "formula" ? (
                    <kui-form-item label={t("menu.page.pageHeader.dialog.form.formula")}>
                      <ExpressionInput v-model={model.value.f} scope={2} />
                    </kui-form-item>
                  ) : null}
                </kui-form>
              </kui-tab-pane>
            )}
            <kui-tab-pane name="text" label={t("menu.page.pageHeader.dialog.textTab")}>
              <kui-form inline={false} itemWidth="95%">
                <kui-form-item label={t("menu.page.pageHeader.dialog.form.textFont")}>
                  <FontBaseSetter v-model={model.value.s} />
                </kui-form-item>
                <kui-form-item label={t("menu.page.pageHeader.dialog.form.fontWeight")}>
                  <kui-switch v-model={model.value.s.bl} size="small" width="100%" />
                </kui-form-item>
                <kui-form-item label={t("menu.page.pageHeader.dialog.form.color")}>
                  <kui-color-picker v-model={model.value.s.color} size="small" width="100%" />
                </kui-form-item>
              </kui-form>
            </kui-tab-pane>
          </kui-tabs>
        </kui-dialog>
      );
    };
  },
});
