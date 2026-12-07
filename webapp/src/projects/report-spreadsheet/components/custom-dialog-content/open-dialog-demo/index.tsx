import { defineComponent } from "vue";
import "./index.scss";

const OpenDialogDemo = defineComponent({
  name: "OpenDialogDemo",
  props: {
    workbook: {
      type: Object,
    },
  },
  emits: ["close"],
  setup(props, { emit }) {
    return () => {
      return (
        <div class="open-dialog-demo">
          <div class="header">打开自定义弹窗</div>
          <div class="body">{JSON.stringify(props.workbook)}</div>
          <div class="footer">
            <kui-button
              type="null"
              onClick={() => {
                emit("close");
              }}
            >
              取消
            </kui-button>
            <kui-button>确定</kui-button>
          </div>
        </div>
      );
    };
  },
});

export default {
  component: OpenDialogDemo,
  name: "OpenDialogDemo",
  label: "弹窗示例",
};
