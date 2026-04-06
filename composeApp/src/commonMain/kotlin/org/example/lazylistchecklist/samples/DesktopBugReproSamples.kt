package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard

private const val ReverseBugItemSize = 50
private const val ReverseBugViewportSize = 100
private const val FocusBugViewportHeight = 190

private data class BugReproRow(
    val id: Int,
    val title: String,
    val accent: Color,
)

private enum class ReversePartialScenario(val label: String) {
    Column("Reverse column"),
    Row("Reverse row"),
    RowRtl("Reverse row RTL"),
}

@Composable
fun ReversePartialScrollBugSample(onBack: () -> Unit) {
    val rows = remember {
        List(4) { index ->
            BugReproRow(
                id = index,
                title = "Item $index",
                accent = if (index % 2 == 0) Color(0xFFE3F2FD) else Color(0xFFFFF3E0),
            )
        }
    }
    var scenario by remember { mutableStateOf(ReversePartialScenario.Column) }
    val columnState = rememberLazyListState()
    val rowState = rememberLazyListState()
    val rtlRowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val activeState = when (scenario) {
        ReversePartialScenario.Column -> columnState
        ReversePartialScenario.Row -> rowState
        ReversePartialScenario.RowRtl -> rtlRowState
    }
    val visibleRange by remember(scenario) {
        derivedStateOf { visibleRange(activeState) }
    }

    DemoScaffold(
        screen = DemoScreen.ReversePartialScrollBug,
        notes = listOf(
            "This mirrors the ignored desktop reverse-layout half-scroll tests: reverse list, two-item viewport, and a half-item forward scroll.",
            "Press Half forward first. On affected builds, partial offsets or visible order can be wrong after that half-step.",
            "Manual tiny wheel or trackpad gestures are still useful here, but the buttons make the half-step repro deterministic.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            ReversePartialScenario.entries.forEach { choice ->
                Button(onClick = { scenario = choice }) {
                    Text(choice.label)
                }
            }
            Button(onClick = { scope.launch { activeState.scrollToItem(0) } }) {
                Text("Reset")
            }
            Button(onClick = { scope.launch { activeState.scrollBy(-(ReverseBugItemSize / 2f)) } }) {
                Text("Half forward")
            }
            Button(onClick = { scope.launch { activeState.scrollBy(ReverseBugItemSize / 2f) } }) {
                Text("Half back")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Scenario", value = scenario.label, modifier = Modifier.weight(1f))
            MetricCard(
                label = "firstVisibleItemIndex",
                value = activeState.firstVisibleItemIndex.toString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "firstVisibleItemScrollOffset",
                value = activeState.firstVisibleItemScrollOffset.toString(),
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = "Expected after reset: 1..0",
            subtitle = "After Half forward, the official ignored tests expect item 0 to keep index 0 with a positive partial offset while the next item becomes partially visible.",
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
            MetricCard(label = "Viewport", value = "${ReverseBugViewportSize}dp", modifier = Modifier.weight(1f))
            MetricCard(label = "Item size", value = "${ReverseBugItemSize}dp", modifier = Modifier.weight(1f))
        }

        when (scenario) {
            ReversePartialScenario.Column -> {
                LazyColumn(
                    state = columnState,
                    reverseLayout = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(ReverseBugViewportSize.dp),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    items(rows, key = { it.id }) { row ->
                        ReverseBugVerticalItem(row)
                    }
                }
            }

            ReversePartialScenario.Row -> {
                LazyRow(
                    state = rowState,
                    reverseLayout = true,
                    modifier = Modifier
                        .width(ReverseBugViewportSize.dp)
                        .height(86.dp),
                    contentPadding = PaddingValues(0.dp),
                ) {
                    items(rows, key = { it.id }) { row ->
                        ReverseBugHorizontalItem(row)
                    }
                }
            }

            ReversePartialScenario.RowRtl -> {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LazyRow(
                        state = rtlRowState,
                        reverseLayout = true,
                        modifier = Modifier
                            .width(ReverseBugViewportSize.dp)
                            .height(86.dp),
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        items(rows, key = { it.id }) { row ->
                            ReverseBugHorizontalItem(row)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReverseBugVerticalItem(row: BugReproRow) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(ReverseBugItemSize.dp)
            .background(row.accent, shape = MaterialTheme.shapes.medium)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(text = row.title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ReverseBugHorizontalItem(row: BugReproRow) {
    Box(
        modifier = Modifier
            .width(ReverseBugItemSize.dp)
            .height(86.dp)
            .background(row.accent, shape = MaterialTheme.shapes.medium)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = row.id.toString(), style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun FocusTraversalViewportBugSample(onBack: () -> Unit) {
    val rows = remember { List(40) { index -> "Focusable item $index" } }
    var reverseLayout by remember { mutableStateOf(false) }
    val normalState = rememberLazyListState(initialFirstVisibleItemIndex = 18)
    val reverseState = rememberLazyListState(initialFirstVisibleItemIndex = 18)
    val listState = if (reverseLayout) reverseState else normalState
    var focusedIndex by remember { mutableIntStateOf(-1) }
    var requestedFocusIndex by remember { mutableIntStateOf(20) }
    val visibleRange by remember(reverseLayout) {
        derivedStateOf { visibleRange(listState) }
    }
    val scope = rememberCoroutineScope()

    DemoScaffold(
        screen = DemoScreen.FocusTraversalViewportBug,
        notes = listOf(
            "This is a smaller beyond-bounds focus repro than the existing focus demo: fixed small viewport, plain focusable rows, and no click logic.",
            "Focus the last visible row, then keep using keyboard navigation in the same direction. On affected builds focus can stick, skip, or need extra key presses at the viewport edge.",
            "Toggle reverse layout as well, because the ignored desktop focus suite covers both normal and reverse lazy-list traversal.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { reverseLayout = !reverseLayout }) {
                Text(if (reverseLayout) "Reverse layout: on" else "Reverse layout: off")
            }
            Button(
                onClick = {
                    scope.launch { listState.scrollToItem(18) }
                    requestedFocusIndex = 20
                },
            ) {
                Text("Reset middle")
            }
            Button(
                onClick = {
                    requestedFocusIndex = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.index ?: requestedFocusIndex
                },
            ) {
                Text("Focus first visible")
            }
            Button(
                onClick = {
                    requestedFocusIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: requestedFocusIndex
                },
            ) {
                Text("Focus last visible")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Focused row", value = if (focusedIndex >= 0) focusedIndex.toString() else "none", modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
            MetricCard(label = "Reverse", value = reverseLayout.toString(), modifier = Modifier.weight(1f))
        }

        MarkerCard(
            title = "Focus the viewport edge",
            subtitle = "After Focus last visible, use Tab or arrow navigation to move beyond the current viewport. If the bug exists, focus may not move cleanly to the next item.",
        )

        LazyColumn(
            state = listState,
            reverseLayout = reverseLayout,
            modifier = Modifier
                .fillMaxWidth()
                .height(FocusBugViewportHeight.dp),
            contentPadding = PaddingValues(0.dp),
        ) {
            items(rows.indices.toList(), key = { it }) { rowIndex ->
                val focusRequester = remember { FocusRequester() }
                val isFocused = focusedIndex == rowIndex

                LaunchedEffect(requestedFocusIndex) {
                    if (requestedFocusIndex == rowIndex) {
                        focusRequester.requestFocus()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(
                            if (isFocused) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.medium,
                        )
                        .focusRequester(focusRequester)
                        .onFocusChanged {
                            if (it.isFocused) {
                                focusedIndex = rowIndex
                            }
                        }
                        .focusable()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = rows[rowIndex],
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isFocused) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun AnimatedPlacementBugSample(onBack: () -> Unit) {
    val seedRows = remember {
        List(12) { index ->
            BugReproRow(
                id = index,
                title = "Animated item $index",
                accent = when (index % 4) {
                    0 -> Color(0xFFE3F2FD)
                    1 -> Color(0xFFFFF3E0)
                    2 -> Color(0xFFE8F5E9)
                    else -> Color(0xFFF3E5F5)
                },
            )
        }
    }
    var rows by remember { mutableStateOf(seedRows) }
    var reverseLayout by remember { mutableStateOf(false) }
    var tallMode by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val visibleRange by remember {
        derivedStateOf { visibleRange(listState) }
    }

    DemoScaffold(
        screen = DemoScreen.AnimatedPlacementBug,
        notes = listOf(
            "This is a smaller animateItem repro focused on placement bugs: deterministic reorder operations, small viewport, reverseLayout toggle, and variable heights.",
            "Use Reverse data, Rotate, and Toggle tall mode repeatedly. On affected desktop builds you may see overlaps, jumps, wrong final order, or disappearing items.",
            "The combination of animateItem plus reverseLayout or size changes is intentional, because the ignored desktop animation suite covers those shapes.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { rows = rows.reversed() }) {
                Text("Reverse data")
            }
            Button(
                onClick = {
                    if (rows.isNotEmpty()) {
                        rows = rows.drop(1) + rows.first()
                    }
                },
            ) {
                Text("Rotate")
            }
            Button(
                onClick = {
                    if (rows.size >= 4) {
                        rows = rows.chunked(3).reversed().flatten()
                    }
                },
            ) {
                Text("Reverse chunks")
            }
            Button(onClick = { reverseLayout = !reverseLayout }) {
                Text(if (reverseLayout) "reverseLayout: on" else "reverseLayout: off")
            }
            Button(onClick = { tallMode = !tallMode }) {
                Text(if (tallMode) "Tall mode: on" else "Tall mode: off")
            }
            Button(onClick = { rows = seedRows }) {
                Text("Reset")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(4) } }) {
                Text("Scroll 4")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Reverse layout", value = reverseLayout.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Tall mode", value = tallMode.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
        }

        MarkerCard(
            title = "Reorder with animation in a small viewport",
            subtitle = "Watch for row overlap, jumpy placement, wrong final order, or rows disappearing while animated movement is in progress.",
        )

        LazyColumn(
            state = listState,
            reverseLayout = reverseLayout,
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                Card(
                    modifier = Modifier
                        .animateItem()
                        .fillMaxWidth()
                        .height(if (tallMode && row.id % 2 == 0) 88.dp else 56.dp),
                    colors = CardDefaults.cardColors(containerColor = row.accent),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .background(Color(0xFF1E293B), shape = MaterialTheme.shapes.small),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = row.title, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = "Stable id=${row.id}",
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

private fun visibleRange(state: androidx.compose.foundation.lazy.LazyListState): String {
    val visible = state.layoutInfo.visibleItemsInfo
    return if (visible.isEmpty()) {
        "none"
    } else {
        "${visible.first().index}..${visible.last().index}"
    }
}
