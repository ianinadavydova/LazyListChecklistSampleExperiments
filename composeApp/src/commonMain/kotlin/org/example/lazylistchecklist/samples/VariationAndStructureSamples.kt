package org.example.lazylistchecklist.samples

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import lazylistchecklistdemo.composeapp.generated.resources.Res
import lazylistchecklistdemo.composeapp.generated.resources.icon_badge
import lazylistchecklistdemo.composeapp.generated.resources.icon_compass
import lazylistchecklistdemo.composeapp.generated.resources.icon_waves
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.MiniGraphic
import org.example.lazylistchecklist.ui.SimpleRowCard
import org.example.lazylistchecklist.ui.demoPaddingValues
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.sin

private data class GraphicPalette(
    val primary: Color,
    val secondary: Color,
    val accent: Color,
)

private data class RenderedGraphicRow(
    val id: Int,
    val title: String,
    val subtitle: String,
    val palette: GraphicPalette,
)

private data class SvgIconRow(
    val id: Int,
    val title: String,
    val subtitle: String,
    val icon: DrawableResource,
    val tint: Color,
)

private data class NetworkPictureRow(
    val id: Int,
    val title: String,
    val subtitle: String,
    val formatLabel: String,
    val url: String,
    val accent: Color,
)

private data class AnimatedContentRow(
    val id: Int,
    val title: String,
    val subtitle: String,
    val accent: Color,
)

private data class RandomPixelPictureRow(
    val id: Int,
    val title: String,
    val subtitle: String,
)

@Composable
fun RenderedGraphicsSample(onBack: () -> Unit) {
    val rows = remember {
        val palettes = renderedGraphicPalettes()
        List(48) { index ->
            val palette = palettes[index % palettes.size]
            RenderedGraphicRow(
                id = index,
                title = "Rendered row $index",
                subtitle = "Canvas-only graphic inside a plain LazyColumn row.",
                palette = palette,
            )
        }
    }

    DemoScaffold(
        screen = DemoScreen.RenderedGraphics,
        notes = listOf(
            "One LazyColumn using items(rows), with a small Canvas graphic rendered in every row.",
            "There are no controls, no async state, and no row mutation logic in this sample.",
            "Use this to isolate LazyColumn behavior with directly rendered Compose graphics.",
        ),
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                RenderedGraphicRowCard(row)
            }
        }
    }
}

