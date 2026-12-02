<div align="center">
  <img src="web-chat/public/icons/icon-192.png" alt="Lola Gateway" width="84" height="84" />
  <h1>Lola Gateway</h1>
  <p>
    Android SMS gateway and family web chat PWA connecting a senior's keypad phone to a shared family chat over live cellular SMS.
  </p>
  <p>
    <a href="https://lola-gateway.web.app"><strong>Live Family Web Chat</strong></a>
    &nbsp;|&nbsp;
    <a href="#ui--navigation"><strong>UI &amp; Navigation</strong></a>
    &nbsp;|&nbsp;
    <a href="#architecture"><strong>Architecture</strong></a>
    &nbsp;|&nbsp;
    <a href="#how-to-run"><strong>How to Run</strong></a>
    &nbsp;|&nbsp;
    <a href="#documentation"><strong>Docs</strong></a>
    &nbsp;|&nbsp;
    <a href="#team"><strong>Team</strong></a>
  </p>
  <p>
    <sub>CS 312: Mobile Computing &middot; CS3103 Group 1 &middot; Batangas State University Alangilan</sub>
  </p>
</div>

---

## Overview

**Lola Gateway** lets an older family member keep using a basic keypad phone while staying part of the family group chat. No smartphone, mobile data, or app install is needed on the senior's phone.

An Android phone running the **Lola Gateway** app acts as the home SMS relay:

- **Outbound (Family -> Lola):** Relatives message in the React Web Chat PWA (or directly from the Gateway app). Firestore stores the message, a Cloudflare Worker sends a high-priority FCM wake signal, and the Android Gateway relays it via `SmsManager` formatted as `Name: message`.
- **Inbound (Lola -> Family):** When Lola replies by normal SMS, `SmsInboundReceiver` checks the E.164 allow-list, writes the reply to Firestore, and shows it to the whole family in real time.
- **Delivery Status & Offline Recovery:** Each message tracks `Queued`, `Sent`, `Pending` (keypad off or delayed delivery report), `Delivered`, and `Failed`. Unsent messages queue locally in Room, retry via `WorkManager`, and resume automatically across Wi-Fi and 4G switches via `NetworkMonitor`.

---

## Repository Layout

| Directory | Stack | Purpose |
| :--- | :--- | :--- |
| [`android-gateway/`](android-gateway) | Kotlin, Jetpack Compose, Room, WorkManager, FCM | Home gateway Android app, SMS engine, allow-list filter, Dual-SIM support, offline queue, and hidden QA CSV export. |
| [`web-chat/`](web-chat) | React 19, TypeScript, Vite, Firebase SDK | Installable family group chat PWA with Google Sign-In, join-code onboarding, live GSM-7/UCS-2 SMS counter, and Light/Dark themes. |
| [`worker/`](worker) | Cloudflare Workers, TypeScript, `jose` | Authenticated `POST /notify` endpoint that verifies Firebase ID tokens and triggers FCM HTTP v1 wakeups without requiring Firebase Blaze. |
| [`firebase/`](firebase) | Firestore Security Rules, Firebase Hosting | Role-based security rules, composite indexes, rules unit tests, and hosting deployment config. |
| [`docs/`](docs) | Markdown, SVG, PNG, HTML | Architecture diagrams, UI wireframes, design spec, testing guide, defect log, and QA evaluation templates. |

---

## Architecture

![Lola Gateway Backend Architecture and SMS Relay Workflow](docs/diagrams/lola-gateway-backend-workflow.png)

---

## UI & Navigation

Both the Android Gateway app and the Family Web Chat PWA share the same 6-screen layout, borderless Light Cream / Dark Twilight themes, and floating bottom dock navigation.

### Navigation Flow

