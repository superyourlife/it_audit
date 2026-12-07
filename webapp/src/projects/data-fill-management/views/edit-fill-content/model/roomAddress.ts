import type { RegionTreeVo } from "../services/api";
import { isRecord } from "./formData";

/** 仅供地址控件使用，不进入 ComputerRoomDTO 或保存报文。 */
export interface RoomAddressParts {
  province: string;
  city: string;
  detail: string;
}

export function normalizeRegionTree(value: unknown): RegionTreeVo[] {
  if (!Array.isArray(value)) throw new Error("省市选项返回的数据结构不正确");
  if (!value.length) throw new Error("省市选项为空，请重新加载");
  const node = (input: unknown): RegionTreeVo => {
    if (
      !isRecord(input) ||
      typeof input.regionName !== "string" ||
      !input.regionName.trim() ||
      (input.children != null && !Array.isArray(input.children))
    ) {
      throw new Error("省市选项返回的数据结构不正确");
    }
    return {
      regionName: input.regionName,
      children: (input.children ?? []).map(node),
    };
  };
  return value.map(node);
}

function longestPrefix(text: string, regions: RegionTreeVo[]): RegionTreeVo | undefined {
  return regions.reduce<RegionTreeVo | undefined>(
    (matched, region) =>
      text.startsWith(region.regionName) &&
      region.regionName.length > (matched?.regionName.length ?? 0)
        ? region
        : matched,
    undefined,
  );
}

/** 只消费匹配到的完整名称，未识别的历史地址保留在详细地址中供用户核对。 */
export function splitRoomAddress(address: string, regions: RegionTreeVo[]): RoomAddressParts {
  const province = longestPrefix(address, regions);
  const remainder = address.slice(province?.regionName.length ?? 0);
  const city = longestPrefix(remainder, province?.children ?? []);
  return {
    province: province?.regionName ?? "",
    city: city?.regionName ?? "",
    detail: remainder.slice(city?.regionName.length ?? 0),
  };
}

export function joinRoomAddress(parts: RoomAddressParts): string {
  return `${parts.province}${parts.city}${parts.detail.trim()}`;
}

export function validateRoomAddress(
  parts: RoomAddressParts,
  regions: RegionTreeVo[],
  maxLength = 500,
): string {
  const province = regions.find((region) => region.regionName === parts.province);
  if (!province) return "请选择机房所在省份";
  if (!province.children.length) return "当前省份暂无城市选项，请重新加载省市选项";
  if (!province.children.some((city) => city.regionName === parts.city))
    return "请选择机房所在城市";
  if (!parts.detail.trim()) return "请输入机房详细地址";
  if (joinRoomAddress(parts).length > maxLength) return `机房地址不能超过${maxLength}字`;
  return "";
}
