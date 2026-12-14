# DayGuide — Android Application

DayGuide is an Android application developed as a Higher Diploma final-year project at HKU SPACE. It brings together weather, transport, timetable and notification features to help users plan their day in Hong Kong.

**Role:** Lead Developer  
**Author:** Law Tsun Kok  
**Project period:** October 2025 – April 2026

## Features

- Real-time weather information and forecasts
- Live traffic-flow visualisation and route recommendations
- KMB bus route search and estimated time of arrival (ETA) information
- Personal timetable and calendar management
- Smart notifications and scheduled reminders
- User profile, feedback and privacy-related screens
- High-fidelity UI/UX designed in Figma

## Tech Stack

- **Language:** Java
- **Platform:** Android Studio, Android SDK
- **Architecture and UI:** AndroidX, Material Components, View Binding, Fragments and ViewPager
- **Local data:** Room database
- **Networking and data:** OkHttp, Gson, REST APIs
- **Map interface:** HTML, CSS and JavaScript in an Android WebView
- **Design:** Figma
- **Version control:** Git

## APIs and Data Sources

- Hong Kong Observatory (HKO)
- OpenWeatherMap
- TomTom Maps and Traffic APIs
- DATA.GOV.HK
- KMB bus data / ETA API

## Getting Started

1. Clone this repository and open the project in Android Studio.
2. Obtain your own API keys from OpenWeatherMap and TomTom.
3. Replace the placeholders below with your own keys:
   - `YOUR_OPENWEATHERMAP_API_KEY` in `HomeFragment.java`
   - `YOUR_TOMTOM_API_KEY` in `app/src/main/assets/map.html`
4. Sync Gradle and run the app on an Android emulator or device (minimum SDK 26).

> API keys have intentionally been removed from this public repository. Never commit real API keys, passwords or other secrets to GitHub.

## Project Highlights

- Led project architecture and development planning using Gantt charts
- Integrated multiple third-party APIs into a single user experience
- Combined native Android screens with a WebView-based map interface
- Implemented local persistence with Room for timetable and event data
- Designed the interface in Figma before implementation

## Notes

This repository is a portfolio version of an academic final-year project. Some features may require valid third-party API keys and network access to display live data.
