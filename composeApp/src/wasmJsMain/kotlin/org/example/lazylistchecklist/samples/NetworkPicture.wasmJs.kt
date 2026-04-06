package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
actual fun NetworkPicture(
    url: String,
    contentDescription: String,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(Color(0xFFEAF2FF))
            .border(1.dp, Color(0xFFB9CAE9), MaterialTheme.shapes.medium)
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "Web placeholder\n${url.substringAfterLast('/').substringBefore('?')}",
            modifier = Modifier.fillMaxSize(),
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF304769),
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
