/*
 * @Author: luoguo
 * @Date: 2024-09-10 16:58:42
 * @LastEditTime: 2024-09-25 16:25:21
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent } from "vue";

export default defineComponent({
  name: "KuiWfmButton",
  components: {},
  props: {
    model: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { attrs }) {
    return () => {
      return (
        <div class="pl-4 pr-4 pt-2 pb-2">
          <kui-button style="width: 100%" {...props} {...attrs}></kui-button>
        </div>
      );
    };
  },
});
