package org.siepmann.intelbrasdevices

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
