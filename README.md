# GameScout 🎮

[![Android Version](https://img.shields.io/badge/Android-5.0%2B-green.svg)](https://developer.android.com)
[![Java](https://img.shields.io/badge/Language-Java-orange.svg)](https://www.java.com/)
[![Firebase](https://img.shields.io/badge/Backend-Firebase-yellow.svg)](https://firebase.google.com/)

**GameScout** is a robust and user-friendly Android application designed for passionate gamers. It serves as a central hub to discover new titles, track favorites, and stay updated on the latest games across all platforms.

---

## 📸 Screenshots

| Home Screen | Game Details | Favorites |
| :---: | :---: | :---: |
| ![Home](https://via.placeholder.com/200x400?text=Home+Screen) | ![Details](https://via.placeholder.com/200x400?text=Game+Details) | ![Favorites](https://via.placeholder.com/200x400?text=Favorites) |

---

## ✨ Key Features

### 🔍 Smart Discovery
- **Explore:** Browse an extensive database of free-to-play games.
- **Filter & Search:** Find exactly what you want using advanced filters for categories (Shooter, MMO, RPG, etc.) and platforms (PC, Web).
- **Search:** Instant search functionality to find specific titles.

### 📋 Detailed Insights
- **Game Info:** Comprehensive details including description, developer, publisher, and release date.
- **Platform Specs:** View requirements and supported platforms.
- **User Reviews:** Read and contribute reviews to help the community.

### 💖 Personal Experience
- **Favorites System:** Save games to your personal library. Synced in real-time with **Google Cloud Firestore**.
- **Smart Recommendations:** Get personalized game suggestions based on your interests.
- **User Profiles:** Manage your account and see your gaming stats.

### 🔒 Secure Access
- **Firebase Authentication:** Secure sign-up and login with email/password.
- **Guest Mode:** Browse games even without an account.

---

## 🛠️ Technical Stack

- **UI/UX:**
  - Material Design 3 (M3) components.
  - ViewBinding for type-safe view interaction.
  - Fragments & Navigation Component for fluid transitions.
- **Networking:**
  - **Retrofit 2:** Type-safe HTTP client for Android.
  - **Gson:** JSON serialization/deserialization.
  - **Glide:** Efficient image loading and caching.
- **Backend:**
  - **Firebase Auth:** Secure user management.
  - **Cloud Firestore:** Real-time NoSQL database for user favorites and reviews.
- **Architecture:**
  - Modular design following **Separation of Concerns**.
  - Custom Adapters for optimized RecyclerView performance.

---

## 🔌 API Reference

GameScout leverages the [FreeToGame API](https://www.freetogame.com/api-doc) to provide up-to-date gaming data.
- `GET /games`: Fetch the full list of games.
- `GET /game?id={id}`: Get detailed information for a specific game.

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Ladybug or newer.
- JDK 11 or higher.
- A Firebase project (for Auth and Firestore).

### Installation
1. Clone the repo:
   ```bash
   git clone https://github.com/dudilevy25/GameScout.git
   ```
2. Setup Firebase:
   - Go to [Firebase Console](https://console.firebase.google.com/).
   - Create a new project and add an Android app.
   - Download `google-services.json` and place it in the `app/` directory.
   - Enable **Authentication** (Email/Password) and **Firestore**.
3. Build and Run:
   - Sync the project with Gradle files.
   - Run on an emulator or physical device.

---

## 🗺️ Roadmap

- [ ] **Dark Mode Support:** Full system-wide dark theme.
- [ ] **Push Notifications:** Alerts for new game releases.
- [ ] **Social Sharing:** Share favorite games with friends.
- [ ] **Offline Mode:** Basic browsing of cached game data.

---

## 🤝 Contributing

Contributions are welcome! If you have suggestions or bug reports, please open an issue or submit a pull request.

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📄 License

Distributed under the MIT License. See `LICENSE` for more information.

## 📧 Contact

Dudi Levy - [@dudilevy25](https://github.com/dudilevy25)

Project Link: [https://github.com/dudilevy25/GameScout](https://github.com/dudilevy25/GameScout)
