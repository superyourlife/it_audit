/*
 * @Author: luoguo
 * @Date: 2024-09-10 16:58:42
 * @LastEditTime: 2024-10-28 15:52:30
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent } from "vue";

export default defineComponent({
  name: "KuiWfmFormItem",
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
    label: String,
    required: Boolean,
  },
  setup(props, { attrs, slots }) {
    return () => {
      return (
        <div>
          {slots.default?.().map((item) => {
            if (item && item.children && item.children?.map) {
              return item.children?.map?.((child) => {
                if (child && !child.props["model"]) {
                  child.props["model"] = props.model;
                }
                if (child && !child.props["label"]) {
                  child.props["label"] = props.label;
                }
                if (child && !child.props["required"]) {
                  child.props["required"] = props.required;
                }
                return child;
              });
            } else {
              if (item && item.props && !item.props["model"]) {
                item.props["model"] = props.model;
              }
              if (item && item.props && !item.props["label"]) {
                item.props["label"] = props.label;
              }
              if (item && item.props && !item.props["required"]) {
                item.props["required"] = props.required;
              }
            }
            return item;
          })}
        </div>
      );
    };
  },
});
