const modules: Record<string, any> = import.meta.glob("./*.ts", { eager: true });

const themes = (t?) => {
  const r = Object.values(modules).map((i) => i.default);
  return r.map((i) => ({
    ...i,
    label: t ? t(i.name) : i.name,
  }));
};

export default themes;
