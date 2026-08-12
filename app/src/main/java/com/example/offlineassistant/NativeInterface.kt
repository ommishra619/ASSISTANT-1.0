package com.example.offlineassistant

object NativeInterface {
    init {
        System.loadLibrary("native-lib")
    }

    external fun initModel(modelDir: String): Boolean
}
