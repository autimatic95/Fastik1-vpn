package com.torbastaev.fastikvpn.vpn

import com.torbastaev.fastikvpn.core.model.ConnectionState
import com.torbastaev.fastikvpn.core.model.VpnError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import com.torbastaev.fastikvpn.core.model.SessionStats

// Единое табло состояния VPN для всего приложения.
// Сервис пишет сюда, что происходит, а экраны читают и перерисовываются.

@Singleton
class VpnStatusHolder @Inject constructor() {

    // Изменяемая части, видны только внутри класса
    private val _state = MutableStateFlow(ConnectionState.DISCONNECTED)
    private val _serverAddress = MutableStateFlow<String?>(null)
    private val _error = MutableStateFlow<VpnError?>(null)
    private val _sessionStats = MutableStateFlow(SessionStats.EMPTY)
    val state: StateFlow<ConnectionState> = _state.asStateFlow()

    val serverAddress: StateFlow<String?> = _serverAddress.asStateFlow()

    val error: StateFlow<VpnError?> = _error.asStateFlow()

    val sessionStats: StateFlow<SessionStats> = _sessionStats.asStateFlow()

    // Меняет состояние. Вызывает сервис, когда туннель включился или выключился
    fun update(newState: ConnectionState) {
        _state.value = newState
    }
    fun setServerAddress(address: String?) {
        _serverAddress.value = address
    }

    fun reportError(newError: VpnError) {
        _error.value = newError
    }

    // Стирает ошибку: перед новой попыткой подключения или после показа сообщения
    fun clearError() {
        _error.value = null
    }

    // Публикует свежую статистику. Вызывает сервис раз в секунду
    fun updateSession(stats: SessionStats) {
        _sessionStats.value = stats
    }

    // Обнуляет статистику, когда VPN выключился
    fun resetSession() {
        _sessionStats.value = SessionStats.EMPTY
    }
}