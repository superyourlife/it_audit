import { computed, defineComponent, unref } from "vue";

export default defineComponent({
  name: "EditItem",
  props: {
    data: {
      type: Array,
      required: true,
    },
    item: {
      type: Object,
      required: true,
    },
    obj: {
      type: Object,
      required: true,
    },
    idKey: {
      type: String,
      required: true,
    },
    childrenKey: {
      type: String,
      required: true,
    },
    readonly: {
      type: Boolean,
      default: false,
    },
  },
  setup(props) {
    const tagRef = computed(() => props.item.mold || "input");

    const mergedProps = computed(() =>
      Object.assign({ width: "auto" }, props.item.props)
    );

    // 适配下拉选项动态值的情况
    const _getSelectOptions = () => {
      return (
        unref(mergedProps).optionsFactory?.(props.obj) ||
        unref(mergedProps).options
      );
    };

    // 适配禁用状态动态值的情况
    const _getDisabled = () => {
      return (
        unref(mergedProps).disabledFunc?.(props.obj) ||
        unref(mergedProps).disabled
      );
    };

    // 适配禁用状态动态值的情况
    const _getTag = () => {
      const dynamicTag = unref(mergedProps).tagFunc?.(props.obj);
      return `kui-${dynamicTag ? dynamicTag : unref(tagRef)}`;
    };

    const events = computed(() => {
      return Object.keys(props.item?.events || {}).reduce((evts, evtName) => {
        evts[evtName] = (val) =>
          props.item?.events[evtName](val, props.obj, props.item);
        return evts;
      }, {});
    });

    // 获取prop位置
    const getPropPosi = (row) => {
      let posi = findPosi(props.data, row, "");

      return posi;
    };
    // 递归查找位置
    const findPosi = (list: any[], row: any, current: string) => {
      let posi;
      for (let i = 0; i < list.length; i++) {
        if (list[i][props.idKey] == row[props.idKey]) {
          return current + i;
        }

        if (list[i][props.childrenKey] && list[i][props.childrenKey]?.length) {
          posi = findPosi(
            list[i][props.childrenKey],
            row,
            i + `.${[props.childrenKey]}.`
          );

          if (posi) return current + posi;
        }
      }

      return posi;
    };

    return () => {
      if (!props.data.length || !Object.keys(props.obj).length) return null;

      const nestProp =
        "tableEditData." + getPropPosi(props.obj) + "." + props.item.prop;
      const renderCell = props.item?.["render-cell"];

      return (
        <kui-form-item
          prop={nestProp}
          rules={props.item.rules || []}
          required={
            typeof props.item.required === "function"
              ? props.item.required(props.obj)
              : props.item.required || false
          }
          label=""
          style="width: 100%;"
        >
          <span class="ghost-expand" />

          {renderCell ? (
            renderCell(props.obj, props.item.prop, props.item)
          ) : props.readonly ? (
            props.item?.readonlyRender ? (
              props.item?.readonlyRender(props.obj[props.item.prop])
            ) : (
              <span>{props.obj[props.item.prop]}</span>
            )
          ) : (
            <kui-prop
              v-model={props.obj[props.item.prop]}
              {...unref(mergedProps)}
              {...events.value}
              options={_getSelectOptions()}
              disabled={_getDisabled()}
              tag={_getTag()}
              tagRef={unref(tagRef)}
            />
          )}
        </kui-form-item>
      );
    };
  },
});
