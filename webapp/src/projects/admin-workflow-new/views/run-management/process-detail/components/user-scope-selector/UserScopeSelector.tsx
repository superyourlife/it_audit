import { ref, defineComponent, type PropType, watch } from "vue";
import s from "./UserScopeSelector.module.scss";
import { useDynamicComponents } from "/@/projects/admin-workflow-new/hooks/useDynamicComponents";
import { isMobileFlow } from "/@/projects/admin-workflow-new/hooks/usePlatform";
import { Tooltip } from "@szkingdom.koca/ui";
import { debounce } from "lodash-es";
type User = {
  name: "string";
  id: "string";
};
export default defineComponent({
  name: "UserScopeSelector",
  emits: ["update:modelValue"],
  directives: { Tooltip },
  props: {
    modelValue: {
      type: Array as PropType<String[]>,
      default: () => [],
    },
    data: {
      type: Array as PropType<User[]>,
      default: () => [],
    },
    multiple: {
      type: Boolean,
      default: false,
    },
    filterable: {
      type: Boolean,
      default: true,
    },
    maxHeight: {
      type: [Number, String],
      default: "",
    },
  },
  setup(props, { emit }) {
    const filterText = ref("");
    const options = ref<User[]>(props.data);

    const debouncedFilter = debounce((val) => {
      if (val === "") {
        options.value = props.data;
        return;
      }
      options.value = props.data.filter((item) => item.name.includes(val));
    }, 500);

    watch(
      [() => filterText.value, () => props.data],
      (val) => {
        debouncedFilter(val[0]);
      },
      {
        deep: true,
      },
    );

    const { renderFirstChar } = useDynamicComponents();
    function isActive(item) {
      if (props.multiple) {
        return props.modelValue.includes(item.id);
      }
      return props.modelValue === item.id;
    }

    function handleSelectItem(item) {
      let modelValue = props.modelValue;
      if (props.multiple) {
        const index = modelValue.indexOf(item.id);
        if (index > -1) {
          modelValue.splice(index, 1);
        } else {
          modelValue.push(item.id);
        }
      } else {
        modelValue = item.id;
      }
      emit("update:modelValue", modelValue);
    }

    const isMobile = isMobileFlow();

    return () => (
      <div class={s["user-scope-selector"]}>
        {props.filterable ? (
          <kui-input
            v-model={filterText.value}
            placeholder="搜索"
            suffix-icon="kui-icon-search"
          ></kui-input>
        ) : null}
        <kui-scrollbar maxHeight={props.maxHeight}>
          <div class={[s["user-list"], !options.value.length && s.empty]}>
            {options.value.length ? (
              options.value.map((item) => (
                <div
                  class={[
                    s[isMobile ? "user-item-mobile" : "user-item"],
                    isActive(item) && s["active-user-item"],
                  ]}
                  onClick={() => handleSelectItem(item)}
                >
                  {!isMobile && renderFirstChar(item.name)}
                  <span
                    v-tooltip={{ content: item.name }}
                    class={s[isMobile ? "user-name-mobile" : "user-name"]}
                  >
                    {item.name}
                  </span>
                </div>
              ))
            ) : (
              <span>无数据</span>
            )}
          </div>
        </kui-scrollbar>
      </div>
    );
  },
});
