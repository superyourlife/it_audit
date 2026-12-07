import { basicSetters } from "/@/projects/report-dashboard/extend/materials/const";

export default (t, ctx) => {
  return {
    props: [
      basicSetters(t, ctx),
      {
        label: t("reportDashboard.settingsPane.example.exampleProperty"),
        prop: "exampleText",
        setter: "ExampleSetter",
        setterProps: {
          size: "small",
        },
      },
    ],
  };
};
