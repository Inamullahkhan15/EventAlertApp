# Campus Event Alert App - Setup Guide

This guide will help you set up and run the Campus Event Alert Android application.

## Prerequisites

- Android Studio Arctic Fox (2020.3.1) or later
- Android SDK API 21 or higher
- Java 8 or higher
- Firebase account

## Step 1: Clone the Repository

```bash
git clone <your-repository-url>
cd campus-event-alert
```

## Step 2: Firebase Setup

### 2.1 Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Create a project" or "Add project"
3. Enter project name: "Campus Event Alert"
4. Enable Google Analytics (optional)
5. Click "Create project"

### 2.2 Add Android App

1. In Firebase Console, click the Android icon to add an Android app
2. Enter package name: `com.eventalert`
3. Enter app nickname: "Campus Event Alert"
4. Click "Register app"

### 2.3 Download Configuration File

1. Download the `google-services.json` file
2. Place it in the `app/` directory of your project
3. Replace the existing placeholder file

### 2.4 Enable Services

1. **Firebase Realtime Database**
   - Go to Realtime Database in Firebase Console
   - Click "Create database"
   - Choose a location
   - Start in test mode (for development)

2. **Firebase Cloud Messaging**
   - Go to Project Settings
   - Go to Cloud Messaging tab
   - Note down the Server key (you'll need this for sending notifications)

## Step 3: Configure Database Rules

In Firebase Realtime Database, set up these rules:

```json
{
  "rules": {
    "events": {
      ".read": true,
      ".write": "auth != null"
    },
    "notification_settings": {
      ".read": "auth != null",
      ".write": "auth != null"
    }
  }
}
```

## Step 4: Build and Run

1. Open the project in Android Studio
2. Sync project with Gradle files
3. Connect an Android device or start an emulator
4. Click "Run" (green play button)

## Step 5: Testing the App

### 5.1 Add Sample Events

You can add sample events to Firebase Realtime Database:

```json
{
  "events": {
    "event1": {
      "id": "event1",
      "title": "Annual Tech Conference 2024",
      "description": "Join us for the biggest tech event of the year featuring keynote speakers and workshops",
      "category": "CONFERENCE",
      "startDate": 1710489600000,
      "endDate": 1710496800000,
      "location": "Main Auditorium, Building A",
      "organizer": "Computer Science Department",
      "isImportant": true,
      "isBookmarked": false,
      "createdAt": 1704067200000,
      "updatedAt": 1704067200000
    },
    "event2": {
      "id": "event2",
      "title": "Mid-Semester Exams",
      "description": "Important examination period for all students",
      "category": "EXAM",
      "startDate": 1710374400000,
      "endDate": 1710378000000,
      "location": "Various Classrooms",
      "organizer": "Academic Department",
      "isImportant": true,
      "isBookmarked": false,
      "createdAt": 1704067200000,
      "updatedAt": 1704067200000
    }
  }
}
```

### 5.2 Test Notifications

1. Use Firebase Console to send test notifications
2. Or use the FCM API to send notifications to topics

## Step 6: Customization

### 6.1 App Colors

Edit `app/src/main/res/values/colors.xml` to customize the app's color scheme.

### 6.2 Event Categories

Modify `EventCategory` enum in `Event.kt` to add or remove event categories.

### 6.3 Notification Settings

Customize notification preferences in `NotificationSettings.kt`.

## Troubleshooting

### Common Issues

1. **Build Errors**
   - Make sure you have the latest Android Studio
   - Sync project with Gradle files
   - Clean and rebuild project

2. **Firebase Connection Issues**
   - Verify `google-services.json` is in the correct location
   - Check internet connection
   - Verify Firebase project settings

3. **Notification Issues**
   - Check notification permissions
   - Verify FCM token is generated
   - Test with Firebase Console

### Debug Mode

Enable debug logging by adding this to your Application class:

```kotlin
if (BuildConfig.DEBUG) {
    FirebaseDatabase.getInstance().setLogLevel(Logger.Level.DEBUG)
}
```

## Next Steps

1. **Add Authentication**: Implement user login/signup
2. **Admin Panel**: Create web interface for event management
3. **Push Notifications**: Set up server for sending notifications
4. **Analytics**: Add Firebase Analytics for user insights
5. **Testing**: Add unit tests and UI tests

## Support

For issues and questions:
- Check the Firebase documentation
- Review Android developer guides
- Create an issue in the project repository

## License

This project is licensed under the MIT License - see the LICENSE file for details.