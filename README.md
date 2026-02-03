# LostFinder

A comprehensive Android application designed to help users report, find, and recover lost items through a community-driven platform. LostFinder leverages modern technologies including Firebase services, Google Maps, and real-time location services to create an efficient lost and found network.

## Overview

LostFinder is a native Android application that enables users to:

- Report lost or found items with detailed descriptions and images
- Search for items using smart search functionality
- View community posts from other users
- Manage and edit their own postings
- Connect with other users to recover their belongings
- Receive notifications about matching items
- Access location-based information via integrated maps

## Features

### 🔐 Authentication & Security

- **Secure Login/Signup System**: Firebase Authentication integration
- **Password Recovery**: Forgot password functionality with email verification
- **Session Management**: Persistent user sessions and logout capability
- **Biometric Support**: Biometric authentication support via AndroidX Biometric library

### 📝 Item Posting System

- **Report Lost Items**: Create detailed lost item postings with:
  - Title and description
  - Multiple image uploads
  - Location information (GPS coordinates)
  - Date and time of loss
  - Item color/physical characteristics
  - Contact details
- **Report Found Items**: Submit found items with similar detail requirements

- **Edit Posts**: Modify existing postings after creation

- **Manage Posts**: View and manage all user-created postings in one place

### 🔍 Search & Discovery

- **Smart Search**: Intelligent search algorithm to find similar items
- **View All Posts**: Browse community postings
- **Filter & Browse**: Discover lost and found items shared by other users
- **Detailed Views**: Access comprehensive item information and contact details

### 📍 Location Services

- **Google Maps Integration**: Visualize loss/found locations
- **GPS Location Support**: Precise location capture and display
- **Location-based Search**: Find items near specific areas

### 🔔 User Engagement

- **Notifications**: Real-time alerts about matching or relevant items
- **Settings**: Customize user preferences and notification settings
- **Help System**: Built-in help and support documentation
- **Contact Information**: Direct messaging capability with item posters

## Technical Stack

### Architecture & Framework

- **Minimum SDK**: Android 9 (API 28)
- **Target SDK**: Android 14 (API 34)
- **Compile SDK**: Android 14 (API 34)
- **Language**: Java 8
- **Build System**: Gradle with Kotlin DSL (build.gradle.kts)

### Key Dependencies

#### Firebase Services

- **Firebase Authentication**: User login and account management
- **Firebase Firestore**: Cloud database for storing item postings and user data
- **Firebase Realtime Database**: Real-time data synchronization
- **Firebase Storage**: Cloud storage for item images

#### Google Services

- **Google Play Services Maps**: Interactive maps for location visualization
- **Google Play Services Places**: Place search and location management
- **Google Play Services Location**: GPS location services

#### UI & Design

- **AndroidX**: Modern Android support library components
- **Material Design**: Google Material Design 3 (version 1.12.0)
- **ConstraintLayout**: Flexible and responsive UI layouts (2.1.4)

#### Utilities

- **Picasso**: Image loading and caching library (2.8)
- **AndroidX Biometric**: Biometric authentication support (1.1.0)

## Project Structure

```
LostFinder/
├── app/                                  # Main application module
│   ├── src/main/
│   │   ├── java/com/s22009967/lostfinder/
│   │   │   ├── LoginActivity.java           # User authentication
│   │   │   ├── SignupActivity.java          # New user registration
│   │   │   ├── ForgotPasswordActivity.java  # Password recovery
│   │   │   ├── DashboardActivity.java       # Main app dashboard
│   │   │   ├── LostItemActivity.java        # Report lost item
│   │   │   ├── FoundItemActivity.java       # Report found item
│   │   │   ├── SmartSearchActivity.java     # Intelligent search
│   │   │   ├── ViewPostActivity.java        # Browse community posts
│   │   │   ├── ManagePostActivity.java      # User's own postings
│   │   │   ├── EditPostActivity.java        # Edit postings
│   │   │   ├── ViewDetailsActivity.java     # Item details view
│   │   │   ├── EditDetailsActivity.java     # Edit item details
│   │   │   ├── MapsActivity.java            # Maps integration
│   │   │   ├── SettingsActivity.java        # User settings
│   │   │   ├── NotificationActivity.java    # Notifications center
│   │   │   └── HelpActivity.java            # Help/support
│   │   ├── res/
│   │   │   ├── layout/                      # XML layout files
│   │   │   ├── drawable/                    # Vector and raster graphics
│   │   │   ├── mipmap-*/                    # App icons (multiple densities)
│   │   │   ├── values/                      # Strings, colors, dimensions
│   │   │   └── menu/                        # Menu resources
│   │   └── AndroidManifest.xml              # App configuration
│   ├── build.gradle.kts                     # App-level build configuration
│   ├── google-services.json                 # Firebase configuration
│   ├── proguard-rules.pro                   # ProGuard obfuscation rules
│   └── build/                               # Compiled build outputs
├── gradle/                                  # Gradle wrapper
├── build.gradle.kts                         # Project-level build config
├── settings.gradle.kts                      # Project module configuration
└── gradle.properties                        # Gradle properties
```

