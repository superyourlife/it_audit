/*
 * @Author: luoguo
 * @Date: 2024-09-10 16:58:42
 * @LastEditTime: 2024-09-20 17:18:26
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent } from "vue";

import { Tabs as VanTabs } from "vant";

export default defineComponent({
  name: "KuiWfmTabs",
  components: {
    VanTabs,
  },
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { attrs, slots }) {
    return () => {
      return (
        <>
          <van-tabs>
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
          </van-tabs>
        </>
      );
    };
  },
});
