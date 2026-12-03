# SaharNoor v2.0 — *Har Sahar, Ek Noor* (ہر سحر، ایک نور)

> **Creator & Developer: Hanan**  
> **© 2026 Hanan Talib. All rights reserved.**
>
> **تخلیق کار و ڈیولپر: حنان**  
> **© 2026 حنان طالب۔ جملہ حقوق محفوظ ہیں۔**

*Copyright covers the SaharNoor app design and source code only—never the Noble Qur'an or Hadith texts.*

---

## Overview

**SaharNoor** is a calm, luxurious, dawn-inspired native Android Islamic companion built with Kotlin, Jetpack Compose, and Material Design 3. Designed to work reliably offline-first with zero user accounts or tracking, SaharNoor v2.0 upgrades the experience with Living Sky themes, deep Qur'an study tools, consent-gated Gemini AI guidance, and a complete personal worship toolkit.

---

## What's New in SaharNoor v2.0

### Opening, Design System & Accessibility
- **Cinematic Opening Animation**: Starry Living Sky horizon, animated crescent & rising sun rays, letter-by-letter *SaharNoor* shimmer reveal, and Urdu Nastaliq subtitle (first launch ~4.5s, returning launch ~2s, tap to skip).
- **5 Themes**: Night Noor (default), Sahar Light, Auto, Pure OLED Black, and Sepia Parchment.
- **4 Languages with Instant RTL**: English, Urdu (`RTL`), Roman Urdu, and Arabic (`RTL`).
- **Accessibility**: **Easy Mode** (larger text & touch targets) and **Reduce Motion** mode.
- **Universal Search**: Quick in-app spotlight search across Surahs, Duas, 99 Names, and all v2.0 tools.
- **Permissions Center & About**: Transparent just-in-time permission diagnostics and shimmering Creator Credit card.

### Prayer, Qibla & Calendar
- **Living Sky Hero**: Dynamic sky gradients, sun/moon arc, live odometer countdown, and astronomical **Moon Phase** widget.
- **Jamaat / Iqamah Times & Adhan Overlay**: Per-prayer Iqamah editor and full-screen Adhan preview overlay.
- **Prayer Analytics & Ramadan Mode 2.0**: 28-day consistency heatmap, Sunnah & Nafl prayer guides, Suhoor/Iftar countdown, Laylatul Qadr odd-night checklist, and preview toggle.
- **2D Qibla Compass & AR Qibla (Beta)**: Live sensor azimuth alignment with haptic feedback, static bearing fallback, and CameraX rear-camera AR directional overlay.
- **Islamic Calendar `.ics` Export**: Single-event and batch `.ics` export plus Hijri moon-sighting adjustment (`-2` to `+2` days) and fasting logs.

### Noble Qur'an, Hifz & Learning
- **Surah Reader**: Continuous scroll & Mushaf `HorizontalPager` reading modes, Tajweed color-coding, Classical Tafsir, Word-by-Word Arabic TTS, 4-color Ayah Highlights + Bookmark Folders, and Speech-Recognition Recitation Check (Beta).
- **Hifz SM-2 Spaced Repetition**: *Sabaq / Sabqi / Manzil* review queue with quality grading.
- **Offline Qur'an Manager**: On-device Surah caching and storage controls.
- **Noorani Qaida & Seerah ﷺ Timeline**: Interactive Arabic letter/vowel TTS lessons and chronological milestones from Makkah to Madinah.
- **Daily Islamic Quiz**: Daily curated questions with streak tracking.

### Tasbih, Calm, Studio & Personal Tracking
- **5 Tasbih Skins & Custom Wird Builder**: Luminous Ring, Prayer Beads, Lantern Glow, Blooming Star, and Classic Digital; Voice Tasbih; multi-step Wird routines; Isal-e-Sawab dedication.
- **Sakinah Heart Calm**: Mood-matched verified Ayah, paired Masnoon Dua, and 4-second breath-paced dhikr orb.
- **Islamic Card Studio**: High-resolution PNG quote card generator (`1:1`, `4:5`, `9:16`) with 4 palettes, 4 geometric patterns, optional Creator watermark, and direct Save to Pictures / Share.
- **Hajj & Umrah Companion**: Interactive 7-round Tawaf & Sa'i counters, step-by-step guides, and packing checklist.
- **Sadaqah & Zakat Log + Shukr & Dua Journal**: Multi-currency charity tracker with Hijri Zakat due date, plus a private gratitude/dua journal protected by an optional SHA-256 4-digit PIN.

### Consent-Gated SaharNoor AI (`gemini-3.8-flash`)
- Disabled by default until explicit user consent (`AiConsentSheet` / Settings).
- **Ask SaharNoor Chat**: `Simple`, `Detailed`, and `Kids` depth levels, voice input, read-aloud TTS, clickable `Surah:Ayah` links, and explicit `[Allow]` / `[Cancel]` action proposals.
- **Smart Dua Finder**, **Weekly Spiritual Reflection** (uses aggregate counts only—zero PII), and **Qur'an Study Planner**.

---

## Tech Stack & Architecture

- **UI**: Jetpack Compose + Material Design 3 + Navigation Compose
- **Local Persistence**:
  - **Room (`version = 2`)** with lossless `MIGRATION_1_2` (Tasbih states/logs/Wirds, Prayer logs, Jamaat times, Ibadah days, Fasting, Sadaqah, Journal entries, Ayah notes/highlights, Hifz progress/SM-2 cards, cached Surahs, AI chat history)
  - **Jetpack DataStore (`PREFS_VERSION = 2`)** with seamless v1 → v2 migration
- **Camera & Media**: CameraX (`AR Qibla`), Android `TextToSpeech` & `SpeechRecognizer`, `MediaPlayer` for Qur'an reciters
- **AI**: Firebase AI Logic (`Firebase.ai`, model `gemini-3.8-flash`) + Firebase App Check

---

## Sources & Credits

- **Aladhan API** — Prayer times, Qibla direction & Hijri calculations
- **Quran.com / Al-Quran Cloud** — Uthmani Qur'an script, Urdu & English translations, Tajweed, Tafsir & reciter audio
- **Qur'an Reciters** — Mishary Alafasy, Abdul Basit, Abdur-Rahman As-Sudais, Mahmoud Al-Husary
- **OpenStreetMap** — *© OpenStreetMap contributors* (Nominatim & Overpass API for city search & nearby Masjids/Halal places)
- **Google Gemini** — Consent-gated Ask SaharNoor AI, Smart Dua Finder & Study Planner

---

## Privacy

All prayers, Tasbih counts, Qur'an bookmarks, highlights, Hifz progress, Sadaqah logs, Journal entries, and preferences remain strictly on your device. No account login or analytics tracking is used. AI features only transmit the active prompt when explicitly enabled by the user.
