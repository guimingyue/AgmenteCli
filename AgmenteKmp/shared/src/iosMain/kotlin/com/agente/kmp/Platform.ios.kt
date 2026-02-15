package com.agente.kmp

import platform.UIKit.UIDevice
import platform.Foundation.NSProcessInfo

actual class Platform actual constructor() {
    actual val name: String = UIDevice.currentDevice.model
}

actual fun getPlatform(): Platform = Platform()