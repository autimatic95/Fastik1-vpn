package com.torbastaev.fastikvpn.vpn

import com.torbastaev.fastikvpn.core.model.VpnError

class VpnStartException(
    val error: VpnError,
    cause: Throwable? = null
) : Exception(cause?.message, cause)