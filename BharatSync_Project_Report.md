---
pdf_options:
  format: A4
  margin: 25mm 20mm 25mm 20mm
  printBackground: true
  displayHeaderFooter: true
  headerTemplate: "<div style='font-size:9px;width:100%;padding:0 20mm;color:#888;font-family:Georgia,serif;display:flex;justify-content:space-between;'><span>BharatSync — Project Report</span><span>CSE225 | Spring 2025</span></div>"
  footerTemplate: "<div style='font-size:9px;width:100%;text-align:center;color:#888;font-family:Georgia,serif;'>Page <span class='pageNumber'></span> of <span class='totalPages'></span></div>"
---

<div class="cover">

<div style="font-size:40px;margin-bottom:8px;">🇮🇳</div>

<span class="cover-title">BharatSync</span>
<span class="cover-subtitle">Project Report</span>

<br/><br/>

**Course Code:** CSE225

**Course Title:** Developing Android Apps

---

**Submitted By:**

Name: **K. Shyam Charan Reddy**

Registration No.: **12322637**

---

**Submitted To:**

**Dr. Anuj Sharma**

*School of Computer Science & Engineering*

**LOVELY PROFESSIONAL UNIVERSITY**

Punjab, India — Spring 2025

</div>

---

## DECLARATION

I, **K. Shyam Charan Reddy**, a student of Bachelor of Technology under CSE discipline at Lovely Professional University, Punjab, hereby declare that all the information furnished in this project report is based on my own work and is genuine. The project **BharatSync** has been developed by me as part of the coursework for CSE225 — Developing Android Apps.

**Your Name:** K. Shyam Charan Reddy

**Registration Number:** 12322637

---

## Table of Contents

1. Project Description
2. Technology Used (Front End / Back End)
3. Screenshots of the Project
4. Conclusion
5. Future Scope
6. GitHub URL Link

---

<div style="page-break-after:always"></div>

## 1. Project Description

### 1.1 Introduction

**BharatSync** is an AI-powered Android application built to promote the *Atmanirbhar Bharat* (Self-Reliant India) and *Vocal for Local* initiatives. It bridges the gap between modern travelers and India's rich, often-overlooked cultural heritage by leveraging Artificial Intelligence, real-time mapping, and gamification.

The application was developed for the **AICTE Student Innovation Challenge** and targets domestic tourists, cultural enthusiasts, and travelers who wish to discover authentic India beyond the mainstream tourist circuit.

### 1.2 Purpose & Motivation

India has thousands of heritage sites, GI-tagged products, and local artisans that remain undiscovered by most travelers. Existing travel applications focus heavily on popular destinations and ignore the grassroots cultural fabric of India. BharatSync was created with a clear mission:

- **Discover** hidden heritage gems not listed on mainstream travel apps.
- **Support** GI-tagged (Geographical Indication) local artisans and Swadeshi products.
- **Engage** users through gamification — the Digital Heritage Passport with badges and points.
- **Plan** personalized AI-generated travel itineraries focused on authentic local experiences.

### 1.3 Scope of the Project

BharatSync covers the following functional domains:

| Domain | Description |
|---|---|
| **User Authentication** | Secure login/registration via Firebase Authentication |
| **Hidden Gems Map** | Real-time map of 15+ curated heritage sites + OpenStreetMap live data |
| **AI Itinerary Planner** | Groq-powered (Llama 3.3-70B) personalized travel planning |
| **GI Tag Scanner** | ML Kit-based QR/barcode scanner for local handicrafts |
| **Heritage Passport** | Gamified progress system — points, badges, visit tracking |
| **Cultural Calendar** | Pan-India festival directory with one-tap itinerary generation |
| **Explore Screen** | Curated discovery feed of local spots and cultural events |

### 1.4 Target Users

- **Primary:** Domestic tourists aged 18–45 interested in experiencing authentic, non-mainstream Indian culture.
- **Secondary:** International travelers seeking unique cultural immersion experiences.
- **Tertiary:** Local artisans and small heritage tourism operators who benefit from increased visibility.

---

<div style="page-break-after:always"></div>

## 2. Technology Used

### 2.1 Front End (Android UI)

The entire UI is built using **Jetpack Compose** — Google's modern, declarative UI toolkit for Android. All screens are written in Kotlin and follow Material Design 3 principles.

| Technology | Version / Details | Purpose |
|---|---|---|
| **Jetpack Compose** | BOM 2024.x | Declarative Android UI framework |
| **Material Design 3** | Compose Material3 | Component library & theming system |
| **Kotlin** | 1.9+ | Primary programming language |
| **Jetpack Navigation** | 2.7.7 | Type-safe screen navigation with deep links |
| **CameraX** | 1.3.x | Camera integration for the Scanner screen |
| **OSMDroid** | Latest | Free OpenStreetMap tile rendering (no billing) |

#### UI Screens

