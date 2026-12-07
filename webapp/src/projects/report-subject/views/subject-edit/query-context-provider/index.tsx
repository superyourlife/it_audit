import { defineComponent, inject, renderSlot } from "vue";

export const QUERY_CONTEXT = Symbol();

export function useQueryContext(): Record<string, any> {
  const inSetup = !!getCurrentInstance();
  const defaultQueryContext = {};

  if (inSetup) {
    return inject(QUERY_CONTEXT, defaultQueryContext);
  } else {
    console.warn("useQueryContext can only be used inside setup().");
    return defaultQueryContext;
  }
}

export default defineComponent({
  name: "QueryContextProvider",
  props: ["context"],
  setup(props, { slots }) {
    provide(QUERY_CONTEXT, props.context);

    return () => {
      return renderSlot(slots, "default", { context: props.context });
    };
  },
});
