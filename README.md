# Lift log (Android)

A simple workout logger: pick an exercise, log weight × reps per set, see history and progress,
and get a notification on your workout days.

## Build the APK
1. Install Android Studio (free): https://developer.android.com/studio
2. Unzip this folder, then in Android Studio choose **File > Open** and pick the `LiftLog` folder.
3. Wait for "Gradle sync" to finish (the first time it downloads a few hundred MB).
4. **Build > Build App Bundle(s) / APK(s) > Build APK(s)**. When it finishes, click **locate**:
   the file is `app/build/outputs/apk/debug/app-debug.apk`.
5. Copy the APK to your phone (USB, Google Drive, email…), open it and allow
   "Install unknown apps" for the app you opened it from.

Or plug your phone in with USB debugging on and press the green **Run** button.

## Notes
- Your log is stored on the phone. Use **Settings > Copy backup** now and then; uninstalling deletes the data.
- Set your workout days and time in **Settings > Workout reminder**. Android will ask to allow notifications.
- The page itself is `app/src/main/assets/index.html` if you want to tweak the look.
