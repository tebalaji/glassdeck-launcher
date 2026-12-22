# GlassDeck Launcher

A **Liquid Glass** productivity dashboard launcher for Android built with **Kotlin** and **Jetpack Compose**.

## Features

- **Liquid Glass Theme:** Layered translucent gradient cards, specular rim borders, optional drifting ambient light orbs, and adjustable frost opacity over your live system wallpaper (`windowShowWallpaper`).
- **Productivity Dashboard:**
  - At-a-glance clock, date, battery percentage, and next alarm (tap to open Clock).
  - Live **Calendar Agenda** widget displaying upcoming events from the next 48 hours (`READ_CALENDAR` permission requested on tap).
  - Persistent **Quick Note** scratchpad saved automatically across restarts.
  - **Quick Actions** row for Wi-Fi / Internet panel, Flashlight toggle (`CameraManager`), Sound / Focus settings, and Lock screen.
  - Configurable **Pinned Favorites** grid (3, 4, or 5 columns) with long-press menu to unpin or open App Info.
- **App Drawer & Folders:**
  - Instant search across app names and categories.
  - Vertical **A–Z alphabet scrubber** for quick jumping.
  - Auto-grouped categories (`Social`, `Work`, `Media`, `Finance`, `Tools`) plus custom user-created folders.
  - Pin/unpin favorites, hide unused apps, move apps between folders, open App Info, or uninstall.
- **Gestures:**
  - Swipe up anywhere on the dashboard to open the App Drawer.
  - Swipe down to open App Search or expand the notification shade (configurable in Settings).
  - Double-tap empty space on the dashboard to lock the screen via the optional `LockScreenService` AccessibilityService.
- **Settings Screen:**
  - Glass frost opacity slider & ambient orbs toggle.
  - Favorites grid columns (3 / 4 / 5).
  - Typography presets (Modern Sans, Editorial Serif, Monospace).
  - Swipe-down gesture action toggle.
  - Restore hidden apps, default launcher picker, Accessibility shortcut, and layout reset.

## Build & Install

```bash
# Build debug APK
gradle assembleDebug

# Install onto a connected Android device (API 26+)
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

After installing:
1. Open **GlassDeck** from your app drawer or tap the **Home** button and select **GlassDeck**.
2. To make it permanent, open **Settings** inside GlassDeck → **Set as Default Home Launcher**.
3. *(Optional)* Tap the **Agenda** card to grant Calendar permission for upcoming events.
4. *(Optional)* Enable **GlassDeck Lock Helper** under **Android Settings → Accessibility** to activate double-tap-to-lock.
