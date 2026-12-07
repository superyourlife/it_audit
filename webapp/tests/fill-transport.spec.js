/** @jest-environment node */
jest.mock("@szkingdom.koca/template/utils", () => ({
  httpClient: { get: jest.fn(), post: jest.fn() },
}));

// Jest 的 Node 沙箱需显式提供浏览器使用的 Web Crypto。
Object.defineProperty(globalThis, "crypto", { configurable: true, value: require("crypto").webcrypto });
const { sm2, sm4 } = require("sm-crypto-v2");
const { httpClient } = require("@szkingdom.koca/template/utils");
const { postFillData } = require("../src/projects/data-fill-management/views/edit-fill-content/services/fillTransport");

test("随机字节按两位十六进制传输，校验响应标签后回显中文", async () => {
  const { privateKey, publicKey } = sm2.generateKeyPairHex();
  httpClient.get.mockResolvedValue({ data: { enabled: true, publicKey } });
  const value = { name: "测试机构" };
  const iv = Uint8Array.from([0, 1, 9, 10, 15, 16, 127, 128, 171, 205, 239, 255]);
  const original = Object.getOwnPropertyDescriptor(globalThis, "crypto");
  Object.defineProperty(globalThis, "crypto", {
    configurable: true,
    value: { getRandomValues: (bytes) => bytes.length === 12 ? iv : require("crypto").randomFillSync(bytes) },
  });
  try {
    httpClient.post.mockImplementation(async (_url, packet, options) => {
      expect(packet.iv).toBe("0001090a0f107f80abcdefff");
      const key = sm2.doDecrypt(packet.wrappedKey.slice(2), privateKey, 1, { output: "array" });
      const gcm = { mode: "gcm", padding: "none", iv: packet.iv };
      const aad = (direction) => new TextEncoder().encode(`fill/1/${direction}/save`);
      const plain = sm4.decrypt(packet.output, key, { ...gcm, tag: packet.tag, associatedData: aad("request") });
      expect(JSON.parse(plain)).toEqual(value);
      const replyIv = require("crypto").randomBytes(12).toString("hex");
      const reply = { iv: replyIv, ...sm4.encrypt(plain, key, { ...gcm, iv: replyIv, associatedData: aad("response") }) };
      const decode = options.config.transformResponse[0];
      expect(() => decode(JSON.stringify({ ...reply, tag: "00".repeat(16) }), {}, 200)).toThrow();
      return decode(JSON.stringify(reply), {}, 200);
    });
    expect(await postFillData("save", value, "save")).toEqual(value);
  } finally {
    if (original) Object.defineProperty(globalThis, "crypto", original);
    else delete globalThis.crypto;
  }
});

test("配置缺失时阻止发送，显式关闭时保留原请求", async () => {
  httpClient.get.mockResolvedValueOnce({ data: {} });
  await expect(postFillData("save", {}, "save")).rejects.toThrow();
  expect(httpClient.post).not.toHaveBeenCalled();
  httpClient.get.mockResolvedValueOnce({ data: { enabled: false } });
  httpClient.post.mockResolvedValueOnce({ code: "0" });
  await postFillData("save", { id: 1 }, "save");
  expect(httpClient.post).toHaveBeenCalledWith("save", { id: 1 });
});
