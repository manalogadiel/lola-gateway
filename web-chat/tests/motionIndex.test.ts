import { describe, expect, it } from "vitest";
import { getDockSlotIndex, getThemeSlotIndex } from "../src/lib/motionIndex";

describe("motionIndex", () => {
  it("maps dock tabs to 0..2 slot indices", () => {
    expect(getDockSlotIndex("home")).toBe(0);
    expect(getDockSlotIndex("people")).toBe(1);
    expect(getDockSlotIndex("settings")).toBe(2);
  });

  it("maps theme preferences to 0..2 slot indices", () => {
    expect(getThemeSlotIndex("auto")).toBe(0);
    expect(getThemeSlotIndex("light")).toBe(1);
    expect(getThemeSlotIndex("dark")).toBe(2);
  });
});
