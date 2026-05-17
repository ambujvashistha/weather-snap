// app/src/main/java/com/ambuj/weathersnap/ui/components/HeaderCard.kt
package com.ambuj.weathersnap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ambuj.weathersnap.ui.theme.AccentDark
import com.ambuj.weathersnap.ui.theme.AccentLime
import com.ambuj.weathersnap.ui.theme.AccentLimeSoft
import com.ambuj.weathersnap.ui.theme.HeaderAccentDark
import com.ambuj.weathersnap.ui.theme.HeaderButtonText
import com.ambuj.weathersnap.ui.theme.TextPrimary

@Composable
fun HeaderCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(AccentLimeSoft, AccentLime)
                )
            )
            .heightIn(min = 88.dp)
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = HeaderAccentDark,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = HeaderAccentDark.copy(alpha = 0.75f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(HeaderAccentDark)
                        .clickable(onClick = onActionClick)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = actionLabel,
                        color = HeaderButtonText,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
