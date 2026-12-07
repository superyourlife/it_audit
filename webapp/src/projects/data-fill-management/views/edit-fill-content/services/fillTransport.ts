import { httpClient } from "@szkingdom.koca/template/utils";
import type { IKocaResponse } from "@szkingdom.koca/template/utils/http/request";
import ApiList from "./url.config";

interface TransportPolicy {
  enabled: boolean;
  publicKey?: string;
}

interface Packet {
  iv: string;
  output: string;
  tag: string;
}

export async function postFillData<T>(
  url: string,
  payload: object,
  operation: string,
  plainRequest?: () => Promise<IKocaResponse<T>>,
) {
  const { data: policy } = await httpClient.get<TransportPolicy>(ApiList.transportPolicy);
  if (policy?.enabled === false) {
    return plainRequest ? plainRequest() : httpClient.post<T>(url, payload);
  }
  if (policy?.enabled !== true || !policy.publicKey) {
    throw new Error("无法获取填报加密配置");
  }

  const { sm2, sm4 } = await import("sm-crypto-v2");
  const key = crypto.getRandomValues(new Uint8Array(16));
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const aad = (direction: string) => new TextEncoder().encode(`fill/1/${direction}/${operation}`);
  const encrypted = sm4.encrypt(JSON.stringify(payload), key, {
    mode: "gcm",
    padding: "none",
    iv,
    associatedData: aad("request"),
  });
  const packet = {
    wrappedKey: "04" + sm2.doEncrypt(key, policy.publicKey, 1),
    iv: Array.from(iv, (byte) => byte.toString(16).padStart(2, "0")).join(""),
    ...encrypted,
  };
  return httpClient.post<T>(url, packet, {
    config: {
      // 在 KOCA 处理 code、业务异常和分页结构前恢复原响应。
      transformResponse: [
        (raw: string, _headers: unknown, status?: number) => {
          if (status === 401 || status === 403) {
            const auth = JSON.parse(raw);
            if (!auth.tag) return auth;
          }
          try {
            const reply: Packet = JSON.parse(raw);
            const plain = sm4.decrypt(reply.output, key, {
              mode: "gcm",
              padding: "none",
              iv: reply.iv,
              tag: reply.tag,
              associatedData: aad("response"),
            });
            return JSON.parse(plain);
          } catch {
            throw new Error("填报响应密文校验失败");
          }
        },
      ],
    },
  });
}
