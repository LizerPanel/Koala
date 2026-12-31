package com.koala.ai

/**
 * Integration checklist for Porcupine:
 * - Add the official Picovoice Android SDK dependency from current vendor documentation.
 * - Add your Picovoice AccessKey via secure build-time configuration.
 * - Place your generated Hey-Koala Android .ppn keyword model in app/src/main/assets.
 * - Initialize PorcupineManager with the keyword model and callback.
 * - Start/stop it only from the user-enabled foreground microphone service.
 *
 * This file deliberately does not fake wake-word detection. The model and vendor key
 * are account-specific and must be supplied before real detection can be built/tested.
 */
object WakeWordIntegration {
    const val KEYWORD_ASSET = "Hey-Koala_android.ppn"
    const val STATUS = "WAITING_FOR_REAL_WAKE_WORD_MODEL_AND_PICOVOICE_ACCESS_KEY"
}
