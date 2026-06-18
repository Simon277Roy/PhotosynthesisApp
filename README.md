# Junior Botanist: Photosynthesis App 🌿☀️

An interactive, educational Android application designed to teach primary school students the core concepts of photosynthesis. Built as a university project for FSKTM.

## 🚀 Features

*   **Interactive AR Mini-Game:** Utilizes hardware-accelerated camera feeds and custom touch listeners to let users physically drag and drop elements (like sunlight) onto a target (a leaf) to trigger absorption events.
*   **Knowledge Quiz Module:** A dynamic, multiple-choice quiz system testing the user's knowledge of botany.
*   **Robust Data Management:** 
    *   Built with a local **Room Database** (SQLite) to ensure data persistence and high-score tracking.
    *   Utilizes proper Entity, DAO, and Database architecture.
    *   Safe execution via `ExecutorService` background threading to maintain a smooth UI experience without crashing the main thread.

## 🛠️ Tech Stack

*   **Language:** Java
*   **Environment:** Android Studio
*   **Database:** Room (Android Architecture Components)
*   **UI:** XML Layouts, Hardware Camera overlays

## 📱 How to Run

1. Clone this repository to your local machine.
2. Open the project in **Android Studio**.
3. Allow Gradle to sync the required Room Database dependencies.
4. Build and run on a physical Android device (recommended for the camera features) or an emulator.
