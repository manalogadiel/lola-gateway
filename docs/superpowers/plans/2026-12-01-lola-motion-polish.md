# Lola Gateway Motion & Tactile Polish Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Eliminate the static feel across Lola Gateway's Android Compose app (and align the Web Chat PWA) with cohesive, Emil Kowalski–grade micro-interactions, sliding nav/segmented pills, spatial screen transitions, tactile press feedback, and subtle haptics.

**Architecture:** Introduce a focused Android motion module (`LolaMotion.kt`) centralizing custom cubic-bezier curves, tight interruptible Compose springs, GPU-only `pressScale` (`graphicsLayer`), light haptic feedback, and `ANIMATOR_DURATION_SCALE` reduced-motion awareness. Apply it consistently across the floating `IconBottomDock`, `MainActivity` screen transitions (with hoisted `messagesFlow` for flash-free chat transitions), interactive cards/buttons/copy morphs, sliding Settings segmented control, live chat bubble/status animations, and rare first-time onboarding entrances; then bring `web-chat` to parity with GPU sliding pills and non-bouncy Emil curves.

**Tech Stack:** Kotlin + Jetpack Compose (`compose-bom 2025.04.01`, `androidx.compose.animation`, `graphicsLayer`, `View.performHapticFeedback`) + JUnit/Robolectric (`android-gateway`); React 19 + TypeScript + CSS transitions/`@starting-style` + Vitest (`web-chat`).

**Spec:** `docs/superpowers/specs/2026-11-20-lola-gateway-design.md` + Emil Kowalski Design Engineering standards (`emil-design-eng` & `review-animations`).

---

## Global Constraints

- **Sub-300ms UI Budget:** Every frequent UI transition stays `<= 260ms` (press `120–150ms`, colors `160–180ms`, tabs `190ms`, push/pop `200–240ms`, reveals `160–200ms`).
- **Emil Easing & Physics:** Strong `ease-out` (`cubic-bezier(0.23, 1, 0.32, 1)`) for enters/exits/presses, iOS drawer curve (`cubic-bezier(0.32, 0.72, 0, 1)`) for spatial navigation slides, tight interruptible springs (`dampingRatio = 0.86f–1.0f`) for pills/presses. Never use `ease-in` on UI; never animate from `scale(0)` (always `>= 0.94f` + `alpha 0f`).
- **GPU-Only & Zero Endless Loops:** Scale/offset animations run strictly inside Compose `graphicsLayer` or CSS `transform`/`opacity`. Zero perpetual pulse/float/bounce loops (including status dots and peeking Lola).
- **Borderless Brand Fidelity:** Preserve Light Cream (`#F8F5EF`) & Dark Twilight (`#0E0D16`), borderless surfaces, icon-only 3-tab dock + right Compose FAB, hidden SMS meter until typing, and hidden 5-tap QA diagnostics.
- **Accessibility First:** Honor Android `ANIMATOR_DURATION_SCALE == 0f` (`LocalReducedMotion`) and CSS `prefers-reduced-motion: reduce` by removing positional/scale movement while retaining gentle `140ms` opacity/color state transitions. Gate all Web hover effects behind `@media (hover: hover) and (pointer: fine)`.
- **Zero New Dependencies & Zero Backend Changes:** Use existing Compose BOM animation APIs and standard CSS only. Do not touch SMS engine, Room schema, Firestore rules, or Worker.

## Motion Audit (Before -> After)

