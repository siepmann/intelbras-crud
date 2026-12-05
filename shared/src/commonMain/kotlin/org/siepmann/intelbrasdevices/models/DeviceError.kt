package org.siepmann.intelbrasdevices.models

/** Falhas esperadas ao falar com a API, já traduzidas para o app (sem tipos do Ktor). */
sealed class DeviceError(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause) {
    class Network(
        cause: Throwable? = null,
    ) : DeviceError("Sem conexão com o servidor", cause)

    class Timeout(
        cause: Throwable? = null,
    ) : DeviceError("O servidor demorou para responder", cause)

    /** 401 ou 403: token ausente, inválido ou expirado. */
    class Unauthorized : DeviceError("Token de acesso inválido")

    class NotFound : DeviceError("Dispositivo não encontrado")

    /** 409: MAC (alarme) ou serial (vídeo) já cadastrado; [field] indica qual campo duplicou, quando conhecido. */
    class Conflict(
        val field: DeviceField? = null,
    ) : DeviceError("Já existe um dispositivo com esse identificador")

    class Unknown(
        cause: Throwable? = null,
    ) : DeviceError("Erro inesperado", cause)
}
