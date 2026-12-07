import { inject } from "vue";
import { usePermission } from "@szkingdom.koca/template/hooks";

export function useModulePermission() {
  const { isAuth: isCoreAuth } = usePermission();
  const permissionsMap =
    (inject("koca-report-subject") as Record<string, any>)?.permissions || {};

  function isModuleAuth(menuId: string) {
    const permission = permissionsMap[menuId] ?? menuId;

    return isCoreAuth(permission);
  }

  return {
    isAuth: isModuleAuth,
  };
}