@Composable
private fun RenderedGraphicRowCard(row: RenderedGraphicRow) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Canvas(modifier = Modifier.size(72.dp)) {
                drawRoundRect(
                    color = row.palette.secondary.copy(alpha = 0.45f),
                    cornerRadius = CornerRadius(size.minDimension * 0.24f),
                )
                drawCircle(
                    color = row.palette.primary,
                    radius = size.minDimension * 0.22f,
                    center = Offset(size.width * 0.33f, size.height * 0.34f),
                )
                drawLine(
                    color = row.palette.accent,
                    start = Offset(size.width * 0.18f, size.height * 0.8f),
                    end = Offset(size.width * 0.84f, size.height * 0.26f),
                    strokeWidth = size.minDimension * 0.1f,
                    cap = StrokeCap.Round,
                )
                drawCircle(
                    color = row.palette.secondary,
                    radius = size.minDimension * 0.13f,
                    center = Offset(size.width * 0.74f, size.height * 0.7f),
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = row.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = row.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun FullViewportGraphicsSample(onBack: () -> Unit) {
    val rows = remember {
        val palettes = renderedGraphicPalettes()
        List(10) { index ->
            val palette = palettes[index % palettes.size]
            RenderedGraphicRow(
                id = index,
                title = "Viewport graphic $index",
                subtitle = "Canvas-only row using fillParentMaxHeight() to take the full list viewport.",
                palette = palette,
            )
        }
    }
    val listState = rememberLazyListState()
    val visibleRange by remember {
        derivedStateOf {
            val visible = listState.layoutInfo.visibleItemsInfo
            if (visible.isEmpty()) {
                "none"
            } else {
                "${visible.first().index}..${visible.last().index}"
            }
        }
    }

    DemoScaffold(
        screen = DemoScreen.FullViewportGraphics,
        notes = listOf(
            "Each row uses fillParentMaxHeight() and fillParentMaxWidth(), so one item should occupy the whole list viewport.",
            "Use this to catch blank bands, wrong clipping, resize issues, and visible-item accounting when graphics rows are viewport-sized.",
            "The content stays simple: one LazyColumn, items(rows), and a Canvas that fills each item.",
        ),
        onBack = onBack,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "firstVisibleItemIndex", value = listState.firstVisibleItemIndex.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
            MetricCard(label = "Total items", value = rows.size.toString(), modifier = Modifier.weight(1f))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                Box(
                    modifier = Modifier
                        .fillParentMaxWidth()
                        .fillParentMaxHeight()
                        .background(row.palette.secondary.copy(alpha = 0.22f)),
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = row.palette.secondary.copy(alpha = 0.28f))
                        drawCircle(
                            color = row.palette.primary.copy(alpha = 0.9f),
                            radius = size.minDimension * 0.18f,
                            center = Offset(size.width * 0.24f, size.height * 0.26f),
                        )
                        drawCircle(
                            color = row.palette.secondary,
                            radius = size.minDimension * 0.11f,
                            center = Offset(size.width * 0.78f, size.height * 0.28f),
                        )
                        drawRoundRect(
                            color = row.palette.accent.copy(alpha = 0.92f),
                            topLeft = Offset(size.width * 0.14f, size.height * 0.56f),
                            size = Size(size.width * 0.72f, size.height * 0.2f),
                            cornerRadius = CornerRadius(size.minDimension * 0.08f),
                        )
                        drawLine(
                            color = row.palette.primary,
                            start = Offset(size.width * 0.1f, size.height * 0.82f),
                            end = Offset(size.width * 0.9f, size.height * 0.16f),
                            strokeWidth = size.minDimension * 0.055f,
                            cap = StrokeCap.Round,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = row.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = row.palette.accent,
                        )
                        Text(
                            text = row.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SvgIconsSample(onBack: () -> Unit) {
    val rows = remember {
        val icons = listOf(
            Triple(Res.drawable.icon_badge, Color(0xFF1D4ED8), "Badge"),
            Triple(Res.drawable.icon_compass, Color(0xFFB45309), "Compass"),
            Triple(Res.drawable.icon_waves, Color(0xFF0F766E), "Waves"),
        )

        List(48) { index ->
            val (icon, tint, label) = icons[index % icons.size]
            SvgIconRow(
                id = index,
                title = "SVG row $index",
                subtitle = "$label icon loaded from a local SVG resource.",
                icon = icon,
                tint = tint,
            )
        }
    }

    DemoScaffold(
        screen = DemoScreen.SvgIcons,
        notes = listOf(
            "One LazyColumn using items(rows), with a local SVG icon in every row.",
            "The SVGs are static resources so this sample stays focused on list + SVG rendering only.",
            "Use it to compare behavior against the Canvas-rendered and network-picture samples.",
        ),
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                SvgIconRowCard(row)
            }
        }
    }
}

@Composable
private fun SvgIconRowCard(row: SvgIconRow) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = row.tint.copy(alpha = 0.12f),
                shape = MaterialTheme.shapes.medium,
            ) {
                Box(
                    modifier = Modifier.size(72.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(row.icon),
                        contentDescription = row.title,
                        tint = row.tint,
                        modifier = Modifier.size(40.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = row.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = row.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun NetworkPicturesSample(onBack: () -> Unit) {
    val rows = remember {
        val pictures = listOf(
            NetworkPictureRow(
                id = 0,
                title = "WEBP picture",
                subtitle = "Remote WEBP image.",
                formatLabel = "WEBP",
                url = "https://www.gstatic.com/webp/gallery/1.webp",
                accent = Color(0xFF0F766E),
            ),
            NetworkPictureRow(
                id = 1,
                title = "JPEG picture",
                subtitle = "Remote JPEG image.",
                formatLabel = "JPEG",
                url = "https://upload.wikimedia.org/wikipedia/commons/a/a9/Example.jpg",
                accent = Color(0xFFB45309),
            ),
            NetworkPictureRow(
                id = 2,
                title = "PNG picture",
                subtitle = "Remote PNG image.",
                formatLabel = "PNG",
                url = "https://upload.wikimedia.org/wikipedia/commons/4/47/PNG_transparency_demonstration_1.png",
                accent = Color(0xFF1D4ED8),
            ),
        )

        List(18) { index ->
            val picture = pictures[index % pictures.size]
            picture.copy(
                id = index,
                title = "${picture.formatLabel} row $index",
                subtitle = "${picture.subtitle} Same URL reused to keep the sample deterministic.",
            )
        }
    }

    DemoScaffold(
        screen = DemoScreen.NetworkPictures,
        notes = listOf(
            "One LazyColumn using items(rows), with a network-loaded image in every row.",
            "Rows cover WEBP, JPEG, and PNG using fixed public URLs and only row-local loading/error UI.",
            "There is no simulated refresh logic, no list mutation, and no extra controls in this sample.",
        ),
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                NetworkPictureRowCard(row)
            }
        }
    }
}

@Composable
private fun NetworkPictureRowCard(row: NetworkPictureRow) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NetworkPicture(
                url = row.url,
                contentDescription = row.title,
                modifier = Modifier.size(width = 112.dp, height = 84.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = row.formatLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = row.accent,
                )
                Text(text = row.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = row.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun AnimatedContentSample(onBack: () -> Unit) {
    val rows = remember {
        val accents = listOf(
            Color(0xFF1D4ED8),
            Color(0xFF0F766E),
            Color(0xFFB45309),
            Color(0xFF7C3AED),
        )

        List(36) { index ->
            val accent = accents[index % accents.size]
            AnimatedContentRow(
                id = index,
                title = "Animated row $index",
                subtitle = "Pure Compose animation with a video-like preview card.",
                accent = accent,
            )
        }
    }

    val transition = rememberInfiniteTransition(label = "animated-content")
    val animationLoop by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 2200,
                easing = LinearEasing,
            ),
        ),
        label = "animated-content-loop",
    )

    DemoScaffold(
        screen = DemoScreen.AnimatedContent,
        notes = listOf(
            "One LazyColumn using items(rows), with a pure Compose animated preview in every row.",
            "This sample avoids platform video playback or media interop so it stays focused on LazyColumn behavior.",
            "Use it for content that repaints continuously while scrolling, resizing, or opening deep in the list.",
        ),
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                AnimatedContentRowCard(
                    row = row,
                    animationLoop = animationLoop,
                )
            }
        }
    }
}

@Composable
private fun AnimatedContentRowCard(
    row: AnimatedContentRow,
    animationLoop: Float,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVideoPreview(
                accent = row.accent,
                animationLoop = animationLoop,
                phaseShift = (row.id % 7) * 0.09f,
                modifier = Modifier.size(width = 112.dp, height = 84.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ANIMATED",
                    style = MaterialTheme.typography.labelLarge,
                    color = row.accent,
                )
                Text(text = row.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = row.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AnimatedVideoPreview(
    accent: Color,
    animationLoop: Float,
    phaseShift: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val loop = (animationLoop + phaseShift) % 1f
        val previewCorner = CornerRadius(size.minDimension * 0.12f)
        val previewInset = size.width * 0.08f
        val previewTop = size.height * 0.12f
        val previewSize = Size(
            width = size.width - (previewInset * 2f),
            height = size.height * 0.6f,
        )

        drawRoundRect(
            color = Color(0xFF111827),
            cornerRadius = previewCorner,
        )
        drawRoundRect(
            color = accent.copy(alpha = 0.16f),
            topLeft = Offset(previewInset, previewTop),
            size = previewSize,
            cornerRadius = CornerRadius(size.minDimension * 0.1f),
        )

        val sweepWidth = size.width * 0.18f
        val sweepCenter = (-sweepWidth) + ((size.width + sweepWidth * 2f) * loop)
        drawLine(
            color = Color.White.copy(alpha = 0.18f),
            start = Offset(sweepCenter, previewTop),
            end = Offset(sweepCenter - (previewSize.height * 0.45f), previewTop + previewSize.height),
            strokeWidth = sweepWidth,
            cap = StrokeCap.Round,
        )

        val playPath = Path().apply {
            moveTo(size.width * 0.36f, size.height * 0.29f)
            lineTo(size.width * 0.36f, size.height * 0.53f)
            lineTo(size.width * 0.57f, size.height * 0.41f)
            close()
        }
        drawPath(
            path = playPath,
            color = Color.White.copy(alpha = 0.92f),
        )

        repeat(4) { index ->
            val wave = sin(((loop + (index * 0.11f)) * 2f * PI).toFloat())
            val barHeight = size.height * (0.09f + ((wave + 1f) * 0.12f))
            val barWidth = size.width * 0.04f
            val barX = size.width * (0.66f + (index * 0.06f))
            val barY = size.height * 0.56f - barHeight
            drawRoundRect(
                color = accent.copy(alpha = 0.92f),
                topLeft = Offset(barX, barY),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth, barWidth),
            )
        }

        val trackTop = size.height * 0.8f
        val trackHeight = size.height * 0.08f
        val trackWidth = size.width - (previewInset * 2f)
        drawRoundRect(
            color = Color.White.copy(alpha = 0.18f),
            topLeft = Offset(previewInset, trackTop),
            size = Size(trackWidth, trackHeight),
            cornerRadius = CornerRadius(trackHeight, trackHeight),
        )
        drawRoundRect(
            color = accent,
            topLeft = Offset(previewInset, trackTop),
            size = Size(trackWidth * loop.coerceIn(0.08f, 1f), trackHeight),
            cornerRadius = CornerRadius(trackHeight, trackHeight),
        )
    }
}

@Composable
fun RandomPixelPicturesSample(onBack: () -> Unit) {
    val listState = rememberLazyListState()
    val rows = remember {
        List(5000) { index ->
            RandomPixelPictureRow(
                id = index,
                title = "Random pixels row $index",
                subtitle = "Deterministic unique pixel picture generated from row id $index.",
            )
        }
    }
    val firstVisibleLabel by remember {
        derivedStateOf { listState.firstVisibleItemIndex.toString() }
    }

    DemoScaffold(
        screen = DemoScreen.RandomPixelPictures,
        notes = listOf(
            "This screen is a single LazyColumn with 5000 rows and no mutation or async loading logic.",
            "Each row draws a deterministic random-pixel picture from its item id, and the top strip encodes the id so every picture is unique.",
            "Use it as a long-list stress sample for image-like content without any network, SVG, or media dependency.",
        ),
        onBack = onBack,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Rows", value = rows.size.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "First visible", value = firstVisibleLabel, modifier = Modifier.weight(1f))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                RandomPixelPictureRowCard(row)
            }
        }
    }
}

