package com.jorgechavezrnd.sirejapp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
