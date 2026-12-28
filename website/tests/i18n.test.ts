import { describe, it, expect } from "vitest";
import { copy, detectLanguage } from "../src/i18n";
describe("automatic language selection and translation coverage", () => {
  it.each([
    ["tr-TR", "tr"],
    ["tr", "tr"],
    ["TR-cy", "tr"],
    ["en-US", "en"],
    ["en-GB", "en"],
    ["de-DE", "en"],
  ])("detects %s as %s", (locale, expected) =>
    expect(detectLanguage([locale])).toBe(expected),
  );
  it("uses the preferred browser language, not any secondary locale", () =>
    expect(detectLanguage(["en-US", "tr-TR"])).toBe("en"));
  it("falls back to English when the locale list is empty", () =>
    expect(detectLanguage([])).toBe("en"));
  it("has matching translation and error keys", () => {
    expect(Object.keys(copy.tr).sort()).toEqual(Object.keys(copy.en).sort());
    expect(Object.keys(copy.tr.viewer).sort()).toEqual(
      Object.keys(copy.en.viewer).sort(),
    );
    expect(Object.keys(copy.tr.errors).sort()).toEqual(
      Object.keys(copy.en.errors).sort(),
    );
    expect(copy.tr.faqs.length).toBe(copy.en.faqs.length);
    expect(copy.tr.clientTabs.length).toBe(copy.en.clientTabs.length);
  });
});
