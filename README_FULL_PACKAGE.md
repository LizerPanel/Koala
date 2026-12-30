# PROJECT KOALA — Full Source Integration Package

This ZIP combines the Android Kotlin source project with the Node.js secure-backend integration and wake-word integration scaffold.

## Included
- Native Android Kotlin project and Gradle files
- Speech recognition and text-to-speech app flow
- Basic Android app commands and contact lookup/dialer handoff
- Foreground microphone service scaffold
- Wake-word integration points for Picovoice Porcupine
- Node.js backend for NVIDIA/Gemini provider requests
- `.env.example` and provider test script

## Important: not a finished or tested APK
The `Hey Koala` wake-word feature will NOT detect anything until you provide all required Picovoice components:
1. A valid Picovoice AccessKey (keep it private; do not commit it).
2. A real Android `.ppn` keyword model trained for `Hey Koala`, placed at `app/src/main/assets/Hey-Koala_android.ppn`.
3. Complete the local AccessKey configuration in the Android integration code as documented in `WakeWordIntegration.kt`.

The app source and backend have not been built or tested as a complete production app in this environment. No APK is included.

## Secure AI setup
- Deploy `backend` to a trusted HTTPS server.
- Configure `NVIDIA_API_KEY` and `GEMINI_API_KEY` as server-side environment secrets.
- Never put provider API keys in Android source code or a public repository.
- Set the Android backend URL in `BackendConfig.kt`.

## Android build
Open `PROJECT_KOALA_2` in AndroidIDE or Android Studio, sync Gradle, then build the debug APK. Android microphone foreground-service restrictions and battery optimization must be tested on the target phone.

## Calling safety
Contact commands hand off to Android's dialer for the user to review and confirm; the app does not silently place calls.
