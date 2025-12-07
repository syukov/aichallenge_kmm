package org.example.kmm_webasm

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform