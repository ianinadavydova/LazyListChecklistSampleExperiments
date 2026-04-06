package org.example.lazylistchecklist.samples

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.SimpleRowCard

private enum class LazyListLayoutInfoMode(
    val label: String,
    val itemCount: Int,
    val summary: String,
) {
    Minimum(
        label = "Minimum demo",
        itemCount = 4,
        summary = "A tiny list where every visible row is easy to inspect.",
    ),
    Maximum(
        label = "Maximum elements",
        itemCount = Int.MAX_VALUE,
        summary = "A virtual list with Int.MAX_VALUE rows to stress LazyColumn count handling.",
    ),
}

private enum class LazyListLayoutInfoTopic(
    val label: String,
    val summary: String,
    val description: String,
    val modeOverride: LazyListLayoutInfoMode? = null,
) {
    Overview(
        label = "Overview",
        summary = "What LazyListLayoutInfo exposes while the list scrolls.",
        description = "This screen mirrors a docs-style page: a lazy sidebar, live property explanations, and a real LazyColumn underneath.",
    ),
    VisibleItemsInfo(
        label = "visibleItemsInfo",
        summary = "The currently measured visible items.",
        description = "Use this to inspect visible indices, offsets, and sizes. This screen shows the current first and last visible index in real time.",
    ),
    ViewportStartOffset(
        label = "viewportStartOffset",
        summary = "The leading edge of the viewport in pixels.",
        description = "This can be negative when content padding extends before the first visible item, so it is useful when checking clipping and padding behavior.",
    ),
    ViewportEndOffset(
        label = "viewportEndOffset",
        summary = "The trailing edge of the viewport in pixels.",
        description = "Together with viewportStartOffset, this defines the active visible window for the lazy list.",
    ),
    TotalItemsCount(
        label = "totalItemsCount",
        summary = "How many logical items the lazy list currently exposes.",
        description = "The minimum mode keeps this very small. The maximum mode pushes it to Int.MAX_VALUE without allocating backing objects.",
    ),
    ViewportSize(
        label = "viewportSize",
        summary = "The measured viewport width and height.",
        description = "Viewport size changes after resize and directly affects visibleItemsInfo, page-scroll behavior, and how many rows are composed.",
    ),
    ReverseLayout(
        label = "reverseLayout",
        summary = "Whether the list is laid out in reverse order.",
        description = "This sample keeps reverseLayout off so the reference values are easier to compare while exploring LazyListLayoutInfo.",
    ),
    BeforeContentPadding(
        label = "beforeContentPadding",
        summary = "Padding before the first list item.",
        description = "This demo deliberately uses non-zero content padding so the before/after padding values are not trivial zeroes.",
    ),
    AfterContentPadding(
        label = "afterContentPadding",
        summary = "Padding after the last list item.",
        description = "Trailing padding affects the final scroll range and can change what looks visible at the bottom edge.",
    ),
    MainAxisItemSpacing(
        label = "mainAxisItemSpacing",
        summary = "Spacing inserted between consecutive items.",
        description = "The demo list uses explicit spacing so this property changes from the default and stays easy to verify visually.",
    ),
    MinimumDemo(
        label = "Minimum demo",
        summary = "A very small real list for manual inspection.",
        description = "This mode keeps the item count tiny so the visible range and total count are easy to reason about.",
        modeOverride = LazyListLayoutInfoMode.Minimum,
    ),
    MaximumElements(
        label = "Maximum elements",
        summary = "A huge virtual list count for stress checks.",
        description = "This mode switches the demo list to Int.MAX_VALUE items while keeping row rendering simple and fully virtualized.",
        modeOverride = LazyListLayoutInfoMode.Maximum,
    ),
}

private data class MinimumLayoutInfoRow(
    val id: Int,
    val title: String,
    val subtitle: String,
)

