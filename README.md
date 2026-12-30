# PROJECT KOALA AI 2.0 — Android source project

## Included in this architecture update
- Native Kotlin Android app shell
- Speech-to-text using the Android speech recognizer (tap-to-speak)
- Android Text-to-Speech responses
- Basic app-opening commands for YouTube, Chrome, WhatsApp and Settings
- Contact lookup and system dialer handoff (user confirms the call)
- NVIDIA-compatible chat-completions client and Gemini generateContent client
- Foreground microphone service scaffold and required manifest declarations

## Not yet production-complete
- The always-on "Hey Koala" detector is NOT implemented. `WakeWordService` is only a foreground-service scaffold. A real on-device wake-word model and licensed runtime must be added, then tested on target Android versions.
- API keys are blank by design. Do not embed real keys in an APK. For production, add a backend that stores API keys as server-side secrets and have the app call that backend.
- The NVIDIA model ID supplied by the project owner is configured in the client, but model availability and account access must be verified with the provider.
- The Gemini model name may need updating to the model enabled for the user's API project.
- Contact permission and runtime handling need to be completed before contact calling can work reliably.
- Android 13+ notification and microphone foreground-service restrictions require testing. A service cannot necessarily be started from the background whenever the app is not visible.

## Build
Open the folder in AndroidIDE / Android Studio, sync Gradle, then Build > Assemble Debug APK.
Expected output: `app/build/outputs/apk/debug/app-debug.apk`.

## Safety and privacy
The app uses ACTION_DIAL, not silent direct calling. The user reviews and confirms calls in Android's dialer. Microphone operation must be user-enabled and visibly indicated.
