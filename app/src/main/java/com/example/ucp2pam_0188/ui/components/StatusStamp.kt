package com.example.ucp2pam_0188.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.ucp2pam_0188.data.model.HewanStatus
import com.example.ucp2pam_0188.ui.theme.TernakShapes

@Composable
fun StatusStamp(
    status: HewanStatus,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val (bg, fg, dot) = when (status) {
        HewanStatus.TERSEDIA -> Triple(
            colors.primaryContainer,
            colors.onPrimaryContainer,
            colors.primary
        )
        HewanStatus.TERJUAL -> Triple(
            colors.tertiaryContainer,
            colors.onTertiaryContainer,
            colors.tertiary
        )
    }

    Surface(
        color = bg,
        shape = TernakShapes.Stamp,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(dot)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelMedium,
                color = fg
            )
        }
    }
}
