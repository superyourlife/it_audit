/**
 * @ Author: Jing Xu
 * @ Create Time: 2024-09-11 15:00:34
 * @ Description:
 */
import metaAll from "./meta-all";
import { VSWrite, getCurrentContent } from "../../bridge";

export const queryMetaAll = async () => {
  return metaAll;
};

export const savePageMeta = async (a, b, c) => {
  console.log(222222, a, b, c);
  VSWrite(b);
};

// export async function queryPageMeta() {
//   const res = await getCurrentContent();
//   return res;
// }
