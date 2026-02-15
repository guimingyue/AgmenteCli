package com.agente.kmp

expect class Platform {
    val name: String
}

expect fun getPlatform(): Platform