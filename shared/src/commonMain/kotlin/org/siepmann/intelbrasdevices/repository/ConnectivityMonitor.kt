package org.siepmann.intelbrasdevices.repository

import kotlinx.coroutines.flow.Flow

/** Emite `true` quando o aparelho tem rede e `false` quando perde; a implementação é de cada plataforma. */
interface ConnectivityMonitor {
    val isOnline: Flow<Boolean>
}