| Before | After | Why |
| --- | --- | --- |
| `IconBottomDock` hard-swaps `periwinkleSoft` background per tab (`LolaComponents.kt:214`) | Single sliding pill (`animateDpAsState` + `PillSpring`) + animated icon tint & `0.92f` press scale + light haptic | Interruptible spatial continuity confirms tab switch immediately |
| `MainActivity` raw `when (tab)` hard-cuts screens & hard-hides dock (`MainActivity.kt:191-194`) | Directional `AnimatedContent` (`±18dp` tabs `190ms`, asymmetric `240ms`/`200ms` Chat push/pop) + `AnimatedVisibility` dock | Spatial consistency; prevents jarring cuts and keeps rapid taps smooth |
| `messagesFlow` recreated inside `GatewayTab.CHAT` branch (`MainActivity.kt:198`) | Hoist `messagesFlow` to `FamilyContent` | Prevents Firestore/Room re-subscription flash ("No messages yet") during Chat transitions |
| Zero press feedback across cards, avatars, buttons, and rows (`HomeScreen`, `PeopleScreen`, `SettingsScreen`, `ChatScreen`) | Reusable GPU `Modifier.pressScale` (`0.96f–0.975f` cards/buttons, `0.92f` circular icons) via `graphicsLayer` | Buttons must physically confirm touch immediately (Emil core principle) |
| Silent `Copy Code` taps on Android (`HomeScreen.kt:205`, `PeopleScreen.kt:138`, `SettingsScreen.kt:140`) | `CopyActionState` morph (`Copy Code` -> `Copied` + periwinkle -> mint, `160ms`, `scale(0.95f)` + fade, `1800ms` reset) | State indication; eliminates dead-feeling copy taps |
| Instant `if (editingFamily)` & `if (draft.isNotBlank())` layout snaps (`SettingsScreen.kt:88`, `ChatScreen.kt:120`) | `AnimatedVisibility` (`expandVertically`/`shrinkVertically` + fade, `160–200ms EaseOutStrong`) | Prevents abrupt layout jumps when editing profile or starting to type |
| `SettingsScreen` theme control hard-swaps active box (`SettingsScreen.kt:213-232`) | Sliding `PillSpring` indicator across `Auto \| Light \| Dark` + smooth `180ms` `LolaTheme` color transitions | Smooth on-screen morph and seamless theme switch instead of harsh flash |
| `ChatScreen` hard `scrollToItem`, static bubbles, hard status swaps (`ChatScreen.kt:59, 107, 238`) | Initial snap + live `animateScrollToItem`, `animateItem()`, `scale(0.96f)+translateY(8dp)` live entry, animated status dot/label | Living conversation feel while staying snappy when opening long history |
| Web `tokens.css:7` uses bouncy `--ease-spring: cubic-bezier(0.34, 1.56, 0.64, 1)` + hard-swapped dock/theme pills + `rotate(-6deg)` FAB | Crisp `cubic-bezier(0.23, 1, 0.32, 1)`, GPU `translateX` sliding dock & theme pills, clean `scale(0.93)` FAB, `@starting-style` bubbles & meter | Removes rubbery overshoot and aligns Web PWA feel 1:1 with Android |

## Review Focus

1. **Rapid tab & Compose tapping (`Chats -> Settings -> People -> Chat`):** Interruptible `PillSpring` and directional `tabDirection(from, to)` must never invert slide direction, freeze off-grid, or desync the active dock slot index (pinned in **Task 1 & Task 2**).
2. **Chat exit animation flash:** Leaving `ChatScreen` via Back must animate out smoothly with existing messages still rendered — hoisting `messagesFlow` guarantees zero empty-state flicker during exit or re-entry (pinned in **Task 2**).
3. **Reduced-motion compliance (`ANIMATOR_DURATION_SCALE == 0f` / `prefers-reduced-motion: reduce`):** Positional offsets and press/entry scales must collapse to `0`/`1f` while preserving `140ms` opacity/color feedback (pinned in **Task 1 & Task 5**).
4. **Copy button rapid double-tap:** Tapping `Copy Code` twice within `1800ms` must reset the countdown cleanly via a monotonically incrementing trigger token rather than reverting early from the first tap's `delay` (pinned in **Task 3**).
5. **Chat scroll behavior on open vs. live send/receive:** Opening a chat with 50 existing messages must jump straight to the bottom without slow-scrolling through history; subsequent live messages animate smoothly into view (pinned in **Task 4**).

---

## File Structure

