import { basicSetters } from "./const";

export default (t, ctx) => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: "资源地址",
        prop: "src",
        setter: "BiPicker",
        setterProps: {
          size: "small",
          rootFilter: (data) => {
            return data.filter((i) => i.value.startsWith("spreadsheet"));
          },
        },
      },
    ],
    defaultValue: {},
  };
};
