/*
 * @Author: luoguo
 * @Date: 2025-06-25 15:24:40
 * @LastEditTime: 2025-06-26 17:39:29
 * @LastEditors: luoguo
 * @Description:
 */
import { extendMobileFileProvidersMap } from "/@/projects/admin-workflow-new/form-extends";

export function useFileProvider($http) {
  const search = new URLSearchParams(window.location.search);
  const providerName = search.get("provider");
  const Provider = providerName && extendMobileFileProvidersMap[providerName];
  if (!Provider) {
    const providers = Object.keys(extendMobileFileProvidersMap);
    if (process.env.NODE_ENV === "development" && providers.length) {
      console.log("可选三方供应商: ", providers);
    }
  }

  const download = async (url, params) => {
    if (!Provider) {
      $http && (await $http.post(url, params, { downloadFile: true }));
    } else {
      const provider = new Provider();
      provider.download(url, params);
    }
  };

  const downloadZip = async (url, params) => {
    if (!Provider) {
      $http && (await $http.post(url, params, { downloadFile: true }));
    } else {
      const provider = new Provider();
      provider.downloadZip(url, params);
    }
  };

  const upload = async (url, params, extra?) => {
    if (!Provider) {
      if ($http) {
        const formData = new FormData();

        Object.entries(params).forEach(([key, value]: [string, any]) => {
          formData.append(key, key == "attachmentFiles" ? value.raw : value);
        });

        const { data } = await $http.post(url, formData, {
          timeout: 60 * 1000,
        });
        return {
          data: data.successAttachmentIds,
        };
      }
    } else {
      const provider = new Provider();
      return await provider.upload(url, params, extra);
    }
  };

  const chooseFile = async (accept) => {
    if (!Provider) {
      return {
        file: null,
        message: "纯H5版本不需要手动选择文件，直接使用KuiUpload即可",
      };
    } else {
      const provider = new Provider();
      return await provider.choose(accept);
    }
  };

  return { download, downloadZip, upload, chooseFile, providerName, isThirdProvider: !!Provider };
}
