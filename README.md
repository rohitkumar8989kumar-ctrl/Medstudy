# MedStudy Android — Version 3

An MBBS study companion starter project for Android, built with Kotlin and Jetpack Compose.

## Version 3 features
- Six MBBS subject areas with starter revision summaries.
- Ten sample offline MCQs with explanations.
- Local persistence for attempted-question count and checklist state.
- Select a PDF from the phone and reopen it with an installed PDF reader.
- AI Tutor screen placeholder with an explicit notice that live AI is not connected.
- GitHub Actions workflow to build a debug APK in the cloud.

## Build an APK using only your phone
1. Download and extract this ZIP on your phone.
2. Create a GitHub account or sign in at https://github.com.
3. Create a new repository named `MedStudy`.
4. Upload the extracted project files and folders to the repository root. Make sure `.github/workflows/android.yml` is included.
5. Open the repository's **Actions** tab. Enable Actions if prompted.
6. Select **Build MedStudy APK**, choose **Run workflow**, and run it (or push a commit to `main`).
7. When the workflow finishes, open the run and download the `MedStudy-debug-apk` artifact.
8. Extract the downloaded artifact ZIP and tap `app-debug.apk` to install. Android may ask you to allow installation from that source.

## Important limitations
- This is a source project, not an already-built APK.
- It has not been compiled or tested on a physical device in this environment. The first cloud build may reveal dependency or configuration issues that need fixing.
- The 10 MCQs and subject summaries are starter/demo content, not a complete MBBS syllabus or verified university question bank.
- AI Tutor is only a user-interface placeholder. No live AI service is connected.
- PDF access uses Android's document picker and an external PDF viewer; the app does not extract or search PDF text.
- Progress is stored in ordinary app preferences on the device, not encrypted.
- The GitHub Actions workflow creates a debug APK for personal testing, not a Play Store release.

## Technical requirements
- Android Gradle Plugin 8.7.3
- Gradle 8.9 or compatible Gradle 8.x
- JDK 17
- Android SDK 35
