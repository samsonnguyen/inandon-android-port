# InAndOn 2.36 startup on Android 7.1.1 ARM

The stock APK reached `MainActivity.onStart` on a 32-bit ARM guest. During application attachment, the native library load calls back into the wrapper's file-backed `MultiDex.installDexes` helper. Android later constructs the activity through `Instrumentation.newActivity`.

## Observed startup sequence

These are the first samples containing the indicated frames on the app's main thread in [the ART method trace](arm-sampled.trace). Times are relative to the start of profiling. Frames between named methods are omitted for readability. The trace used a 5,000 µs sampling interval on a fresh process with existing app data.

| Time | Main-thread stack or event |
| ---: | --- |
| 0.528 s | `Application.attach` → `WrapperProxyApplication.attachBaseContext` → `MyWrapperProxyApplication.initProxyApplication` |
| 0.906 s | Under `initProxyApplication`, `System.loadLibrary` → `Runtime.nativeLoad` → `MultiDex.installDexes` → `MultiDex$V19.install` → `makeDexElements`. The same stack reaches `DexPathList.makePathElements`, `DexFile.loadDex` and `DexFile.openDexFileNative`. |
| 2.987 s | `WrapperProxyApplication.onCreate` → `Ooo0ooO0oO` → `MyApplication.onCreate` |
| 6.756 s | `ActivityThread.performLaunchActivity` → `Instrumentation.newActivity` → `Class.newInstance` → `MainActivity.<init>` |
| 7.108 s | `Instrumentation.callActivityOnCreate` → `Activity.performCreate` → `MainActivity.onCreate` |
| 12.907 s | `MainActivity.onCreate` → `MainActivity.checkPermissions` |
| 13.160 s | `Instrumentation.callActivityOnStart` → `MainActivity.onStart` |

On a separate first launch, logcat recorded ART referencing `MyApplication` and `MainActivity`, followed by a system permission request from the app. About 13 seconds after ART first mentioned the activity, a separate `dex2oat` process opened `files/prodexdir/00O000ll111l_0.dex` and later crashed in the ARM shell library. The application process survived until the test force-stopped it. A further launch under full method instrumentation hit a window-token exception. The successful sample above comes from a third launch. The test covered startup through the permission flow. A follow-up paired run confirmed catalog access. [Paired ARM baseline](paired-arm-baseline.md)

## ARM64 implication

The wrapper prepares the class loader while Android is still attaching the application. The delegate's `onCreate` runs before the framework creates the launcher. An ARM64 replacement needs to make the delegate, launcher and dependencies visible by these points. The sampled Java frames identify the file-backed helper on API 25. They do not record its filename arguments, pinpoint the native function making the callback, or establish that a particular on-disk DEX supplied the activity. Android 17 ARM64 startup remains unverified.

The Android 11 x86 comparison guest installed the same APK with `primaryCpuAbi=armeabi`. It failed in `initProxyApplication` because the wrapper tried to load an x86 shell into the ARM process (`EM_386 (3) instead of EM_ARM (40)`).

## Reproduce on the configured Windows host

The APK is `apks/Phone_VODSK_V2.36_20260402.apk`, SHA-256 `2cc923d1ecfde30a96dcf80038ddee10c265ef2e199e2f7657d62b1c05f71a5e`. The saved AVD is `inandon25arm`, using the API 25 Google APIs `armeabi-v7a` system image and emulator 30.0.26. Run in PowerShell from the repository root.

```powershell
$lab = Join-Path $env:LOCALAPPDATA InandonLab
$env:ANDROID_HOME = Join-Path $lab arm-sdk
$env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
$env:ANDROID_AVD_HOME = Join-Path $lab avds
$sys = Join-Path $env:ANDROID_HOME 'system-images\android-25\google_apis\armeabi-v7a'
$adb = Join-Path $env:ANDROID_HOME 'platform-tools\adb.exe'
$guest = 'emulator-5586'
Start-Process "$lab\legacy30\emulator\emulator.exe" -WindowStyle Hidden -ArgumentList @(
    '-avd','inandon25arm','-sysdir',('"{0}"' -f $sys),'-port','5586',
    '-no-window','-no-audio','-no-snapshot','-no-boot-anim','-accel','off',
    '-gpu','swiftshader_indirect','-memory','1024','-cores','2'
)
& $adb -s $guest wait-for-device
while ((& $adb -s $guest shell getprop sys.boot_completed | Out-String).Trim() -ne '1') {
    Start-Sleep -Seconds 3
}
& $adb -s $guest push apks/Phone_VODSK_V2.36_20260402.apk /data/local/tmp/inandon236.apk
& $adb -s $guest shell pm install -r /data/local/tmp/inandon236.apk
& $adb -s $guest shell am force-stop com.ktv.phone.vod
& $adb -s $guest shell am start --start-profiler /data/local/tmp/inandon-sampled.trace --sampling 5000 -n com.ktv.phone.vod/.activity.MainActivity
```

After the app requests permissions, finish the capture and stop this guest.

```powershell
& $adb -s $guest shell am profile stop com.ktv.phone.vod
& $adb -s $guest shell ls -l /data/local/tmp/inandon-sampled.trace
& $adb -s $guest pull /data/local/tmp/inandon-sampled.trace ./inandon-sampled.trace
& $adb -s $guest emu kill
```
