package com.torbastaev.fastikvpn.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.torbastaev.fastikvpn.core.model.ConnectionState
import com.torbastaev.fastikvpn.core.model.VpnError
import com.torbastaev.fastikvpn.domain.repository.IpRepository
import com.torbastaev.fastikvpn.vpn.VpnController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class HomeViewModel @Inject constructor(
    private val ipRepository: IpRepository,
    private val vpnController: VpnController
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var ipJob: Job? = null
    private var pingJob: Job? = null
    private var errorJob: Job? = null

    init {
        refreshIp()
        viewModelScope.launch {
            vpnController.state.collect { newState -> onVpnStateChanged(newState) }
        }
        viewModelScope.launch {
            vpnController.error.collect { error ->
                if (error != null) showError(error)
            }
        }
        viewModelScope.launch {
            vpnController.sessionStats.collect { stats ->
                _uiState.update { it.copy(session = stats) }
            }
        }
    }


    fun onConnectClick() {
        if (!_uiState.value.isAuthorized) return
        when (_uiState.value.connectionState) {
            ConnectionState.DISCONNECTED -> vpnController.connect()
            ConnectionState.CONNECTED -> vpnController.disconnect()
            ConnectionState.CONNECTING -> Unit
        }
    }

    fun onIpCardClick() {
        _uiState.update { it.copy(isPingVisible = !it.isPingVisible) }
    }

    fun onPingRefreshClick() {
        val state = _uiState.value
        if (state.connectionState == ConnectionState.CONNECTED && !state.isPingLoading) {
            measurePing()
        }
    }

    private fun onVpnStateChanged(newState: ConnectionState) {
        val oldState = _uiState.value.connectionState
        _uiState.update { it.copy(connectionState = newState) }

        when {
            newState == ConnectionState.CONNECTED && oldState != ConnectionState.CONNECTED -> {
                refreshIp()
                measurePing()
            }
            newState == ConnectionState.DISCONNECTED && oldState != ConnectionState.DISCONNECTED -> {
                pingJob?.cancel()
                _uiState.update { it.copy(pingMs = null, isPingLoading = false) }
                refreshIp()
            }
        }
    }

    private fun refreshIp() {
        ipJob?.cancel()
        val serverAddress = vpnController.serverAddress.value
        if (_uiState.value.connectionState == ConnectionState.CONNECTED && serverAddress != null) {
            _uiState.update { it.copy(ipAddress = serverAddress, isIpLoading = false) }
            return
        }

        _uiState.update { it.copy(isIpLoading = true) }
        ipJob = viewModelScope.launch {
            val ip = ipRepository.getPublicIp()
            _uiState.update { it.copy(ipAddress = ip, isIpLoading = false) }
        }
    }

    private fun measurePing() {
        pingJob?.cancel()
        _uiState.update { it.copy(isPingLoading = true) }
        pingJob = viewModelScope.launch {
            vpnController.measurePing()
                .onSuccess { ms ->
                    _uiState.update { it.copy(pingMs = ms, isPingLoading = false) }
                }
                .onFailure {
                    // Замер не удался: значит, сервер не отвечает
                    _uiState.update { it.copy(pingMs = null, isPingLoading = false) }
                    showError(VpnError.SERVER_UNREACHABLE)
                }
        }
    }
    private fun showError(error: VpnError) {
        errorJob?.cancel()
        _uiState.update { it.copy(error = error) }

        errorJob = viewModelScope.launch {
            delay(ERROR_SHOW_MS)
            _uiState.update { it.copy(error = null) }
            // Стираем ошибку и на общем табло, чтобы она не показалась снова
            vpnController.clearError()
        }
    }

    private companion object {
        const val PING_MIN_MS = 30
        const val PING_MAX_MS = 150
        const val PING_MIN_DELAY_MS = 400L
        const val PING_MAX_DELAY_MS = 1200L
        const val ERROR_SHOW_MS = 6_000L
    }
}