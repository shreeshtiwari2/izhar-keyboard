package com.izhar.keyboard

import com.facebook.react.ReactActivity
import com.facebook.react.ReactActivityDelegate
import com.facebook.react.defaults.DefaultNewArchitectureEntryPoint.fabricEnabled
import com.facebook.react.defaults.DefaultReactActivityDelegate

/**
 * MainActivity
 *
 * The launcher activity for the Izhar app. This is a thin wrapper around
 * ReactActivity — React Native handles all UI rendering from here via the
 * "IzharKeyboard" JS component registered in index.js.
 *
 * The activity is used for:
 *   - Onboarding: guiding users to enable the keyboard in IME settings.
 *   - Sticker pack management: browsing, downloading, and deleting packs.
 *   - Settings: customisation options.
 */
class MainActivity : ReactActivity() {

    /**
     * The name of the root React component registered with AppRegistry.
     * Must match the first argument to AppRegistry.registerComponent() in index.js.
     */
    override fun getMainComponentName(): String = "IzharKeyboard"

    /**
     * Creates the activity delegate.
     * DefaultReactActivityDelegate wires up Fabric (New Architecture) based on
     * the fabricEnabled flag, which is derived from newArchEnabled in gradle.properties.
     *
     * fabricEnabled is false while newArchEnabled=false, so Fabric is skipped.
     */
    override fun createReactActivityDelegate(): ReactActivityDelegate {
        return DefaultReactActivityDelegate(
            this,
            mainComponentName,
            fabricEnabled
        )
    }
}
