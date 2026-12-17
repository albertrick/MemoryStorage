# RAM-ly (MemoryStorage)

**RAM-ly** is an Android application (written in Java) for cataloging and managing a personal inventory of computer RAM modules (memory sticks). It combines cloud-synced storage via Firebase with AI-powered photo recognition using Google Gemini to automatically extract technical specifications from photos of RAM sticks.

---

## Features

- **User Authentication (`LoginActivity`)**
  - Register and sign in with Email & Password using Firebase Authentication.
  - Supports a **"Stay connected"** option to keep users logged in across sessions.
  - Each user has an isolated inventory tied to their account, with user profiles stored in Firebase Realtime Database (`MemSticks/Users/{uid}`).
- **Real-Time Inventory Management (`MainFragment`)**
  - View all saved RAM sticks synced in real time from Cloud Firestore (`users/{uid}/inventory`).
  - Quickly filter the list by Form Factor (`DIMM`, `SO-DIMM`).
  - Edit or delete existing memory sticks directly from the list.
- **Add / Edit Memory Sticks + AI Recognition (`AddNewFragment`)**
  - Manually enter or update specifications:
    - **Form Factor:** `DIMM`, `SO-DIMM`
    - **Capacity:** `256MB` – `64GB`
    - **Generation:** `SDRAM`, `DDR`, `DDR2`, `DDR3`, `DDR3L`, `DDR4`, `DDR5`
    - **Speed:** `66MHz` – `6000MHz`
    - **Manufacturer** & **Serial Number**
  - **AI Photo Scanning:** Capture up to two photos (front and back) of a RAM stick and send them to **Gemini (`gemini-2.5-flash`)** to automatically detect and pre-fill the module's specifications.
- **Statistics & Multi-Criteria Filtering (`StatsFragment`)**
  - Filter your inventory simultaneously by Form Factor, Capacity, Generation, and Speed.
  - Displays a live count of matching modules along with the filtered list.
- **Swipeable Navigation (`MainActivity` & `MasterActivity`)**
  - Smooth navigation across **Stats**, **Inventory**, and **Add New** tabs using `ViewPager2` and `BottomNavigationView`.
  - Options menu to disconnect (sign out) or exit the app.

---

## Tech Stack

- **Language:** Java (Java 11 compatibility)
- **Android SDK:** `minSdk 24`, `targetSdk 35`, `compileSdk 35`
- **Backend & Auth:** Firebase Authentication, Cloud Firestore, Firebase Realtime Database
- **AI Integration:** Google Generative AI SDK (`com.google.ai.client.generativeai:generativeai:0.9.0`, model `gemini-2.5-flash`)

---

## Adding `google-services.json` (Firebase Setup)

This project requires a valid Firebase configuration file (`google-services.json`) to build and connect to Firebase services. The Google Services Gradle plugin (`com.google.gms.google-services`) is already configured in `build.gradle` and `app/build.gradle`.

### 1. Create a Firebase Project & Enable Required Services

1. Open the [Firebase Console](https://console.firebase.google.com/) and create a new project (or select an existing one).
2. Enable the services used by the app before downloading `google-services.json`:
   - **Authentication:** Go to **Build → Authentication → Get started**, then enable the **Email/Password** sign-in provider. *(If you re-enable Google Sign-In in `LoginActivity`, also enable the **Google** sign-in provider and add your app's SHA-1 fingerprint.)*
   - **Cloud Firestore:** Go to **Build → Firestore Database → Create database** (used for storing each user's RAM inventory under `users/{uid}/inventory`).
   - **Realtime Database:** Go to **Build → Realtime Database → Create Database** (used for storing user profiles under `MemSticks/Users/{uid}`).

> **Tip:** Create the Realtime Database *before* downloading `google-services.json` so the file automatically includes your `firebase_url`. If you enable it afterward, re-download `google-services.json` and replace the old copy.

### 2. Register the Android App

1. In the Firebase Console, open **Project Overview** and click **Add app → Android** (or go to **Project Settings → Your apps → Add app**).
2. Enter the exact Android package name configured in `app/build.gradle`:
   ```text
   com.example.memorystorage
   ```
3. *(Optional)* Enter an app nickname (e.g., `RAM-ly`) and your debug SHA-1 signing certificate if you plan to use Google Sign-In.
4. Click **Register app**.

### 3. Download and Place `google-services.json`

1. Click **Download google-services.json** (you can also download it anytime from **Project Settings → General → Your apps**).
2. Place the downloaded file inside the **`app/`** module directory (not the repository root):
   ```text
   MemoryStorage/
   ├── build.gradle
   ├── settings.gradle
   └── app/
       ├── build.gradle
       ├── google-services.json   <-- Place the file here
       └── src/
   ```
   In Android Studio, switch the Project panel from **Android** view to **Project** view and copy or drag `google-services.json` directly into the `app/` folder.

### 4. Sync and Run

1. In Android Studio, click **File → Sync Project with Gradle Files** (or click the **Sync Now** banner).
2. Build and run the project on an emulator or physical Android device.

---

## Configuring the Gemini API Key (For AI Photo Scanning)

To use the AI-powered RAM photo recognition feature in `AddNewFragment`, add your Gemini API key to the project's `local.properties` file (which is excluded from Git):

1. Obtain an API key from [Google AI Studio](https://aistudio.google.com/).
2. Open (or create) `local.properties` in the project root directory and add:
   ```properties
   api.key=YOUR_GEMINI_API_KEY
   ```
3. Sync Gradle so `BuildConfig.Gemini_API_Key` is regenerated with your key.

---

## Project Structure

```text
app/src/main/java/com/example/memorystorage/
├── Activities/   # LoginActivity, MainActivity
├── Adapters/     # MemoryStickAdapter (RecyclerView adapter with edit/delete actions)
├── Enums/        # FormFactor, MemoryCapacity, MemoryGeneration, MemorySpeed
├── Fragments/    # MainFragment, AddNewFragment, StatsFragment
├── Models/       # MasterActivity, MemoryStick, User
└── Network/      # FBRef (Firebase references), GeminiManager, GeminiCallback, Prompts
```
