package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.RendererSelection
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private const val RendererStressItemCount = 5_000_000

@Composable
fun RendererGradientStressSample(
    onBack: () -> Unit,
    currentRendererLabel: String?,
    onRendererSelected: (RendererSelection) -> Unit,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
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
        screen = DemoScreen.RendererGradientStress,
        notes = listOf(
            "This screen is for Desktop renderer comparison. The renderer buttons relaunch the app with a different SKIKO_RENDER_API value.",
            "The list itself stays simple: one LazyColumn, items(count = 5_000_000), no data mutation, and deterministic per-row gradients.",
            "The Software button uses SOFTWARE_COMPAT because it is the safer Skiko software path for manual testing on macOS.",
            "Use deep jumps like 1,000,000 or 4,999,999 to compare renderer behavior under heavy virtualization and long scroll ranges.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            RendererSelection.entries.forEach { selection ->
                Button(onClick = { onRendererSelected(selection) }) {
                    Text(selection.label)
                }
            }
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(1_000_000) } }) {
                Text("1,000,000")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(4_999_999) } }) {
                Text("4,999,999")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Renderer",
                value = currentRendererLabel ?: "Not desktop",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "First visible",
                value = listState.firstVisibleItemIndex.toString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Visible range",
                value = visibleRange,
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = "5,000,000 deterministic gradient rows",
            subtitle = "Every row uses a different index-derived gradient without allocating a backing list. Compare scrolling, redraw, flicker, and clipping across renderer relaunches.",
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(
                count = RendererStressItemCount,
                key = { it },
            ) { index ->
                RendererGradientRow(index = index)
            }
        }
    }
}

@Composable
private fun RendererGradientRow(index: Int) {
    val start = gradientColor(index, salt = 11)
    val middle = gradientColor(index, salt = 23)
    val end = gradientColor(index, salt = 37)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .background(
                brush = Brush.linearGradient(
                    listOf(start, middle, end),
                ),
                shape = MaterialTheme.shapes.large,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .height(52.dp)
                .weight(0.18f)
                .background(
                    color = Color.White.copy(alpha = 0.18f),
                    shape = MaterialTheme.shapes.medium,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = index.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
        }

        Column(
            modifier = Modifier.weight(0.82f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Gradient row $index",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Renderer stress marker $index",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.92f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun gradientColor(index: Int, salt: Int): Color {
    val mixed = index * 1103515245 + salt * 12345
    val red = 48 + ((mixed ushr 16) and 0x7F)
    val green = 64 + ((mixed ushr 8) and 0x7F)
    val blue = 96 + (mixed and 0x7F)
    return Color(red, green, blue)
}
