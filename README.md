# MedStudy V5

MedStudy is an MBBS study companion Android app built with Kotlin and Jetpack Compose.

## Included in this V5 project
- Premium green Material 3 interface and updated V5 branding
- MBBS subject list with starter revision guidance
- PDF selection and reopening from device storage
- Free lecture and practical-video resource links (streaming requires internet)
- Offline starter MCQ practice
- Offline daily study checklist with locally saved progress
- Study profile dashboard
- AI Tutor screen placeholder; a secure AI backend is not configured in this project

## Build APK with GitHub Actions
1. Upload the contents of this project folder to the root of a GitHub repository.
2. Open the repository's **Actions** tab.
3. Run **Build MedStudy V5 APK** (or push a commit to `main`).
4. Download the `MedStudy-V5-debug-apk` artifact from the completed workflow.

The project uses JDK 17 and Gradle 8.9 via GitHub Actions.

## Notes
- Notes, starter MCQs, checklist, and saved progress work offline.
- Video links require an internet connection and open in a browser or supported app.
- AI answers are not enabled. Do not place private API keys inside the Android app.
- This is a starter study app, not a substitute for current medical curricula, faculty teaching, or clinical supervision.
