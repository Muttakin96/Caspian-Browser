package com.revivelabs.caspianbrowser.nativecore

import android.util.Log

internal object NativeCoreRuntime {
    @Volatile
    var isAvailable: Boolean = false
        private set

    fun initializeAsync() {
        Thread({
            try {
                NativeCoreBridge.initialize()
                isAvailable = true
            } catch (error: Exception) {
                Log.e(TAG, "Native core initialization failed", error)
            } catch (error: LinkageError) {
                Log.e(TAG, "Native core library could not be loaded", error)
            }
        }, "CaspianNativeInit").apply {
            isDaemon = true
            start()
        }
    }

    private const val TAG = "NativeCoreRuntime"
}
