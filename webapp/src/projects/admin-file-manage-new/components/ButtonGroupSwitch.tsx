import { defineComponent, toRefs } from "vue";

interface Btn {
  icon: string;
  onClick: () => void;
}

export default defineComponent({
  name: "ButtonGroupSwitch",
  props: {
    btns: {
      type: Array<Btn>,
      default: () => [],
    },
  },
  setup(props) {
    const renderIcon = (btn) => {
      return <img src={new URL(`../../../assets/icons/${btn.icon}.svg`, import.meta.url).href} />;
    };

    const { btns } = toRefs(props) as any;
    return () => (
      <div class="button-group-switch">
        {btns.value.length > 0 &&
          btns.value.map((btn) => (
            <div
              class={["button-group-switch-item", "cursor-pointer", { "is-active": btn.active }]}
              onClick={btn.click}
            >
              {renderIcon(btn)}
            </div>
          ))}
      </div>
    );
  },
});
