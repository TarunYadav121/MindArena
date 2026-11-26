# 🏆 MindArena — Next-Gen Competitive Knowledge & Quiz Platform

> **Comprehensive Project Specification & Technical Documentation**  
> *Designed for easy presentation (PPT) creation, architectural review, and developer onboarding.*

---

## 📌 Executive Summary

**MindArena** is a native Android application built using **Kotlin** and **Jetpack Compose**. It reimagines the online quiz experience by combining **minimalist editorial aesthetic**, **selective Liquid Glass UI treatment**, and **competitive multiplayer mechanics**. 

Unlike conventional quiz apps that rely on noisy advertisements, hyper-saturated visuals, and sluggish WebViews, MindArena provides a calm, high-legibility interface designed to promote deep focus, daily learning habits, and real-time knowledge competition.

---

## 🎯 1. Project Overview & Primary Objectives

### Project Overview
MindArena serves as a unified digital arena where users can test their knowledge across diverse subjects (*General Knowledge, Science, Technology, Mathematics, History, English, Geography*), track performance metrics over time, participate in live multiplayer rooms, and discover curated daily challenges.

### Core Objectives
1. **Calm Competitiveness**: Balance intense trivia competition with a distraction-free, aesthetically pleasing editorial UI.
2. **Instant Responsiveness**: Deliver 60+ FPS fluid UI animations and instant client-side filtering over datasets without network latency.
3. **Daily Habit Formation**: Engage users through streak tracking, daily challenge numbers (#094), and milestone progress stats.
4. **100% Offline Reliability**: Bundle local design assets (*DM Serif Display* and *DM Sans* typography) to ensure seamless performance regardless of network conditions.

---

## ⚠️ 2. Problem Statement (PS) vs. Our Solution

| Category | Problem Statement (Existing Quiz Platforms) | Our Solution (MindArena) |
| :--- | :--- | :--- |
| **Visual Design** | Chaotic layouts, bright neon colors, excessive ads, and cognitive overload. | **Editorial Aesthetic**: Warm cream background (`#FAF7F2`), terracotta primary (`#D97757`), and dark espresso typography (`#302923`). |
| **User Experience** | Heavy modal popups, generic stock photos, and slow list scrolling. | **Selective Liquid Glass**: Translucent floating navigation bar with soft shadows and delicate highlights. |
| **Interactivity** | Static, repetitive single-player multiple-choice questions. | **Live Arenas & Quick Access**: Instant multiplayer room joining, custom quiz creation, and solo practice modes. |
| **Discovery** | Rigid search bars with slow server-dependent filters. | **Stateful Local Filtering**: Real-time multi-attribute filtering (Difficulty, Question Type, Duration, and Sorting). |
| **Performance** | Reliance on web wrappers (WebViews) or heavy third-party SDKs causing lag and high battery drain. | **100% Native Jetpack Compose**: Built with declarative Compose foundation, minimal memory footprint, and local font bundling. |

---

## 🛠️ 3. Exhaustive Tech Stack & Technical Specifications

### A. Core Development Stack
* **Programming Language**: **Kotlin 2.x** — 100% idiomatic Kotlin, utilizing Coroutines, StateFlow, named arguments, and type-safe data classes.
* **UI Framework**: **Jetpack Compose** — Modern declarative UI framework with Unidirectional Data Flow (UDF).
* **Target SDK**: **Android 16 / API 37** (Compile & Target SDK: 37).
* **Minimum SDK**: **Android 7.0 / API 24** (Compatible with ~98.5% of active Android devices worldwide).
* **Build System**: **Gradle Kotlin DSL (`build.gradle.kts`)** with Version Catalogs.

### B. Android Jetpack Libraries & Dependencies
* **Compose BOM (`androidx.compose:compose-bom`)**: Ensures synchronized, compatible versioning across all Compose artifacts.
* **Compose Material 3 (`androidx.compose.material3`)**: Modern Material 3 UI foundations customized with MindArena design tokens.
* **Extended Material Icons (`androidx.compose.material:material-icons-extended`)**: Vector icon library providing domain-specific icons (*Biotech, Code, Calculate, Language, Map, History, Tune, FlashOn, LocalFireDepartment*).
* **Google Fonts Compose Integration (`androidx.compose.ui:ui-text-google-fonts`)**: Dynamically resolves and caches *DM Serif Display* and *DM Sans* with local cert fallback in `font_certs.xml`.
* **Activity Compose (`androidx.activity:activity-compose`)**: Provides `enableEdgeToEdge()` integration for modern transparent system bar drawing.
* **Core KTX (`androidx.core:core-ktx`)**: Essential Kotlin extensions for system interactions and lifecycle management.

### C. Technical Architecture & Patterns
* **Architecture Pattern**: **Unidirectional Data Flow (UDF) & Component-Driven Architecture**.
* **State Management**: Reactive state holding via `mutableStateOf` and `remember` for instant filter evaluation and screen switching.
* **Edge-to-Edge Drawing**: Inset handling enabling content to flow seamlessly beneath status and navigation bars with transparent window backgrounds.

---

## 🏗️ 4. Detailed Project Architecture & Folder Structure

```
MindArena/
├── app/
│   ├── build.gradle.kts                  # Module-level build configuration & dependencies
│   └── src/main/
│       ├── AndroidManifest.xml           # App manifest configuration
│       ├── java/com/example/mindarena/
│       │   ├── MainActivity.kt           # App entry point with edge-to-edge setup
│       │   └── ui/
│       │       ├── MainContainer.kt      # Top-level scaffold & tab navigation overlay
│       │       ├── components/           # Shared, reusable UI component library
│       │       │   ├── Header.kt         # Unified MindArena header (Logo, Bell, Avatar)
│       │       │   ├── Navigation.kt     # Floating Liquid Glass bottom navigation bar
│       │       │   ├── Badges.kt         # Difficulty badges (Easy, Medium, Hard) & status tags
│       │       │   ├── Buttons.kt        # Terracotta primary action buttons
│       │       │   ├── SearchBar.kt      # Search input field
│       │       │   └── FilterBottomSheet.kt # Interactive modal filter dialog
│       │       ├── home/                 # Home Screen Feature Package
│       │       │   ├── HomeScreen.kt     # Complete Home screen composable
│       │       │   ├── DailyChallengeCard.kt # Dark Espresso daily challenge card
│       │       │   ├── LiveInArenaCard.kt    # Live multiplayer room banner
│       │       │   ├── QuickAccessSection.kt # 3-action card suite (Live, Create, Solo)
│       │       │   ├── YourProgressSection.kt # Statistics cards (Quizzes, Accuracy, Points)
│       │       │   └── DailyStreakCard.kt    # 7-day visual streak tracker
│       │       ├── explore/              # Explore Screen Feature Package
│       │       │   ├── ExploreScreen.kt     # Complete Explore screen with reactive filter state
│       │       │   ├── SubjectChips.kt      # Horizontally scrollable subject chips
│       │       │   ├── FeaturedChallengeCard.kt # Curated challenge card with microscope graphic
│       │       │   └── QuizListCard.kt      # Quiz cards & mock dataset
│       │       └── theme/                # Design System Tokens
│       │           ├── Color.kt          # Complete MindArena color palette
│       │           ├── Type.kt           # DM Serif Display & DM Sans typography scale
│       │           └── Theme.kt          # MaterialTheme color scheme definition
│       └── res/
│           ├── values/
│           │   ├── font_certs.xml        # Google Fonts certificate array definition
│           │   ├── strings.xml           # Application string resources
│           │   └── themes.xml            # System theme configuration
│           └── drawable/                 # Vector launcher assets
└── design-reference/                     # Primary design specification assets & reference images
```

---

## 🎨 5. Design System Specification (Stitch Visual Source of Truth)

MindArena's visual language is strictly governed by the `design-system.txt` specification and Google Stitch design reference screenshots (`home-top.png`, `explore.png`):

### Color Palette Tokens
| Token Name | Hex Code | Usage |
| :--- | :--- | :--- |
| `WarmCream` | `#FAF7F2` | Primary Screen Background |
| `Terracotta` | `#D97757` | Primary Accent, Active Highlights, Main Buttons |
| `Espresso` | `#302923` | Primary Headings, Text, Dark Card Surfaces |
| `MutedTaupe` | `#81766E` | Secondary Body Text, Unselected Icons, Metadata |
| `PaperWhite` | `#FFFFFF` | Card Surfaces, Search Fields, Filter Containers |
| `SandBorder` | `#E9E1D8` | Subtle Card Borders, Input Outlines, Dividers |
| `SelectedBackground` | `#F4E3DC` | Active Pill Highlights, Flame Icon Background |
| `BadgeEasyBg / Text` | `#E2EAD8` / `#3F6212` | Easy Difficulty Badge |
| `BadgeMediumBg / Text` | `#F7EAD7` / `#92400E` | Medium Difficulty Badge |
| `BadgeHardBg / Text` | `#F9E0DD` / `#991B1B` | Hard Difficulty Badge |

### Typography Scale
* **Display Font**: *DM Serif Display* (32sp for screen titles, 26sp for card headers).
* **Interface Font**: *DM Sans* (14–16sp for body text, 14–15sp for buttons, 12sp for metadata, 11sp for navigation labels).

### Liquid Glass Styling Guidelines
* **Container**: `PaperWhite` with `0.92f` translucency and `32dp` rounded corner shape.
* **Highlight**: Delicate `1dp` `SandBorder` border with `12dp` elevation spot shadow (`Color.Black.copy(alpha = 0.08f)`).
* **Active Indicator**: Circular pill background in `SelectedBackground` (`#F4E3DC`) with `Terracotta` icon and label.

---

## 📱 6. In-Depth Feature Breakdown

### 1. Home Screen Experience
* **Shared App Header**: Features a Terracotta square block with a white serif 'M', bold brand text (*"Mind"* in Espresso, *"Arena"* in Terracotta), notification bell button with circular outline, and a neutral profile avatar.
* **Editorial Heading**: High-impact welcome heading (*"Every answer moves you up."*) in 32sp DM Serif Display.
* **Daily Challenge Card**: Dark Espresso card (`#302923`, 18dp rounded corners) highlighting Challenge `#094`, title *"How far can you go?"*, metadata *"General Knowledge • 10 Questions • 5 min"*, and a full-width `"Start Challenge →"` Terracotta button.
* **Live in the Arena Banner**: Pulsing red indicator dot, `"Live in the Arena"` title, `"LIVE"` status tag, and active multiplayer room (*"Speed Trivia: Science & Cosmos • 18 players competing"*).
* **Quick Access Suite**:
  1. *Join a Live Quiz*: Subtitle *"Enter a room code and compete"*, Tag `"Code"`, Lightning icon.
  2. *Create a Challenge*: Subtitle *"Build your own custom quiz"*, Tag `"Custom"`, Plus icon.
  3. *Practice Solo*: Subtitle *"Self-paced study mode"*, Tag `"Solo"`, School/Book icon.
* **Your Progress Section**: 3 statistical cards displaying *Completed Quizzes (24)*, *Average Accuracy (88%)*, and *Total Points (1,420 pts)*.
* **Daily Streak Card**: Visual counter displaying *"7 Day Streak!"* with a flame icon and weekly day completion indicators (`M, T, W, T, F, S, S`).

### 2. Explore Screen & Discovery Engine
* **Screen Header**: *"Explore"* heading with subtitle *"Find your next challenge."*
* **Search Field**: Clean input field with a search glass leading icon and placeholder *"Search quizzes, subjects or topics"*.
* **Browse Subjects (Single-Line Row)**: Horizontally scrollable row containing actual subject categories:
  * 🌐 *General Knowledge*
  * 🧪 *Science*
  * 💻 *Technology*
  * 📐 *Mathematics*
  * 📜 *History*
  * 📖 *English*
  * 🗺️ *Geography*
* **Discovery Tabs & Filter Control**: Left container with discovery tabs (*All, Popular, New*) paired on the right with a Filter button featuring a dynamic red active filter count badge.
* **Modal Filter Bottom Sheet**: Interactive filter sheet supporting:
  * **Difficulty**: All, Easy, Medium, Hard
  * **Question Type**: All, MCQ, Written
  * **Duration**: All, Short (<7 min), Medium (7–10 min), Long (>10 min)
  * **Sorting**: Recommended, Popular, Newest
* **Featured Science Challenge**: Curated Editor's Pick card featuring a microscope graphic overlay, metadata (*"15 Questions • Medium • 8 min"*), and an `"Explore Quiz →"` button.
* **Discover Quizzes List**: Filtered quiz cards with topic icons, natural title text wrapping, category tags, difficulty badges, and detail action chevrons.

---

## 💼 7. Real-World Use Cases & User Journeys

### Use Case 1: Daily Habit Learning (Student)
* **Goal**: Maintain daily learning momentum without long study sessions.
* **Journey**: User opens MindArena -> Checks 7-Day Streak on Home screen -> Taps `"Start Challenge"` on Daily Challenge #094 -> Completes 10 general knowledge questions -> Progress stats update to 25 completed quizzes.

### Use Case 2: Competitive Trivia Challenge (Trivia Enthusiast)
* **Goal**: Compete in real-time against other live players.
* **Journey**: User opens MindArena -> Views `"Live in the Arena"` section -> Sees 18 players competing in *"Speed Trivia: Science & Cosmos"* -> Taps `"Join Room >"` -> Enters room code and joins real-time leaderboard match.

### Use Case 3: Target Subject Study (Exam Preparation)
* **Goal**: Practice specific Mathematics or Technology questions before an exam.
* **Journey**: User taps Explore tab in bottom navigation -> Taps *"Mathematics"* subject chip -> Opens Filter sheet and selects Difficulty: *"Hard"* & Question Type: *"Written"* -> Browse matching filtered quizzes (*e.g., "Mathematical Reasoning"*) -> Begins focused practice.

---

## 🚀 8. Future Roadmap & Enhancements

1. **Backend Integration (Firebase / Ktor)**: Connect mock quiz data and user statistics to a live cloud database and authentication system.
2. **Real-time WebSockets for Multiplayer**: Power Live Arena rooms with real-time WebSocket communication for live score sync and countdown timers.
3. **AI-Generated Quizzes (AppFunctions / Gemini)**: Allow users to generate custom quizzes from text notes or prompt inputs via on-device AI integration.
4. **Gamified Leaderboards & Badges**: Expand user profiles with unlockable achievements, global rankings, and avatar customization.

---

## 💻 9. Build & Setup Instructions

### Prerequisites
* **Android Studio**: Ladybug (2024.2.1) or newer.
* **JDK**: Java 11 or higher.
* **Android Device/Emulator**: Android 7.0 (API level 24) or higher.

### Step-by-Step Installation
1. **Clone the Repository**:
   ```bash
   git clone https://github.com/YourUsername/MindArena.git
   cd MindArena
   ```
2. **Open Project in Android Studio**:
   * Select `File -> Open` and choose the `MindArena` root folder.
   * Wait for Gradle sync to complete automatically.
3. **Build the Debug APK**:
   * Run via Android Studio play button or execute in terminal:
     ```bash
     ./gradlew app:assembleDebug
     ```
4. **Run Unit & Instrument Tests**:
   ```bash
   ./gradlew test
   ```

---

## 📝 License & Credits

* **Application Name**: MindArena
* **Design Reference**: Google Stitch UI Design Specification
* **Typography**: *DM Serif Display* and *DM Sans* (Google Fonts)
* **Framework**: Native Android with Kotlin & Jetpack Compose
