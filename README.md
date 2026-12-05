# LexiGo

**Download: [lexigo-debug.apk](https://github.com/ABOBKR-TAGALDEN/lexigo/raw/main/apk/lexigo-debug.apk)** · a debug build for Android 7.0 and newer; Android asks you to allow installs from this source the first time

An Android app that teaches English from the alphabet up: letters first, then everyday words. New users go through a short onboarding, then move across a world map of levels made of lessons. Each lesson mixes learn, listen and choose tasks, ends with a results screen, and progress is saved on the device while achievements unlock as you go. Words are read aloud with text-to-speech.

## Features

- Onboarding, home and profile screens
- World map of levels, each made of lessons
- Results after every lesson and achievements to collect
- Progress saved locally with Room
- Text-to-speech pronunciation

## Tech

Kotlin, Jetpack Compose, Navigation 3, Room, ViewModel, Android TextToSpeech. Min SDK 24.

| Folder | What's in it |
|---|---|
| `app/src/main/java/com/example/lexigo/ui/screens` | Onboarding, home, world map, level, lesson, results, achievements, profile |
| `app/src/main/java/com/example/lexigo/data/local` | Room database, DAOs and entities for progress, stats and achievements |
| `app/src/main/java/com/example/lexigo/data` | Curriculum provider and repository |
| `app/src/main/java/com/example/lexigo/navigation` | Routes and the navigation graph |

## Build it

Open the project in Android Studio and run the `app` configuration, or from a terminal:

```bash
./gradlew assembleDebug
```

---

Built by **Abobkr Tagalden** (أبوبكر تاج الدين) · [abobkrtagalden.com](https://abobkrtagalden.com) · [LinkedIn](https://www.linkedin.com/in/abobkr-tagalden-11091438a)
