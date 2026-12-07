import { useI18n } from "@szkingdom.koca/template/hooks";
import { defineComponent } from "vue";
import "./index.scss";

export default defineComponent({
  name: "DialogFooter",
  props: {
    showOkBtn: {
      type: Boolean,
      default: true,
    },
    showCancelBtn: {
      type: Boolean,
      default: true,
    },
    okCallback: {
      type: Function,
    },
    cancelCallback: {
      type: Function,
    },
  },
  setup(props, { slots }) {
    const { t } = useI18n();
    const confirm = () => {
      props.okCallback?.();
    };
    const close = () => {
      props.cancelCallback?.();
    };
    return () => {
      const { showOkBtn, showCancelBtn } = props;
      return (
        <div class="dlg-footer">
          <div class="left">{slots.left?.()}</div>
          <div class="right">
            {showCancelBtn && (
              <kui-button type="default" size="small" onClick={close}>
                {t("menu.common.cancel")}
              </kui-button>
            )}
            {showOkBtn && (
              <kui-button size="small" onClick={confirm}>
                {t("menu.common.ok")}
              </kui-button>
            )}
          </div>
        </div>
      );
    };
  },
});