| File | Action | Responsibility |
| --- | --- | --- |
| `android-gateway/.../ui/theme/LolaMotion.kt` | Create | Curves, durations, springs, `LocalReducedMotion`, `pressScale`, `rememberLightHaptic`, `tabDirection`, `dockSlotIndex`, `reducedMotionEnabled` |
| `android-gateway/.../ui/theme/LolaTheme.kt` | Modify | Provide `LocalReducedMotion` + smoothly animate core palette tokens on theme switch |
| `android-gateway/.../ui/components/LolaComponents.kt` | Modify | Sliding-pill `IconBottomDock`, tactile Compose FAB, animated `BridgeStatusStrip`, `CopyFeedbackButton` / `rememberCopyFeedback` |
| `android-gateway/.../MainActivity.kt` | Modify | Root `AnimatedContent`, directional `FamilyContent` `AnimatedContent`, animated dock visibility, hoisted `messagesFlow` |
| `android-gateway/.../ui/home/HomeScreen.kt` | Modify | Tactile `pressScale` on avatars & chat card, animated status inline, `CopyFeedbackButton`, animated search match |
| `android-gateway/.../ui/people/PeopleScreen.kt` | Modify | Tactile `CopyFeedbackButton` + `+ Invite` copy morph, `animateItem()` member rows |
| `android-gateway/.../ui/settings/SettingsScreen.kt` | Modify | Sliding `Appearance` segmented control, `AnimatedVisibility` edit panel, tactile `SimChip`, rows, `Switch` haptic, `Copy` feedback |
| `android-gateway/.../ui/chat/ChatScreen.kt` | Modify | Initial snap vs. live `animateScrollToItem`, `animateItem()`, subtle live bubble entrance, animated status dot/label, animated SMS meter & Send button |
| `android-gateway/.../ui/onboarding/OnboardingScreen.kt` | Modify | One-shot gentle first-time entrance stagger, horizontal step `AnimatedContent`, animated error banner, tactile CTAs |
| `android-gateway/.../ui/loading/LoadingScreen.kt` | Modify | One-shot peeking Lola slide-up entrance (zero endless loops) |
| `android-gateway/.../test/.../ui/theme/LolaMotionTest.kt` | Create | JVM unit tests pinning tab direction, dock slot mapping, reduced-motion scale resolution, and animation duration budgets |
| `web-chat/src/lib/motionIndex.ts` | Create | Pure slot-index resolvers for sliding dock & theme pills |
| `web-chat/tests/motionIndex.test.ts` | Create | Vitest tests for sliding pill slot indices and clamping |
| `web-chat/src/components/IconBottomDock.tsx` | Modify | Render GPU-translated sliding active pill behind the 3 dock buttons |
| `web-chat/src/screens/SettingsScreen.tsx` | Modify | Render GPU-translated sliding active pill behind `Auto \| Light \| Dark` |
| `web-chat/src/styles/tokens.css` & `app.css` | Modify | Refine curves (remove bouncy overshoot), sliding pill CSS, clean FAB active scale, `@starting-style` chat bubble & SMS meter, reduced-motion rules |

---

### Task 1: Android Motion System Foundation & Smooth Theme Colors

**Files:**
- Create: `android-gateway/app/src/main/java/dev/lolagateway/ui/theme/LolaMotion.kt`
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/ui/theme/LolaTheme.kt:199-210`
- Test: `android-gateway/app/src/test/java/dev/lolagateway/ui/theme/LolaMotionTest.kt`

**Interfaces:**
- Produces in `dev.lolagateway.ui.theme`:
  - `object LolaMotion`: `EaseOutStrong`, `EaseDrawer`, `EaseInOutStrong`, `PressMs = 130`, `ColorMs = 170`, `TabMs = 190`, `PushMs = 240`, `PopMs = 200`, `RevealMs = 200`, `ReducedFadeMs = 140`, `PressSpring`, `PillSpring`, `fun dockSlotIndex(tab: GatewayTab): Int`, `fun tabDirection(from: GatewayTab, to: GatewayTab): Int`, `fun isReducedMotion(animatorDurationScale: Float): Boolean`
  - `val LocalReducedMotion: ProvidableCompositionLocal<Boolean>`
  - `fun Modifier.pressScale(pressedScale: Float = 0.965f, enabled: Boolean = true, interactionSource: MutableInteractionSource? = null): Modifier`
  - `@Composable fun rememberLightHaptic(): () -> Unit`
  - `@Composable fun rememberCopyFeedback(resetMs: Long = 1800L, onCopy: () -> Unit): Pair<Boolean, () -> Unit>`

- [ ] **Step 1: Write failing unit tests in `LolaMotionTest.kt`**

```kotlin
package dev.lolagateway.ui.theme

