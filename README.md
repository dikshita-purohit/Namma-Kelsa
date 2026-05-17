# MindMatrix Namma Kelsa

MindMatrix NammaKelsa is a localized (English/Kannada) service-bridging platform built with a modern Android stack. It connects homeowners with verified local workers through a clean, human-centric interface.

## 🚀 Setup & Execution

### 1. Project Import
1. Extract the provided ZIP folder.
2. In Android Studio Panda (2025.03.2), go to `File > Open`.
3. Select the project root and wait for the Gradle Sync to complete.

### 2. Configuration (check once)
- Firebase: The `google-services.json` and API configurations are already included in the project.
- Cloudinary: Set up Cloudinary credentials for image storage (see CLOUDINARY_SETUP.md)
- Gradle: Dependencies for Firebase (Firestore, Auth), Cloudinary, Hilt, Compose, and Gemini AI are pre-configured.

### 3. Build and Run
1. Click on the `Build` button in Android Studio.
2. Select `Make Project` to compile the code.
3. Once compiled, click on the `Run` button to launch the app on an emulator or physical device.


## 📱 Features

### For Workers
- **Profile Creation**: Create detailed worker profiles with skills, daily rates, locality, and profile photos
- **Availability Management**: Toggle availability to accept or decline job requests
- **Gallery Management**: Upload and manage work photos to showcase skills
- **Rating System**: Receive ratings and reviews from homeowners

### For Homeowners
- **Worker Search**: Search for workers by skills, location, and rating
- **Worker Profiles**: View detailed worker profiles including skills, rates, and gallery
- **Inquiry System**: Send inquiries to workers for job requests
- **Rating & Reviews**: Rate and review workers after service completion

### Authentication
- **Email/Password Authentication**: Secure sign up and sign in
- **Google Sign-In**: One-tap sign-in with Google account
- **Role Selection**: Choose between Worker or Homeowner role
- **Session Management**: Persistent authentication state

## Tech Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose
- **Architecture**: MVVM with Hilt Dependency Injection
- **Navigation**: Jetpack Navigation Compose
- **Backend**: Firebase
  - Authentication
  - Firestore (Database)
- **Image Storage**: Cloudinary
  - Profile photos
  - Work gallery images
- **AI Integration**: Google Gemini AI for intelligent search
- **Image Loading**: Coil
- **Async Operations**: Kotlin Coroutines & Flow

##  📁 Project Structure

```
app/
├── src/main/java/com/example/mindmatrixnammakelsa/
│   ├── data/
│   │   ├── cloudinary/     # Cloudinary configuration
│   │   ├── model/          # Data models (User, Worker, Rating, etc.)
│   │   └── repository/     # Data repositories (Firestore, Cloudinary)
│   ├── navigation/
│   │   ├── NavGraph.kt     # Navigation graph
│   │   └── Screen.kt       # Screen routes
│   ├── ui/
│   │   ├── screens/        # Composable screens
│   │   └── viewmodel/      # ViewModels for business logic
│   └── NammaKelsaApplication.kt
├── google-services.json    # Firebase configuration
├── CLOUDINARY_SETUP.md     # Cloudinary setup guide
└── build.gradle.kts        # App-level build configuration
```

## Screens

1. **SplashScreen**: App loading and authentication check
2. **LoginScreen**: Email/password and Google authentication
3. **RoleSelectionScreen**: Choose Worker or Homeowner role
4. **WorkerRegistrationScreen**: Create worker profile
5. **WorkerHomeScreen**: Worker dashboard with availability toggle
6. **UploadGalleryScreen**: Upload work photos
7. **HomeownerSearchScreen**: Search for workers
8. **GenAISearchScreen**: AI-powered worker search using Gemini
9. **WorkerListScreen**: Display search results
10. **WorkerDetailScreen**: View worker details and send inquiries
11. **RatingScreen**: Rate and review workers

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 17
- Android SDK 36
- Firebase account
- Cloudinary account (for image storage)
- Google AI API key (for Gemini integration)

### Firebase Setup (How it is done)

1. **Create Firebase Project**
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Create a new project

2. **Add Android App**
   - Package name: `com.example.mindmatrixnammakelsa`
   - Download `google-services.json`
   - Place it in `app/` directory

3. **Enable Services**
   - Authentication: Enable Email/Password and Google Sign-In
   - Firestore: Create database

4. **Cloudinary Setup**
   - Create a Cloudinary account at [cloudinary.com](https://cloudinary.com)
   - Create an unsigned upload preset
   - Set environment variables:
     - `CLOUDINARY_CLOUD_NAME`: Your Cloudinary cloud name
     - `CLOUDINARY_UPLOAD_PRESET`: Your upload preset name
   - See [CLOUDINARY_SETUP.md](CLOUDINARY_SETUP.md) for detailed instructions

5. **Google AI Setup**
   - Get API key from [Google AI Studio](https://aistudio.google.com/)
   - Add the API key to your project configuration

6. **Get SHA-1 Fingerprint**
   ```bash
   keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
   ```
   - Add SHA-1 to Firebase Console → Project Settings → Your Apps

### Build Configuration

The project uses:
- `compileSdk = 36`
- `minSdk = 24`
- `targetSdk = 36`

### Dependencies

Key dependencies include:
- Jetpack Compose BOM
- Firebase BOM (Auth, Firestore)
- Cloudinary Android SDK (Image storage)
- Hilt for dependency injection
- Coil for image loading
- Navigation Compose
- Material 3
- Google AI Client (Gemini)
- Android Credentials API (Google Sign-In)
- Accompanist Permissions

## Running the App

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle files
4. Place `google-services.json` in `app/` directory
5. Run on emulator or physical device

## Authentication Flow

```
Splash Screen
    ↓
    ├─ Authenticated → Check Onboarding
    │                   ↓
    │                   ├─ Onboarded → Navigate to appropriate home
    │                   └─ Not Onboarded → Role Selection
    │
    └─ Not Authenticated → Login Screen
                            ↓
                            Role Selection
```

## Data Models

### User
- `uid`: Unique identifier
- `role`: UserRole (WORKER, HOMEOWNER, NONE)
- `isOnboarded`: Boolean

### Worker
- `uid`: User ID
- `name`: Full name
- `skills`: List of skills
- `dailyRate`: Daily rate in INR
- `locality`: Location
- `geoPoint`: Geographic coordinates
- `phoneNumber`: Contact number
- `photoUrl`: Profile photo URL
- `galleryUrls`: List of work photo URLs
- `isAvailable`: Availability status

### Rating
- `ratingId`: Unique identifier
- `workerUid`: Worker being rated
- `homeownerUid`: Homeowner providing rating
- `rating`: Star rating (1-5)
- `review`: Text review
- `timestamp`: Rating date

## App Permissions

The app requires the following permissions:
- `INTERNET` - Network access for Firebase and API calls
- `CAMERA` - For capturing profile and work photos
- `READ_MEDIA_IMAGES` / `READ_EXTERNAL_STORAGE` - For image selection
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` - For location-based worker search
- `CALL_PHONE` - For contacting workers directly
- `RECORD_AUDIO` - For voice features

## Available Skills

Plumber, Electrician, Carpenter, Painter, Mason, Cleaner, Gardener, Driver, Cook, Security Guard, Tailor, Mechanic, Homemaker

