package org.siepmann.intelbrasdevices.ui.components

/** Estados sem conteúdo da lista: carregando, vazio e erro com "tentar de novo". */
sealed interface StatusKind {
    data object Loading : StatusKind

    data class Empty(
        val message: String,
    ) : StatusKind

    data class Error(
        val message: String,
    ) : StatusKind
}