@Composable
fun LazyListLayoutInfoSidebarSample(onBack: () -> Unit) {
    val minimumRows = remember {
        listOf(
            MinimumLayoutInfoRow(0, "Header row", "Row 0 makes the visible range easy to read at the top of the list."),
            MinimumLayoutInfoRow(1, "Metrics row", "Row 1 sits near the center so viewport size changes are easy to spot."),
            MinimumLayoutInfoRow(2, "Padding row", "Row 2 helps verify beforeContentPadding and mainAxisItemSpacing."),
            MinimumLayoutInfoRow(3, "Footer row", "Row 3 is the last logical item in the minimum dataset."),
        )
    }
    val minimumState = rememberLazyListState()
    val maximumState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(LazyListLayoutInfoMode.Minimum) }
    var selectedTopic by remember { mutableStateOf(LazyListLayoutInfoTopic.Overview) }

    val activeState = if (mode == LazyListLayoutInfoMode.Minimum) minimumState else maximumState
    val visibleRangeText by remember(activeState) {
        derivedStateOf {
            val visible = activeState.layoutInfo.visibleItemsInfo
            if (visible.isEmpty()) {
                "none"
            } else {
                "${visible.first().index}..${visible.last().index}"
            }
        }
    }

    DemoScaffold(
        screen = DemoScreen.LazyListLayoutInfoSidebar,
        notes = listOf(
            "Inspired by the LazyListLayoutInfo reference page layout: a sidebar on one side and a real lazy list on the other.",
            "The sidebar itself is also a LazyColumn, so the whole screen stays inside standard Compose lazy-list primitives.",
            "Use Minimum demo for easy property inspection, then switch to Maximum elements to see the same metrics on an Int.MAX_VALUE virtual list.",
        ),
        onBack = onBack,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val compact = maxWidth < 980.dp
            if (compact) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LazyListLayoutInfoSidebar(
                        selectedTopic = selectedTopic,
                        onSelect = { topic ->
                            selectedTopic = topic
                            topic.modeOverride?.let { mode = it }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                    )
                    LazyListLayoutInfoContent(
                        mode = mode,
                        selectedTopic = selectedTopic,
                        visibleRangeText = visibleRangeText,
                        activeState = activeState,
                        minimumRows = minimumRows,
                        onModeSelected = { mode = it },
                        onJumpToStart = {
                            scope.launch { activeState.scrollToItem(0) }
                        },
                        onJumpToMiddle = {
                            scope.launch {
                                activeState.scrollToItem(
                                    if (mode == LazyListLayoutInfoMode.Minimum) 2 else 1_000_000
                                )
                            }
                        },
                        onJumpToDeep = {
                            scope.launch {
                                activeState.scrollToItem(
                                    if (mode == LazyListLayoutInfoMode.Minimum) minimumRows.lastIndex else 100_000_000
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    LazyListLayoutInfoSidebar(
                        selectedTopic = selectedTopic,
                        onSelect = { topic ->
                            selectedTopic = topic
                            topic.modeOverride?.let { mode = it }
                        },
                        modifier = Modifier
                            .width(280.dp)
                            .fillMaxHeight(),
                    )
                    LazyListLayoutInfoContent(
                        mode = mode,
                        selectedTopic = selectedTopic,
                        visibleRangeText = visibleRangeText,
                        activeState = activeState,
                        minimumRows = minimumRows,
                        onModeSelected = { mode = it },
                        onJumpToStart = {
                            scope.launch { activeState.scrollToItem(0) }
                        },
                        onJumpToMiddle = {
                            scope.launch {
                                activeState.scrollToItem(
                                    if (mode == LazyListLayoutInfoMode.Minimum) 2 else 1_000_000
                                )
                            }
                        },
                        onJumpToDeep = {
                            scope.launch {
                                activeState.scrollToItem(
                                    if (mode == LazyListLayoutInfoMode.Minimum) minimumRows.lastIndex else 100_000_000
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun LazyListLayoutInfoSidebar(
    selectedTopic: LazyListLayoutInfoTopic,
    onSelect: (LazyListLayoutInfoTopic) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "sidebar-header") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "LazyListLayoutInfo",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Sidebar topics",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(LazyListLayoutInfoTopic.entries, key = { it.label }) { topic ->
                val selected = topic == selectedTopic
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(topic) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(
                            text = topic.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            },
                        )
                        Text(
                            text = topic.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LazyListLayoutInfoContent(
    mode: LazyListLayoutInfoMode,
    selectedTopic: LazyListLayoutInfoTopic,
    visibleRangeText: String,
    activeState: LazyListState,
    minimumRows: List<MinimumLayoutInfoRow>,
    onModeSelected: (LazyListLayoutInfoMode) -> Unit,
    onJumpToStart: () -> Unit,
    onJumpToMiddle: () -> Unit,
    onJumpToDeep: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layoutInfo = activeState.layoutInfo

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MarkerCard(
            title = "androidx.compose.foundation LazyListLayoutInfo",
            subtitle = "A docs-style sidebar shell with live metrics from a real LazyColumn. Switch between a tiny dataset and an Int.MAX_VALUE virtual list.",
        )

        ControlStrip {
            LazyListLayoutInfoMode.entries.forEach { entry ->
                Button(onClick = { onModeSelected(entry) }) {
                    Text(entry.label)
                }
            }
            Button(onClick = onJumpToStart) {
                Text("Top")
            }
            Button(onClick = onJumpToMiddle) {
                Text(if (mode == LazyListLayoutInfoMode.Minimum) "Row 2" else "1,000,000")
            }
            Button(onClick = onJumpToDeep) {
                Text(if (mode == LazyListLayoutInfoMode.Minimum) "End" else "100,000,000")
            }
        }

        ControlStrip {
            MetricCard(label = "Mode", value = mode.label)
            MetricCard(label = "Visible range", value = visibleRangeText)
            MetricCard(label = "Total items", value = groupDigits(layoutInfo.totalItemsCount))
            MetricCard(
                label = "Viewport size",
                value = "${layoutInfo.viewportSize.width} x ${layoutInfo.viewportSize.height}",
            )
        }

        ControlStrip {
            MetricCard(label = "viewportStartOffset", value = layoutInfo.viewportStartOffset.toString())
            MetricCard(label = "viewportEndOffset", value = layoutInfo.viewportEndOffset.toString())
            MetricCard(label = "beforeContentPadding", value = layoutInfo.beforeContentPadding.toString())
            MetricCard(label = "afterContentPadding", value = layoutInfo.afterContentPadding.toString())
            MetricCard(label = "mainAxisItemSpacing", value = layoutInfo.mainAxisItemSpacing.toString())
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFF6F4FF),
            ),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = selectedTopic.label,
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = selectedTopic.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Current value: ${currentTopicValue(selectedTopic, mode, activeState, visibleRangeText)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        MarkerCard(
            title = mode.label,
            subtitle = mode.summary,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            state = activeState,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 18.dp,
                top = 16.dp,
                end = 22.dp,
                bottom = 28.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            when (mode) {
                LazyListLayoutInfoMode.Minimum -> {
                    items(minimumRows, key = { it.id }) { row ->
                        SimpleRowCard(
                            title = row.title,
                            subtitle = row.subtitle,
                        )
                    }
                }

                LazyListLayoutInfoMode.Maximum -> {
                    items(mode.itemCount, key = { it }) { index ->
                        MaximumLayoutInfoRow(index = index)
                    }
                }
            }
        }
    }
}

@Composable
private fun MaximumLayoutInfoRow(index: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (index % 2 == 0) Color(0xFFE8F1FF) else Color(0xFFF4F8FF),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Virtual row ${groupDigits(index)}",
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = "This row comes from items(count = Int.MAX_VALUE) and is only composed when it enters the viewport.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun currentTopicValue(
    topic: LazyListLayoutInfoTopic,
    mode: LazyListLayoutInfoMode,
    state: LazyListState,
    visibleRangeText: String,
): String {
    val layoutInfo = state.layoutInfo
    return when (topic) {
        LazyListLayoutInfoTopic.Overview -> "${mode.label}, visible=$visibleRangeText"
        LazyListLayoutInfoTopic.VisibleItemsInfo -> visibleRangeText
        LazyListLayoutInfoTopic.ViewportStartOffset -> layoutInfo.viewportStartOffset.toString()
        LazyListLayoutInfoTopic.ViewportEndOffset -> layoutInfo.viewportEndOffset.toString()
        LazyListLayoutInfoTopic.TotalItemsCount -> groupDigits(layoutInfo.totalItemsCount)
        LazyListLayoutInfoTopic.ViewportSize -> "${layoutInfo.viewportSize.width} x ${layoutInfo.viewportSize.height}"
        LazyListLayoutInfoTopic.ReverseLayout -> layoutInfo.reverseLayout.toString()
        LazyListLayoutInfoTopic.BeforeContentPadding -> layoutInfo.beforeContentPadding.toString()
        LazyListLayoutInfoTopic.AfterContentPadding -> layoutInfo.afterContentPadding.toString()
        LazyListLayoutInfoTopic.MainAxisItemSpacing -> layoutInfo.mainAxisItemSpacing.toString()
        LazyListLayoutInfoTopic.MinimumDemo -> "4 items"
        LazyListLayoutInfoTopic.MaximumElements -> "Int.MAX_VALUE = ${groupDigits(Int.MAX_VALUE)}"
    }
}

private fun groupDigits(value: Int): String =
    value.toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
