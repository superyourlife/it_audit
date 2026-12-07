import { defineComponent, ref, nextTick, withKeys } from "vue";
import { debounce } from "lodash-es";
import "./index.scss";

export default defineComponent({
  name: "EditableComponent",
  props: ["value", "maxlength"],
  emits: ["change", "cancel"],
  setup(props, { emit, slots }) {
    const inputRef = ref<any>(null);
    const innerValue = ref(props.value);
    const isEdit = ref(false);

    const onValueChange = (val) => {
      emit("change", val);
    };

    let lastBlurTime;
    const blurCheck = () => {
      if (lastBlurTime) {
        const now = Date.now();
        const flag = now - lastBlurTime > 1000;
        lastBlurTime = now;

        return flag;
      } else {
        lastBlurTime = Date.now();
        return true;
      }
    };

    const onInputHandler = debounce(onValueChange, 50);

    // 当前是取消操作
    let isCancel = false;
    const onBlurHandler = () => {
      if (isCancel) {
        isCancel = false;
        return;
      }
      if (blurCheck()) {
        inputRef.value?.blur?.();
        emit("change", innerValue.value);
        isEdit.value = false;
      }
    };

    const onCancelHandler = () => {
      emit("cancel");
      isCancel = true;
    };

    const onKeyDownHandler = withKeys(
      (e: KeyboardEvent) => {
        if (e.key === "Enter") {
          onBlurHandler();
        } else if (e.key === "Escape") {
          onCancelHandler();
        }
      },
      ["enter", "esc"]
    );

    const onEditHandler = (flag) => {
      isEdit.value = flag;
      if (flag) {
        innerValue.value = props.value;
        // magic number: 200 ???
        nextTick(() => {
          setTimeout(() => {
            inputRef.value?.select?.();
          }, 200);
        });
      }
    };

    const renderEditComponent = () => {
      return slots?.editComponent ? (
        slots.editComponent({
          innerValue,
          onInputHandler,
          onBlurHandler,
          onKeyDownHandler,
        })
      ) : (
        <el-input
          ref={inputRef}
          v-model={innerValue.value}
          maxlength={props.maxlength}
          show-word-limit={!!props.maxlength}
          onInput={onInputHandler}
          onBlur={onBlurHandler}
          onKeydown={onKeyDownHandler}
        />
      );
    };

    const renderReadonlyComponent = () => {
      return (
        <div onDblclick={() => onEditHandler(true)} class="read-component">
          {slots?.default?.()}
        </div>
      );
    };

    return () => {
      return (
        <div class="editable-component">
          {isEdit.value ? renderEditComponent() : renderReadonlyComponent()}
        </div>
      );
    };
  },
});
