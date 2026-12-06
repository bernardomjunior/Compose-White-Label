package com.bernardo.whitelabel.buildsrc

/** Android SDK levels shared by every module, so they change in one place. */
object BuildVersion {
    /** Compose 1.13 requires API 37.1 or later. */
    const val COMPILE_SDK: Int = 37
    const val COMPILE_SDK_MINOR: Int = 1
    const val TARGET_SDK: Int = 37
    const val MIN_SDK: Int = 30


    const val VERSION_CODE = 1
    const val VERSION_NAME = "1.0"
}