```mermaid
flowchart LR
    Load["Loading & Sync"] --> Auth{"Signed In & Linked?"}
    Auth -- "No" --> Onboard["Welcome & Sign In"]
    Onboard --> Home
    Auth -- "Yes" --> Home["Home (Chats)"]

    subgraph Dock["Floating Bottom Dock (3 Tabs + Compose)"]
        Home <--> People["People"]
        People <--> Settings["Settings"]
        Home <--> Settings
    end

    Home -- "Family Chat / Compose" --> Chat["Family Group Chat"]
    People -- "Compose" --> Chat
    Settings -- "Compose" --> Chat
    Chat -- "Back" --> Home
    Settings -. "5-tap app version (Android)" .-> QA["QA Diagnostics & CSV Export"]
```

### Screens & Controls

| Screen / Control | Purpose |
| :--- | :--- |
| **1. Welcome & Sign In** | Google Sign-In followed by Gateway family creation (Android) or Family Join Code entry (Web Chat). |
| **2. Home (Chats)** | Search bar, live SMS Bridge status banner (pause/resume or grant permissions), horizontal family People strip, Family Group Chat card, and join-code copy card. |
| **3. People** | Linked keypad senior card (`Reachable via SMS`), joined family member list with SMS nicknames, and `+ Invite` / `Copy Code` actions. |
| **4. Family Group Chat** | Full-screen SMS thread with inline delivery status (`Queued`, `Sent`, `Pending`, `Delivered`, `Failed` + `Retry`), warm marigold bubbles for Lola's SMS replies, and a composer with a live GSM-7 / UCS-2 segment counter that appears while typing. |
| **5. Loading & Sync** | Initial auth and family-sync state with the peeking Lola illustration. |
| **6. Settings** | SMS nickname and Lola phone editor, join code copy, SMS Bridge toggle, permissions, Dual-SIM selector, battery optimization shortcut, `Auto / Light / Dark` theme switcher, sign out, and hidden 5-tap QA Diagnostics. |
| **Floating Bottom Dock** | Icon-only 3-tab dock (`Chats`, `People`, `Settings`) with a sliding active pill plus a circular `Compose` button on the right to jump straight into Family Group Chat. Hidden while inside Chat. |

### Light Mode (Light Cream)

![Lola Gateway UI Wireframes - Light Mode](docs/diagrams/lola-gateway-ui-wireframes.png)

### Dark Mode (Dark Twilight)

![Lola Gateway UI Wireframes - Dark Mode](docs/diagrams/lola-gateway-ui-wireframes-dark.png)

---

## How to Run

### Prerequisites

| Tool | Version / Notes |
| :--- | :--- |
| **JDK** | OpenJDK 17 or 21 |
| **Android SDK & ADB** | Compile SDK 35, Min SDK 26 (Android 8.0+), physical Android phone with an active SIM for live SMS |
| **Node.js & npm** | Node 20+ (tested on Node 24) |
| **Firebase CLI** | Needed only for local Firestore emulator tests or deploying rules/hosting |
| **Cloudflare Wrangler** | Included in `worker/devDependencies` for deploying `/notify` |

---

### 1. Android Gateway App (`android-gateway/`)

1. Place your Firebase Android config file at `android-gateway/app/google-services.json` (git-ignored). Make sure your machine's debug keystore SHA-1 is registered in the Firebase project so Google Sign-In works.
2. Build and run unit tests:

```bash
cd android-gateway
./gradlew :app:assembleDebug :app:testDebugUnitTest
```

On Windows PowerShell:

```powershell
cd android-gateway
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
```

3. Install the debug APK on a connected Android phone via ADB:

```bash
adb install -r android-gateway/app/build/outputs/apk/debug/app-debug.apk
```

4. On the phone, open **Lola Gateway**, sign in with Google, enter your family details and Lola's mobile number, grant SMS / Phone State / Notification permissions, and exempt the app from battery optimization.

---

### 2. Family Web Chat PWA (`web-chat/`)

1. Create `web-chat/.env.local` (git-ignored) with your Firebase Web config and Worker URL:

```env
VITE_FIREBASE_API_KEY=your_api_key
VITE_FIREBASE_AUTH_DOMAIN=your_project.firebaseapp.com
VITE_FIREBASE_PROJECT_ID=your_project_id
VITE_FIREBASE_APP_ID=your_app_id
VITE_WORKER_NOTIFY_URL=https://your-worker.workers.dev/notify
```

