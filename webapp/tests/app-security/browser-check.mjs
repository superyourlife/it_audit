import assert from "node:assert/strict";
import { createRequire } from "node:module";
import { tmpdir } from "node:os";
import { join } from "node:path";
import { requirePackage } from "./packages.mjs";

const require = createRequire(import.meta.url);
const { chromium } = process.env.APP_SECURITY_PLAYWRIGHT_PATH
  ? require(process.env.APP_SECURITY_PLAYWRIGHT_PATH)
  : requirePackage("playwright");
const browser = await chromium.launch({
  headless: true,
  ...(process.platform === "win32" ? { channel: "msedge" } : {}),
});
try {
  const page = await browser.newPage({ viewport: { width: 1440, height: 960 } });
  const errors = [];
  page.on("pageerror", (error) => {
    errors.push(error.message);
    console.error("PAGE_ERROR", error.message);
  });
  page.on("console", (message) => {
    if (message.type() === "error") console.error("BROWSER_CONSOLE", message.text());
  });
  page.on("response", (result) => {
    if (result.status() >= 400) console.error("FAILED_RESOURCE", result.status(), result.url());
  });
  await page.goto("http://127.0.0.1:5188");
  await page.locator(".el-table__body-wrapper .el-table__row").first().waitFor();
  const requestCount = (suffix) =>
    page.evaluate(
      (end) => window.__requests.filter((item) => item.url.endsWith(end)).length,
      suffix,
    );
  const lastRequest = (suffix) =>
    page.evaluate(
      (end) => window.__requests.filter((item) => item.url.endsWith(end)).at(-1),
      suffix,
    );
  const dialog = page.locator(".el-dialog:visible");
  const shot = async (name) => {
    await page.evaluate(() => window.ElementPlus.ElMessage.closeAll());
    await page.waitForTimeout(400);
    const path = join(tmpdir(), `app-security-${name}.png`);
    await page.screenshot({ path, fullPage: true, animations: "disabled" });
    console.log("SCREENSHOT", path);
  };

  assert.equal(await page.locator(".query-panel .field-label").count(), 3);
  assert.equal(await page.getByRole("button", { name: "新增发布", exact: true }).count(), 1);
  await shot("news");
  await page.getByPlaceholder("请输入标题关键词").fill("测试查询");
  await page.getByRole("button", { name: "查询", exact: true }).click();
  await page.waitForTimeout(100);
  await page.getByPlaceholder("请输入标题关键词").fill("未生效的条件");
  await page.getByRole("button", { name: "导出", exact: true }).click();
  const exported = await lastRequest("/导出");
  assert.deepEqual(exported.data, { title: "测试查询" });
  console.log("PASS 已生效筛选条件导出，不携带分页");

  await page.locator(".el-pagination .btn-next").click();
  await page.waitForTimeout(100);
  assert.equal((await lastRequest("/page")).data.pageNum, 2);
  await page.getByRole("button", { name: "重置", exact: true }).click();
  await page.waitForTimeout(100);
  const resetPage = await lastRequest("/page");
  assert.equal(resetPage.data.pageNum, 1);
  assert.equal(resetPage.data.title, undefined);
  console.log("PASS 分页及筛选重置");

  await page.getByRole("button", { name: "新增发布", exact: true }).click();
  await dialog.locator(".el-input__inner").first().fill("新增资讯交互测试");
  const editorBody = dialog.frameLocator(".tox-edit-area iframe").locator("body");
  await editorBody.waitFor();
  await editorBody.fill("测试富文本正文");
  await page.evaluate(() => {
    const editor = window.tinymce.activeEditor;
    editor.setContent(
      "<h2>测试标题</h2><p><strong>测试正文</strong></p><table><tbody><tr><td>表格内容</td></tr></tbody></table>",
    );
    editor.fire("change");
  });
  await shot("news-richtext");
  await dialog.locator('input[type="file"]').setInputFiles({
    name: "测试附件.txt",
    mimeType: "text/plain",
    buffer: Buffer.from("test content"),
  });
  await page.getByText("附件上传成功", { exact: true }).waitFor();
  await dialog.getByRole("button", { name: "保存并发布" }).click();
  await page.waitForTimeout(100);
  const saved = await lastRequest("/save");
  assert.equal(saved.data.title, "新增资讯交互测试");
  assert.equal(saved.data.attachments[0].fileId, "file-test");
  assert.equal(saved.data.attachments[0].fileName, "测试附件.txt");
  assert.ok(saved.data.content.includes("<strong>测试正文</strong>"));
  assert.ok(saved.data.content.includes("<table"));
  await page.evaluate((content) => {
    window.__newsContent = content;
  }, saved.data.content);
  console.log("PASS 附件先上传，业务保存仅提交fileId和元信息");

  await page.getByRole("button", { name: "查看详情", exact: true }).first().click();
  assert.equal(await dialog.locator('iframe[sandbox=""]').count(), 1);
  await dialog.frameLocator('iframe[sandbox=""]').getByText("测试正文", { exact: true }).waitFor();
  assert.equal(await dialog.getByRole("button", { name: "保存修改" }).count(), 0);
  await shot("news-detail");
  await dialog.getByRole("button", { name: "关闭", exact: true }).last().click();
  const plainText = "历史纯文本 < 2 & 3\n第二行";
  await page.evaluate((content) => {
    window.__newsContent = content;
  }, plainText);
  await page.getByRole("button", { name: "查看详情", exact: true }).first().click();
  assert.equal(
    await dialog.frameLocator('iframe[sandbox=""]').locator("body").innerText(),
    plainText,
  );
  await dialog.getByRole("button", { name: "关闭", exact: true }).last().click();
  await page.evaluate((content) => {
    window.__newsContent = content;
  }, saved.data.content);
  await page.getByRole("button", { name: "编辑", exact: true }).first().click();
  await editorBody.waitFor();
  assert.ok((await editorBody.innerHTML()).includes("<strong>测试正文</strong>"));
  await dialog.locator(".el-input__inner").first().fill("编辑资讯交互测试");
  await dialog.getByRole("button", { name: "保存修改" }).click();
  await page.waitForTimeout(100);
  assert.equal((await lastRequest("/update")).data.title, "编辑资讯交互测试");
  console.log("PASS 查看详情、编辑和保存");

  await page.getByRole("button", { name: "批量导入", exact: true }).click();
  assert.ok((await dialog.innerText()).includes("增量导入"));
  await dialog.locator('input[type="file"]').setInputFiles({
    name: "资讯测试.xlsx",
    mimeType: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
    buffer: Buffer.from("fixture"),
  });
  await dialog.getByRole("button", { name: "开始导入" }).click();
  await page.waitForTimeout(100);
  assert.equal(await requestCount("/导入"), 1);
  assert.equal(await page.locator(".el-message-box:visible").count(), 0);
  console.log("PASS 资讯增量导入交互");

  for (const [kind, title, filters] of [
    ["filing", "备案数据", 7],
    ["certification", "认证数据", 8],
  ]) {
    await page.locator("aside").getByRole("button", { name: title, exact: true }).click();
    await page.locator(".el-table__body-wrapper .el-table__row").first().waitFor();
    assert.equal(await page.locator(".query-panel .field-label").count(), filters);
    assert.equal(await page.getByRole("button", { name: "新增发布", exact: true }).count(), 0);
    assert.ok((await page.locator(".dataset-summary").innerText()).includes("26"));
    assert.equal(
      await page.getByText("所属证监局选项加载失败，请刷新页面重试", { exact: true }).count(),
      0,
    );
    await shot(kind);
    await page
      .locator(".query-panel .el-form-item")
      .filter({ hasText: "机构类型" })
      .locator(".el-select")
      .click();
    for (const option of ["证券", "基金", "期货", "会管单位"]) {
      await page.getByRole("option", { name: option, exact: true }).waitFor();
    }
    await page.getByRole("option", { name: "基金", exact: true }).click();
    const bureauSelect = page
      .locator(".query-panel .el-form-item")
      .filter({ hasText: "所属证监局" })
      .locator(".el-select");
    assert.equal(await page.getByPlaceholder("请输入所属证监局关键词", { exact: true }).count(), 0);
    await bureauSelect.click();
    await shot(`${kind}-bureau-open`);
    await page.getByRole("option", { name: "北京证监局", exact: true }).waitFor();
    assert.equal(await page.getByRole("option", { name: "北京证监局", exact: true }).count(), 1);
    const businessBureau = kind === "filing" ? "浙江局（备案填写）" : "浙江监管局（认证填写）";
    const otherBureau = kind === "filing" ? "浙江监管局（认证填写）" : "浙江局（备案填写）";
    await page.getByRole("option", { name: businessBureau, exact: true }).waitFor();
    assert.equal(await page.getByRole("option", { name: otherBureau, exact: true }).count(), 0);
    await page.getByRole("option", { name: businessBureau, exact: true }).click();
    await page.getByRole("button", { name: "查询", exact: true }).click();
    await page.waitForTimeout(100);
    assert.equal((await lastRequest(`/${kind}/page`)).data.bureau, businessBureau);
    await page.getByRole("button", { name: "导出", exact: true }).click();
    assert.equal((await lastRequest(`/${kind}/export`)).data.bureau, businessBureau);
    await bureauSelect.click();
    await bureauSelect.locator("input").fill("北京");
    await page.getByRole("option", { name: "北京证监局", exact: true }).click();
    await page.getByRole("button", { name: "查询", exact: true }).click();
    await page.waitForTimeout(100);
    const query = await lastRequest(`/${kind}/page`);
    assert.equal(query.data.orgType, "基金");
    assert.equal(query.data.bureau, "北京证监局");
    await page.getByRole("button", { name: "导出", exact: true }).click();
    const orgExport = await lastRequest(`/${kind}/export`);
    assert.equal(orgExport.data.orgType, "基金");
    assert.equal(orgExport.data.bureau, "北京证监局");
    assert.equal(orgExport.data.pageNum, undefined);
    await bureauSelect.hover();
    await bureauSelect.locator(".el-select__suffix .el-icon").last().click();
    await page.getByRole("button", { name: "查询", exact: true }).click();
    await page.waitForTimeout(100);
    assert.ok(!(await lastRequest(`/${kind}/page`)).data.bureau);
    await bureauSelect.click();
    await page.getByRole("option", { name: "上海证监局", exact: true }).click();
    await page.getByRole("button", { name: "重置", exact: true }).click();
    await page.waitForTimeout(100);
    assert.ok(!(await lastRequest(`/${kind}/page`)).data.bureau);
    assert.equal(await requestCount("/getCsrcRegionName"), 0);
    assert.equal(await requestCount(`/${kind}/bureaus`), 1);
    console.log(`PASS ${title}证监局下拉、搜索、清空、重置和导出参数`);
    assert.equal(
      await page.locator(".el-table__header-wrapper").getByText("APP编码", { exact: true }).count(),
      0,
    );
    assert.equal(
      await page
        .locator(".el-table__body-wrapper")
        .getByText("0012345678901234567890", { exact: true })
        .count(),
      0,
    );
    if (kind === "filing") {
      for (const label of [
        "支持华为手机应用市场下载",
        "检测支持IPV6访问的应用流量占比",
        "检测时间",
      ]) {
        assert.equal(
          await page.locator(".el-table__header-wrapper").getByText(label, { exact: true }).count(),
          1,
        );
      }
      await page.locator(".el-table__body-wrapper .el-scrollbar__wrap").evaluate((element) => {
        element.scrollLeft = element.scrollWidth;
      });
      await page
        .locator(".el-table__body-wrapper")
        .getByText("25.5", { exact: true })
        .first()
        .waitFor();
      await page
        .locator(".el-table__body-wrapper")
        .getByText("2025年10月21日", { exact: true })
        .first()
        .waitFor();
      await shot("filing-detection-list");
    }
    await page.getByRole("button", { name: "查看详情", exact: true }).first().click();
    await dialog.getByText("证券", { exact: true }).waitFor();
    await dialog.getByText("北京证监局", { exact: true }).waitFor();
    await dialog.getByText("0012345678901234567890", { exact: true }).waitFor();
    if (kind === "filing") {
      await dialog.getByText("Android/iOS/定制平台", { exact: true }).waitFor();
      await dialog.getByText("25.5", { exact: true }).waitFor();
      await dialog.getByText("2025年10月21日", { exact: true }).waitFor();
      await shot("filing-multi-detail");
    }
    await dialog.getByRole("button", { name: "关闭", exact: true }).last().click();
    await page.getByRole("button", { name: "编辑", exact: true }).first().click();
    const appCodeInput = dialog.getByPlaceholder("请输入APP编码", { exact: true });
    assert.equal(await appCodeInput.inputValue(), "0012345678901234567890");
    await appCodeInput.fill(`APP-${kind}-002`);
    const platformField = dialog.locator(".el-form-item").filter({ hasText: "适用移动平台类型" });
    if (kind === "filing") {
      assert.equal(await platformField.locator(".el-tag").count(), 3);
      await platformField.locator(".el-select").click();
      await page.getByRole("option", { name: "鸿蒙", exact: true }).click();
      await page.getByRole("option", { name: "其它", exact: true }).click();
      assert.equal(await dialog.getByPlaceholder("请输入其它平台具体内容").count(), 0);
      await page.getByRole("option", { name: "其它", exact: true }).click();
      await page.keyboard.press("Escape");
      const otherInput = dialog.getByPlaceholder("请输入其它平台具体内容");
      assert.equal(await otherInput.inputValue(), "");
      await otherInput.fill("编辑定制平台");
      await shot("filing-multi-edit");
    } else {
      assert.equal(await platformField.locator(".el-tag").count(), 0);
    }
    await dialog
      .locator(".el-form-item")
      .filter({ hasText: "机构类型" })
      .locator(".el-select")
      .click();
    await page.getByRole("option", { name: "期货", exact: true }).click();
    const editedBureau = `${title}新增自填局`;
    await dialog.getByPlaceholder("请输入所属证监局", { exact: true }).fill(editedBureau);
    if (kind === "filing") {
      const huawei = dialog
        .locator(".el-form-item")
        .filter({ hasText: "支持华为手机应用市场下载" });
      assert.equal(await huawei.locator(".el-form-item__label.is-required").count(), 0);
      await huawei.locator(".el-select").click();
      await page.getByRole("option", { name: "否", exact: true }).click();
      const ratio = dialog.getByPlaceholder("请输入检测支持IPV6访问的应用流量占比", {
        exact: true,
      });
      assert.equal(await ratio.inputValue(), "25.5");
      await ratio.fill("101");
      const before = await requestCount("/filing/update");
      await dialog.getByRole("button", { name: "保存修改", exact: true }).click();
      await page
        .getByText("检测支持IPV6访问的应用流量占比须为0至100的数值，不带%号", { exact: true })
        .waitFor();
      assert.equal(await requestCount("/filing/update"), before);
      await ratio.fill("25.75");
      const detection = dialog.locator(".el-form-item").filter({ hasText: "检测时间" });
      assert.equal(await detection.locator("input").inputValue(), "2025年10月21日");
      await detection.locator("input").click();
      await page.locator(".el-date-picker:visible").getByText("22", { exact: true }).click();
      await shot("filing-detection-edit");
    }
    await dialog.getByRole("button", { name: "保存修改", exact: true }).click();
    await page.waitForTimeout(100);
    const updated = await lastRequest(`/${kind}/update`);
    assert.equal(updated.data.orgType, "期货");
    assert.equal(updated.data.bureau, editedBureau);
    assert.equal(updated.data.appCode, `APP-${kind}-002`);
    console.log(`PASS ${title}列表隐藏APP编码，详情和编辑保留编码及前导零文本回显`);
    if (kind === "filing") {
      assert.equal(updated.data.huaweiMarketDownload, "否");
      assert.equal(updated.data.ipv6TrafficRatio, "25.75");
      assert.equal(updated.data.detectionDate, "2025-10-22");
      console.log("PASS 备案检测字段回显、是/否选择、占比范围拦截和日期保存");
    }
    await bureauSelect.click();
    await page.getByRole("option", { name: editedBureau, exact: true }).waitFor();
    await page.keyboard.press("Escape");
    assert.equal(await requestCount(`/${kind}/bureaus`), 2);
    if (kind === "filing") {
      assert.deepEqual(updated.data.platform.split("/"), ["Android", "iOS", "鸿蒙", "其它"]);
      assert.equal(updated.data.other, "编辑定制平台");
      console.log("PASS 备案多平台回显、多选编辑和其它说明切换，认证仍单选");
    } else {
      assert.equal(updated.data.platform, "Android");
    }
    console.log(`PASS ${title}机构类型下拉、证监局筛选、导出、详情与编辑参数`);
    if (kind === "filing") {
      const credit = page.getByPlaceholder("请输入统一社会信用代码关键词");
      await credit.fill("001234");
      await page.getByRole("button", { name: "查询", exact: true }).click();
      await page.waitForTimeout(100);
      assert.equal((await lastRequest("/page")).data.unifiedSocialCreditCode, "001234");
      await page.getByRole("button", { name: "导出", exact: true }).click();
      const exported = await lastRequest("/filing/export");
      assert.equal(exported.data.unifiedSocialCreditCode, "001234");
      assert.equal(exported.data.pageNum, undefined);
      await page.getByRole("button", { name: "查看详情", exact: true }).first().click();
      await dialog.getByText("001234567890123456", { exact: true }).waitFor();
      await dialog.getByRole("button", { name: "关闭", exact: true }).last().click();
      await page.getByRole("button", { name: "编辑", exact: true }).first().click();
      const creditInput = dialog.getByPlaceholder("请输入统一社会信用代码", { exact: true });
      const orgInput = dialog.getByPlaceholder("请输入机构名称", { exact: true });
      const beforeUpdate = await requestCount("/filing/update");
      for (const [input, label] of [
        [orgInput, "机构名称"],
        [creditInput, "统一社会信用代码"],
      ]) {
        const original = await input.inputValue();
        assert.ok(
          await input
            .locator("xpath=ancestor::div[contains(@class,'el-form-item')]")
            .first()
            .evaluate((item) => item.classList.contains("is-required")),
        );
        for (const empty of ["", "   "]) {
          await input.fill(empty);
          await dialog.getByRole("button", { name: "保存修改", exact: true }).click();
          await page.getByText(`请填写${label}`, { exact: true }).last().waitFor();
          assert.equal(await requestCount("/filing/update"), beforeUpdate);
          await page.evaluate(() => window.ElementPlus.ElMessage.closeAll());
        }
        await input.fill(original);
      }
      await creditInput.fill("009876543210123456");
      await dialog.getByRole("button", { name: "保存修改", exact: true }).click();
      await page.waitForTimeout(100);
      assert.equal(
        (await lastRequest("/filing/update")).data.unifiedSocialCreditCode,
        "009876543210123456",
      );
      console.log("PASS 统一社会信用代码筛选、导出、详情与编辑参数");
    }
    await page.getByRole("button", { name: "批量导入", exact: true }).click();
    assert.ok((await dialog.innerText()).includes("全量覆盖"));
    if (kind === "filing") {
      assert.ok((await dialog.innerText()).includes("合并"));
    }
    await dialog.locator('input[type="file"]').setInputFiles({
      name: "名单测试.xlsx",
      mimeType: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
      buffer: Buffer.from("fixture"),
    });
    const before = await requestCount(`/${kind}/import`);
    await dialog.getByRole("button", { name: "开始导入" }).click();
    await page
      .locator(".el-message-box")
      .getByRole("button", { name: "取消", exact: true })
      .click();
    assert.equal(await requestCount(`/${kind}/import`), before);
    if (kind === "filing") {
      await page.evaluate(() => {
        window.__filingImportError = "行业测试APP存在业务字段不一致，请重新录入";
      });
    }
    await dialog.getByRole("button", { name: "开始导入" }).click();
    await page
      .locator(".el-message-box")
      .getByRole("button", { name: "确认覆盖", exact: true })
      .click();
    await page.waitForTimeout(100);
    assert.equal(await requestCount(`/${kind}/import`), before + 1);
    if (kind === "filing") {
      await dialog
        .getByText("行业测试APP存在业务字段不一致，请重新录入", { exact: true })
        .waitFor();
      assert.ok((await dialog.innerText()).includes("名单测试.xlsx"));
      await page.evaluate(() => {
        window.__filingImportError = "";
      });
      await dialog.getByRole("button", { name: "开始导入" }).click();
      await page
        .locator(".el-message-box")
        .getByRole("button", { name: "确认覆盖", exact: true })
        .click();
      await page.waitForTimeout(100);
      assert.equal(await requestCount("/filing/import"), before + 2);
      await dialog.waitFor({ state: "hidden" });
      assert.equal(await dialog.count(), 0);
      console.log("PASS 导入业务字段冲突提示、保留文件和修正后重试");
    }
    console.log(`PASS ${title}无新增入口，全量导入先二次确认`);
  }

  await page.getByRole("button", { name: "删除", exact: true }).first().click();
  await page
    .locator(".el-message-box")
    .getByRole("button", { name: "确定删除", exact: true })
    .click();
  await page.waitForTimeout(100);
  assert.equal(await requestCount("/delete"), 1);
  await page.evaluate(() => {
    window.__failNext = "/page";
  });
  await page.getByRole("button", { name: "查询", exact: true }).click();
  await page.getByRole("button", { name: "重新加载", exact: true }).waitFor();
  await page.getByRole("button", { name: "重新加载", exact: true }).click();
  await page.waitForTimeout(100);
  assert.equal(await page.locator(".table-error").count(), 0);
  console.log("PASS 删除与查询失败重试");
  assert.deepEqual(errors, []);
  console.log("BROWSER_CHECK_COMPLETE (模拟接口，非真实后端联调)");
} finally {
  await browser.close();
}
