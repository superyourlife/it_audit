import { useRedirect } from "@/projects/report-base/redirect";
import { transUrlParam } from ".";

export function openUrl(hyperlink) {
  const { url, args, target } = hyperlink;
  const query = args
    .map((arg) => {
      return `${arg.code}=${arg.v}`;
    })
    .join("&");
  window.open(`${url}?${query}`, target);
}

export function openMenu(hyperlink) {
  const { args, menuCode } = hyperlink;
  const { createRedirectUrl } = useRedirect();
  const [type, id] = menuCode.split("_");
  const url = createRedirectUrl(id, type, { custom: true });

  const res = transUrlParam(url);
  const query = args.reduce((res, arg) => {
    res[arg.code] = arg.v;
    return res;
  }, {});
  (window.parent as any).router.push({
    path: url,
    query: {
      ...res,
      ...query,
    },
  });
}

export function runCode(hyperlink) {
  const { body, args } = hyperlink;
  const argsCode: any = [];
  const argsValue: any = [];
  args.forEach((arg) => {
    argsCode.push(arg.code);
    argsValue.push(arg.v);
  });
  try {
    const fun = new Function(...argsCode, body);
    return fun(...argsValue);
  } catch (e) {
    throw new Error("自定义方法执行错误", e);
  }
}
