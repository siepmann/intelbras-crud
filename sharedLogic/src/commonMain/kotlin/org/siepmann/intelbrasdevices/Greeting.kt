package org.siepmann.intelbrasdevices

class Greeting {
    private val platform = getPlatform()

    fun greet(): String = sayHello(platform.name)
}
