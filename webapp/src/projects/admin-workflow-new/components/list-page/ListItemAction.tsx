import { defineComponent } from "vue";
import { omit, isFunction } from "lodash-es";
import "./ListItemAction.scss";
import { repairUnit } from "@szkingdom.koca/ui/es/utils/index";
export default defineComponent({
  name: "ListItemAction",
  props: {
    item: {
      type: Object,
      default: () => ({}),
    },
    displayNum: {
      type: Number,
      default: 2,
    },
    data: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props) {
    const btnFilter = (btn) => {
      if (isFunction(props.item.btnFilter)) {
        return props.item.btnFilter(btn, props.data);
      }
      return true;
    };

    const btns = computed(() => props.item.btns.filter((btn) => btnFilter(btn)));

    const displayNum = computed(() => {
      if (btns.value.length === props.displayNum + 1) {
        return props.displayNum + 1
      }
      return props.displayNum
    })

    const tileBtns = computed(() => btns.value.slice(0, displayNum.value));

    const foldBtns = computed(() =>
      btns.value.slice(displayNum.value).map((btn, index) => ({
        ...btnDefaultProps,
        ...btn,
        label: btn.text,
        value: index,
      })),
    );

    const actionColStyle = computed(() => {
      const styleObj = {};
      if (props.item.width) {
        styleObj.width = repairUnit(props.item.width);
      }
      return styleObj;
    });

    const btnDefaultProps = {
      type: "",
    };

    function handleCommand(index) {
      foldBtns.value[index].click?.(props.data);
    }

    return () => (
      <div class="list-item-action" style={actionColStyle.value}>
        {tileBtns.value.map((btn, index) => (
          <>
          <kui-button
            size="small"
            {...btnDefaultProps}
            {...omit(btn, ["click"])}
            is-text
            type="primary"
            onClick={() => btn.click(props.data)}
          ></kui-button>
          { index < tileBtns.value.length -1 && <kui-divider margin={0} direction="vertical"/>}
          </>
        ))}
        {foldBtns.value.length ? (
          <>
          <kui-divider margin={0} direction="vertical"/>
          <kui-dropdown
          items={foldBtns.value}
            placement="bottom"
            onCommand={handleCommand}
            popper-class="list-item-action-popper"
          >
            <kui-button size="small" type="primary" is-text icon="kui-icon-more-fill"></kui-button>
          </kui-dropdown>
          </>
        ) : null}
      </div>
    );
  },
});
