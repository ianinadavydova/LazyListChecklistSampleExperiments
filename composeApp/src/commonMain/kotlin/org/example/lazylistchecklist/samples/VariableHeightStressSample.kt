package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private const val VariableHeightStressItemCount = 50_000
private const val VariableHeightZeroModulo = 211
private const val VariableHeightHugeModulo = 997
private const val VariableHeightVeryHugeModulo = 4_999

@Composable
fun VariableHeightStressSample(onBack: () -> Unit) {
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
    val zeroHeightMarkers = remember {
        interestingIndexes(match = ::isZeroHeightIndex)
    }
    val hugeHeightMarkers = remember {
        interestingIndexes(match = ::isHugeHeightIndex)
    }

    DemoScaffold(
        screen = DemoScreen.VariableHeightStress,
        notes = listOf(
            "This is a 50,000-item LazyColumn with deterministic random-like row heights.",
            "Some rows are exactly 0.dp tall, some are extremely tall, and the rest vary across a wide normal range.",
            "Use the jump buttons to land near zero-height and huge-height markers without adding extra mutation or async list logic.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(zeroHeightMarkers.first()) } }) {
                Text("Zero ${zeroHeightMarkers.first()}")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(hugeHeightMarkers.first()) } }) {
                Text("Huge ${hugeHeightMarkers.first()}")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(10_000) } }) {
                Text("10,000")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(25_000) } }) {
                Text("25,000")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(49_999) } }) {
                Text("End")
            }
            Button(onClick = { scope.launch { listState.animateScrollToItem(hugeHeightMarkers.last()) } }) {
                Text("Animate huge")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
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
            MetricCard(
                label = "Total rows",
                value = groupDigits(VariableHeightStressItemCount),
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Zero markers",
                value = zeroHeightMarkers.joinToString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Huge markers",
                value = hugeHeightMarkers.joinToString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Current first height",
                value = "${variableHeightFor(listState.firstVisibleItemIndex)} dp",
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = "Variable-height stress list",
            subtitle = "Rows use items(count = 50,000). Multiples of 211 collapse to 0.dp, multiples of 997 become huge, and multiples of 4,999 become very huge.",
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
           // contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(count = VariableHeightStressItemCount, key = { it }) { index ->
                VariableHeightRow(index = index)
            }
        }
    }
}

@Composable
private fun VariableHeightRow(index: Int) {
    val height = variableHeightFor(index)
    val kind = heightKind(index)
    val containerColor = when (kind) {
        VariableHeightKind.Zero -> Color(0xFFD7CCC8)
        VariableHeightKind.Huge -> Color(0xFFFFECB3)
        VariableHeightKind.VeryHuge -> Color(0xFFFFCDD2)
        VariableHeightKind.Normal -> if (index % 2 == 0) Color(0xFFE3F2FD) else Color(0xFFE8F5E9)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(height.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
        ),
    ) {
        if (height > 0) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(containerColor)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                if (height < 40) {
                    Text(
                        text = "#$index · ${height}dp",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                    )
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.align(Alignment.TopStart),
                    ) {
                        Text(
                            text = "Variable row $index",
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${kind.label} height = ${height}dp",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = if (height >= 180) 2 else 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (height >= 360) {
                            Text(
                                text = "Very tall marker for viewport jumps and offset checks.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class VariableHeightKind(val label: String) {
    Zero("Zero"),
    Normal("Normal"),
    Huge("Huge"),
    VeryHuge("Very huge"),
}

private fun variableHeightFor(index: Int): Int {
    val normalized = positivePseudoRandom(index)
    return when {
        isZeroHeightIndex(index) -> 0
        index != 0 && index % VariableHeightVeryHugeModulo == 0 -> 900 + (normalized % 260)
        index != 0 && index % VariableHeightHugeModulo == 0 -> 420 + (normalized % 280)
        else -> 18 + (normalized % 180)
    }
}

private fun heightKind(index: Int): VariableHeightKind =
    when {
        isZeroHeightIndex(index) -> VariableHeightKind.Zero
        index != 0 && index % VariableHeightVeryHugeModulo == 0 -> VariableHeightKind.VeryHuge
        index != 0 && index % VariableHeightHugeModulo == 0 -> VariableHeightKind.Huge
        else -> VariableHeightKind.Normal
    }

private fun isZeroHeightIndex(index: Int): Boolean =
    index != 0 && index % VariableHeightZeroModulo == 0

private fun isHugeHeightIndex(index: Int): Boolean =
    index != 0 && (index % VariableHeightHugeModulo == 0 || index % VariableHeightVeryHugeModulo == 0)

private fun positivePseudoRandom(index: Int): Int {
    val value = index.toLong() * 1_103_515_245L + 12_345L
    return ((value and 0x7fff_ffffL).toInt())
}

private fun interestingIndexes(match: (Int) -> Boolean): List<Int> {
    val markers = mutableListOf<Int>()
    var index = 1
    while (index < VariableHeightStressItemCount && markers.size < 3) {
        if (match(index)) {
            markers += index
        }
        index++
    }
    index = VariableHeightStressItemCount / 2
    while (index < VariableHeightStressItemCount && markers.size < 5) {
        if (match(index)) {
            markers += index
        }
        index++
    }
    index = VariableHeightStressItemCount - 1
    while (index > 0 && markers.size < 6) {
        if (match(index)) {
            markers += index
        }
        index--
    }
    return markers.distinct().sorted()
}

private fun groupDigits(value: Int): String =
    value.toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
