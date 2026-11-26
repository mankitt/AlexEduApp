# Times Tables

Times Tables is the CP3406 Assessment 3 education app in the AlexEduApp Android project. It is designed for primary school learners aged 8–11 who are practising multiplication. The goal is to connect a times-table fact to equal groups and help learners recall the same fact in later rounds.

## Run the app

1. Open this project in Android Studio and sync Gradle.
2. Select the `app` run configuration and an emulator or device on Android 15 (API 35) or above.
3. Choose **Run**. From the home screen, choose **Start practice**.

## Core screens

| Screen | What to try |
| --- | --- |
| Landing | Start a practice round or open Settings, Your progress, or the reading activity. |
| Practice | Choose and check an answer for each of five questions. A wrong answer offers a hint and one retry. The score counts first attempts. Feedback explains equal groups in words and uses a dot diagram. Complete a round to see the result and optionally save it. |
| Settings | Switch between Starter (factors 2–5) and Challenge (3–12). This preference applies to the next round and persists across launches. |
| Your progress | See saved rounds, total correct answers, and scores by round and difficulty. Clear saved scores using the confirmation dialog. |

Settings also links to the bundled image and the original Room database demo. The demo accepts made-up nicknames and stores them separately from assessed practice scores.

The reading activity has an offline worked example and an optional **Load online reading** button. When requested, it retrieves a short multiplication extract from the [Simple English Wikipedia article](https://simple.wikipedia.org/wiki/Multiplication) using the [MediaWiki TextExtracts API](https://www.mediawiki.org/wiki/Extension:TextExtracts#API). The in-app attribution links to the article and its licence. If the request fails, the worked example remains available and the learner can retry.

## Implementation

- Kotlin, Material 3 and Jetpack Compose render the screens. Navigation Compose maps the home, settings, practice, result, progress, and reading destinations.
- `PracticeRound` handles question generation and scoring independently of Android. The practice screen saves the question seed, selected answer, and prior answers so the round survives recreation.
- `ProgressViewModel` and `ReadingViewModel` receive their repositories through ViewModel factories. The Compose screens collect their flows with lifecycle awareness.
- Room stores practice attempts on the device. The migration from schema 1 to 2 adds `practice_attempts` and preserves the earlier demo's `users` table. A round ID prevents duplicate saves. SharedPreferences stores the difficulty.
- The reading repository uses a fixed HTTPS endpoint with timeouts. No learner identity, answers, or scores are included in requests. The provider receives ordinary connection information such as the device's public IP address.

## Design choices

- Practice works offline without an account or a time limit. Feedback explains the answer in text so learners do not have to rely on colour or the dot diagram.
- Learners choose the difficulty, whether to fetch online reading, and whether to store a score. They can delete saved scores after reviewing what will be removed.
- The Assessment 2 accessibility presentation informed the large, spaced answer targets, selectable answer state, separate confirmation, and one retry. Practice works with taps and includes spoken descriptions for the hint diagram. The Compose tests cover selection, confirmation and retry. Switch Access and testing with learners who have motor impairments are still to be done.

## Verify

From the root on Windows, with the Android Studio JDK available:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

Unit tests cover question validity, deterministic rounds, scoring, and repository data handling. Device tests cover Compose feedback and state restoration, preserving existing Room records during migration, avoiding duplicate saves, and reopening the database to verify persistence.

For a manual demo:

1. Set **Challenge**, return home, start practice, and finish a five-question round.
2. Choose **Save score**, then **View progress**. Force-stop and reopen the app, then check the difficulty and score again.
3. Open **Learn about multiplication** and choose **Load online reading**. Repeat with networking off to check the offline example and retry message.
4. Clear saved scores and check that the progress screen returns to its empty state.

## Assessment submission

1. In Android Studio, use **File → Export → Export to ZIP File** and reopen the exported project archive to check its contents.
2. Write your self-reflection from your own development and testing experience. Use one concrete example each for your learning-design choice, an implementation challenge, an ethical design decision, and an improvement you would make. Export the reflection as a PDF.
3. Push your reviewed commits to GitHub and check that your lecturer and subject coordinator can access the repository. Submit the ZIP, reflection PDF, and repository link to the LearnJCU Assignment 3 dropbox.