2. Install dependencies, start the dev server, or run tests and production build:

```bash
cd web-chat
npm install
npm run dev          # Starts local dev server at http://localhost:5173
npm test             # Runs Vitest unit tests
npm run build        # Type-checks and builds dist/
```

---

### 3. Cloudflare Worker Push Relay (`worker/`)

1. Install dependencies and run tests:

```bash
cd worker
npm install
npm run check
npm test
```

2. Configure the Firebase service account secrets in Cloudflare (never commit keys):

```bash
npx wrangler secret put FIREBASE_PROJECT_ID
npx wrangler secret put FIREBASE_CLIENT_EMAIL
npx wrangler secret put FIREBASE_PRIVATE_KEY
```

3. Deploy the worker:

```bash
npm run deploy
```

---

### 4. Firebase Security Rules & Hosting (`firebase/`)

1. Install dependencies and run the Firestore rules and hosting config tests:

```bash
cd firebase
npm install
npm run test:emulator
npm run test:hosting
```

2. Deploy Firestore rules, indexes, and the Web Chat PWA to Firebase Hosting:

```bash
firebase deploy --only firestore --project lola-gateway
firebase deploy --only hosting --project lola-gateway
```

---

### Quick End-to-End Test & QA Mode

1. Set up the family bridge on the Android Gateway phone and copy the **Family Join Code** from Home or Settings.
2. Open [https://lola-gateway.web.app](https://lola-gateway.web.app) (or your local Vite URL), sign in with Google, and join using that code.
3. Send a message from Web Chat and verify it arrives on Lola's keypad phone as `Nickname: message`, then reply from the keypad phone and confirm it shows up in the shared chat.
4. **QA Diagnostics:**
   - **Android:** Go to **Settings** and tap `Lola Gateway 1.0` five times to open hidden QA Diagnostics (test SMS, invalid-number test, and CSV export for `lola-messages.csv` and `lola-handoffs.csv`).
   - **Web Chat:** Append `?qa=1` to the URL to enable timestamp logging and browser CSV export.

---

## Documentation

| Document | Description |
| :--- | :--- |
| [Team Testing & Setup Guide](docs/TEAM_TESTING_GUIDE.md) | Step-by-step phone setup, live testing scenarios, and hosting redeploy steps. |
| [Team Distribution & Git Workflow](docs/TEAM_DISTRIBUTION.md) | Folder ownership, Firestore schema contract, and branching workflow. |
| [Design Specification](docs/superpowers/specs/2026-11-20-lola-gateway-design.md) | Full technical spec, Firestore data model, SMS rules, and security boundaries. |
| [QA Test Plan](docs/qa/test-plan.md) | CS 312 Part 5 protocols for latency, handoff, status accuracy, and 8-hour battery trials. |
| [QA Defect Log](docs/qa/defect-log.md) | Tracked issues (`BUG-001` to `BUG-022`) with root causes and resolutions. |
| [QA Evaluation Report](docs/qa/evaluation-report.md) | Automated test baseline and physical trial reporting templates. |
| [Interactive UI Wireframes](docs/ui/lola-gateway-wireframes.html) | Local HTML preview of all 6 screens in Light and Dark themes. |

---

## Team

| Member | Role | Focus Areas |
| :--- | :--- | :--- |
| **Manalo, Gadiel Gospel L.** | Lead Full Stack Developer | Android Gateway app (Kotlin + Compose, SMS engine, Room/WorkManager, `NetworkMonitor`), Cloudflare Worker `/notify` push relay, Firebase setup, UI motion polish, system integration. |
| **Bueno, Sebastian Miguel A.** | Full Stack Developer | Family Web Chat PWA (React + TypeScript + Vite), Firestore Security Rules and unit tests, Firebase Hosting setup and deployment, family session recovery. |
| **Ponce, Jyvhan Earl D.** | Quality Assurance & Documentation | Major project documentation, end-to-end defect auditing and fixes (`BUG-001` to `BUG-022`), Web Chat branding/UI refinements, QA test plan, evaluation report, and physical field trials. |
