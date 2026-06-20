# CodeAlpha_FitnessTrackerApp

Fitness Tracker app for the CodeAlpha internship task.

## What the App Does

- Tracks daily fitness activities such as steps, workout minutes, exercise type, and calories burned.
- Lets users manually log fitness data.
- Shows a dashboard summary for today's activity.
- Shows goal progress bars for steps, calories, and workout time.
- Shows a weekly steps summary with visual bars.
- Saves records on the phone using local storage.

## How to Run in Android Studio

1. Open Android Studio.
2. Click **Open**.
3. Select this folder:

   `CodeAlpha_FitnessTrackerApp`

4. Wait for Gradle sync to finish.
5. Click the green **Run** button.
6. Choose an emulator or connected Android phone.

## How to Make the APK

1. Open the project in Android Studio.
2. Click **Build** in the top menu.
3. Click **Build App Bundle(s) / APK(s)**.
4. Click **Build APK(s)**.
5. When Android Studio finishes, click **Locate** to open the APK file.

If Android Studio says the Android SDK is missing, open **Tools > SDK Manager**, install the recommended SDK, then build again.

## Important File Names

Main app code:

`app/src/main/java/com/codealpha/fitnesstracker/MainActivity.java`

App configuration:

`app/src/main/AndroidManifest.xml`

Gradle files:

`settings.gradle`

`build.gradle`

`app/build.gradle`