@Composable
private fun RandomPixelPictureRowCard(row: RandomPixelPictureRow) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RandomPixelPicture(
                seed = row.id,
                modifier = Modifier.size(width = 112.dp, height = 84.dp),
            )

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = row.title, style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = row.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun RandomPixelPicture(
    seed: Int,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val columns = 16
        val rows = 12
        val inset = size.minDimension * 0.06f
        val contentWidth = size.width - (inset * 2f)
        val contentHeight = size.height - (inset * 2f)
        val cellWidth = contentWidth / columns
        val cellHeight = contentHeight / rows

        drawRoundRect(
            color = Color(0xFF111827),
            cornerRadius = CornerRadius(size.minDimension * 0.12f),
        )

        for (y in 0 until rows) {
            for (x in 0 until columns) {
                val color = if (y == 0 && x < 13) {
                    if (((seed shr x) and 1) == 1) {
                        Color(0xFFF8FAFC)
                    } else {
                        Color(0xFF0F172A)
                    }
                } else {
                    deterministicPixelColor(seed = seed, x = x, y = y)
                }

                drawRoundRect(
                    color = color,
                    topLeft = Offset(
                        x = inset + (x * cellWidth),
                        y = inset + (y * cellHeight),
                    ),
                    size = Size(
                        width = cellWidth + 0.5f,
                        height = cellHeight + 0.5f,
                    ),
                    cornerRadius = CornerRadius(1.5f, 1.5f),
                )
            }
        }
    }
}

