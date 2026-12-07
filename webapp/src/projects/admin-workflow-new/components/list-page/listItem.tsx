import { defineComponent, inject, withModifiers } from "vue";
import { repairPx } from "@szkingdom.koca/ui/es/utils/dom/style";
import ListItemAction from "./ListItemAction";
import { formatValue } from "./utils";
import { LIST_PAGE_INJECTION_KEY } from "./token";
import "./listItem.scss";
import { Tooltip } from "@szkingdom.koca/ui";
import { isFunction } from "lodash-es";
export default defineComponent({
  name: "ListItem",
  components: { ListItemAction },
  directives: { Tooltip },
  props: {
    data: {
      type: Object,
      default: () => {},
    },
    items: {
      type: Array,
      default: () => [],
    },
    width: [String, Number],
    selectable: {
      type: Boolean,
      default: false,
    },
    rowKey: {
      type: [String, Number],
      required: true,
    },
  },
  emits: ["row-selected-change", "click-title", "expand"],
  setup(props, { slots, emit }) {
    const parent = inject(LIST_PAGE_INJECTION_KEY);
    const store = parent.store;

    function toggleExapnd() {
      emit("expand", props.rowKey, props.data);
    }

    function isVisible(item) {
      if (item.visible === false) return false;
      if (isFunction(item.visible)) return item.visible(props.data);
      return true;
    }

    const fieldList = computed(() => {
      return props.items.filter((item) => {
        if (!isVisible(item)) {
          return false;
        }
        return !item.type || item.type === "expand";
      });
    });

    const selectItem = computed(() => {
      return props.items.find((item) => item.type === "select");
    });

    const selectItemDisabled = computed(() => {
      if (selectItem.value && selectItem.value.disabled) {
        if (typeof selectItem.value.disabled === "function") {
          return selectItem.value.disabled(props.data);
        }
        if (typeof selectItem.value.disabled === "boolean") {
          return selectItem.value.disabled;
        }
      }
      return false;
    });


    const rightColumns = computed(() => {
      return props.items.filter((item) => item.type === "column" && item.position !== "left");
    });

    const actionCol = computed(() => props.items.find((item) => item.type === "button"));

    const titleProp = computed(() => {
      const titleItem = props.items.find((item) => item.type === "title");
      return titleItem?.prop;
    });

    function hanelChangeSelection(flag) {
      emit("row-selected-change", props.data, flag);
    }

    function isItemVisible(item) {
      if (item.visible === false) return false;
      if (isFunction(item.visible)) return item.visible(props.data);
      return true;
    }

    function renderExpand(item) {
      return (
        <div
          class={["field-item", "expand-field"]}
          style={{ ...item.style, width: item.width ? repairPx(item.width) : null }}
          onClick={withModifiers(toggleExapnd, ["capture"])}
        >
          {item.render ? (
            h(item.render(props.data))
          ) : item.label ? (
            <span class="expand-label">{item.label}</span>
          ) : null}
          <i class="kui-icon-arrow-down"></i>
        </div>
      );
    }

    function renderField(item) {
      return (
        <div
          class="field-item"
          style={{ ...item.style, width: item.width ? repairPx(item.width) : null }}
        >
          {slots[`${item.prop}Label`] || item.label ? (
            <div class="field-label">
              {slots[`${item.prop}Label`] ? (
                slots[`${item.prop}Label`]?.()
              ) : (
                <span>{item.label}</span>
              )}
            </div>
          ) : null}
          {slots[item.prop] ? (
            <span class="field-value">{slots[item.prop]?.({ value: props.data[item.prop] })}</span>
          ) : (
            <span class="field-value" v-tooltip={{ content: formatValue(item, props.data) }}>
              {formatValue(item, props.data)}
            </span>
          )}
        </div>
      );
    }

    function renderColumn(item) {
      return (
        <div
          class="list-item-column"
          style={{ ...item.style, width: item.width ? repairPx(item.width) : null }}
        >
          <span class={["list-item-column-cell", `is-${item.position ?? "left"}`]}>
            {slots[item.prop] ? slots[item.prop](props.data) : props.data[item.prop]}
          </span>
        </div>
      );
    }

    return () => {
      return (
        <div class="list-item">
          <div class={`list-item-main-wrapper ${props.selectable ? "selectable" : ""}`}>
            <div class="list-item-main">
              {/* 单独的列 */}
              <div class="list-item-main-fields">
                <div class="list-item-title">
                  <div class="title-content">
                    {props.selectable ? (
                      <div class="list-item-checkbox">
                        <kui-checkbox
                          modelValue={store.isSelected(props.data)}
                          onChange={hanelChangeSelection}
                          disabled={selectItemDisabled.value}
                        ></kui-checkbox>
                      </div>
                    ) : null}
                    {titleProp.value ? (
                      <span
                        v-tooltip={{ content: props.data[titleProp.value] }}
                        onClick={() => emit("click-title", props.data)}
                        class="title-txt"
                      >
                        {slots[titleProp.value]
                          ? slots[titleProp.value]?.({ data: props.data })
                          : props.data[titleProp.value]}
                      </span>
                    ) : null}
                  </div>
                  {actionCol.value ? (
                    <div class="list-item-main-action">
                      <list-item-action item={actionCol.value} data={props.data}></list-item-action>
                    </div>
                  ) : null}
                </div>
                <div class="content">
                  <div class="field-list">
                    {fieldList.value.map((item) => {
                      switch (item.type) {
                        case "expand":
                          return renderExpand(item);
                        default:
                          return isItemVisible(item) ? renderField(item) : null;
                      }
                    })}
                  </div>
                </div>
              </div>
              {/* 单独的列 */}
              {rightColumns.value.map((item) => renderColumn(item))}
            </div>
            {slots.expand ? (
              <div class={["list-item-expand-wrapper"]}>
                <div class="list-item-expand-content">
                  <div style="height: 20px;"></div>
                  {slots.expand({ row: props.data })}
                </div>
              </div>
            ) : null}
          </div>
        </div>
      );
    };
  },
});
