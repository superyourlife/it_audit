/*
 * @Author: luoguo
 * @Date: 2025-06-25 14:14:51
 * @LastEditTime: 2025-06-25 14:15:08
 * @LastEditors: luoguo
 * @Description:
 */
import { defineComponent } from "vue";

export default defineComponent({
  name: "HelloWorldMobile",
  props: {
    msg: {
      type: String,
      default: "Hello World Mobile",
    },
  },
  setup(props) {
    return () => (
      <div>
        <h1>{props.msg}</h1>
      </div>
    );
  },
});
