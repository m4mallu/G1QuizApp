<p align="center"><img src="icon.svg" width="128" alt="G1 Quiz icon"></p>
<h1 align="center">G1 Quiz App</h1>
<p align="center"><b>Ontario G1 Driving Knowledge Test Practice</b><br>Learn • Practice • Improve</p>
<p align="center">
<img src="https://img.shields.io/badge/Version-2.0-blue" alt="Version 2.0">
<img src="https://img.shields.io/badge/Kotlin-Android-7F52FF" alt="Kotlin Android">
<img src="https://img.shields.io/badge/Questions-133-blue" alt="133 questions">
<img src="https://img.shields.io/badge/Mode-Offline-green" alt="Offline">
</p>
<p align="center"><a href="https://raw.githubusercontent.com/m4mallu/G1QuizApp/master/G1Quiz.apk"><img src="https://img.shields.io/badge/Download-APK-brightgreen?style=for-the-badge&amp;logo=android" alt="Download APK"></a></p>
<p align="center">Free • Android 7.0+ • No registration required</p>

## About
G1 Quiz App is an independent offline Android application for Ontario driving knowledge test practice.

## Features
- 133 road-sign and driving-rule questions.
- Modern Material 3 interface and scalable vector illustrations.
- Randomized questions and answer options (except order-dependent options).
- Practice sessions of 10, 20, 40 or all questions.
- Immediate answer feedback, bookmarks and mistake review.
- Saved quiz progress, results and performance statistics.
- Light, dark and system appearance modes.
- Offline quiz operation.

## What's new in 2.0
| Component | Improvement |
|---|---|
| UI | Redesigned practice and result screens |
| Question bank | 43 flagged records revised |
| Illustrations | 133 VectorDrawable resources |
| Launcher icon | Canadian maple leaf, G1 and steering wheel |
| Resources | Legacy question PNGs removed |

## Download and installation
Download [G1Quiz.apk](https://raw.githubusercontent.com/m4mallu/G1QuizApp/master/G1Quiz.apk), open it on your Android device and allow installation from that source if prompted. An existing installation may require the same signing key to update.

**APK note:** The included APK is the developer-supplied tested build generated before the final launcher icon update. Rebuild and replace it to distribute the new icon. The source includes the new icon.

## Technical specifications
| Component | Details |
|---|---|
| Language | Kotlin |
| UI | Material 3 |
| Minimum SDK | 24 (Android 7.0) |
| Compile / target SDK | 34 |
| JDK | 17 |
| Gradle | 8.1.1 |
| Database | Local JSON |
| Artwork | Android VectorDrawable |

## Build from source
```bash
git clone https://github.com/m4mallu/G1QuizApp.git
cd G1QuizApp
chmod +x gradlew
./gradlew --setup-only
./gradlew assembleDebug
```
Open the folder in Android Studio with JDK 17 and Android SDK 34. Gradle initialization requires internet access and curl on Linux.

## Project structure
```text
G1QuizApp/
├── app/
│   ├── src/main/
│   │   ├── assets/questions.json
│   │   ├── java/com/g1quiz/app/
│   │   ├── res/
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── gradle/
├── gradlew
├── gradlew.bat
├── gradle.properties
├── build.gradle
├── settings.gradle
├── icon.svg
├── G1Quiz.apk
└── README.md
```

## Disclaimer
This independent educational project is not affiliated with the Ontario Ministry of Transportation. Consult the [Official Ontario Driver's Handbook](https://www.ontario.ca/document/official-mto-drivers-handbook) for current rules and regulations.

## Developer
**Renjith Rajan (M4Mallu)** — [GitHub](https://github.com/m4mallu) | [Telegram](https://t.me/Alienprojectsofficial)

Made with Kotlin for Ontario learners 🇨🇦. If you find this useful, consider starring the repository.
