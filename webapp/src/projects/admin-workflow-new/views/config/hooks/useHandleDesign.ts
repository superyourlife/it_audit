import type { ProcessType } from "../types/process";
export const useHandleDesign = () => {
  function handleDesign(row, readonly = false) {
    if (row.paintTool === "antvx6") {
      handleOpenProcessDesigner(row, true, readonly);
    } else {
      handleOpenOldProcessDesigner(row);
    }
  }

  function handleOpenProcessDesigner(row: ProcessType, _blank: boolean = true, readonly = false) {
    const query = [
      "showPropertiesPanel=true",
      "showStencil=true",
      `readonly=${readonly}`,
      `status=${row.status}`,
      "solutionName=" + row.solutionName,
      `solutionKey=${row.solutionKey}`,
      `solutionId=${row.solutionId}`,
    ];
    // 是否有草稿
    if (row.version) {
      query.push(`version=${row.version}`);
    } else if (row.status === 1 && row.currentVaildVersion) {
      query.push(`version=${row.currentVaildVersion}`);
    }
    if ([0, 2].includes(row.status)) {
      query.push(`draftCreateTime=${row.draftCreateTime || row.createTime}`);
    }

    const { origin, pathname } = location;
    const path =
      origin + pathname + "#/admin-workflow-new/views/config/ProcessPanel?" + query.join("&");
    if (_blank) {
      window.open(path, "_blank", "");
    } else {
      location.replace(path);
    }
  }

  function handleOpenOldProcessDesigner(row, readonly = false) {
    window.open(
      `./wfapp/modeler.html?type=solution&modelId=${row.solutionId}&readonly=${
        readonly ? "true" : "false"
      }`,
      "ProcessConfig",
      `width=${window.screen.width}, height=${
        window.screen.availHeight - 60
      }, top=0, left=-10, toolbar=no, menubar=no, location=no, status=no`,
    );
  }

  return {
    handleDesign,
    handleOpenProcessDesigner,
  };
};
