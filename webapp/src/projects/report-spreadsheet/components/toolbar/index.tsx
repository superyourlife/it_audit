import { defineComponent, ref, reactive, computed } from "vue";
import ToolItem from "./ToolItem";
import "./index.scss";
import { VueDraggableNext } from "vue-draggable-next";
import { useI18n } from "@szkingdom.koca/template/hooks";
import PagiConfig from "./pagi/config";
import CustomConfig from "./custom/config";
import { ElMessageBox } from "element-plus";

const configMap = {
  Pagi: PagiConfig,
  Custom: CustomConfig,
};

export default defineComponent({
  name: "Toolbar",
  props: {
    items: {
      type: Array,
      default: () => [],
    },
    reportType: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    const { t } = useI18n();
    const selected = ref(-1);
    const addForm = ref();
    const state = reactive({
      model: {
        function: "Custom",
        icon: "",
        label: "",
        tips: "",
        config: {},
      },
      showAdd: false,
    });
    const formItems = computed(() => [
      {
        label: t("menu.toolbar.add.function"),
        prop: "function",
        mold: "select",
        options: [
          {
            label: t("menu.toolbar.pagi"),
            value: "Pagi",
          },
          {
            label: t("menu.toolbar.export.label"),
            value: "Export",
          },
          props.reportType == "group" && {
            label: t("menu.toolbar.print"),
            value: "Print",
          },
          props.reportType == "group" && {
            label: t("menu.toolbar.modeSwitch"),
            value: "ModeSwitch",
          },
          {
            label: t("menu.toolbar.custom"),
            value: "Custom",
          },
        ].filter(Boolean),
        width: "100%",
      },
      {
        label: t("menu.toolbar.add.label"),
        prop: "label",
        rules: [{ valid: "length[0,6]" }],
        disabled: state.model.function == "Pagi",
        width: "100%",
      },
      {
        label: t("menu.toolbar.add.icon"),
        prop: "icon",
        mold: "icon-picker",
        disabled: state.model.function == "Pagi",
        readonly: true,
        width: "100%",
      },
      {
        label: t("menu.toolbar.add.tips"),
        prop: "tips",
        rules: [{ valid: "length[0,64]" }],
        width: "100%",
        type: "textarea",
      },
    ]);
    const handleDelete = (index) => {
      ElMessageBox.confirm(t("menu.toolbar.deleteTips"), t("menu.menu.confirmTitle"), {
        type: "warning",
      }).then(() => {
        props.items.splice(index, 1);
        selected.value = -1;
      });
    };
    const renderToolItem = () => {
      const { items } = props;
      return items.map((item: any, index) => {
        return (
          <ToolItem
            item={item}
            key={index}
            selected={selected.value == index}
            onClick={() => {
              selected.value = index;
            }}
            onDelete={() => {
              handleDelete(index);
            }}
          ></ToolItem>
        );
      });
    };
    const renderConfigBox = () => {
      if (selected.value == -1) {
        return;
      }
      const item: any = props.items[selected.value];
      const Wrap = configMap[item.function];
      return <Wrap config={item.config} />;
    };
    const handleOk = () => {
      props.items.push({
        ...toRaw(state.model),
      });
      handleCancel();
    };
    const handleCancel = () => {
      addForm.value.resetFields();
      state.showAdd = false;
    };
    return () => {
      return (
        <div class="toolbar-container">
          <div class="toolbar-wrap">
            <VueDraggableNext list={props.items} class="toolbar">
              {renderToolItem()}
            </VueDraggableNext>
            <div
              class="add-btn"
              onClick={() => {
                state.showAdd = true;
              }}
            >
              <i class="kui-icon-plus"></i>
            </div>
            <kui-dialog
              v-model={state.showAdd}
              width="500"
              okCallback={handleOk}
              cancelCallback={handleCancel}
            >
              <kui-form
                ref={addForm}
                title={t("menu.toolbar.add.title")}
                model={state.model}
                items={formItems.value}
                item-width="98%"
                size="small"
              ></kui-form>
            </kui-dialog>
          </div>
          <div class="config-box">{renderConfigBox()}</div>
        </div>
      );
    };
  },
});
