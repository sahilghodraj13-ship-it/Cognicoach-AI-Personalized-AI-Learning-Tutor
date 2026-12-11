# CogniCoach — AI Personalized Learning Coach (Android)

[![Download Latest APK](https://img.shields.io/badge/Download-CogniCoach%20APK-2563EB?style=for-the-badge&logo=android)](https://github.com/sahilghodraj13-ship-it/Cognicoach-AI-Personalized-AI-Learning-Tutor/releases/latest/download/CogniCoach-debug.apk)

CogniCoach is an adaptive Android learning coach built with Kotlin and Jetpack Compose for Grades 9–12 Science students (starting with Maharashtra State Board MSBSHSE and extensible to other curricula, subjects, languages, and regions).

## Download Android APK

Tap the blue button above or open **[Releases](https://github.com/sahilghodraj13-ship-it/Cognicoach-AI-Personalized-AI-Learning-Tutor/releases/latest)** (built automatically via [GitHub Actions](https://github.com/sahilghodraj13-ship-it/Cognicoach-AI-Personalized-AI-Learning-Tutor/actions) — no Google Play fee required).

1. Download `CogniCoach-debug.apk` on your Android phone.
2. Tap the file and allow **Install unknown apps** if prompted.
3. Open **CogniCoach** and choose Demo Mode or add your own Gemini API key in **Settings**.

> **Note:** This repository contains the native Android app (`.apk`). It does not include a browser-hosted web app; a web version requires a separate web project (e.g., React/PWA).

## Key Features

- **Adaptive Tutoring Cycle:** `DIAGNOSE → EXPLAIN → PRACTICE → EVALUATE → ADAPT → REVISE`
- **Multilingual & Regional Support:** Speak and learn in regional Indian and international languages based on your state or country.
- **Interactive Visual Diagrams:** Topic-specific science diagrams inside both lessons and AI Tutor replies.
- **Voice Typing & Spoken Replies:** Hands-free speech-to-text input (live Voice Typing or audio recording) and automatic spoken tutor responses.
- **Mistake Memory & Smart Revision:** Tracks recurring misconceptions and schedules spaced-repetition reviews (SM-2).
- **12 Complete Screens:** Onboarding, Profile Setup, Curriculum Selection, Home Dashboard, AI Tutor Chat, Learning Diagnosis, Interactive Lessons, Practice Quiz, Mistake Analysis, Revision Centre, Progress Analytics, and Settings.

## Tech Stack

- Kotlin + Jetpack Compose (Material 3)
- Room Database + DataStore Preferences
- Retrofit + OkHttp + Moshi (Gemini API with offline/Demo fallback)
- Android `SpeechRecognizer`, `AudioRecord`, and `TextToSpeech`
