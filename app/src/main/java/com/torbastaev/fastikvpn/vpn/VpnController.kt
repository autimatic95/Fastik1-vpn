package com.torbastaev.fastikvpn.vpn

import android.content.Context
import androidx.core.content.ContextCompat
import com.torbastaev.fastikvpn.core.model.ConnectionState
import com.torbastaev.fastikvpn.core.model.VpnError
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import com.torbastaev.fastikvpn.core.model.SessionStats

// Пульт управления VPN для остального приложения.

@Singleton
class VpnController @Inject constructor(
    @ApplicationContext private val context: Context,
    private val statusHolder: VpnStatusHolder,
    private val xrayCore: XrayCore
) {

    // Табло: текущее состояние подключения
    val state: StateFlow<ConnectionState> = statusHolder.state

    val serverAddress: StateFlow<String?> = statusHolder.serverAddress

    // Последняя ошибка
    val error: StateFlow<VpnError?> = statusHolder.error

    // Статистика текущей сессии: объём, скорость, время
    val sessionStats: StateFlow<SessionStats> = statusHolder.sessionStats

    // Запускает сервис как foreground. Разрешения должны быть получены ДО этого вызова.
    fun connect() {
        statusHolder.clearError()
        ContextCompat.startForegroundService(context, FastikVpnService.startIntent(context))
    }

    // Отправляет сервису команду остановки. Разрешения для этого не нужны.
    fun disconnect() {
        context.startService(FastikVpnService.stopIntent(context))
    }
    fun clearError() {
        statusHolder.clearError()
    }
    suspend fun measurePing(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching { xrayCore.measureDelay(PING_URL).toInt() }
    }

    private companion object {
        // Служебный адрес Google для проверки связи: отвечает пустым ответом 204
        const val PING_URL = "https://www.gstatic.com/generate_204"
    }
}
