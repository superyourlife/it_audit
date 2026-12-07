import { v4 as uuidv4 } from "uuid";

export function uid(bit = 32) {
  return uuidv4().substring(0, bit);
}
