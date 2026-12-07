/**
 * @ Author: Jing Xu
 * @ Create Time: 2024-09-11 15:51:58
 * @ Description:
 */
import { useVsCode } from "@szkingdom.koca/eco-client-sdk";

const { sendToVsCode } = useVsCode();
export function VSWrite(data) {
  sendToVsCode({
    type: "VSWrite",
    data: JSON.stringify(data),
  });
}

export async function getCurrentContent(sendToVsCode) {
  const res = await sendToVsCode({
    type: "VSReadCurrent",
  });
  console.log(222, res);
  return res;
}
