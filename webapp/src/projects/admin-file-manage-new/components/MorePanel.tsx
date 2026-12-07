import { defineComponent } from "vue";
import { MoreFilled } from "@szkingdom.koca/icons-vue";
import { isFunction } from "lodash";
export default defineComponent({
  name: "MorePanel",
  props: {
    btns: {
      type: Array,
      default: () => [],
    },
    data: {
      type: Object,
    },
  },
  setup(props, { attrs }) {
    const handleBtnClick = (btn) => {
      if (isFunction(btn?.click)) {
        btn.click(props.data);
      }
    };
    return () => (
      <kui-tooltip
        trigger="click"
        effect="light"
        placement="right-end"
        popperClass={"file-new-more-panel"}
        showArrow={false}
      >
        {{
          default: () => (
            <kui-icon {...attrs} class={"file-new-more-panel-reference"}>
              <MoreFilled />
            </kui-icon>
          ),
          content: () => (
            <div class="more-btns-wrapper">
              {(props.btns as any).map((btn, index) => {
                const btnEl = (
                  <kui-button
                    type="default"
                    {...btn}
                    isText
                    visible={btn.showOnlyFile?props.data.itemType=="1":(btn.showOnlyFolder?props.data.itemType=="0":true)}
                    onClick={() => handleBtnClick(btn)}
                  ></kui-button>
                );
                return index == 2 ? [btnEl, <kui-divider margin={7}></kui-divider>] : btnEl;
              })}
            </div>
          ),
        }}
      </kui-tooltip>
    );
  },
});
