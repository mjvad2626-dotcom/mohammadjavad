# MJA Quiz

A separate Android app for daily online multiple-choice quizzes.

## Current implementation
- Android app shell and compact launcher icon.
- Google sign-in flow using Firebase Authentication.
- Daily quiz loading from Firestore document `daily_quizzes/YYYY-MM-DD`.
- Saves a user's daily result under `users/{uid}/daily_results/{YYYY-MM-DD}`.

## Required one-time setup before Google sign-in and online data can work
1. Create a Firebase project at https://console.firebase.google.com/.
2. Add an Android app with package name `com.mja.quiz`.
3. Enable **Authentication → Sign-in method → Google**.
4. Enable **Cloud Firestore**.
5. Download `google-services.json` and place it in `app/google-services.json`.
6. Add the generated Web client ID to `app/src/main/res/values/strings.xml` as `default_web_client_id`.
7. Add the SHA-1 fingerprint for the signed app in Firebase project settings.

The current repository intentionally does not contain a Firebase configuration file or OAuth credentials. Google sign-in will remain unavailable until the app is registered in the user's Firebase project.

## Daily quiz data shape
Create a document in `daily_quizzes` whose ID is the date in ISO format (for example `2026-12-12`), with a `questions` array. Each question has:
- `question`: string
- `options`: array of four strings
- `correctIndex`: integer from 0 to 3

For production, quiz generation, daily rotation, anti-repeat enforcement, and answer validation must be handled by trusted server-side code (such as Firebase Cloud Functions), not by the Android client.
