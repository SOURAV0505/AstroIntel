package com.astrointel.jyotish.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.astrointel.jyotish.ui.theme.ElectricMagenta
import com.astrointel.jyotish.ui.theme.LiquidGold
import com.astrointel.jyotish.ui.theme.RadioCyan
import com.astrointel.jyotish.ui.theme.SolarOrange
import com.astrointel.jyotish.ui.theme.TextMuted
import com.astrointel.jyotish.ui.theme.TextPrimary

@Composable
fun LoadingOverlay(message: String = androidx.compose.ui.res.stringResource(com.astrointel.jyotish.R.string.birth_computing)) {
    Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = RadioCyan, modifier = Modifier.size(40.dp))
            Spacer(Modifier.height(12.dp))
            Text(message, color = TextPrimary, fontWeight = FontWeight.SemiBold)
            Text(
                androidx.compose.ui.res.stringResource(com.astrointel.jyotish.R.string.loading_engine_note),
                color = TextMuted
            )
        }
    }
}

@Composable
fun ErrorBanner(message: String, onRetry: (() -> Unit)? = null) {
    GlassCard {
        Text(
            androidx.compose.ui.res.stringResource(com.astrointel.jyotish.R.string.error_attention),
            color = SolarOrange,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(6.dp))
        Text(message, color = TextPrimary)
        if (onRetry != null) {
            TextButton(onClick = onRetry) {
                Text(androidx.compose.ui.res.stringResource(com.astrointel.jyotish.R.string.action_retry), color = RadioCyan)
            }
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    GlassCard {
        Text(title, color = LiquidGold, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(body, color = TextMuted, textAlign = TextAlign.Start)
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(12.dp))
            NeonButton(actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun SnackbarLine(message: String, onDismiss: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(message, color = RadioCyan, modifier = Modifier.weight(1f))
        TextButton(onClick = onDismiss) {
            Text("OK", color = ElectricMagenta)
        }
    }
}
