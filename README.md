# GEMNA Automation (Android starter)

Arabic Android starter app: command entry, clipboard copying, opening Gemini (app/browser fallback), and a minimal AccessibilityService placeholder.

## Build on GitHub Actions (phone-friendly)
1. Create a GitHub repository and upload this project tree.
2. Ensure `.github/workflows/build.yml` is uploaded.
3. Open Actions tab, choose **Build GEMNA APK**, and press **Run workflow** (or push to main).
4. When the run completes, download the `GEMNA-debug-apk` artifact and extract `app-debug.apk`.
5. Install the APK on your Android phone.
6. In Android Settings > Accessibility, enable GEMNA service if needed. The current starter service observes events only.

## Included
- Arabic UI
- Enter a task, copy it to clipboard
- Launch Gemini app when installed, otherwise open gemini.google.com
- Accessibility service placeholder (no autonomous clicking/uploading)

The Gemini web/app UI may change; image/video workflows require user confirmation and are not fully automated in this starter.
