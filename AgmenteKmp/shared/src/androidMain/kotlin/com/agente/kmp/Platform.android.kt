package com.agente.kmp

import com.agente.kmp.Greeting

actual class Platform actual constructor() {
    actual val name: String = "Android"
}

actual fun getPlatform(): Platform = Platform()