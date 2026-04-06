package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard

private const val ZeroViewportPaddingRowCount = 200
private const val ScrollIndicatorOverflowRowCount = Int.MAX_VALUE
private const val ScrollIndicatorOverflowRowHeight = 64

@Composable
fun NegativeInitialIndexSample(onBack: () -> Unit) {
    var showRepro by remember { mutableStateOf(false) }

    DemoScaffold(
        screen = DemoScreen.NegativeInitialIndex,
        notes = listOf(
            "This screen keeps the app safe until you press the trigger button.",
            "The repro uses rememberLazyListState(initialFirstVisibleItemIndex = -1) on a plain LazyColumn.",
            "If Compose rejects invalid initial state cleanly, it should throw an argument error up front instead of crashing deeper in lazy-list internals.",
        ),
        onBack = onBack,
    ) {
        if (!showRepro) {
            MarkerCard(
                title = "Potential invalid-initial-state crash",
                subtitle = "Press the trigger button to compose LazyColumn with rememberLazyListState(initialFirstVisibleItemIndex = -1).",
            )

            Button(onClick = { showRepro = true }) {
                Text("Trigger negative initial index repro")
            }
        } else {
            val listState = rememberLazyListState(initialFirstVisibleItemIndex = -1)

            MarkerCard(
                title = "Negative initial index is now active",
                subtitle = "If the app survives, that already means Compose normalized or tolerated the invalid value on this build.",
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(count = 20) { index ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    ) {
                        Text(
                            text = "Row $index",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ZeroViewportPaddingSemanticsSample(onBack: () -> Unit) {
    var viewportHeight by remember { mutableStateOf(0.dp) }
    var contentPadding by remember { mutableStateOf(96.dp) }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 50)

    val viewportHeightPx by remember {
        derivedStateOf { listState.layoutInfo.viewportSize.height }
    }
    val beforePaddingPx by remember {
        derivedStateOf { listState.layoutInfo.beforeContentPadding }
    }
    val afterPaddingPx by remember {
        derivedStateOf { listState.layoutInfo.afterContentPadding }
    }
    val semanticsViewportLength by remember {
        derivedStateOf { viewportHeightPx - beforePaddingPx - afterPaddingPx }
    }
    val visibleIndexes by remember {
        derivedStateOf { listState.layoutInfo.visibleItemsInfo.map { it.index } }
    }

    DemoScaffold(
        screen = DemoScreen.ZeroViewportPaddingSemantics,
        notes = listOf(
            "This keeps the content shape plain: one LazyColumn, one rememberLazyListState, and one items(count) block.",
            "With viewport height 0.dp and large content padding, visibleItemsInfo may still report an anchor item even though nothing is actually visible.",
            "The semantics path also computes viewport minus content padding, which can become negative in this configuration.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { viewportHeight = 0.dp }) {
                Text("Viewport 0")
            }
            Button(onClick = { viewportHeight = 40.dp }) {
                Text("Viewport 40")
            }
            Button(onClick = { viewportHeight = 120.dp }) {
                Text("Viewport 120")
            }
            Button(onClick = { contentPadding = 0.dp }) {
                Text("Padding 0")
            }
            Button(onClick = { contentPadding = 48.dp }) {
                Text("Padding 48")
            }
            Button(onClick = { contentPadding = 96.dp }) {
                Text("Padding 96")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Viewport px",
                value = viewportHeightPx.toString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Padding px",
                value = "${beforePaddingPx}+${afterPaddingPx}",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Semantics viewport",
                value = semanticsViewportLength.toString(),
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Visible count",
                value = visibleIndexes.size.toString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Visible indexes",
                value = if (visibleIndexes.isEmpty()) "none" else visibleIndexes.joinToString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "First visible",
                value = listState.firstVisibleItemIndex.toString(),
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = "Zero-height list with positive padding",
            subtitle = "If the API were strictly visibility-based, visibleItemsInfo would be empty here. If semantics viewport length were clamped, it would not go negative.",
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color.Red)
                .background(Color(0x1AFF0000)),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(viewportHeight),
                contentPadding = PaddingValues(vertical = contentPadding),
            ) {
                items(count = ZeroViewportPaddingRowCount, key = { it }) { index ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(36.dp)
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (index % 2 == 0) {
                                Color(0xFFE3F2FD)
                            } else {
                                Color(0xFFFFF3E0)
                            },
                        ),
                    ) {
                        Text(
                            text = "Row $index",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ScrollIndicatorOverflowSample(onBack: () -> Unit) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val scrollIndicator = listState.scrollIndicatorState
    val contentSizeText by remember {
        derivedStateOf { scrollIndicator?.contentSize?.toString() ?: "null" }
    }
    val scrollOffsetText by remember {
        derivedStateOf { scrollIndicator?.scrollOffset?.toString() ?: "null" }
    }
    val viewportSizeText by remember {
        derivedStateOf { scrollIndicator?.viewportSize?.toString() ?: "null" }
    }
    val firstVisibleText by remember {
        derivedStateOf { listState.firstVisibleItemIndex.toString() }
    }

    DemoScaffold(
        screen = DemoScreen.ScrollIndicatorOverflow,
        notes = listOf(
            "This is a plain LazyColumn with items(count = Int.MAX_VALUE). There is no extra header item, so it avoids the known interval-count overflow crash.",
            "The purpose is narrower: show that scrollIndicatorState uses Int math for contentSize and scrollOffset and can overflow even when the list itself renders.",
            "The ScrollIndicatorState contract says contentSize should be non-negative, so a negative value here is a real API bug, not just a stress oddity.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(1_000_000) } }) {
                Text("1,000,000")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(50_000_000) } }) {
                Text("50,000,000")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(Int.MAX_VALUE / 2) } }) {
                Text("Midpoint")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Indicator content",
                value = contentSizeText,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Indicator offset",
                value = scrollOffsetText,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Indicator viewport",
                value = viewportSizeText,
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "First visible",
                value = firstVisibleText,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Total rows",
                value = groupDigits(Int.MAX_VALUE),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Row height",
                value = "${ScrollIndicatorOverflowRowHeight}dp",
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = "Huge virtual list with scroll-indicator math",
            subtitle = "If Indicator content becomes negative, Compose is violating its own non-negative ScrollIndicatorState contract under a valid virtual list configuration.",
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(count = ScrollIndicatorOverflowRowCount) { index ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ScrollIndicatorOverflowRowHeight.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (index % 2 == 0) Color(0xFFE8F5E9) else Color(0xFFE3F2FD),
                    ),
                ) {
                    Text(
                        text = "Virtual row ${groupDigits(index)}",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun InfiniteContentPaddingSample(onBack: () -> Unit) {
    var showRepro by remember { mutableStateOf(false) }

    DemoScaffold(
        screen = DemoScreen.InfiniteContentPadding,
        notes = listOf(
            "This keeps the screen safe until you trigger the repro.",
            "The repro uses contentPadding = PaddingValues(vertical = Dp.Infinity) on a plain LazyColumn.",
            "PaddingValues accepts Infinity because it only rejects negative values, but LazyList later converts it to Int.MAX_VALUE pixels and adds it with plain Int math.",
        ),
        onBack = onBack,
    ) {
        if (!showRepro) {
            MarkerCard(
                title = "Potential infinite-padding overflow",
                subtitle = "Press the trigger button to compose a plain LazyColumn with Dp.Infinity content padding on the main axis.",
            )

            Button(onClick = { showRepro = true }) {
                Text("Trigger infinite content padding repro")
            }
        } else {
            MarkerCard(
                title = "Infinite content padding is now active",
                subtitle = "If the app survives, inspect whether the list renders, clamps, or reports obviously broken viewport values.",
            )

            SimpleEdgeCaseList(
                contentPadding = PaddingValues(vertical = Dp.Infinity),
            )
        }
    }
}

@Composable
fun InfiniteSpacingSample(onBack: () -> Unit) {
    var showRepro by remember { mutableStateOf(false) }

    DemoScaffold(
        screen = DemoScreen.InfiniteSpacing,
        notes = listOf(
            "This keeps the screen safe until you trigger the repro.",
            "The repro uses verticalArrangement = Arrangement.spacedBy(Dp.Infinity) on a plain LazyColumn.",
            "Arrangement.spacedBy() does not reject Infinity, and LazyList later uses the rounded spacing as a raw Int spacing value.",
        ),
        onBack = onBack,
    ) {
        if (!showRepro) {
            MarkerCard(
                title = "Potential infinite-spacing overflow",
                subtitle = "Press the trigger button to compose a plain LazyColumn with Arrangement.spacedBy(Dp.Infinity).",
            )

            Button(onClick = { showRepro = true }) {
                Text("Trigger infinite spacing repro")
            }
        } else {
            MarkerCard(
                title = "Infinite spacing is now active",
                subtitle = "If the app survives, check whether item spacing collapses, overflows, or produces obviously incorrect viewport/item math.",
            )

            SimpleEdgeCaseList(
                verticalArrangement = Arrangement.spacedBy(Dp.Infinity),
            )
        }
    }
}

@Composable
fun UnspecifiedSpacingSample(onBack: () -> Unit) {
    var showRepro by remember { mutableStateOf(false) }

    DemoScaffold(
        screen = DemoScreen.UnspecifiedSpacing,
        notes = listOf(
            "This keeps the screen safe until you trigger the repro.",
            "The repro uses verticalArrangement = Arrangement.spacedBy(Dp.Unspecified) on a plain LazyColumn.",
            "Unlike PaddingValues, Arrangement.spacedBy() does not reject Dp.Unspecified. The rounded pixel conversion path is expected to coerce NaN to 0, which makes this an API-consistency check.",
        ),
        onBack = onBack,
    ) {
        if (!showRepro) {
            MarkerCard(
                title = "Unspecified spacing consistency check",
                subtitle = "Press the trigger button to compose a plain LazyColumn with Arrangement.spacedBy(Dp.Unspecified).",
            )

            Button(onClick = { showRepro = true }) {
                Text("Trigger unspecified spacing repro")
            }
        } else {
            MarkerCard(
                title = "Unspecified spacing is now active",
                subtitle = "If the app survives and rows look normally spaced, Compose probably converted Dp.Unspecified to 0 instead of rejecting it.",
            )

            SimpleEdgeCaseList(
                verticalArrangement = Arrangement.spacedBy(Dp.Unspecified),
            )
        }
    }
}

@Composable
private fun ColumnScope.SimpleEdgeCaseList(
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(6.dp),
) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        contentPadding = contentPadding,
        verticalArrangement = verticalArrangement,
    ) {
        items(count = 20) { index ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (index % 2 == 0) Color(0xFFE8F5E9) else Color(0xFFE3F2FD),
                ),
            ) {
                Text(
                    text = "Row $index",
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
        }
    }
}

private fun groupDigits(value: Int): String =
    value.toString().reversed().chunked(3).joinToString(",").reversed()
