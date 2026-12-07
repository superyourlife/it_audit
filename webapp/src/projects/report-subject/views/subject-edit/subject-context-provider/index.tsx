import { defineComponent, inject, renderSlot, type Ref } from "vue";
import Subject from "../model/Subject";

export const SUBJECT_CONTEXT = Symbol();

export type ISubjectContext = {
  subjectInstance?: Ref<Subject>;
};

export function useSubjectContext(): ISubjectContext {
  const inSetup = !!getCurrentInstance();
  const defaultQueryContext = {};

  if (inSetup) {
    return inject(SUBJECT_CONTEXT, defaultQueryContext);
  } else {
    console.warn("useSubjectContext can only be used inside setup().");
    return defaultQueryContext;
  }
}

export default defineComponent({
  name: "SubjectContextProvider",
  props: ["context"],
  setup(props, { slots }) {
    provide(SUBJECT_CONTEXT, props.context);

    return () => {
      return renderSlot(slots, "default", { context: props.context });
    };
  },
});
