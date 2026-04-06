package org.example.lazylistchecklist.samples

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun NetworkPicture(
    url: String,
    contentDescription: String,
    modifier: Modifier,
)
