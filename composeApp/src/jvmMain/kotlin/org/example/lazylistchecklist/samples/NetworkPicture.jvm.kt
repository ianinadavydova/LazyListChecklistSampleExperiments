package org.example.lazylistchecklist.samples

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

private sealed interface NetworkPictureState {
    data object Loading : NetworkPictureState

    data class Loaded(val bitmap: ImageBitmap) : NetworkPictureState

    data class Error(val message: String) : NetworkPictureState
}

private val networkPictureCache = ConcurrentHashMap<String, NetworkPictureState>()

@Composable
actual fun NetworkPicture(
    url: String,
    contentDescription: String,
    modifier: Modifier,
) {
    val state by produceState<NetworkPictureState>(
        initialValue = networkPictureCache[url] ?: NetworkPictureState.Loading,
        key1 = url,
    ) {
        val cached = networkPictureCache[url]
        if (cached != null) {
            value = cached
            return@produceState
        }

        val loadedState = loadNetworkPicture(url)
        networkPictureCache[url] = loadedState
        value = loadedState
    }

    when (val current = state) {
        is NetworkPictureState.Loaded -> Image(
            bitmap = current.bitmap,
            contentDescription = contentDescription,
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop,
        )

        NetworkPictureState.Loading -> NetworkPicturePlaceholder(
            text = "Loading",
            modifier = modifier,
        )

        is NetworkPictureState.Error -> NetworkPicturePlaceholder(
            text = current.message,
            modifier = modifier,
        )
    }
}

@Composable
private fun NetworkPicturePlaceholder(
    text: String,
    modifier: Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

private suspend fun loadNetworkPicture(url: String): NetworkPictureState = withContext(Dispatchers.IO) {
    runCatching {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 10_000
            readTimeout = 10_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "LazyListChecklistDemo/1.0")
        }

        try {
            connection.inputStream.use { input ->
                NetworkPictureState.Loaded(input.readBytes().decodeToImageBitmap())
            }
        } finally {
            connection.disconnect()
        }
    }.getOrElse { error ->
        NetworkPictureState.Error(error.message ?: "Load failed")
    }
}