import dev.lolagateway.ui.components.GatewayTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LolaMotionTest {
    @Test
    fun dockSlotIndexMapsTabsCorrectly() {
        assertEquals(0, LolaMotion.dockSlotIndex(GatewayTab.HOME))
        assertEquals(0, LolaMotion.dockSlotIndex(GatewayTab.CHAT))
        assertEquals(1, LolaMotion.dockSlotIndex(GatewayTab.PEOPLE))
        assertEquals(2, LolaMotion.dockSlotIndex(GatewayTab.SETTINGS))
    }

    @Test
    fun tabDirectionMatchesSpatialOrder() {
        assertEquals(1, LolaMotion.tabDirection(GatewayTab.HOME, GatewayTab.PEOPLE))
        assertEquals(1, LolaMotion.tabDirection(GatewayTab.PEOPLE, GatewayTab.SETTINGS))
        assertEquals(-1, LolaMotion.tabDirection(GatewayTab.SETTINGS, GatewayTab.HOME))
        assertEquals(0, LolaMotion.tabDirection(GatewayTab.HOME, GatewayTab.HOME))
    }

    @Test
    fun reducedMotionDetectsZeroAnimatorScale() {
        assertTrue(LolaMotion.isReducedMotion(0f))
        assertFalse(LolaMotion.isReducedMotion(1f))
        assertFalse(LolaMotion.isReducedMotion(0.5f))
    }

    @Test
    fun uiDurationsStayWithinEmilSub300msBudget() {
        assertTrue(LolaMotion.PressMs in 100..160)
        assertTrue(LolaMotion.TabMs <= 250)
        assertTrue(LolaMotion.PushMs < 300)
        assertTrue(LolaMotion.PopMs <= LolaMotion.PushMs)
    }
}
```

- [ ] **Step 2: Run test to verify it fails**
  Run: `.\gradlew.bat :app:testDebugUnitTest --tests "dev.lolagateway.ui.theme.LolaMotionTest"`
  Expected: FAIL (unresolved reference `LolaMotion`).

- [ ] **Step 3: Implement `LolaMotion.kt` and update `LolaTheme.kt`**
  - Create `LolaMotion.kt` with the exact tokens, `LocalReducedMotion`, GPU-only `Modifier.pressScale` (using `MutableInteractionSource` + `collectIsPressedAsState()` + `animateFloatAsState(target, PressSpring)` + `graphicsLayer { scaleX = s; scaleY = s }`, collapsing scale to `1f` when `LocalReducedMotion.current`), `rememberLightHaptic()` using `LocalView.current.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)`, and `rememberCopyFeedback` using an incrementing `copyEpoch` (`LaunchedEffect(copyEpoch)`) so rapid double-taps reset the `1800ms` timer cleanly without premature flicker.
  - Update `LolaTheme.kt` to read `Settings.Global.ANIMATOR_DURATION_SCALE` into `LocalReducedMotion` and animate the palette colors smoothly (`animateColorAsState` with `tween(LolaMotion.ColorMs, easing = LolaMotion.EaseOutStrong)`) when toggling Light/Dark.

- [ ] **Step 4: Run test to verify it passes**
  Run: `.\gradlew.bat :app:testDebugUnitTest --tests "dev.lolagateway.ui.theme.LolaMotionTest"`
  Expected: PASS.

- [ ] **Step 5: Commit**
  `git commit -m "feat(android): add motion tokens, pressScale, haptics, and smooth theme colors"`

---

### Task 2: Sliding-Pill `IconBottomDock` & Spatial Screen Transitions (`MainActivity`)

**Files:**
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/ui/components/LolaComponents.kt:169-225`
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/MainActivity.kt:97-251`

**Interfaces:**
- Consumes: `LolaMotion`, `LocalReducedMotion`, `Modifier.pressScale`, `rememberLightHaptic` from Task 1.
- Produces: Animated sliding-pill `IconBottomDock(selected: GatewayTab, select: (GatewayTab) -> Unit)` (signature unchanged!) and smooth directional transitions in `MainActivity`.

- [ ] **Step 1: Upgrade `IconBottomDock` in `LolaComponents.kt`**
  - Inside the pill `Surface`, use `BoxWithConstraints(Modifier.fillMaxSize().padding(6.dp))` with `slotWidth = maxWidth / 3`.
  - Render a single sliding indicator `Box` (`width = slotWidth`, `fillMaxHeight()`, `background(lola.periwinkleSoft, CircleShape)`) positioned via GPU `graphicsLayer { translationX = indicatorXPx }` where `indicatorX` animates with `animateDpAsState(slotWidth * LolaMotion.dockSlotIndex(selected), if (reduced) snap() else LolaMotion.PillSpring)`.
  - Render the 3 `DockIcon` slots above the pill with transparent background, `animateColorAsState` tint (`ColorMs`), subtle `graphicsLayer` icon scale (`1.06f` selected / `0.90f` pressed / `1.0f` idle), `indication = null` (so no ugly gray ripple box collides with the sliding pill!), and `haptic()` on tab change.
  - Add `pressScale(pressedScale = 0.91f)` + `haptic()` on the right floating Compose FAB.

- [ ] **Step 2: Upgrade `MainActivity.kt` transitions & hoist `messagesFlow`**
  - Hoist `messagesFlow` + `messages` state to `FamilyContent` (scoped to `profile.familyId`, right next to `membersFlow`) so entering/exiting Chat never flashes `"No messages yet"` or drops the stream mid-transition.
  - Wrap root `when` (`Loading` / `Onboarding` / `Family`) in `AnimatedContent(targetState = rootStage)` using a clean `220ms EaseOutStrong` fade + subtle `scaleIn(0.985f)`.
  - Wrap `bottomBar` in `AnimatedVisibility(visible = tab != GatewayTab.CHAT)` with `slideInVertically(tween(200, easing = EaseOutStrong)) { it } + fadeIn(tween(180))` and asymmetric faster exit `slideOutVertically(tween(150, easing = EaseOutStrong)) { it } + fadeOut(tween(130))` (fade-only when `reduced`).
  - Replace `when (tab)` with `AnimatedContent(targetState = tab)` using `LolaMotion.tabDirection(initialState, targetState)`:
    - Entering `CHAT`: `slideInHorizontally(tween(PushMs, easing = EaseDrawer)) { (it * 0.14f).toInt() } + scaleIn(tween(PushMs, easing = EaseDrawer), 0.985f) + fadeIn(tween(180))` over gentle `-6%` exit shift + fade.
    - Exiting `CHAT`: `slideInHorizontally(tween(PopMs, easing = EaseDrawer)) { -(it * 0.08f).toInt() } + fadeIn(tween(180))` over `+14%` exit slide + fade.
    - Tab ↔ Tab (`HOME` / `PEOPLE` / `SETTINGS`): subtle `±8%` horizontal slide (`TabMs = 190ms`, `EaseOutStrong`) + fade (`0.75f -> 1f`).
    - When `LocalReducedMotion.current`: `140ms` pure crossfade only.

- [ ] **Step 3: Verify build & unit tests**
  Run: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest`
  Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 4: Commit**
  `git commit -m "feat(android): add sliding dock pill and spatial screen transitions"`

