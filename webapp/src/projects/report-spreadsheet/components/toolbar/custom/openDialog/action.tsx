import { defineComponent, ref, createVNode, render } from "vue";
import { getOpenDialogServiceIns } from "./service";

const MyDialog = defineComponent({
  name: "MyDialog",
  props: {
    config: {
      type: Object,
    },
    workbook: {
      type: Object,
    },
  },
  setup(props) {
    const visible = ref(true);
    const renderBody = () => {
      const dialogService = getOpenDialogServiceIns();
      const Wrap = dialogService.getComponent(props.config?.component);
      return (
        <Wrap
          workbook={props.workbook}
          onClose={() => {
            visible.value = false;
          }}
        />
      );
    };
    return () => {
      return (
        <kui-dialog
          v-model={visible.value}
          show-footer={false}
          show-title={false}
          destroy-on-close={true}
          fullscreen={props.config?.fullscreen}
          width={props.config?.width}
        >
          {renderBody()}
        </kui-dialog>
      );
    };
  },
});

const MyDrawer = defineComponent({
  name: "MyDrawer",
  props: {
    config: {
      type: Object,
    },
    workbook: {
      type: Object,
    },
  },
  setup(props) {
    const visible = ref(true);
    const renderBody = () => {
      const dialogService = getOpenDialogServiceIns();
      const Wrap = dialogService.getComponent(props.config?.component);
      return (
        <Wrap
          workbook={props.workbook}
          onClose={() => {
            visible.value = false;
          }}
        />
      );
    };
    return () => {
      const { config } = props;
      return (
        <kui-drawer
          v-model={visible.value}
          with-header={false}
          size={config?.width}
          direction={config?.direction}
        >
          {renderBody()}
        </kui-drawer>
      );
    };
  },
});
const CUSTOM_DIALOG_ID = "__custom_dialog";
const click = (btnItem, workbook, appContext) => {
  console.log("打开弹窗", btnItem, workbook);
  const { config } = btnItem;
  const { openType } = config;
  const Wrap = openType == "drawer" ? MyDrawer : MyDialog;
  const fullscreen = openType == "fullDialog";
  const oldContainer = document.getElementById(CUSTOM_DIALOG_ID);
  oldContainer?.remove();
  const container = document.createElement("div");
  container.id = CUSTOM_DIALOG_ID;
  const vnode = createVNode(Wrap, {
    config: { ...config, fullscreen },
    workbook,
  });
  vnode.appContext = appContext;
  render(vnode, container);
  document.body.appendChild(container);
};

export const action = {
  label: "打开弹窗",
  value: "OpenDialog",
  click,
};
