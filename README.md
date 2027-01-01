# Metro TV Launcher (Windows Phone 8 UI for Android TV 9+)

A lightweight, hardware-accelerated Android TV 9 (API 28) launcher inspired by Windows Phone 8's Metro UI.

## Features
- **Turnstile Feather Animations**: Left-hinged 3D staggered transitions between pages and app launches.
- **Panorama Header**: Horizontal navigation (`start` | `all apps` | `settings`).
- **Pin / Unpin & Resize Tiles**: Long-press OK on any app tile to pin/unpin it from Start or toggle Wide/Square size.
- **Custom Accent Color Picker**: Choose from classic Windows Phone 8 accent colors in Settings.
- **GitHub Actions Ready**: Includes `.github/workflows/build.yml` to automatically compile and upload the debug APK.

## How to Build via GitHub Actions
1. Create a new repository on GitHub.
2. Upload/push the contents of this folder to the root of your repository (making sure `.github/workflows/build.yml` is preserved).
3. Go to the **Actions** tab → select **Build Metro TV APK** → download `MetroTV-Launcher-Debug.apk` from the artifacts once the run completes.