---

### Task 3: Tactile Cards, Copy Confirmation Morph, Sliding Theme Control & Expandable Settings

**Files:**
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/ui/components/LolaComponents.kt:40-135`
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/ui/home/HomeScreen.kt`
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/ui/people/PeopleScreen.kt`
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/ui/settings/SettingsScreen.kt`

**Interfaces:**
- Consumes: `LolaMotion`, `Modifier.pressScale`, `rememberLightHaptic`, `rememberCopyFeedback` from Task 1.
- Produces: Reusable `CopyCodeButton(onCopy: () -> Unit, label: String = "Copy Code")` in `LolaComponents.kt`, animated `BridgeStatusStrip`, and animated `StatusInline`.

- [ ] **Step 1: Upgrade `StatusInline`, `BridgeStatusStrip`, and add `CopyCodeButton` in `LolaComponents.kt`**
  - `StatusDot` / `StatusInline`: animate dot color (`animateColorAsState`, `ColorMs`) and smoothly crossfade status label (`AnimatedContent`, `160ms`).
  - `BridgeStatusStrip`: animate `bg` and `dot` colors (`animateColorAsState`, `ColorMs`), crossfade title/subtitle/action via `AnimatedContent`, and apply `pressScale(0.975f)` + `haptic()` on click.
  - `CopyCodeButton`: uses `rememberCopyFeedback(1800L, onCopy)` to morph container color (`periwinkle -> mint`, `170ms`), label (`Copy Code -> Copied`, `AnimatedContent` with `scaleIn(0.95f) + fadeIn(150ms)`), `pressScale(0.95f)`, and `haptic()`.

