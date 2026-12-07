/*
 * @Author: luoguo
 * @Date: 2024-09-10 16:58:42
 * @LastEditTime: 2024-09-26 09:41:03
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent } from "vue";

import { Tab as VanTab } from "vant";

export default defineComponent({
  name: "KuiWfmTab",
  components: {
    VanTab,
  },
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
    label: String,
  },
  setup(props, { slots }) {
    return () => {
      return (
        <>
          <van-tab title={props.label}>
            {slots.default?.().map((item) => {
              if (item && item.children && item.children?.map) {
                return item.children?.map?.((child) => {
                  if (child && !child.props["model"]) {
                    child.props["model"] = props.model;
                  }
                  return child;
                });
              } else if (item && item.props && !item.props["model"]) {
                item.props["model"] = props.model;
              }
              return item;
            })}
          </van-tab>
        </>
      );
    };
  },
});
