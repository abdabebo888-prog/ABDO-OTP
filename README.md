# ABDO OTP Android project

Android WebView wrapper for the official Facebook website only.

## Included
- ABDO OTP branded header
- HTTPS Facebook host allow-list
- WebView cookies and DOM storage for normal browser sessions
- Two-factor authentication is completed manually on Facebook's official page
- Cookie values, passwords and 2FA codes are not extracted or transmitted

## Build an APK
This repository includes a GitHub Actions workflow at `.github/workflows/build-apk.yml`.

1. Create a GitHub repository and upload the contents of this folder (the `ABDO_OTP` folder contents, not the parent folder).
2. Open the repository's **Actions** tab.
3. Select **Build ABDO OTP APK** and press **Run workflow**.
4. When it finishes, open the workflow run and download the `ABDO-OTP-debug-apk` artifact.
5. Extract the downloaded artifact ZIP on Android and install `app-debug.apk`.

For local build, open this folder in Android Studio and run **Build > Build APK(s)**.

Package ID: `com.abdo.otp`