private fun deterministicPixelColor(
    seed: Int,
    x: Int,
    y: Int,
): Color {
    var value = seed * 0x9E3779B9.toInt()
    value = value xor (x * 0x85EBCA6B.toInt())
    value = value xor (y * 0xC2B2AE35.toInt())
    value = value xor (value ushr 16)
    value *= 0x27D4EB2D
    value = value xor (value ushr 15)

    val red = ((value ushr 16) and 0xFF) / 255f
    val green = ((value ushr 8) and 0xFF) / 255f
    val blue = (value and 0xFF) / 255f

    return Color(
        red = 0.2f + (red * 0.75f),
        green = 0.18f + (green * 0.75f),
        blue = 0.2f + (blue * 0.75f),
        alpha = 1f,
    )
}

private fun renderedGraphicPalettes(): List<GraphicPalette> =
    listOf(
        GraphicPalette(
            primary = Color(0xFF0F766E),
            secondary = Color(0xFF99F6E4),
            accent = Color(0xFF115E59),
        ),
        GraphicPalette(
            primary = Color(0xFFB45309),
            secondary = Color(0xFFFDE68A),
            accent = Color(0xFF92400E),
        ),
        GraphicPalette(
            primary = Color(0xFF7C3AED),
            secondary = Color(0xFFDDD6FE),
            accent = Color(0xFF5B21B6),
        ),
        GraphicPalette(
            primary = Color(0xFF2563EB),
            secondary = Color(0xFFBFDBFE),
            accent = Color(0xFF1D4ED8),
        ),
    )

