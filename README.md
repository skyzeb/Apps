# Chaos Grimoire

An in-depth Chaos Magick & Chaos Witchcraft compendium, Austin Osman Spare Sigil Generator, and Astral Servitor Workshop with Law of Threefold safeguards.

Built and published by **Maldeviur Group (Pty) Ltd.**

---

## Features

- **The Chaos Codex**: In-depth chapters covering Chaos Magick (belief as tools, Kia, inhibitory & excitatory gnosis), Chaos Witchcraft (hedge craft, animism, lunar cycles), Spare Sigil theory, and ethical thoughtform programming.
- **Ritual Photography Plates**: High-resolution ritual altar photography with full-screen zoom and tradition notes.
- **Sigil Generator**: Interactive Austin Osman Spare letter-reduction cipher (removing vowels & duplicate letters), Chaosphere / Planetary Kamea / Hedge Glyph Sacred Geometry renderers, custom ritual inks, and real-time Gnosis Pulse mode.
- **Servitor Forge & Observatory**: Construct creator for benevolent and malevolent (cautionary) servitors with energy tracking, ritual feeding logs, dormancy toggles, and clean dissolution safeguards.
- **Law of Threefold Return**: Prominent warnings and pre-working audits ensuring responsible, balanced practice.
- **100% Offline & Private**: Zero cloud requirements or accounts; all data is stored securely on-device with Room SQLite.

---

## How to Convert into APK on GitHub

This repository comes pre-configured with **GitHub Actions** (`.github/workflows/build-apk.yml`) so you can generate an installable `.apk` file directly on GitHub without installing Android Studio.

### Method 1: Automatic Build on Push (GitHub Actions)
1. Push this repository to your GitHub account (via **Push to GitHub** in the AI Studio menu or `git push`).
2. Go to your GitHub repository in your web browser.
3. Click on the **Actions** tab at the top.
4. You will see the **Build Android APK** workflow running.
5. Once it completes with a green checkmark, click on the workflow run.
6. Scroll down to the **Artifacts** section and download **`ChaosGrimoire-APK`**.

### Method 2: One-Click Manual Build
1. In your GitHub repository, navigate to the **Actions** tab.
2. Under "Workflows" on the left, click **Build Android APK**.
3. Click the **Run workflow** dropdown on the right.
4. (Optional) Check "Publish as a GitHub Release" to automatically attach `ChaosGrimoire.apk` directly to Releases for a one-click phone download.
5. Click **Run workflow**.

### Method 3: Direct Download via GitHub Releases
If you push a Git tag (e.g., `git tag v1.0.0 && git push origin v1.0.0`), the workflow will automatically create a **Release** on your repository and attach the raw `ChaosGrimoire.apk` file so you can tap and install directly on your Android phone.

---

## Building Locally via Command Line

If you have Java 17+ installed on your computer:

```bash
chmod +x gradlew
./gradlew assembleDebug
```

The compiled APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`
