import chromium from "@sparticuz/chromium";
import { chromium as playwright } from "playwright";
import assert from "node:assert/strict";
const browser = await playwright.launch({
  executablePath: await chromium.executablePath(),
  args: chromium.args.filter((a) => !a.includes("disable-web-security")),
  headless: true,
});
try {
  const ctx = await browser.newContext({
    viewport: { width: 390, height: 844 },
    hasTouch: true,
    isMobile: true,
    locale: "tr-TR",
    reducedMotion: "reduce",
  });
  const page = await ctx.newPage(),
    base = process.env.REVIEW_URL || "http://127.0.0.1:8787";
  await page.goto(base, { waitUntil: "networkidle" });
  const cdp = await ctx.newCDPSession(page);
  for (const selector of ["#glass-scene canvas", ".sky-viewer canvas"]) {
    const node = page.locator(selector);
    await node.scrollIntoViewIfNeeded();
    await page.waitForFunction(
      (s) => document.querySelector(s)?.dataset.ready === "true",
      selector,
    );
    const attr = selector.includes("glass") ? "data-camera" : "data-yaw",
      before = await node.getAttribute(attr),
      rect = await node.boundingBox();
    const x = rect.x + rect.width * 0.4,
      y = rect.y + rect.height * 0.5;
    await cdp.send("Input.dispatchTouchEvent", {
      type: "touchStart",
      touchPoints: [{ x, y }],
    });
    await cdp.send("Input.dispatchTouchEvent", {
      type: "touchMove",
      touchPoints: [{ x: x + 65, y: y + 20 }],
    });
    await cdp.send("Input.dispatchTouchEvent", {
      type: "touchEnd",
      touchPoints: [],
    });
    assert.notEqual(
      await node.getAttribute(attr),
      before,
      selector + " touch drag",
    );
  }
  const noGL = await browser.newContext({ locale: "en-US" });
  await noGL.addInitScript(() => {
    const original = HTMLCanvasElement.prototype.getContext;
    HTMLCanvasElement.prototype.getContext = function (type, ...args) {
      return type.startsWith("webgl")
        ? null
        : original.call(this, type, ...args);
    };
  });
  const fallback = await noGL.newPage();
  await fallback.goto(base, { waitUntil: "networkidle" });
  assert.equal(await fallback.locator(".viewer-unavailable").count(), 2);
  assert.equal(
    await fallback.locator('#skies img:not([src*="shader-"])').count(),
    0,
  );
  console.log(
    "PASS: actual touch drags rotate both viewers; WebGL-disabled fallback is textual with no gameplay photos.",
  );
} finally {
  await browser.close();
}
