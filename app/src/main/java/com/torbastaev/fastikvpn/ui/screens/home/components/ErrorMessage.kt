package com.torbastaev.fastikvpn.ui.screens.home.components

import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.torbastaev.fastikvpn.R
import com.torbastaev.fastikvpn.core.constants.AnimationConstants
import com.torbastaev.fastikvpn.core.constants.Dimens
import com.torbastaev.fastikvpn.core.model.VpnError
import com.torbastaev.fastikvpn.core.theme.FastikTheme

@Composable
fun ErrorMessage(
    error: VpnError?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.ErrorMessageHeight),
        contentAlignment = Alignment.Center
    ) {

        Crossfade(
            targetState = error,
            animationSpec = tween(durationMillis = AnimationConstants.FADE_MS),
            label = "errorMessage"
        ) { current ->
            if (current != null) {
                Text(
                    text = stringResource(errorTextRes(current)),
                    style = MaterialTheme.typography.bodyMedium,
                    color = FastikTheme.colors.error,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = Dimens.ScreenPadding)
                )
            }
        }
    }
}

// Выбирает текст для каждой ошибки.

@StringRes
private fun errorTextRes(error: VpnError): Int = when (error) {
    VpnError.INVALID_SERVER_LINK -> R.string.error_invalid_link
    VpnError.TUNNEL_NOT_CREATED -> R.string.error_tunnel
    VpnError.CORE_START_FAILED -> R.string.error_core
    VpnError.SERVER_UNREACHABLE -> R.string.error_server_unreachable
    VpnError.UNKNOWN -> R.string.error_unknown
}