## Activities Overview

| Activity                   | Purpose                                       |
| -------------------------- | --------------------------------------------- |
| **LoginActivity**          | User authentication and login                 |
| **SignupActivity**         | New user registration                         |
| **ForgotPasswordActivity** | Password reset functionality                  |
| **DashboardActivity**      | Main hub with access to all features          |
| **LostItemActivity**       | Create lost item reports                      |
| **FoundItemActivity**      | Create found item reports                     |
| **SmartSearchActivity**    | Search for items using intelligent algorithms |
| **ViewPostActivity**       | Browse all community posts                    |
| **ManagePostActivity**     | View and manage user's own posts              |
| **EditPostActivity**       | Edit existing post details                    |
| **ViewDetailsActivity**    | View full item details                        |
| **EditDetailsActivity**    | Modify item details                           |
| **MapsActivity**           | View loss/found locations on map              |
| **SettingsActivity**       | Manage app preferences                        |
| **NotificationActivity**   | View alerts and notifications                 |
| **HelpActivity**           | Access help and support information           |

## Permissions Required

- `INTERNET`: Network connectivity
- `ACCESS_NETWORK_STATE`: Network status checking
- `READ_EXTERNAL_STORAGE`: Access device storage for image selection
- `ACCESS_FINE_LOCATION`: Precise GPS location access
- `ACCESS_COARSE_LOCATION`: Approximate location access
- `CALL_PHONE`: Direct calling capability for item posters

## Configuration

### Firebase Setup

The app requires Firebase configuration through `google-services.json`. This file should be placed in the `app/` directory and contains:

- Authentication credentials
- Firestore database configuration
- Storage bucket information
- Realtime Database credentials

#### Setting Up Firebase Credentials (Important!)

**⚠️ SECURITY WARNING**: The `google-services.json` file contains sensitive API keys and should NEVER be committed to public repositories.

**For Development:**

1. **Obtain `google-services.json`**:
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Select your project (lostfinder-bc7cd)
   - Download `google-services.json` from Project Settings
   - Place it in the `app/` directory

2. **File Location**: `app/google-services.json`

3. **Automatic Inclusion**: Firebase Gradle plugin automatically reads this file during build

**Using the Template File:**

- A template file `google-services.json.example` is provided in the `app/` directory
- Use it as a reference for the expected structure
- Do NOT use the example file directly—you need the actual credentials

**Firebase Configuration in Gradle:**

The `build.gradle.kts` (app level) includes Firebase plugin:

```kotlin
plugins {
    id("com.android.application")
    id("com.google.gms.google-services") // Automatically processes google-services.json
}
```

### Google Maps API

The app uses Google Maps API which is configured via:

- `my_api_key` string resource in `values/strings.xml`
- Metadata entry in AndroidManifest.xml

**Setting Up Google Maps API Key:**

