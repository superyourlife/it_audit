import KocaUI from "@szkingdom.koca/ui";
import FormDialog from "./form-dialog";
import { h, ref, createApp } from "vue";
export async function saveSection() {
  return new Promise((resolve, reject) => {
    const myFormRef = ref();
    const mountNode = document.createElement("div");
    document.body.appendChild(mountNode);
    const app = createApp({
      render() {
        return h(FormDialog, {
          ref: myFormRef,
          onSubmit(data) {
            setTimeout(() => {
              mountNode.remove();
            }, 500);
            resolve(data);
          },
          onClose() {
            setTimeout(() => {
              mountNode.remove();
            }, 500);
            reject();
          },
        });
      },
    });
    app.use(KocaUI);
    app.mount(mountNode);
    myFormRef.value.show();
  });
}
