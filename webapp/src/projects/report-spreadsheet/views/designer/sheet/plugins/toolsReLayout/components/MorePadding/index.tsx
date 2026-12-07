import { defineComponent, computed } from "vue";
import { MorePaddingProps } from "./props";
import { Check } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import "./index.scss";

const MorePadding = defineComponent({
  name: "MorePadding",
  props: MorePaddingProps,
  setup(props) {
    const { t } = useI18n();
    const handleClick = (e) => {
      props.onChange?.("custom");
    };
    const isCustom = computed(() => {
      return props.value == "custom";
    });
    return () => {
      return (
        <div class="more-padding" onClick={handleClick}>
          {isCustom.value && (
            <div class="checked">
              <kui-icon>
                <Check />
              </kui-icon>
            </div>
          )}
          <span>{t("menu.page.padding.custom")}</span>
        </div>
      );
    };
  },
});

export { MorePadding, MorePaddingProps };
