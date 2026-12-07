import { omit, pick } from "lodash-es";
import KuiWfFormItem from "../../form-designer/packages/form-lib/components/common/kui-wf-form-item";
import {
  CommonDataEntryProps,
  KuiWfFormItemProps,
  OnlyFormItemPropKeys,
} from "../../form-designer/packages/form-lib/config";
import { useFormItemState } from "../../form-designer/packages/form-lib/hooks/use-linkage";
import { useSubfields } from "../hooks/useSubfields";

export const ComponentHoc = (Component) => {
  return defineComponent({
    name: Component.name,
    props: { ...CommonDataEntryProps, ...Component.props },
    emits: Component.emits,
    setup(props, { attrs, expose }) {
      const { isDisabled } = useFormItemState(props);
      const subFields = useSubfields(props);

      const componentRef = ref<any>();
      const validate = async () => {
        if (componentRef.value?.validate && typeof componentRef.value?.validate === "function") {
          return await componentRef.value?.validate();
        }
        return true;
      };

      expose({
        validate,
      });

      return () => (
        <KuiWfFormItem
          {...pick(props, Object.keys(KuiWfFormItemProps))}
          {...pick(attrs, ["class"])}
          width="100%"
        >
          <Component
            ref={componentRef}
            {...omit(attrs, ["class"])}
            {...omit(props, Object.keys(OnlyFormItemPropKeys))}
            {...(subFields ? { subFields } : {})}
            disabled={isDisabled.value}
          />
        </KuiWfFormItem>
      );
    },
  });
};
