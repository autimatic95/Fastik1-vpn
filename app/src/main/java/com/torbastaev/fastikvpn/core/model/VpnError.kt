package com.torbastaev.fastikvpn.core.model

enum class VpnError {
    // Ссылка на сервер не задана или не разобралась
    INVALID_SERVER_LINK,

    // Система не создала виртуальную сетевую карту
    TUNNEL_NOT_CREATED,

    // Ядро Xray не запустилось
    CORE_START_FAILED,

    // VPN включён, но сервер не отвечает на проверочный запрос
    SERVER_UNREACHABLE,

    // Любая непредвиденная ошибка
    UNKNOWN
}