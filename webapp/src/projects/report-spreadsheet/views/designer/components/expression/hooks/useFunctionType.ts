import { useI18n } from "@szkingdom.koca/template/hooks";

export function useFunctionType() {
  const { t } = useI18n();
  return [
    {
      code: "normal",
      name: t("expression.functionTypeNormal"),
    },
  ];
}
