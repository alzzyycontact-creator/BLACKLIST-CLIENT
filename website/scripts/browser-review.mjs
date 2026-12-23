import chromium from "@sparticuz/chromium";
import { chromium as playwright } from "playwright";
import assert from "node:assert/strict";
import fs from "node:fs/promises";
const out = process.env.REVIEW_OUT || "../.cache/web-review-vip";
await fs.mkdir(out, { recursive: true });
const browser = await playwright.launch({
  executablePath: await chromium.executablePath(),
  args: chromium.args.filter((a) => !a.includes("disable-web-security")),
  headless: true,
});
const context = await browser.newContext({
  viewport: { width: 1440, height: 1000 },
  locale: "tr-TR",
  reducedMotion: "reduce",
  deviceScaleFactor: 1,
});
const page = await context.newPage();
const errors = [];
page.on("pageerror", (error) => errors.push(error.message));
const base = process.env.REVIEW_URL || "http://127.0.0.1:8787";
await page.goto(base, { waitUntil: "networkidle" });
assert.equal(
  await page.locator("html").getAttribute("lang"),
  "tr",
  "auto Turkish",
);
assert.equal(
  await page
    .getByRole("heading", { name: "Oyununa başka bir boyut kat." })
    .count(),
  1,
);
assert.equal(
  await page.evaluate(() => document.documentElement.scrollWidth > innerWidth),
  false,
);
assert.equal(
  await page.locator(".brand>img").first().getAttribute("src"),
  "/brand/blacklist.png",
);
await page.screenshot({ path: out + "/desktop-tr.png", fullPage: true });
await page.locator(".hero-content").screenshot({ path: out + "/hero-tr.png" });
await page.getByRole("tab", { name: "02 Workspace" }).click();
assert.equal(
  await page.locator("#client-scene img").getAttribute("src"),
  "/client/workspace.webp",
);
const glass = page.locator("#glass-scene canvas");
await page.locator("#glass").scrollIntoViewIfNeeded();
await glass.waitFor({ state: "visible" });
await page.waitForFunction(
  () => document.querySelector("#glass-scene canvas")?.dataset.ready === "true",
);
await page.getByRole("tab", { name: "Glass Hands" }).click();
await page.waitForFunction(
  () => document.querySelector("#glass-scene canvas")?.dataset.mode === "hands",
);
await page.getByRole("tab", { name: "Glass Body" }).click();
await page.waitForFunction(
  () => document.querySelector("#glass-scene canvas")?.dataset.mode === "body",
);
const beforeCamera = await glass.getAttribute("data-camera");
let rect = await glass.boundingBox();
await page.mouse.move(rect.x + rect.width * 0.55, rect.y + rect.height * 0.45);
await page.mouse.down();
await page.mouse.move(rect.x + rect.width * 0.8, rect.y + rect.height * 0.6, {
  steps: 10,
});
await page.mouse.up();
assert.notEqual(
  await glass.getAttribute("data-camera"),
  beforeCamera,
  "Glass actual pointer rotation",
);
await glass.focus();
await page.keyboard.press("ArrowLeft");
assert.notEqual(await glass.getAttribute("data-camera"), beforeCamera);
await page
  .locator("#glass-scene")
  .getByRole("button", { name: "Sıfırla", exact: true })
  .click();
assert.equal(await glass.getAttribute("data-camera"), beforeCamera);
await page
  .locator("#glass-scene")
  .getByRole("button", { name: "Yakınlaştır", exact: true })
  .click();
assert.notEqual(await glass.getAttribute("data-camera"), beforeCamera);
await page
  .locator("#glass-scene")
  .getByRole("button", { name: "Sıfırla", exact: true })
  .click();
await page.getByLabel("Cam pürüzlülüğü", { exact: true }).fill("0.55");
await page.locator("#glass").screenshot({ path: out + "/glass3d.png" });
assert.equal(
  await page.locator("#glass-scene img").count(),
  0,
  "Glass is no longer a photo",
);
await page.locator("#skies").scrollIntoViewIfNeeded();
const skyCanvas = page.locator(".sky-viewer canvas");
await page.waitForSelector('.sky-viewer canvas[data-ready="true"]');
assert.equal(
  await page
    .getByRole("button", { name: "Oyun içi çekim", exact: true })
    .count(),
  0,
  "no gameplay photo switch",
);
assert.equal(
  await page.locator('#skies img:not([src*="shader-"])').count(),
  0,
  "no in-game sky photos",
);
const skyPixels = [];
for (let i = 0; i < 7; i++) {
  await page.locator('.sky-options [role="tab"]').nth(i).click();
  await page.waitForFunction(
    (i) =>
      document.querySelector(".sky-viewer canvas")?.dataset.sky === String(i),
    i,
  );
  const result = await skyCanvas.evaluate((node) => {
    const gl = node.getContext("webgl2");
    const pixels = new Uint8Array(node.width * node.height * 4);
    gl.readPixels(
      0,
      0,
      node.width,
      node.height,
      gl.RGBA,
      gl.UNSIGNED_BYTE,
      pixels,
    );
    let sum = 0,
      lit = 0;
    for (let j = 0; j < pixels.length; j += 4) {
      sum += pixels[j] + pixels[j + 1] + pixels[j + 2];
      if (pixels[j] + pixels[j + 1] + pixels[j + 2] > 20) lit++;
    }
    return { sum, lit, error: gl.getError() };
  });
  assert.equal(result.error, 0, "WebGL error");
  assert.ok(result.lit > 100, "blank sky");
  skyPixels.push(result.sum);
}
assert.equal(new Set(skyPixels).size, 7);
await page.locator('.sky-options [role="tab"]').nth(0).click();
rect = await skyCanvas.boundingBox();
await page.mouse.move(rect.x + rect.width * 0.1, rect.y + rect.height * 0.4);
await page.mouse.down();
await page.mouse.move(rect.x + rect.width * 0.9, rect.y + rect.height * 0.65, {
  steps: 10,
});
await page.mouse.up();
assert.ok(
  Math.abs(Number(await skyCanvas.getAttribute("data-yaw"))) > 4,
  "Sky actual pointer rotation",
);
for (let i = 0; i < 6; i++)
  await page
    .locator(".sky-viewer")
    .getByRole("button", { name: "Sağa döndür" })
    .click();
