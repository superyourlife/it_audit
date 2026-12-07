// 隔离的组件验收环境：使用真实页面和公开 Vue/Element Plus，替代 koca 外壳及 HTTP 服务。
// 富文本使用项目实际KuiRichtext/TinyMCE；不连接生产后端，不能替代真实koca/文件模块联调。
import { createServer } from "node:http";
import { readFileSync, existsSync, statSync } from "node:fs";
import { resolve, dirname, sep } from "node:path";
import { requirePackage, resolvePackage } from "./packages.mjs";

const root = process.cwd();
const ts = requirePackage("typescript", "5.");
const sfc = requirePackage("@vue/compiler-sfc", "3.5.13");
const vue = requirePackage("vue", "3.5.13");
const vueRoot = dirname(resolvePackage("vue", "3.5.13"));
const elementRoot = resolve(dirname(resolvePackage("element-plus", "2.8.0")), "..");
const sass = requirePackage("sass");
const dayjsRoot = dirname(resolvePackage("dayjs", "1.11."));
const richtextPath = resolve("node_modules/@szkingdom.koca.pro/richtext/dist/es/index.mjs");

const fakeApi = `
export const httpClient = { async post(url, data) {
  window.__requests.push({url,data: data instanceof FormData ? Object.fromEntries(data) : data});
  if(window.__failNext && url.endsWith(window.__failNext)) {window.__failNext='';throw new Error('测试请求失败，请重试');}
  if(url.endsWith('/permissions')) {
    if(window.__permissionsDelay) await new Promise(resolve=>setTimeout(resolve,window.__permissionsDelay));
    return {body:window.__permissions || {canWrite:true,canManageDepartments:true}};
  }
  if(url.includes('/user-department/')) {
    if(url.endsWith('/page')) {
      let rows=window.__departmentRows;
      if(data.departmentCode) rows=rows.filter(row=>data.departmentCode==='UNASSIGNED'?!row.departmentCode:row.departmentCode===data.departmentCode);
      if(data.keyword) rows=rows.filter(row=>(row.userNo+row.userCode+row.userName).includes(data.keyword));
      return {body:{total:rows.length,data:rows.slice((data.pageNum-1)*data.pageSize,data.pageNum*data.pageSize)}};
    }
    const row=window.__departmentRows.find(item=>item.userNo===data.userNo);
    if(row) row.departmentCode=url.endsWith('/remove')?null:data.departmentCode;
    return {body:'success'};
  }
  if(url.includes('resumeUpload')) return {body:{fileCode:'file-test',fileName:'测试附件.txt',fileSize:12,fileType:'txt'}};
  if(url.endsWith('/dict')) return {body:{}};
  if(url.endsWith('/summary')) return {body:{total:26,lastImportAt:'2026-10-15 10:00:00'}};
  const kind = url.includes('/filing/') ? 'filing' : url.includes('/certification/') ? 'certification' : 'news';
  if(url.endsWith('/bureaus')) {
    if(window.__bureauFail) throw new Error('测试证监局选项失败');
    const custom=kind==='filing'?'浙江局（备案填写）':'浙江监管局（认证填写）';
    const names=['北京证监局', '上海证监局', custom, '北京证监局', '', '   ', ...(window.__newBureau?.[kind]?[window.__newBureau[kind]]:[])];
    // 模拟生产请求适配器转换后的结构，不能只用原始 body 数组验收。
    return {code:'0',total:names.length,data:names};
  }
  if(url.endsWith('/update') && data.bureau) (window.__newBureau ||= {})[kind]=data.bureau;
  if(kind==='filing' && url.endsWith('/import') && window.__filingImportError) throw new Error(window.__filingImportError);
  const record = { id:'test-id', title:'关于开展证券期货业 App 安全认证工作的通知', type:'资讯', date:'2026-10-15', content:window.__newsContent || '<p>这是一条用于页面交互验收的<b>测试资讯</b>。</p>', appName:'行业 App 测试样例', platform:'Android', org:'测试证券股份有限公司', orgType:'证券', unifiedSocialCreditCode:'001234567890123456', bureau:'北京证监局', regProvinceCity:'北京市', regCity:'北京市', certified:'是', certNo:'TEST-20261015-001', publicStatus:'已公示', publicDate:'2026-10-10', remark:'仅用于页面验收', version:'V1.0', inspector:'测试测评中心', status:'有效', attachments:[] };
  if(kind!=='news') record.appCode='0012345678901234567890';
  if(kind==='filing') Object.assign(record,{platform:'Android/iOS/其它',other:'定制平台',huaweiMarketDownload:'是',ipv6TrafficRatio:'25.5',detectionDate:'2025-10-21'});
  if(url.endsWith('/page')) { const start=((data.pageNum||1)-1)*(data.pageSize||10); return {body:{total:26,data:Array.from({length:Math.min(data.pageSize||10,26-start)},(_,i)=>({...record,id:String(start+i+1),title:record.title+' '+(start+i+1),appName:record.appName+' '+(start+i+1)}))}}; }
  if(url.endsWith('/detail')) return {body:{...record,id:data.id}};
  if(url.endsWith('/导入') || url.endsWith('/import')) return {body:{importedCount:2,importedAt:'2026-10-15 10:00:00'}};
  return {body:'success'};
}};`;

