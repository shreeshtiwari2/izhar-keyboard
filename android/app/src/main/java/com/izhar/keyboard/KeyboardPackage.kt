package com.izhar.keyboard

import com.facebook.react.ReactPackage
import com.facebook.react.bridge.NativeModule
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.uimanager.ViewManager

/**
 * KeyboardPackage
 *
 * Standard ReactPackage that registers KeyboardModule with the React Native
 * runtime. Add this to MainApplication.getPackages() so that the module
 * is available as NativeModules.IzharKeyboard in JavaScript.
 */
class KeyboardPackage : ReactPackage {

    /**
     * Returns the list of native modules provided by this package.
     * Currently only KeyboardModule is registered here.
     */
    override fun createNativeModules(
        reactContext: ReactApplicationContext
    ): List<NativeModule> {
        return listOf(KeyboardModule(reactContext))
    }

    /**
     * No custom native view managers are needed for this package.
     * The keyboard UI is rendered as a native View inside InputMethodService,
     * not as a React Native component tree.
     */
    override fun createViewManagers(
        reactContext: ReactApplicationContext
    ): List<ViewManager<*, *>> {
        return emptyList()
    }
}
