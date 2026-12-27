# My Solar Monitor — Android project

This is a native Android WebView wrapper for the existing MINDRA logger dashboard.
It does not reimplement the logger's proprietary pages or invent undocumented APIs.
The dashboard's own Setup, Live Data, Settings and Service controls remain the source
of those functions.

## Default connection
`http://192.168.31.100`

The app also lets you change the dashboard address from the top-right menu.

## Requirements
- Android Studio (current stable)
- Android SDK Platform 35
- JDK 17 (Android Studio bundled JBR is suitable)
- Phone connected to the same JioAirFiber LAN as the logger

## Build an APK
1. Open Android Studio.
2. Choose **Open** and select this project folder.
3. Allow Gradle sync and install the requested Android SDK components.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. The debug APK will be at:
   `app/build/outputs/apk/debug/app-debug.apk`

For a shareable release APK, use **Build > Generate Signed Bundle / APK > APK**
and create/store your own signing key securely.

## Notes and limitations
- This app needs the phone to be on the same home Wi-Fi as the logger.
- `192.168.31.100` is the address observed in the supplied Jio router screenshot.
  If the router changes it, use the app's top-right menu to update it. A DHCP
  reservation for the logger's MAC address is recommended.
- Android cleartext HTTP is enabled because the logger's local dashboard uses HTTP.
  Do not expose this dashboard directly to the public internet.
- The app has no backend, account system, telemetry, or remote-access service.
- The source project is provided; an APK has not been compiled or signed here.


## Build without installing Android Studio (GitHub Actions)
This project includes `.github/workflows/build-apk.yml`.
1. Create a new GitHub repository.
2. Upload the contents of this project ZIP to the repository (extract the ZIP first).
3. Open the repository's **Actions** tab and select **Build Android APK**.
4. Run the workflow if it has not started automatically.
5. When the run completes, open it and download the **My-Solar-Monitor-APK** artifact.
6. Extract the downloaded artifact ZIP to get `app-debug.apk`, then install it on your Android phone.

This uses GitHub's cloud build runner; no Android Studio is needed on your phone or PC.