const main = `
import {createApp,ref,h,computed} from '/vendor/vue.js';
import Page from '/src/projects/app-security/components/SecurityPage.vue';
import Departments from '/src/projects/app-security/views/departments/index.vue';
const {ElButton,ElForm,ElFormItem,ElRow,ElCol,ElInput,ElSelect,ElOption,ElDatePicker} = window.ElementPlus;
window.__requests=[];
window.__departmentRows=[{userNo:'u1',userCode:'cstc1',userName:'安全用户',departmentCode:'SECURITY'},{userNo:'u2',userCode:'cstc2',userName:'待关联用户',departmentCode:null}];
const app = createApp({ setup(){const kind=ref('news');window.__setKind=(value)=>kind.value=value;return ()=>kind.value==='departments'?h(Departments,{key:kind.value}):h(Page,{kind:kind.value,key:kind.value})}});
app.use(window.ElementPlus);
app.component('page-wrapper',{template:'<main class="test-page-wrapper"><slot /></main>'});
for(const [name,component] of Object.entries({'kui-form':ElForm,'kui-form-item':ElFormItem,'kui-row':ElRow,'kui-col':ElCol,'kui-input':ElInput,'kui-date':ElDatePicker}))app.component(name,component);
app.component('kui-button',{inheritAttrs:false,setup(_,{attrs,slots}){return ()=>h(ElButton,{...attrs,type:['primary','danger','success','warning','info'].includes(attrs.type)?attrs.type:undefined},slots)}});
app.component('kui-select',{inheritAttrs:false,props:['options','modelValue'],emits:['update:modelValue'],setup(props,{attrs,emit}){return ()=>h(ElSelect,{...attrs,modelValue:props.modelValue,'onUpdate:modelValue':(value)=>emit('update:modelValue',value)},()=>props.options.map(option=>h(ElOption,option)))}});
app.mount('#app');
`;

