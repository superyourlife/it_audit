import { defineComponent, computed } from "vue";
import { MoreStripeProps } from "./props";
import { Check } from "@szkingdom.koca/icons-vue";
import { useI18n } from "@szkingdom.koca/template/hooks";
import "./index.scss";

const MoreStripe = defineComponent({
  name: "MoreStripe",
  props: MoreStripeProps,
  setup(props) {
    const { t } = useI18n();
    const handleClick = (e) => {
      // e.stopPropagation();
      props.onChange?.("custom");
    };
    const isCustom = computed(() => {
      return (
        props.value &&
        typeof props.value == "string" &&
        props.value !== "none" &&
        !props.value.startsWith("koca-")
      );
    });
    return () => {
      return (
        <div class="more-stripe" onClick={handleClick}>
          {isCustom.value && (
            <div class="checked">
              <kui-icon>
                <Check />
              </kui-icon>
            </div>
          )}
          <span>{t("menu.page.stripe.custom")}</span>
        </div>
      );
    };
  },
});

export { MoreStripe, MoreStripeProps };