- [ ] **Step 2: Apply tactile polish to `HomeScreen.kt` and `PeopleScreen.kt`**
  - `HomeScreen`: apply `pressScale(0.93f)` + `haptic()` to Lola and family avatar items in the `People` row, `pressScale(0.975f)` to the Family Chat card, `AnimatedVisibility` for search match/empty switch, and `CopyCodeButton(copy)` on the Invite Code card.
  - `PeopleScreen`: replace static `Copy Code` button with `CopyCodeButton(copyCode)`, add `rememberCopyFeedback` morph (`+ Invite` -> `Code Copied`, color shift to `mintInk`) on the top-right invite action, and add `pressScale(0.96f)` on interactive actions.

- [ ] **Step 3: Apply sliding segmented theme control & expandable edit panel in `SettingsScreen.kt`**
  - Replace the static `Appearance` (`Auto | Light | Dark`) `Row` with a `BoxWithConstraints` sliding pill (`lola.surface` pill slides smoothly with `LolaMotion.PillSpring` via `graphicsLayer { translationX = ... }`, plus `animateColorAsState` text color and `haptic()`).
  - Wrap `if (editingFamily)` in `AnimatedVisibility(enter = expandVertically(tween(RevealMs, easing = EaseOutStrong)) + fadeIn(tween(180)), exit = shrinkVertically(tween(160, easing = EaseOutStrong)) + fadeOut(tween(130)))`.
  - Animate `SimChip` background/text color + `pressScale(0.95f)` + `haptic()`.
  - Add `pressScale(0.975f)` to clickable `SettingRow`s, `Save Changes`, and `Sign Out`; add `rememberCopyFeedback` (`Copy` -> `Copied`) on `Family Join Code` row and `haptic()` on SMS Bridge `Switch` toggle & 5-tap diagnostics unlock.

- [ ] **Step 4: Verify build & unit tests**
  Run: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest`
  Expected: `BUILD SUCCESSFUL`.

- [ ] **Step 5: Commit**
  `git commit -m "feat(android): add tactile feedback, copy morphs, and sliding settings controls"`

---

### Task 4: Fluid Chat Messaging, Live Status Morphing & Onboarding/Loading Polish

**Files:**
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/ui/chat/ChatScreen.kt`
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/ui/onboarding/OnboardingScreen.kt`
- Modify: `android-gateway/app/src/main/java/dev/lolagateway/ui/loading/LoadingScreen.kt`

**Interfaces:**
- Consumes: `LolaMotion`, `LocalReducedMotion`, `Modifier.pressScale`, `rememberLightHaptic` from Task 1.

- [ ] **Step 1: Upgrade `ChatScreen.kt`**
  - Track `hasInitializedScroll` so initial mount snaps immediately with `list.scrollToItem(messages.lastIndex)`, while newly arriving or sent messages smoothly scroll with `list.animateScrollToItem(messages.lastIndex)` (respecting `LocalReducedMotion`).
  - Track initial message IDs (`initialMessageIds`) so historical messages render instantly without stagger lag, while newly added live messages enter with a crisp one-shot `graphicsLayer` reveal (`scale 0.96f -> 1f`, `translationY 10.dp -> 0.dp`, `alpha 0f -> 1f`, `180ms EaseOutStrong`) + `Modifier.animateItem(placementSpec = spring(dampingRatio = 0.88f, stiffness = 500f))`.
  - Animate inline delivery status dot (`animateColorAsState`, `ColorMs`) and status label (`AnimatedContent`, `160ms`) so `Queued -> Sent -> Pending -> Delivered` transitions glide smoothly.
  - Wrap the SMS segment meter (`if (draft.isNotBlank())`) and `error` banner in `AnimatedVisibility(expandVertically + fadeIn / shrinkVertically + fadeOut)` (`160ms EaseOutStrong`).
  - Animate Send button color (`animateColorAsState`), ready-state scale (`0.94f -> 1f`), `pressScale(0.90f)`, and `haptic()` on send; add `pressScale(0.90f)` on Back button and `pressScale(0.95f)` on Retry link.

- [ ] **Step 2: Upgrade `OnboardingScreen.kt` and `LoadingScreen.kt`**
  - `OnboardingScreen`: one-shot gentle entrance on first mount (`visible` flipped in `LaunchedEffect(Unit)` — canopy `0ms`, title/subtitle `45ms`, CTA/inputs `90ms`, `240ms EaseOutStrong`, `translateY(10.dp) + alpha`, never blocking touches); wrap `!signedIn` vs. `signedIn` form in directional `AnimatedContent` (`220ms EaseDrawer`); wrap error banner in `AnimatedVisibility`; add `pressScale(0.97f)` + `haptic()` to primary pill buttons.
  - `LoadingScreen`: one-shot subtle peek-up entrance for `lola_peeking` (`translateY(20.dp -> 0.dp)` + `alpha(0f -> 1f)`, `260ms EaseOutStrong`, zero looping!).

- [ ] **Step 3: Verify Android build, unit tests, and install to connected phone**
  Run: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest`
  Then: `adb install -r android-gateway/app/build/outputs/apk/debug/app-debug.apk`
  Expected: `BUILD SUCCESSFUL` and `Success` on connected Samsung Galaxy A32.

