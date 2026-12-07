import { defineComponent } from "vue";

const OpenDialogDemo1 = defineComponent({
  name: "OpenDialogDemo1",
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
          <div class="header">弹窗</div>
          <div class="body">熊富全</div>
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
  component: OpenDialogDemo1,
  name: "OpenDialogDemo1",
  label: "弹窗2",
};
