export const UNIVER_API_SYMBOL = Symbol("univerAPI");
export const REGISTER_UNIVER_SYMBOL = Symbol("registerUniver");
export const UNIVER_SYMBOL = Symbol("univer");

export function useProvideUniverAPI() {
  const univerAPIRef = shallowRef(null);
  const univerRef = ref(null);

  const registerUniver = ({ univerAPI, univer }) => {
    univerAPIRef.value = univerAPI;
    univerRef.value = univer;
  };

  provide(REGISTER_UNIVER_SYMBOL, registerUniver);
  provide(UNIVER_API_SYMBOL, univerAPIRef);
  provide(UNIVER_SYMBOL, univerRef);

  return { univerAPIRef, univerRef, registerUniver };
}

export function useUniverAPI() {
  return inject(UNIVER_API_SYMBOL) as Ref<any>;
}

export function useUniver() {
  return inject(UNIVER_SYMBOL) as Ref<any>;
}
