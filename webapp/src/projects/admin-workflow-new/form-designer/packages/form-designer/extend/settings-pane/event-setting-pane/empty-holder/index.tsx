/*
 * @Author: xiongfuquan
 * @Date: 2022-05-31 16:04:15
 * @LastEditors: xiongfuquan
 * @LastEditTime: 2024-01-10 10:14:52
 * @Description: 属性占位框
 */

import { defineComponent } from "vue";
import "./index.scss";

export default defineComponent({
  props: {
    placeHolder: {
      type: String,
      default: "",
    },
  },
  setup(props) {
    return () => {
      const { placeHolder } = props;
      return (
        <div class="event-box-empty">
          <div class="wrap">
            <lc-icon name="lc-icon-empty-status-model" class="icon" />
            <div>{placeHolder}</div>
          </div>
        </div>
      );
    };
  },
});
