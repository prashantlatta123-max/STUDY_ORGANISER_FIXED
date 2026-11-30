# STUDY ORGANISER — SAROTECH

Android source project for the RPSC 1st Grade School Lecturer preparation planner.

## Included
- Kotlin + Jetpack Compose UI; Android package `com.sarotech.studyorganiser`.
- User-controlled study-plan start date. Reminders are not scheduled until Start Plan is pressed.
- Day-wise Chemistry Paper-II and Paper-I General Studies focus topics; Sunday is revision-only.
- Daily checklist stored in Room database.
- 9:00 PM daily feedback reminder and configurable morning study reminder.
- Custom three-note notification chime bundled in `res/raw/study_chime.wav`.
- Daily feedback history: Chemistry MCQs, GK MCQs, study minutes, confidence rating and notes.
- Progress screen with completion counts and feedback history.
- Bundled syllabus documents: Paper-I General Studies PDF, Paper-II Chemistry PDF, and roadmap DOCX.
- Additional PDF import into app-private storage; built-in PDF page viewer for PDF files.
- Offline-first local Room database and local document storage.

## Build
1. Open this folder in Android Studio (Hedgehog or newer recommended).
2. Use JDK 17.
3. Allow Gradle sync to download the Android Gradle Plugin and dependencies.
4. Build > Build Bundle(s) / APK(s) > Build APK(s).

The GitHub Actions workflow at `.github/workflows/android.yml` builds `assembleDebug` and uploads the APK artifact. It creates the Gradle wrapper during CI.

## Important Android reminder behavior
- Android 13+ requires the user to grant notification permission.
- Android 12+ may require the user to allow exact alarms in system settings. If exact-alarm access is unavailable, the app uses an inexact alarm and Android may delay delivery to conserve battery.
- The 9:00 PM reminder is activated after Start Plan is pressed. The morning reminder time can be changed in Settings.
- If the app's notification channel was previously created, Android keeps its sound/importance settings; users can adjust them in Android App Notification settings.

## Data and privacy
- Checklist, feedback and imported PDFs are stored locally in app-private storage.
- Uninstalling the app or clearing its data removes local records and uploads. Export/restore backup is not included in this source version.
- Bundled syllabus PDFs are copied into private app storage on first launch and remain available offline.

## Syllabus sources
The two bundled syllabus PDFs were included from the user's existing Library files. The bundled DOCX is the day-wise Chemistry + GK planning document. Always check the latest RPSC notice for amendments.
