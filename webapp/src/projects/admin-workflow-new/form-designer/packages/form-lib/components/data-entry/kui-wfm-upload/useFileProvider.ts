/*
 * @Author: luoguo
 * @Date: 2025-06-25 15:24:40
 * @LastEditTime: 2025-06-30 13:50:53
 * @LastEditors: luoguo
 * @Description:
 */
import ApiList from "/@/projects/admin-workflow-new/url.config";
import { extendMobileFileProvidersMap } from "/@/projects/admin-workflow-new/form-extends";
import { downloadByUrl } from "../../../utils";
import { isString, isObject } from "lodash-es";

export function useFileProvider(api) {
  const search = new URLSearchParams(window.location.search);
  const providerName = search.get("provider");
  const Provider = providerName && extendMobileFileProvidersMap[providerName];
  if (!Provider) {
    const providers = Object.keys(extendMobileFileProvidersMap);
    if (process.env.NODE_ENV === "development" && providers.length) {
      console.log("可选三方供应商: ", providers);
    }
  }

  const download = async (file) => {
    if (!Provider) {
      if (file.url) {
        // 通过 a 链接下载文件
        downloadByUrl({ url: file.url });
      } else if (file.code) {
        // 通过code下载
        if (isString(file.code)) {
          await api.downloadFile(file.code);
        } else if (isObject(file.code) && file.code.bizParam) {
          await api.downloadFile(file.code.bizParam.fileId);
        } else if (isObject(file.code) && file.code.fileCode) {
          await api.downloadFile(file.code.fileCode);
        }
      }
    } else {
      const provider = new Provider();
      provider.download(file.url || `${ApiList.fileDownload}/${file.code}`, {}, "GET");
    }
  };

  const upload = async (url, params, extra?) => {
    if (!Provider) {
      if (api) {
        const formData = new FormData();

        Object.entries(params).forEach(([key, value]: [string, any]) => {
          formData.append(key, key == "file" ? value.raw : value);
        });

        const res = await api.handleUploadFile(formData, url);
        return res;
      }
    } else {
      const provider = new Provider();
      return await provider.upload(url || ApiList.fileUpload, params, extra);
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

  return { download, upload, chooseFile, providerName, isThirdProvider: !!Provider };
}
