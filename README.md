# Campus Event Alert App

A beginner-friendly Android application that helps students stay updated with campus events and manage their schedules effectively.

## Features

- **Real-time Notifications**: Receive instant alerts for campus events
- **Event Categories**: 
  - 🎓 Seminars
  - 📝 Exams
  - 🎉 Fests
  - 📢 Important Notices
- **Event Management**: View, filter, and manage upcoming events
- **Schedule Integration**: Add events to your personal calendar
- **Offline Support**: Access events even without internet connection

## Tech Stack

- **Language**: Kotlin
- **Platform**: Android (API 21+)
- **Backend**: Firebase
  - Firebase Cloud Messaging (FCM) for push notifications
  - Firebase Realtime Database for event storage
  - Firebase Authentication for user management
- **Local Storage**: SQLite (Room Database)
- **Architecture**: MVVM with Repository pattern
- **UI**: Material Design 3

## Project Structure

```
app/
├── src/main/
│   ├── java/com/eventalert/
│   │   ├── data/
│   │   │   ├── local/          # Room database
│   │   │   ├── remote/         # Firebase services
│   │   │   └── repository/     # Data repositories
│   │   ├── ui/
│   │   │   ├── events/         # Event list and details
│   │   │   ├── notifications/  # Notification settings
│   │   │   └── profile/        # User profile
│   │   ├── utils/              # Helper classes
│   │   └── di/                 # Dependency injection
│   └── res/
│       ├── layout/             # UI layouts
│       ├── values/             # Resources
│       └── drawable/           # Icons and images
```

## Getting Started

1. Clone the repository
2. Open in Android Studio
3. Add your Firebase configuration
4. Build and run the app

## Screenshots

[Coming soon]

## Contributing

This is a beginner-friendly project. Feel free to contribute!