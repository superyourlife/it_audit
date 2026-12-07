const adaptors = import.meta.glob("./*.ts");
const ADAPTOR_MAP: Record<string, Function> = {};
Object.entries(adaptors).forEach(([key, value]) => {
  const name = key.replace(/(\.\/|\.ts)/g, "");
  ADAPTOR_MAP[name] = value as Function;
});

export default ADAPTOR_MAP;