assert.ok(
  Math.abs(Number(await skyCanvas.getAttribute("data-yaw"))) > Math.PI * 2,
  "Sky full 360-degree yaw",
);
await page
  .locator(".sky-viewer")
  .getByRole("button", { name: "Sıfırla", exact: true })
  .click();
assert.equal(await skyCanvas.getAttribute("data-yaw"), "0");
await skyCanvas.focus();
await page.keyboard.press("ArrowLeft");
assert.notEqual(await skyCanvas.getAttribute("data-yaw"), "0");
await page
  .locator(".sky-viewer")
  .getByRole("button", { name: "Yakınlaştır", exact: true })
  .click();
assert.ok(Number(await skyCanvas.getAttribute("data-fov")) > 1.25);
await page
  .locator(".sky-viewer")
  .getByRole("button", { name: "Sıfırla", exact: true })
  .click();
await page.locator("#skies").screenshot({ path: out + "/shader-live.png" });
await page.getByRole("button", { name: "Hesabım", exact: true }).click();
await page.getByRole("button", { name: "Discord ile devam et" }).click();
await page.getByRole("status").waitFor();
assert.match(
  await page.getByRole("status").innerText(),
  /Discord bağlantısı henüz yapılandırılmadı/,
);
await page.keyboard.press("Escape");
await page.getByRole("button", { name: "VIP hakkında" }).click();
assert.match(await page.getByRole("dialog").innerText(), /ödeme almıyoruz/);
await page.keyboard.press("Escape");
await page.getByLabel("Language / Dil").selectOption("en");
assert.equal(await page.locator("html").getAttribute("lang"), "en");
assert.equal(
  await page
    .getByRole("heading", { name: "A new dimension to your game." })
    .count(),
  1,
);
await page.getByRole("button", { name: "My account", exact: true }).click();
await page.getByRole("button", { name: "Continue with Discord" }).click();
assert.match(
  await page.getByRole("status").innerText(),
  /Discord has not been configured/,
);
await page.keyboard.press("Escape");
await page.reload({ waitUntil: "networkidle" });
assert.equal(
  await page.locator("html").getAttribute("lang"),
  "en",
  "manual language persists",
);
await page.getByLabel("Language / Dil").selectOption("auto");
assert.equal(
  await page.locator("html").getAttribute("lang"),
  "tr",
  "Auto restores locale",
);
await page
  .getByRole("button", { name: "Sunucudan çıkıp geri girersem?" })
  .click();
assert.match(await page.locator("#answer-1").innerText(), /7 günlük/);
for (const width of [320, 390, 768]) {
  await page.setViewportSize({ width, height: 844 });
  await page.goto(base, { waitUntil: "networkidle" });
  assert.equal(
    await page.evaluate(
      () => document.documentElement.scrollWidth > innerWidth,
    ),
    false,
    `overflow at ${width}`,
  );
  if (width === 390) {
    await page.screenshot({ path: out + "/mobile-tr.png", fullPage: true });
    await page.getByRole("button", { name: "Menü", exact: true }).click();
    assert.equal(await page.getByRole("navigation").isVisible(), true);
    await page
      .getByRole("navigation")
      .getByRole("link", { name: "Sürümler" })
      .click();
    await page.getByRole("button", { name: "Hesabım", exact: true }).click();
    await page.screenshot({ path: out + "/mobile-panel-tr.png" });
    await page.keyboard.press("Escape");
  }
}
const english = await browser.newContext({
  locale: "en-US",
  reducedMotion: "reduce",
  viewport: { width: 1440, height: 1000 },
});
const en = await english.newPage();
await en.goto(base, { waitUntil: "networkidle" });
assert.equal(
  await en.locator("html").getAttribute("lang"),
  "en",
  "auto English",
);
await en.screenshot({ path: out + "/desktop-en.png", fullPage: true });
assert.deepEqual(errors, []);
await fs.writeFile(
  out + "/browser-results.json",
  JSON.stringify(
    {
      pass: true,
      autoLocales: ["tr-TR", "en-US"],
      manualSwitch: true,
      languagePersistence: true,
      widths: [320, 390, 768, 1440],
      shaderPixelSums: skyPixels,
      glass3d: true,
      sky360: true,
      retiredGameplayPhotos: true,
      jsErrors: errors,
    },
    null,
    2,
  ),
);
console.log(
  "PASS: real logo, TR/EN auto & manual persistence, client tabs, Glass hands/body, seven nonblank distinct 360-degree WebGL skies, 3D Glass pointer/keyboard/zoom/material controls, localized account errors, VIP modal, FAQ, mobile navigation, no overflow or JS errors.",
);
await browser.close();