@Composable
fun StickyHeadersSample(onBack: () -> Unit) {
    val sections = remember { ('A'..'F').map { it.toString() } }

    DemoScaffold(
        screen = DemoScreen.StickyHeaders,
        notes = listOf(
            "Each section header uses stickyHeader with plain section rows underneath.",
            "Use this to check pinning behavior, order, and scroll-to-off-screen behavior around multiple headers.",
            "The rows are intentionally simple so any header overlap or duplication stands out.",
        ),
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            sections.forEach { section ->
                stickyHeader(key = "header-$section") {
                    Surface(
                        tonalElevation = 3.dp,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Section $section",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.titleSmall,
                        )
                    }
                }

                items(20, key = { "$section-$it" }) { index ->
                    SimpleRowCard(
                        title = "Section $section row $index",
                        subtitle = "Sticky header should stay pinned while this section scrolls.",
                    )
                }
            }
        }
    }
}

@Composable
fun LazyRowSample(onBack: () -> Unit) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var wideCards by remember { mutableStateOf(false) }
    val visibleRange by remember {
        derivedStateOf {
            val visible = listState.layoutInfo.visibleItemsInfo
            if (visible.isEmpty()) {
                "none"
            } else {
                "${visible.first().index}..${visible.last().index}"
            }
        }
    }

    DemoScaffold(
        screen = DemoScreen.LazyRow,
        notes = listOf(
            "Use this for horizontal gesture checks on macOS, including trackpad swipes and Magic Mouse wheel gestures.",
            "The scroll buttons cover programmatic horizontal scrolling to start, middle, and end.",
            "Resize the window while horizontally scrolling to look for corruption or jumps.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Start")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(20) } }) {
                Text("Middle")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(59) } }) {
                Text("End")
            }
            Button(onClick = { scope.launch { listState.animateScrollToItem(40) } }) {
                Text("Animate 40")
            }
            Button(onClick = { wideCards = !wideCards }) {
                Text(if (wideCards) "Wide cards: on" else "Wide cards: off")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "firstVisibleItemIndex", value = listState.firstVisibleItemIndex.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
            MetricCard(label = "Card width", value = if (wideCards) "240.dp" else "140.dp", modifier = Modifier.weight(1f))
        }

        LazyRow(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            contentPadding = demoPaddingValues(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(60, key = { it }) { index ->
                Card(
                    modifier = Modifier
                        .width(if (wideCards) 240.dp else 140.dp)
                        .fillMaxHeight(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MiniGraphic(modifier = Modifier.size(96.dp))
                        Text(text = "LazyRow item $index")
                        Text(
                            text = "Items should remain ordered left-to-right and the last card must be reachable.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
