// app/src/main/java/com/ambuj/weathersnap/ui/components/Buttons.kt
package com.ambuj.weathersnap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ambuj.weathersnap.ui.theme.AccentDark
import com.ambuj.weathersnap.ui.theme.AccentLime
import com.ambuj.weathersnap.ui.theme.SurfaceOutline
import com.ambuj.weathersnap.ui.theme.TextPrimary

@Composable
fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(AccentLime)   // Always lime green — no transparent/invisible state
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp)
    ) {
        Text(
            text = text,
            color = AccentDark,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = if (!enabled) Modifier.alpha(0.5f) else Modifier
        )
    }
}

@Composable
fun OutlinePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(AccentDark)
            .border(1.dp, SurfaceOutline, RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp)
    ) {
        Text(
            text = text,
            color = TextPrimary,
            style = MaterialTheme.typography.labelLarge
        )
    }
}