1. **Login / Register Screen** — Firebase email/password authentication with animated transitions
2. **Home Screen** — Dashboard with "Gem of the Day," quick navigation tiles, and heritage stats
3. **Map Screen** — Interactive OSMDroid map with 15 seeded heritage site markers + live OSM fetch
4. **Itinerary Screen** — AI chat-style interface for generating multi-day travel plans
5. **Scanner Screen** — CameraX viewfinder + ML Kit barcode detection overlay
6. **Explore Screen** — Scrollable discovery feed of cultural sites
7. **Cultural Calendar Screen** — Filterable list of India's major festivals
8. **Heritage Passport Screen** — User's gamified progress: badges, points, visit counts

### 2.2 Back End & Services

| Technology | Role |
|---|---|
| **Firebase Authentication** | User sign-in, registration, and session management |
| **Room Database (SQLite)** | Local offline persistence for heritage sites and user passport |
| **Retrofit 2** | HTTP client for REST API communication |
| **Groq API (Llama 3.3-70B)** | LLM inference for AI itinerary generation |
| **Overpass API (OpenStreetMap)** | Free, no-key heritage site data across India |
| **BharatSync Internal API** | Backend at `api.bharatsync.com` for additional features |

### 2.3 AI & Machine Learning

| Component | Technology | Details |
|---|---|---|
| **AI Itinerary Planner** | Groq (Llama 3.3-70B-versatile) | Generates day-by-day itineraries themed around Atmanirbhar Bharat, with local food, hidden gems, GI artisans, and festivals |
| **GI Tag Scanner** | ML Kit Barcode Scanning | Scans QR codes on GI-tagged products in real-time; maps to handicraft database via `GiTagAnalyzer` |
| **Object Detection** | ML Kit Object Detection | Supplementary visual recognition for handicraft items |

### 2.4 Architecture & Design Patterns

BharatSync follows **Clean Architecture** with **MVVM (Model-View-ViewModel)**:

```
UI Layer (Compose Screens)
    │
ViewModel Layer (StateFlow + Hilt)
    │
Repository Layer (Single Source of Truth)
    │
Data Sources (Room DB + Retrofit APIs + Firebase)
```

| Pattern | Tool |
|---|---|
| Dependency Injection | Hilt (Dagger) — `@Module`, `@Singleton`, `@Provides` |
| Reactive State | Kotlin StateFlow & Flow |
| Offline-First | Room with 7-day cache TTL for heritage data |
| Async Handling | Kotlin Coroutines (`Dispatchers.IO`) |

### 2.5 Build & DevOps

| Tool | Purpose |
|---|---|
| Gradle KTS (Kotlin DSL) | Build configuration with version catalog (`libs.versions.toml`) |
| KSP (Kotlin Symbol Processing) | Used by Hilt and Room for compile-time code generation |
| Google Services Plugin | Firebase integration and configuration |
| BuildConfig | Securely injects `GROQ_API_KEY` from `local.properties` at build time |

- **Min SDK:** 26 (Android 8.0) — covers ~95% of active Android devices
- **Target SDK:** 36 (Android 14)
- **Language:** Kotlin (JVM Target 17)

---

<div style="page-break-after:always"></div>

## 3. Screenshots of the Project

> *The following section describes each key screen of the BharatSync application.*

### 3.1 Login & Registration Screen

The login screen features a full-gradient background with saffron and deep blue tones, animated slide-in transitions, and toggles between Login and Register modes. Firebase Authentication handles secure credential management.

**Key elements:**
- Email & password fields with show/hide password toggle
- Register mode with display name input
- Animated error messaging
- Bottom navigation bar appears post-authentication

---

### 3.2 Home Screen — Dashboard

The home screen serves as the central hub. It displays:

- **"Gem of the Day"** — A randomly selected heritage site card with historical significance and a "Plan a Visit" button
- **Quick-action tiles** — Map, Planner, Scanner, Calendar, Explore
- **Heritage Stats** — Visited sites count, scan count, and earned badges

---

### 3.3 Map Screen — Hidden Gems

An interactive OSMDroid map rendering India's heritage gems:

- **15 curated seed sites** pre-loaded (Taj Mahal, Hampi, Ajanta Caves, Qutub Minar, Konark, etc.)
- **Live OpenStreetMap data** fetched via Overpass API using a focused Overpass QL query
- **7-day local cache** using Room Database to support offline access
- Each marker tap shows site name, festival info, and an "Add to Itinerary" shortcut button

---

### 3.4 AI Itinerary Planner

Powered by Groq's Llama 3.3-70B model:

- User inputs **destination, number of days,** and **interests**
- AI generates a detailed multi-day itinerary with Morning / Afternoon / Evening breakdown
- Includes local food recommendations, hidden gem spots, GI artisan visits, and festival alerts
- Pre-filled navigation from Map and Cultural Calendar screens via deep links

---

### 3.5 GI Tag Scanner

