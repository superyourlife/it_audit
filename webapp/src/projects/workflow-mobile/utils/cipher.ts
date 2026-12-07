/*
 * @Descripttion:
 * @Author: 徐雨 <xuyu@szkingdom.com>
 * @Date: 2025-06-17 09:50:22
 * @LastEditors: 徐雨 <xuyu@szkingdom.com>
 * @LastEditTime: 2025-06-17 09:50:25
 */
import CryptoES from "crypto-es";
const { encrypt, decrypt } = CryptoES.AES;
const { Utf8: UTF8, Base64 } = CryptoES.enc;
const { parse } = UTF8;
const { Pkcs7: pkcs7 } = CryptoES.pad;
const { ECB } = CryptoES.mode;
const { MD5: md5 } = CryptoES;

export interface EncryptionParams {
  key: string;
  iv: string;
}

export class AesEncryption {
  private key;
  private iv;

  constructor(opt: Partial<EncryptionParams> = {}) {
    const { key, iv } = opt;
    if (key) {
      this.key = parse(key);
    }
    if (iv) {
      this.iv = parse(iv);
    }
  }

  get getOptions() {
    return {
      mode: ECB,
      padding: pkcs7,
      iv: this.iv,
    };
  }

  encryptByAES(cipherText: string) {
    return encrypt(cipherText, this.key, this.getOptions).toString();
  }

  decryptByAES(cipherText: string) {
    return decrypt(cipherText, this.key, this.getOptions).toString(UTF8);
  }
}

export function encryptByBase64(cipherText: string) {
  return UTF8.parse(cipherText).toString(Base64);
}

export function decodeByBase64(cipherText: string) {
  return Base64.parse(cipherText).toString(UTF8);
}

export function encryptByMd5(password: string) {
  return md5(password).toString();
}