1. Generate an API key in [Google Cloud Console](https://console.cloud.google.com/)
2. Enable the Maps SDK for Android
3. Add the key to `res/values/strings.xml`:

```xml
<string name="my_api_key">YOUR_GOOGLE_MAPS_API_KEY</string>
```

4. For production releases, use Google Play Console to generate a Release API key with SHA-1 fingerprint

### Local Development Properties

The `local.properties` file should contain:

```properties
sdk.dir=/path/to/android/sdk
# Add any sensitive local properties here
```

⚠️ **DO NOT commit `local.properties` to version control** — it's already in `.gitignore`

### Protecting Sensitive Information

**Files ignored from Git (for security):**

- `google-services.json` - Firebase credentials
- `local.properties` - Local development settings
- `*.keystore` - Signing keys
- `*.jks` - Java keystore files
- `secrets.properties` - Any secrets file

These are configured in `.gitignore` and will not be pushed to GitHub.

## Building & Running

### Prerequisites

- Android Studio (latest version)
- JDK 8 or higher
- Android SDK with API 28+ installed
- Gradle (included via wrapper)
- Firebase project credentials (`google-services.json`)
- Google Maps API key

### First-Time Setup

Before building, you must configure credentials:

1. **Set up Firebase**:
   - Request `google-services.json` from the project maintainer
   - Place it in: `app/google-services.json`
   - ⚠️ This file is NOT in the repository for security reasons

2. **Set up Google Maps API**:
   - Request the API key from project maintainer
   - Add to `res/values/strings.xml` or environment variable

3. **Verify configuration**:
   ```bash
   # Check that google-services.json is in place
   ls app/google-services.json
   ```

### Build Steps

1. **Clone/Open Project**

   ```bash
   cd LostFinder
   ```

2. **Build the Project**

   ```bash
   ./gradlew build
   ```

3. **Run on Emulator or Device**

   ```bash
   ./gradlew installDebug
   ```

4. **Build Release APK**
   ```bash
   ./gradlew assembleRelease
   ```

## Development

### Project Configuration

- **Namespace**: `com.s22009967.lostfinder`
- **Version**: 1.0 (Version Code: 1)
- **Java Compatibility**: Java 8 source and target

### Build Configuration

- **minSdk**: 28 (Android 9)
- **targetSdk**: 34 (Android 14)
- **Proguard**: Configured for production builds

## Data Model

The app stores data in three primary Firebase services:

### Firestore Collections

- **Users**: User profiles and authentication data
- **LostItems**: Lost item postings with details
- **FoundItems**: Found item postings
- **Notifications**: User notifications

### Firebase Storage

- Images uploaded with lost/found item reports
- User profile pictures

### Realtime Database

- Real-time updates for notifications
- Live post status updates

## Features in Detail

### Smart Search

- Analyzes item descriptions and characteristics
- Matches similar lost and found items
- Filters by location, date, and item type
- Returns ranked results based on relevance

### Location-Based Services

- Capture GPS coordinates when reporting items
- Display locations on Google Maps
- Search within location radius
- Address lookup and place search

### Notifications

- Real-time alerts for potential matches
- Contact request notifications
- Post activity updates
- Customizable notification preferences

### User Dashboard

Central hub providing quick access to:

- Report new lost item
- Report new found item
- Smart search tool
- View community posts
- Manage personal posts
- User settings
- Notifications
- Help documentation

## Testing

The project includes test infrastructure:

- **Unit Tests**: JUnit 4 (version 4.13.2)
- **UI Tests**: Espresso (version 3.5.1)
- **Test Runner**: AndroidX Test Runner

Run tests with:

```bash
./gradlew test
```

## Deployment

### Release Build

```bash
./gradlew assembleRelease
```

### Code Obfuscation

- ProGuard is configured via `proguard-rules.pro`
- Set `isMinifyEnabled = true` in release build type for production

## Security Considerations

- Firebase Security Rules protect database access
- Storage bucket rules restrict file access
- User authentication required for post creation
- Biometric authentication support for sensitive operations
- Data extraction rules configured for backup management

## Future Enhancement Opportunities

- Push notification system expansion
- Advanced image recognition for item matching
- Social features (messaging, reviews, ratings)
- Item category taxonomy expansion
- Reward/incentive system for recoveries
- Integration with local authorities
- Machine learning-based smart search improvements
- Multi-language support
- Offline mode support

## Contributing

This project follows standard Android development practices and conventions:

- Follows Google Java Style Guide
- Uses AndroidX for compatibility
- Leverages Firebase for backend services
- Implements proper activity lifecycle management

## License

[License information to be added]

## Support & Contact

For issues, questions, or contributions, please refer to the Help section within the app or contact through the in-app messaging system.

---

**Package Name**: `com.s22009967.lostfinder`  
**Current Version**: 1.0  
**Last Updated**: January 2026
