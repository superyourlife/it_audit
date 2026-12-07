import { defineComponent } from "vue";
import styles from "./index.module.scss";
import { SetterItem } from "@szkingdom.koca/lowcode-engine";
export default defineComponent({
  name: "SetterGroup",
  components: { SetterItem },
  props: {
    groupName: String,
    setterList: {
      type: Object,
      default: () => [],
    },
    tempModel: {
      type: Object,
      default: () => ({}),
    },
    node: {
      type: Object,
      default: () => ({}),
    },
    propModel: {
      type: Object,
      default: () => ({}),
    },
  },
  setup(props, { slots }) {
    const isCollapsed = ref(false);

    function handleToggleCollapsed() {
      isCollapsed.value = !isCollapsed.value;
    }

    return () => {
      return (
        <div class={[styles["setter-group"], isCollapsed.value && styles["is-collapsed"]]}>
          <div class={styles["setter-group-name"]} onClick={handleToggleCollapsed}>
            <span>{props.groupName}</span>
            <i class="kui-icon-caret-top-fill"></i>
          </div>
          <div class={styles["setter-group-list-wrapper"]}>
            <div class={styles["setter-group-list"]}>
              {/* 暂时这么处理v-model */}
              {slots.vModel?.()}
              {props.setterList.map((item) => (
                <setter-item
                  item={item}
                  propModel={props.propModel}
                  temp-model={props.tempModel}
                  node={props.node}
                  inline={item.inline ?? false}
                ></setter-item>
              ))}
            </div>
          </div>
        </div>
      );
    };
  },
});
