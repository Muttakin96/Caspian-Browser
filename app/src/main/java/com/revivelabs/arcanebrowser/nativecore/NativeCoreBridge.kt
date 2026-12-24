package com.revivelabs.arcanebrowser.nativecore

internal class NativeCoreBridge private constructor() {
    companion object {
        private const val EXPECTED_API_VERSION = 1
        private const val EXPECTED_CORE_NAME = "arcane-core"

        init {
            System.loadLibrary("arcane_jni")
        }

        @JvmStatic
        private external fun nativeApiVersion(): Int

        @JvmStatic
        private external fun nativeCoreName(): String

        fun initialize() {
            check(nativeApiVersion() == EXPECTED_API_VERSION) {
                "Incompatible Arcane native API version"
            }
            check(nativeCoreName() == EXPECTED_CORE_NAME) {
                "Unexpected Arcane native core"
            }
        }
    }
}
