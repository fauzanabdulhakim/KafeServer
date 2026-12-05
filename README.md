# KafeServer — Merchant Admin & Kitchen Display System (Android)

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android SDK](https://img.shields.io/badge/Android%20SDK-23%E2%80%9334-3DDC84?logo=android&logoColor=white)](https://developer.android.com/)
[![Firebase](https://img.shields.io/badge/Firebase%20BoM-33.1.2-FFCA28?logo=firebase&logoColor=black)](https://firebase.google.com/)
[![Version](https://img.shields.io/badge/Version-2.0.0-0A7EA4)](app/build.gradle)
[![Android CI](https://github.com/fauzanabdulhakim/KafeServer/actions/workflows/android-ci.yml/badge.svg)](https://github.com/fauzanabdulhakim/KafeServer/actions/workflows/android-ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A **100% Kotlin** native Android application (`versionName 2.0.0`, `versionCode 2`) for cafe **merchants, cashiers, and kitchen operations (Kitchen Display System / KDS)**, built as the official operational companion to the [**Kafe**](https://github.com/fauzanabdulhakim/Kafe) customer app.

> **Architecture Note**: Despite its name, `KafeServer` is **not** a backend HTTP/REST API service. It is a merchant-side Android mobile/tablet client connected directly to **Firebase Authentication**, **Firebase Realtime Database**, and **Firebase Cloud Storage**.

---

## Key Features

- **Staff Authentication & Activation**: Phone OTP authentication via **FirebaseUI Phone Auth** with staff authorization lookup on `Server/{uid}`. Newly registered staff accounts default to inactive (`active: false`) until approved in Firebase, and sessions are fully cleared via `ServerSessionManager.clearSession()` on sign-out.
- **Real-time Kitchen Display System (KDS)**:
  - Live `Firebase Realtime Database` order streaming powered by **Kotlin Coroutines & `StateFlow`** (`OrderKotlinViewModel`).
  - Adaptive layouts: **1-column** list on phones and a **2-column KDS grid + summary header** on tablets (`layout-sw600dp`).
  - Interactive status filter chips (`All`, `Placed`, `Shipping`/`Preparing`, `Shipped`) with dedicated `FilterOrdersByStatusUseCase.STATUS_ALL` separated from `OrderStatusMapper.STATUS_CANCELLED (-1)`.
  - One-tap status progression (`Placed -> Shipping -> Shipped` or `Cancelled`) with automatic lock on terminal states (`Shipped`/`Cancelled`).
- **Category & Menu Management**:
  - Update category names and upload cover images to Firebase Cloud Storage (`images/{uuid}`) with lifecycle null-safety and automatic `imageUri` reset.
  - Local menu search, domain-validated food updates (`ValidateFoodInputUseCase`), and menu item deletion.
  - **Real-time Inventory Control (86-ing)**: Toggle `isAvailable` (`@PropertyName("available")`) to mark out-of-stock items (`[HABIS] / Out of Stock`) immediately reflected in the `Kafe` customer app.
- **Size & Add-on Editor**: Dedicated `SizeAddonEditActivity` to add, edit, and remove menu sizes and add-ons with unsaved-changes confirmation and `bindingAdapterPosition`-safe RecyclerView adapters.
- **Refund Resolution Panel**: Real-time monitoring of customer refund requests (`RequestRefund`), sorted newest-first, with **Approve** (`APPROVED`) and **Reject** (`REJECTED`) actions on a PCI DSS-friendly data model free of raw card fields.

---

## Architecture & Integration with `Kafe`

The KDS module (`Order`) implements **MVVM + `StateFlow` + Domain UseCases** (`OrderKotlinViewModel`, `FilterOrdersByStatusUseCase`, `OrderStatusMapper`, `UiState`), while catalog and refund modules combine ViewModel, ViewBinding, EventBus, and Firebase SDKs. All boolean Firebase properties (`isActive`, `isAvailable`, `isCod`, `isDone`) use explicit `@get:PropertyName` and `@set:PropertyName` annotations to guarantee schema consistency across `Kafe` and `KafeServer`.

```mermaid
flowchart LR
    subgraph AdminApp["KafeServer (Android - Admin & KDS Tablet)"]
        OrderUI["OrderFragment (KDS 1-col / sw600dp 2-col)"]
        OrderVM["OrderKotlinViewModel (StateFlow)"]
        Domain["Domain Layer (UseCases & OrderStatusMapper)"]
        CatalogUI["Category, FoodList, SizeAddon & Refund UI"]
    end

    subgraph Firebase["Firebase Backend-as-a-Service"]
        Auth["Firebase Phone Auth"]
        RTDB[("Firebase Realtime Database + database.rules.json")]
        Storage[("Firebase Cloud Storage + storage.rules")]
    end

    CustomerApp["Kafe (Android - Customer)"]

    OrderUI --> OrderVM --> Domain
    OrderVM --> RTDB
    CatalogUI --> RTDB
    CatalogUI --> Storage
    AdminApp --> Auth
    CustomerApp <--> RTDB
```

### Managed Firebase Realtime Database Nodes

| RTDB Node | Operations in `KafeServer` | Relationship with `Kafe` |
|---|---|---|
| `Server/{uid}` | Read and register staff accounts (`active`) | `KafeServer` only |
| `Category/{menu_id}` | Read and update categories, `foods`, `size`, `addon`, and `available` stock | Read by `Kafe` for catalog & stock checks |
| `Order/{orderKey}` | Stream live orders and update `orderStatus` (`0`, `1`, `2`, `-1`), `cod` | Created and tracked live by `Kafe` |
| `RequestRefund/{orderNumber}` | Stream refund requests and update `status` (`APPROVED`/`REJECTED`, `done = true`) | Submitted by `Kafe` on non-COD cancellation |

---

## Tech Stack

| Category | Technology & Version |
|---|---|
| **Language** | Kotlin `2.2.10` (100% Kotlin) |
| **App Version** | `versionCode 2`, `versionName "2.0.0"` (`android:allowBackup="false"`) |
| **SDK & Build** | Android SDK `compileSdk/targetSdk 34`, `minSdk 23`, JDK 17, AGP `9.5.1`, Gradle `9.6.0` |
| **UI, Font & Navigation** | XML Views, ViewBinding, Material Components `1.12.0`, Navigation Component `2.7.7`, `sw600dp` tablet layouts, Glide `4.16.0`, **Poppins Medium** font (SIL OFL 1.1) |
| **State & Concurrency** | AndroidX Lifecycle `2.8.3` (`ViewModel`, `LiveData`), Kotlin Coroutines & `StateFlow` `1.8.1`, EventBus `3.3.1` |
| **Backend & Security** | Firebase BoM `33.1.2` (`auth`, `database`, `storage`), FirebaseUI Auth `8.0.2`, reference rules [firebase/database.rules.json](firebase/database.rules.json) & [firebase/storage.rules](firebase/storage.rules) |
| **Testing & CI** | JUnit `4.13.2`, `kotlinx-coroutines-test` `1.8.1` (32 JVM unit tests), GitHub Actions CI |

---

## Prerequisites

- **JDK 17** (Eclipse Temurin / OpenJDK 17 / JetBrains Runtime 17)
- Latest **Android Studio** compatible with AGP `9.5.1` and Gradle `9.6.0`
- **Android SDK Platform 34** and Build Tools `34.0.0`
- Android device or emulator running **API 23+** (a `sw600dp` tablet emulator is recommended to preview the 2-column KDS layout)
- The same **Firebase** project used by the `Kafe` customer app, with **Authentication (Phone)**, **Realtime Database**, and **Cloud Storage** enabled

---

## Installation & Configuration

1. **Clone the repository**
   ```bash
   git clone https://github.com/fauzanabdulhakim/KafeServer.git
   cd KafeServer
   ```

2. **Configure Firebase (`google-services.json`)**
   - The bundled `app/google-services.json` is a **mock configuration** (`kafe-mock-app`) so unit tests and CI builds run safely without live credentials.
   - Download your real `google-services.json` from Firebase Console for package `com.fauzan.kafeserver` (see `app/google-services.json.example`) and replace `app/google-services.json` locally. Never commit live credentials to a public repository.

3. **Deploy Firebase Security Rules & Activate Staff Accounts**
   - Enable the **Phone** sign-in provider in Firebase Authentication.
   - Apply [firebase/database.rules.json](firebase/database.rules.json) to Firebase Realtime Database and [firebase/storage.rules](firebase/storage.rules) to Firebase Cloud Storage:
     - The RTDB rules restrict merchant write access to UIDs where `root.child('Server').child(auth.uid).child('active').val() === true` and prevent clients from self-activating staff accounts.
     - For Storage rules, synchronize a Firebase Auth custom claim (`staffActive = true`) via Cloud Functions / Admin SDK when approving staff.
   - Launch the app, complete phone sign-in and staff registration, then set `Server/{uid}/active` to `true` in Firebase Console to grant access to `HomeActivity`.

---

## Running Tests & Builds

```bash
# Run all 32 JVM unit tests (use gradlew.bat on Windows)
./gradlew testDebugUnitTest

# Build Debug APK
./gradlew assembleDebug
```

---

## Known Limitations

1. **Create Category / Create Food UI**: The UI currently supports updating categories, updating/deleting/86-ing food items, and full CRUD for sizes and add-ons; dedicated UI flows for creating brand-new categories or menu items are not yet implemented.
2. **Automatic Refund-to-Order Sync**: Approving a refund in `RefundFragment` updates `RequestRefund/{orderNumber}` (`status` & `done = true`) and does not automatically modify the corresponding node under `Order`.

---

## Related Repository

- [**Kafe**](https://github.com/fauzanabdulhakim/Kafe) — Customer-facing Android application connected to the same Firebase ecosystem.

---

## License

- The source code in this repository is licensed under the **MIT License** — see [LICENSE](LICENSE) for details.
- **Poppins Medium** (`app/src/main/res/font/poppins_medium.ttf`) is licensed under the **SIL Open Font License 1.1** — see [FONT_LICENSE.txt](FONT_LICENSE.txt).
