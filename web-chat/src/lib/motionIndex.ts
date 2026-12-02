import type { MainTab } from "../components/IconBottomDock";
import type { ThemePreference } from "./types";

export function getDockSlotIndex(tab: MainTab): number {
  switch (tab) {
    case "people":
      return 1;
    case "settings":
      return 2;
    default:
      return 0;
  }
}

export function getThemeSlotIndex(pref: ThemePreference): number {
  switch (pref) {
    case "light":
      return 1;
    case "dark":
      return 2;
    default:
      return 0;
  }
}