- **CameraX** provides real-time camera preview
- **ML Kit Barcode Scanner** (`FORMAT_QR_CODE`) processes each frame
- Decoded QR code value is mapped to the Handicraft database
- Displays product name, GI tag, artisan ID, price, and Swadeshi verification badge

---

### 3.6 Cultural Calendar

A scrollable directory of India's major festivals:

- **Diwali, Holi, Durga Puja, Navratri, Onam, Pongal, Eid, Christmas,** and 15+ more festivals
- Each entry shows festival emoji, month, region, and a short description
- **"Plan a Trip"** button pre-fills the AI Itinerary Planner with the festival's associated location

---

### 3.7 Heritage Passport

A gamified user profile screen:

- **Accumulated Points** — earned by visiting sites and scanning GI tags
- **Unlocked Badges** — e.g., `Taj_Mahal_Explorer`, `Kanjeevaram_Scan`, `Hampi_Pioneer`
- **Visit Count** & **Scan Count** — persisted in Room Database for offline access
- Synced via Firebase Firestore when online

---

<div style="page-break-after:always"></div>

## 4. Conclusion

BharatSync successfully demonstrates how modern Android development technologies can be combined with AI and open-data APIs to build a culturally meaningful, production-grade application. The project achieved all its core objectives:

1. **Cultural Discovery** — Users explore 15+ curated hidden gems on a live map, with real-time OpenStreetMap enrichment, without requiring any paid mapping API.

2. **AI-Powered Planning** — The Groq LLM integration (Llama 3.3-70B) delivers high-quality, Atmanirbhar Bharat-themed travel itineraries at zero cost, replacing expensive proprietary AI services.

3. **GI Tag Ecosystem** — The ML Kit barcode scanner bridges the physical and digital worlds for Swadeshi products, directly supporting local artisan discoverability.

4. **Gamification & Engagement** — The Heritage Passport system (points, badges, visit tracking) creates a compelling loop for repeat engagement, encouraging users to explore more of India's cultural heritage.

5. **Offline-First Architecture** — Room Database with intelligent 7-day cache TTL ensures the app is fully functional without an internet connection — critical for heritage sites in remote India.

The development process reinforced best practices in **Clean Architecture**, **MVVM**, **Dependency Injection with Hilt**, and **reactive programming with Kotlin Coroutines and StateFlow**. The result is a modular, testable, and scalable Android application aligned with India's Digital India and Atmanirbhar Bharat missions.

---

## 5. Future Scope

BharatSync has been designed as a living platform. The following enhancements are planned:

| # | Feature | Description |
|---|---|---|
| 1 | **Community Reviews** | Users post reviews and photos for heritage sites, building a crowdsourced knowledge base |
| 2 | **AR Heritage Tours** | Augmented Reality overlays at heritage sites using ARCore |
| 3 | **Artisan Direct Marketplace** | In-app e-commerce for GI-tagged products, connecting artisans with buyers |
| 4 | **Multilingual Support** | Itineraries in Hindi, Tamil, Telugu, Bengali, and other regional languages |
| 5 | **Offline Map Tiles** | Pre-download OSMDroid tiles for key heritage regions |
| 6 | **Social Sharing** | Share Heritage Passport badges to social platforms for organic growth |
| 7 | **Government Integration** | Sync with ASI (Archaeological Survey of India) official data feeds |
| 8 | **Festival Notifications** | Push notifications for upcoming local festivals based on user's region |
| 9 | **AI Photo Analysis** | ML Kit image labeling to auto-identify heritage sites from user photos |
| 10 | **Wearable Support** | Wear OS companion app to display nearby heritage gems on a smartwatch |

---

## 6. GitHub URL Link

> **Repository:** [https://github.com/shyam-charan/BharatSync](https://github.com/shyam-charan/BharatSync)

*(Link to be updated upon public repository creation)*

---

## References

1. Android Developers Documentation — *Jetpack Compose, CameraX, Room, Navigation* — [https://developer.android.com](https://developer.android.com)
2. Google ML Kit — *Barcode Scanning API* — [https://developers.google.com/ml-kit/vision/barcode-scanning](https://developers.google.com/ml-kit/vision/barcode-scanning)
3. Groq Documentation — *Llama 3.3-70B API* — [https://console.groq.com/docs](https://console.groq.com/docs)
4. OpenStreetMap Overpass API — [https://overpass-api.de](https://overpass-api.de)
5. OSMDroid — *Android Maps Library* — [https://github.com/osmdroid/osmdroid](https://github.com/osmdroid/osmdroid)
6. Firebase Authentication — *Google Firebase Docs* — [https://firebase.google.com/docs/auth](https://firebase.google.com/docs/auth)
7. Dagger Hilt — *Dependency Injection for Android* — [https://dagger.dev/hilt](https://dagger.dev/hilt)
8. AICTE — *Student Innovation Challenge Guidelines* — [https://www.aicte-india.org](https://www.aicte-india.org)

---

*End of Report*

*K. Shyam Charan Reddy | 12322637 | CSE225 | Lovely Professional University | Spring 2025*
