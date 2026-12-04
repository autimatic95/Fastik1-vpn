package com.torbastaev.fastikvpn.ui.screens.home

import com.torbastaev.fastikvpn.core.model.ConnectionState
import com.torbastaev.fastikvpn.core.model.SessionStats
import com.torbastaev.fastikvpn.core.model.VpnError

data class HomeUiState(
    val connectionState: ConnectionState = ConnectionState.DISCONNECTED,
    val ipAddress: String? = null,
    val isIpLoading: Boolean = true,
    val pingMs: Int? = null,
    val isPingLoading: Boolean = false,
    val isPingVisible: Boolean = false,
    val isAuthorized: Boolean = true,
    val error: VpnError? = null,
    val session: SessionStats = SessionStats.EMPTY
)