# Izhar Keyboard — Dev Environment Setup

Follow these steps in order. Takes about 30–45 min on a clean machine.

---

## 1. Install Node.js (v20 LTS)

**macOS**
```bash
brew install node@20
echo 'export PATH="/usr/local/opt/node@20/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
node -v   # should print v20.x.x
```

**Windows**  
Download and install from https://nodejs.org → "LTS" button.

---

## 2. Install JDK 17

Android requires JDK 17 exactly.

**macOS**
```bash
brew install openjdk@17
sudo ln -sfn /usr/local/opt/openjdk@17/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-17.jdk
java -version   # should print 17.x.x
```

**Windows**  
Download from https://adoptium.net → Temurin 17.  
Set `JAVA_HOME` in System Environment Variables to the install path (e.g. `C:\Program Files\Eclipse Adoptium\jdk-17.x.x`).

---

## 3. Install Android Studio

Download from https://developer.android.com/studio  
During install, make sure these components are checked:
- Android SDK
- Android SDK Platform
- Android Virtual Device

After install opens, go to **SDK Manager** (top-right gear icon):
- Under **SDK Platforms**: install **Android 14 (API 34)**
- Under **SDK Tools**: install **Android SDK Build-Tools 34**, **Android Emulator**, **Android SDK Platform-Tools**

**Set environment variables** (add to `~/.zshrc` on macOS or System Env on Windows):
```bash
export ANDROID_HOME=$HOME/Library/Android/sdk          # macOS
export PATH=$PATH:$ANDROID_HOME/emulator
export PATH=$PATH:$ANDROID_HOME/platform-tools
```
Windows path is typically `C:\Users\<you>\AppData\Local\Android\Sdk`

---

## 4. Create an Android Emulator (or use a real device)

In Android Studio → **Device Manager** → **Create Device**:
- Choose **Pixel 7**
- System image: **API 34 (Android 14)**
- Finish → Start the emulator

**Real device**: Enable Developer Options (tap Build Number 7 times in Settings → About Phone), then enable USB Debugging.

---

## 5. Install React Native CLI

```bash
npm install -g react-native-cli
```

Verify:
```bash
npx react-native --version
```

---

## 6. Install project dependencies

```bash
cd /Users/shreeshtiwari/Documents/projects/self/Izhar
npm install
```

---

## 7. Run the app on your device/emulator

```bash
# Terminal 1 — start the Metro bundler
npx react-native start

# Terminal 2 — build and install on Android
npx react-native run-android
```

The Izhar app should appear on your device/emulator.

---

## 8. Enable the keyboard on your device

1. Go to **Settings → General Management → Keyboard → On-screen keyboards**  
   (exact path varies by Android version)
2. Toggle **Izhar Keyboard** ON
3. In any text field, tap the keyboard icon in the navigation bar → select **Izhar**

You should now see the Izhar keyboard appear. 🎉

---

## Troubleshooting

| Problem | Fix |
|---|---|
| `ANDROID_HOME not set` | Re-check step 3 and restart terminal |
| `SDK not found` | Open Android Studio → SDK Manager → confirm API 34 is installed |
| `Metro bundler port in use` | `npx react-native start --port 8082` |
| Keyboard not appearing in list | Uninstall & reinstall the APK, then re-enable in settings |