- [ ] **Step 4: Commit**
  `git commit -m "feat(android): polish chat message motion, status morphs, and onboarding transitions"`

---

### Task 5: Web Chat PWA Emil Kowalski Parity Polish

**Files:**
- Create: `web-chat/src/lib/motionIndex.ts`
- Create: `web-chat/tests/motionIndex.test.ts`
- Modify: `web-chat/src/components/IconBottomDock.tsx`
- Modify: `web-chat/src/screens/SettingsScreen.tsx:232-246`
- Modify: `web-chat/src/styles/tokens.css:6-10`
- Modify: `web-chat/src/styles/app.css`

**Interfaces:**
- Produces: `getDockSlotIndex(tab: MainTab): number` and `getThemeSlotIndex(pref: ThemePreference): number` in `web-chat/src/lib/motionIndex.ts`.

- [ ] **Step 1: Write failing Vitest test in `web-chat/tests/motionIndex.test.ts`**

```ts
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
```

- [ ] **Step 2: Run test to verify it fails**
  Run: `npm test -- tests/motionIndex.test.ts` (from `web-chat/`)
  Expected: FAIL (cannot resolve `../src/lib/motionIndex`).

- [ ] **Step 3: Implement `motionIndex.ts`, sliding dock & theme pills, and refined Emil CSS**
  - Create `web-chat/src/lib/motionIndex.ts`.
  - In `IconBottomDock.tsx`, render `<span className="dock-active-pill" aria-hidden="true" style={{ transform: \`translateX(\${getDockSlotIndex(activeTab) * 100}%)\` }} />` directly inside `.icon-dock` (update element `transform` directly, NOT a parent CSS variable — honoring Emil's style-recalc rule!).
  - In `SettingsScreen.tsx`, render `<span className="theme-seg-pill" aria-hidden="true" style={{ transform: \`translateX(\${getThemeSlotIndex(themePref) * 100}%)\` }} />` inside a 3-column equal-width `.theme-seg`.
  - In `tokens.css` & `app.css`:
    - Replace rubbery `--ease-spring: cubic-bezier(0.34, 1.56, 0.64, 1)` with crisp `--ease-spring: cubic-bezier(0.22, 1, 0.36, 1)` (tight, responsive, zero sloppy bounce) and `--ease-drawer: cubic-bezier(0.32, 0.72, 0, 1)`.
    - Clean `.dock-primary-right:active` to `transform: scale(0.93)` (remove gimmicky `rotate(-6deg)`).
    - Add `@starting-style` GPU entrance (`opacity: 0; transform: translateY(6px) scale(0.97)`) on `.msg-group` and `.sms-meter` (180ms `var(--ease-out)`), gated safely under `@media (prefers-reduced-motion: reduce)` so reduced motion disables all transforms and sliding pill travel.

- [ ] **Step 4: Run Web Chat tests & build**
  Run: `npm test && npm run build` (from `web-chat/`)
  Expected: All Vitest suites pass and Vite production build succeeds cleanly.

- [ ] **Step 5: Commit**
  `git commit -m "feat(web-chat): add sliding dock/theme pills and refine motion curves"`