function mapImports(source) {
  return source.replace(/(["'])([^"']+)\1/g, (match, quote, specifier) => {
    if (specifier === "vue") return `${quote}/vendor/vue.js${quote}`;
    if (specifier === "element-plus") return `${quote}/vendor/element.js${quote}`;
    if (specifier === "dayjs") return `${quote}/vendor/dayjs.js${quote}`;
    if (specifier === "@szkingdom.koca/template/utils") return `${quote}/fixture/api.js${quote}`;
    if (specifier === "@szkingdom.koca.pro/richtext") return `${quote}/fixture/richtext.js${quote}`;
    if (specifier.includes("warning-notice/components/AttachmentList.vue"))
      return `${quote}/fixture/attachment.js${quote}`;
    return match;
  });
}

const server = createServer((request, response) => {
  try {
    const url = new URL(request.url, "http://localhost");
    let name = decodeURIComponent(url.pathname);
    let result;
    let type = "text/javascript; charset=utf-8";
    if (name === "/favicon.ico") {
      response.writeHead(204);
      response.end();
      return;
    }
    if (name === "/") {
      type = "text/html; charset=utf-8";
      result = `<!doctype html><html lang="zh-CN"><meta charset="utf-8"><link rel="stylesheet" href="/vendor/element.css"><style>*{box-sizing:border-box}body{margin:0;font-family:'Microsoft YaHei',sans-serif;background:#eff3fa}header{height:56px;padding:0 24px;background:#fff;border-bottom:1px solid #eee;display:flex;align-items:center;gap:24px}header small{margin-left:auto;color:#909399}aside{position:absolute;width:210px;top:56px;bottom:0;background:white;padding:24px 12px}aside b{display:block;padding:0 12px 20px}aside button{display:block;width:100%;height:44px;border:0;background:none;text-align:left;padding-left:24px;color:#606266;cursor:pointer}aside button.active{color:#1664ff;background:#edf4ff}.test-page-wrapper{position:absolute;left:220px;right:12px;top:68px;bottom:12px}</style><header><b>行业信息技术监管系统</b><span>APP安全</span><small>隔离验收环境 · 非生产数据 / 非真实koca外壳</small></header><aside><b>APP安全</b><button class="active" onclick="switchKind(this,'news')">信息资讯</button><button onclick="switchKind(this,'filing')">备案数据</button><button onclick="switchKind(this,'certification')">认证数据</button></aside><div id="app"></div><script>function switchKind(button,kind){document.querySelectorAll('aside button').forEach(item=>item.classList.remove('active'));button.classList.add('active');window.__setKind(kind)}</script><script src="/vendor/vue.global.js"></script><script src="/vendor/element.global.js"></script><script src="/vendor/dayjs.global.js"></script><script type="module" src="/fixture/main.js"></script></html>`;
    } else if (name === "/vendor/vue.global.js")
      result = readFileSync(resolve(vueRoot, "dist/vue.global.prod.js"));
    else if (name === "/vendor/element.global.js")
      result = readFileSync(resolve(elementRoot, "dist/index.full.min.js"));
    else if (name === "/vendor/dayjs.global.js")
      result = readFileSync(resolve(dayjsRoot, "dayjs.min.js"));
    else if (name === "/vendor/element.css") {
      result = readFileSync(resolve(elementRoot, "dist/index.css"));
      type = "text/css";
    } else if (name === "/vendor/vue.js")
      result = `export const {${Object.keys(vue)
        .filter((key) => /^[a-zA-Z_$][\w$]*$/.test(key) && key !== "default")
        .join(",")}} = window.Vue;`;
    else if (name === "/vendor/element.js")
      result = "export const {ElMessage,ElMessageBox}=window.ElementPlus;";
    else if (name === "/vendor/dayjs.js") result = "export default window.dayjs;";
    else if (name === "/fixture/api.js") result = fakeApi;
    else if (name === "/fixture/main.js") result = main;
    else if (name === "/fixture/richtext.js")
      result = mapImports(readFileSync(richtextPath, "utf8"));
    else if (name.startsWith("/tinymce/")) {
      const path = resolve(root, "public", "." + name);
      if (!path.startsWith(resolve(root, "public/tinymce") + sep) || !existsSync(path)) {
        response.writeHead(404);
        response.end();
        return;
      }
      result = readFileSync(path);
      type = path.endsWith(".css")
        ? "text/css"
        : path.endsWith(".js")
          ? "text/javascript"
          : "application/octet-stream";
    } else if (name === "/fixture/attachment.js")
      result =
        "export default {props:['modelValue'],template:'<div><span v-for=\"file in modelValue\">{{file.fileName}}（预览下载组件在真实系统中复用预警通报）</span></div>'};";
    else {
      if (name.startsWith("/@/")) name = "/src/" + name.slice(3);
      let path = resolve(root, "." + name);
      if (!path.startsWith(root + sep)) throw new Error("path not allowed");
      if (!existsSync(path) && existsSync(path + ".ts")) path += ".ts";
      if (!existsSync(path) || !statSync(path).isFile()) {
        response.writeHead(404);
        response.end();
        return;
      }
      const source = readFileSync(path, "utf8");
      if (path.endsWith(".vue")) {
        const { descriptor, errors } = sfc.parse(source, { filename: path });
        if (errors.length) throw errors[0];
        const script = sfc.compileScript(descriptor, { id: name, inlineTemplate: true });
        result = ts.transpileModule(script.content, {
          compilerOptions: { target: ts.ScriptTarget.ES2022, module: ts.ModuleKind.ES2022 },
        }).outputText;
        for (const style of descriptor.styles)
          if (style.src) result += `\nimport ${JSON.stringify(style.src)};`;
        result = mapImports(result);
      } else if (path.endsWith(".ts"))
        result = mapImports(
          ts.transpileModule(source, {
            compilerOptions: { target: ts.ScriptTarget.ES2022, module: ts.ModuleKind.ES2022 },
          }).outputText,
        );
      else if (path.endsWith(".scss"))
        result = `const style=document.createElement('style');style.textContent=${JSON.stringify(sass.compileString(source).css)};document.head.append(style);`;
      else if (path.endsWith(".svg") && !url.searchParams.has("asset"))
        result = `export default ${JSON.stringify(url.pathname + "?asset")};`;
      else {
        result = source;
        type = path.endsWith(".svg") ? "image/svg+xml" : "text/plain";
      }
    }
    response.writeHead(200, { "Content-Type": type, "Cache-Control": "no-store" });
    response.end(result);
  } catch (error) {
    response.writeHead(500);
    response.end(String(error.stack));
    console.error(error);
  }
});
server.listen(5188, "127.0.0.1", () => console.log("APP_SECURITY_PREVIEW http://127.0.0.1:5188"));
