# Times Tables

Times Tables is the CP3406 Assessment 3 education app in the AlexEduApp Android project. It is designed for primary school learners aged 8–11 who are practising multiplication. The goal is to connect a times-table fact to equal groups and help learners recall the same fact in later rounds.

## Run the app

1. Open this project in Android Studio and sync Gradle.
2. Select the `app` run configuration and an emulator or device on Android 15 (API 35) or above.
3. Choose **Run**. From the home screen, choose **Start practice**.

## Core screens

| Screen | What to try |
| --- | --- |
| Landing | Start a practice round or open Settings, Your progress, or the reading activity. On wider windows, the illustration and shortcuts sit side by side. |
| Practice | Choose and check an answer for each of five questions. A wrong answer offers a hint and one retry. The score counts first attempts. Feedback explains equal groups in words and uses a dot diagram. Complete a round to see the result and optionally save it. |
| Settings | Switch between Starter (factors 2–5) and Challenge (3–12). This preference applies to the next round and persists across launches. |
| Your progress | See saved rounds, total correct answers, and scores by round and difficulty. Delete an individual score or clear the list after confirming. Saved scores reflect completed rounds and cannot be edited. |

The reading activity has an offline worked example illustrated by the original `app/src/main/assets/lessons/three-baskets.png` image. It also offers an optional **Load online reading** button. When requested, it retrieves a short multiplication extract from the [Simple English Wikipedia article](https://simple.wikipedia.org/wiki/Multiplication) using the [MediaWiki TextExtracts API](https://www.mediawiki.org/wiki/Extension:TextExtracts#API). The in-app attribution links to the article and its licence. If the request fails, the worked example remains available and the learner can retry.

## Implementation

- Kotlin, Material 3 and Jetpack Compose render the screens. Navigation Compose maps the home, settings, practice, result, progress, and reading destinations. The launcher, splash and Material colour scheme share the same navy palette.
- `PracticeRound` generates and scores questions independently of Android. `PracticeViewModel` validates answer selections and owns the round. Its `SavedStateHandle` stores the seed, answers and retry state for restoration.
- `TimesTablesApplication` starts Koin. The `di` package provides Room, repositories, the Retrofit API and destination-scoped ViewModels. The screens observe ViewModel state with lifecycle awareness.
- Room stores practice attempts on the device. The migration from schema 1 to 2 adds `practice_attempts` and preserves the legacy `users` table. A round ID prevents duplicate saves. SharedPreferences stores the difficulty.
- The reading repository uses Retrofit for a fixed HTTPS endpoint with timeouts. No learner identity, answers, or scores are included in requests. The provider receives ordinary connection information such as the device’s public IP address. Practice and Room progress work offline.

## Design choices

- Practice works offline without an account or a time limit. Feedback explains the answer in text so learners do not have to rely on colour or the dot diagram.
- Learners choose the difficulty, whether to fetch online reading, and whether to store a score. They can delete saved scores after reviewing what will be removed.
- Answer choices form a single column on narrow screens and a two-by-two grid next to the question on wider screens. Settings, progress and reading keep a bounded content width to make text and controls easier to scan.
- The Assessment 2 accessibility presentation informed the large, spaced answer targets, selectable answer state, separate confirmation, and one retry. Practice works with taps and includes spoken descriptions for the hint diagram. The Compose tests cover selection, confirmation and retry. Switch Access and testing with learners who have motor impairments are still to be done.

## Verify

From the root on Windows, with the Android Studio JDK available:

```powershell
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --warning-mode all
.\gradlew.bat :app:connectedDebugAndroidTest
```

The latest full verification run passed 14 JVM tests and six Android emulator tests. JVM coverage includes question generation, scoring, ViewModel state restoration, repository operations and Retrofit failures. Emulator tests cover screen rotation, answer retries, Room migration and persistence, and cancelling or confirming score deletion. Android Lint reported dependency version advisories.

To verify the app manually:

1. Set **Challenge**, return home, and start practice. Select an answer and rotate the device. Check that the question and selected answer are still there. Confirm the answer and finish the five-question round.
2. Choose **Save score**, then **View progress**. Force-stop and reopen the app, then use **View saved progress** on the home screen to check the score.
3. Open **Learn about multiplication** and choose **Load online reading**. Repeat with networking off to check the offline example and retry message.
4. Save two scores, delete one from the progress list and confirm the other remains. Cancel a clear-all request, check that the result remains, then confirm clear-all and check the empty state.

## Reflection draft

**Learning design.** The app presents multiplication as equal groups. The illustrated example connects three baskets of four apples with repeated addition, and the practice questions use a dot diagram to reinforce the same idea. The two difficulty levels let a learner choose which factors to practise.

**Accessibility and learner control.** The motor-access concerns from Assessment 2 informed the large answer targets, the separate Check answer action and the chance to retry. Separating selection from confirmation makes an accidental tap reversible. The trade-off is an extra tap per question. Saving scores is voluntary, and deleting a saved score requires confirmation.

**Implementation and evidence.** One challenge was keeping the same randomized question and selected answer when a device rotates. The ViewModel saves the question seed and answer state, and an emulator test rotates the device before checking the answer. Another test reopens the Room database to confirm a saved round survives, while the progress screen test checks that cancelling a deletion preserves the result.

**Limitations and next evaluation.** Automated tests verify specific behaviours. A future evaluation should include Switch Access and feedback from learners with limited hand movement. In particular, it could measure whether confirmation reduces accidental submissions enough to justify the extra tap. Add your own observations from a test you performed before turning this draft into the submission PDF.

## Assessment submission

1. In Android Studio, use **File → Export → Export to ZIP File** and reopen the exported project archive to check its contents.
2. Review the reflection draft above, add your own development and testing observations, and save the personal reflection as a separate PDF for LearnJCU.
3. Push your reviewed commits to GitHub and check that your lecturer and subject coordinator can access the repository. Submit the ZIP, reflection PDF, and repository link to the LearnJCU Assignment 3 dropbox.
