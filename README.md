# EventAlertApp

Beginner-friendly Android app that sends notifications about campus events: seminars, exams, fests, and important notices.

Tech Stack
- Android (Kotlin)
- Firebase Cloud Messaging (notifications)
- Firebase Realtime Database (event storage) or local SQLite as fallback

Getting Started
1) Create a Firebase project and enable Cloud Messaging and Realtime Database.
2) Download `google-services.json` from Firebase Console and place it at `app/google-services.json`.
3) Optionally seed sample events under path `/events/{id}`.
4) Build and run the app on Android 8.0+.

FCM Topics
- The app can subscribe to topics per category: `seminars`, `exams`, `fests`, `notices`.
- Send a message to a topic from Firebase Console to notify subscribers.

Local Reminders
- Tap "Set reminder" on an event to schedule a local notification using WorkManager.

Notes
- On Android 13+, the app requests the POST_NOTIFICATIONS runtime permission.
- Replace mock events with live data by connecting `MainViewModel` to Firebase.

www.codealpha.tech