import DialogFooter from "../dialogFooter";
import { defineComponent } from "vue";
import { IDialogService } from "@univerjs/ui";

export default defineComponent({
  name: "ConditionPopup",
  props: {
    content: {
      type: String,
      default: "",
    },
    accessor: {
      type: Object,
      default: () => ({}),
    },
    dialogId: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    const handleOk = () => {
      const dialogService = props.accessor.get(IDialogService);
      dialogService.close(props.dialogId);
    };
    return () => {
      return (
        <div>
          <div v-html={props.content}></div>
          <DialogFooter showCancelBtn={false} okCallback={handleOk} />
        </div>
      );
    };
  },
});
