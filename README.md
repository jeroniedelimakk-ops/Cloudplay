# CloudPlay Android starter — v0.2.0

An Android client shell for connecting to a trusted HTTPS remote-Android web client.

## What's new
- HTTPS-only remote web-client URL input.
- WebView with JavaScript and DOM storage for compatible streaming clients.
- Fullscreen video support.
- Basic loading and connection error messages.

## Important: this is not a cloud server
CloudPlay does not create or host a virtual Android device. It does not include an Android VM, GPU, game installation, streaming backend, or MLBB. A separate remote Android service and compatible browser client are required. The app cannot guarantee MLBB compatibility or free server availability.

A possible experimental route is Emuly, which runs an Android emulator in a GitHub Codespace and offers browser interaction: https://emuly.xyz/ . It is a third-party open-source experiment, not a CloudPlay backend. GitHub Free Codespaces has a monthly included quota (currently 120 core-hours and 15 GB-month storage for personal accounts); usage is limited and not intended as an unlimited gaming host. Check the current official GitHub quota before starting: https://docs.github.com/en/billing/concepts/product-billing/github-codespaces

Do not add payment details or enable paid usage if your goal is to stay free. Do not enter your MLBB credentials into unknown services. Use only HTTPS web-client URLs from providers you trust.

## Build APK using an Android phone
1. Download and extract this ZIP.
2. Sign in to GitHub and create a repository named `CloudPlay`.
3. Upload the contents of this project, preserving folders.
4. Open the repository's Actions tab.
5. Run **Build CloudPlay APK**.
6. Download the `CloudPlay-v0.2.0-debug-apk` artifact from the completed workflow.
7. Extract the artifact ZIP and install `app-debug.apk`.

## Build configuration
- Android Gradle Plugin 8.7.3
- Kotlin 2.0.21
- Gradle 8.9
- JDK 17
- Minimum Android 8.0 (API 26)
