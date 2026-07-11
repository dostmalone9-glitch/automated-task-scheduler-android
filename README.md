# Automated Task Scheduler Android App

A Kotlin-based Android application that enables users to define, schedule, and automate recurring background tasks integrated with push notifications. It employs Android `WorkManager` for background job execution, `Room Database` for offline storage, and `Firebase Cloud Messaging (FCM)` for remote push notification sync.

## 📱 App Features

- **Automated Scheduling:** Leverages `WorkManager` to run periodic checks and schedule notifications even if the app is closed or the device restarts.
- **Offline Storage:** Utilizes `Room Database` (with Kotlin Coroutines and Flows) to store, fetch, and list scheduled tasks locally.
- **FCM Push Notification Service:** Built-in Firebase Messaging service listener to receive and deliver remote task alerts directly from a server.
- **Modern Architecture:** Uses MVVM pattern practices, Kotlin Coroutines, Jetpack components, and Clean Architecture principles.

---

## 🛠️ Tech Stack & Architecture

- **Language:** Kotlin
- **Background Tasks:** Android Jetpack `WorkManager` (using `PeriodicWorkRequestBuilder` with minimum 15-minute intervals)
- **Local Database:** Room Persistence Library (SQLite wrapper)
- **Push Services:** Firebase Cloud Messaging (FCM)
- **Minimum SDK:** Android SDK 26 (Android 8.0)
- **Target SDK:** Android SDK 34 (Android 14)

---

## 📁 Project Structure

```
automated-task-scheduler-android
│   build.gradle.kts          # Project-level build script
│   settings.gradle.kts        # Multi-project gradle settings
│   README.md                 # Project documentation
│   .gitignore
│
\---app
    │   build.gradle.kts      # Module-level build script
    │
    \---src
        \---main
            │   AndroidManifest.xml  # Application configurations & permissions
            │
            +---java/com/example/taskscheduler
            │       MainActivity.kt               # Main interface activity
            │       MyFirebaseMessagingService.kt # FCM Listener Service
            │       Task.kt                       # Room Entity model
            │       TaskDao.kt                    # Room Data Access Object
            │       TaskDatabase.kt               # Room database manager
            │       TaskWorker.kt                 # WorkManager periodic worker
            │
            \---res
                +---layout
                │       activity_main.xml         # UI Layout
                │
                \---values
                        strings.xml               # App String values
```

---

## 🚀 Getting Started & Build Instructions

1. **Clone the repository:**
   ```bash
   git clone https://github.com/dostmalone9-glitch/automated-task-scheduler-android.git
   cd automated-task-scheduler-android
   ```

2. **Open in Android Studio:**
   - Launch **Android Studio**.
   - Click **Open** and select the cloned `automated-task-scheduler-android` directory.
   - Wait for Gradle sync to complete.

3. **Add Firebase (Optional for remote pushes):**
   - Register the package `com.example.taskscheduler` in your Firebase Console.
   - Download the `google-services.json` file.
   - Place it inside the `app/` folder.

4. **Run App:**
   - Connect an emulator or physical Android device.
   - Press the **Run** button (`Shift + F10`) in Android Studio.
