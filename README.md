# GymSync

An Android app for tracking workouts and food. It started as a group project at York
University, where six of us took it to a first prototype. I built the home screen for that one.

This is my redesign of it. The code here is all new, and I used AI to help me rebuild it.
It hasn't been launched, and the project is on hold for now.

![A workout with a rest timer, the home screen and the food page](docs/screens.jpg)

## What it does

- **Home.** Your next workout, how the week is going, your streak and how much you lifted this month.
- **Workouts.** Tick off a set and a rest timer starts. Weights are filled in from last time.
- **Exercises.** 23 to pick from, and you can add your own.
- **Food.** Calories, protein, carbs and fat against your goals for the day.
- **No account.** Everything stays on the phone. If you close the app in the middle of a workout,
  it's still there when you come back.

![Adding food, the list of exercises and a finished workout](docs/more-screens.jpg)

The names and numbers in the pictures are samples. The app can fill them in for you too, with
"Look around with sample data" on the first screen.

## The design

The main button is big and always at the bottom, so it's easy to reach between sets. Everything
sits on an 8 dp grid, like the spacing guides from Atlassian and Ant Design. Buttons are at least
48 dp, and the screens still work with large text.

## Run it

You need Android Studio. Open the folder, let it sync and press Run. It works on Android 8 and up.

To run the tests:

```bash
./gradlew testDebugUnitTest          # training rules and saving
./gradlew connectedDebugAndroidTest  # goes through the app on a phone or emulator
```

## Where things are

- `data/` has the exercises, the rules (streaks, rest, what comes next) and saving.
- `ui/` has one file for each screen, plus the colours, type and spacing in `Theme.kt`.

It's written in Kotlin with Jetpack Compose. The fonts are Inter and Manrope, under the
[SIL Open Font License](FONTS-LICENSE.txt).
