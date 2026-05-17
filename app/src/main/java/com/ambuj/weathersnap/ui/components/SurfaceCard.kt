// app/src/main/java/com/ambuj/weathersnap/ui/components/SurfaceCard.kt
package com.ambuj.weathersnap.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.ambuj.weathersnap.ui.theme.SurfaceCard
import com.ambuj.weathersnap.ui.theme.SurfaceOutline

@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier,
    contentPadding: androidx.compose.ui.unit.Dp = 20.dp,
    background: Color = SurfaceCard,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(background)
            .border(1.dp, SurfaceOutline, RoundedCornerShape(22.dp))
            .padding(contentPadding)
    ) {
        content()
    }
}
