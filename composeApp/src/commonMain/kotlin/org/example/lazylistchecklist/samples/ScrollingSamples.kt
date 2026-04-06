package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.SimpleRowCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private enum class ScrollProfile(
    val label: String,
    val rowHeight: Dp,
    val spacing: Dp,
) {
    Default("Default", 56.dp, 8.dp),
    Tiny("Tiny", 2.dp, 2.dp),
    Tall("Tall", 220.dp, 12.dp),
    Spaced("Spaced", 56.dp, 36.dp),
}

@Composable
fun ManualScrollingSample(onBack: () -> Unit) {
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
        screen = DemoScreen.ManualScrolling,
        notes = listOf(
            "Use this as the main smoke screen for trackpad, inertial scrolling, mouse wheel, blank-gap checks, and resize checks.",
            "The rows are intentionally simple and repetitive so visual glitches are easier to spot.",
            "For dual-display and retina/non-retina checks, keep this sample open while moving the window.",
        ),
        onBack = onBack,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "First visible lazy index", value = listState.firstVisibleItemIndex.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
            MetricCard(label = "Total rows", value = "5000", modifier = Modifier.weight(1f))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(5000, key = { it }) { index ->
                SimpleRowCard(
                    title = "Scroll row $index",
                    subtitle = if (index % 100 == 0) {
                        "Marker row $index for jump detection while manually scrolling."
                    } else {
                        "Simple row for smooth-scrolling smoke coverage."
                    },
                )
            }
        }
    }
}

@Composable
fun EndlessAutoScrollSample(onBack: () -> Unit) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var autoScroll by remember { mutableStateOf(true) }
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

    LaunchedEffect(autoScroll) {
        if (!autoScroll) return@LaunchedEffect

        while (isActive) {
            if (listState.canScrollForward) {
                listState.scrollBy(3f)
                delay(16)
            } else {
                listState.scrollToItem(0)
                delay(250)
            }
        }
    }

    DemoScaffold(
        screen = DemoScreen.EndlessAutoScroll,
        notes = listOf(
            "This screen keeps one simple LazyColumn scrolling forever with no data mutation or custom drawing.",
            "When the list reaches the bottom it jumps back to row 0 and continues automatically.",
            "Use Pause if you want to inspect a position, then Resume to continue the loop.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { autoScroll = !autoScroll }) {
                Text(if (autoScroll) "Pause" else "Resume")
            }
            Button(onClick = {
                autoScroll = false
                scope.launch { listState.scrollToItem(0) }
            }) {
                Text("Reset")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Auto scroll", value = autoScroll.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "First visible", value = listState.firstVisibleItemIndex.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(5000, key = { it }) { index ->
                SimpleRowCard(
                    title = "Auto row $index",
                    subtitle = if (index % 250 == 0) {
                        "Marker row $index for endless auto-scroll checks."
                    } else {
                        "Minimal row for continuous scrolling."
                    },
                )
            }
        }
    }
}

@Composable
fun ProgrammaticScrollingSample(onBack: () -> Unit) {
    var profile by remember { mutableStateOf(ScrollProfile.Default) }
    var initialDataIndex by remember { mutableIntStateOf(0) }
    var listInstance by remember { mutableIntStateOf(0) }

    DemoScaffold(
        screen = DemoScreen.ProgrammaticScrolling,
        notes = listOf(
            "Use the profile buttons to switch between tiny, tall, and widely spaced rows without changing the surrounding controls.",
            "The list includes a header and footer so index-based scroll behavior can be checked with non-data items present.",
            "Use Reopen at 1000 to mimic starting the screen from a deep link or programmatic initial position.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            ScrollProfile.entries.forEach { choice ->
                Button(onClick = { profile = choice }) {
                    Text(choice.label)
                }
            }
            Button(
                onClick = {
                    initialDataIndex = 1000
                    listInstance++
                },
            ) {
                Text("Reopen at 1000")
            }
            Button(
                onClick = {
                    initialDataIndex = 0
                    listInstance++
                },
            ) {
                Text("Reopen at top")
            }
        }

        key(profile, listInstance) {
            ProgrammaticScrollingPane(
                profile = profile,
                initialDataIndex = initialDataIndex,
            )
        }
    }
}

@Composable
private fun ColumnScope.ProgrammaticScrollingPane(
    profile: ScrollProfile,
    initialDataIndex: Int,
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = lazyIndexForData(initialDataIndex),
    )
    val lastDataIndex = 1999
    val visibleDataRange by remember {
        derivedStateOf {
            val visible = listState.layoutInfo.visibleItemsInfo
                .map { it.index - 1 }
                .filter { it in 0..lastDataIndex }
            if (visible.isEmpty()) {
                "none"
            } else {
                "${visible.first()}..${visible.last()}"
            }
        }
    }

    ControlStrip {
        Button(onClick = { scope.launch { listState.scrollToItem(lazyIndexForData(0)) } }) {
            Text("scrollTo top")
        }
        Button(onClick = { scope.launch { listState.scrollToItem(lazyIndexForData(1000)) } }) {
            Text("scrollTo 1000")
        }
        Button(onClick = { scope.launch { listState.scrollToItem(lazyIndexForData(lastDataIndex)) } }) {
            Text("scrollTo end")
        }
        Button(onClick = { scope.launch { listState.animateScrollToItem(lazyIndexForData(750)) } }) {
            Text("animate 750")
        }
        Button(onClick = { scope.launch { listState.animateScrollToItem(lazyIndexForData(lastDataIndex)) } }) {
            Text("animate end")
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        MetricCard(label = "Profile", value = profile.label, modifier = Modifier.weight(1f))
        MetricCard(label = "Initial row", value = initialDataIndex.toString(), modifier = Modifier.weight(1f))
        MetricCard(label = "Visible data", value = visibleDataRange, modifier = Modifier.weight(1f))
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxWidth(),
            //.weight(1f),
        contentPadding = demoPaddingValues(),
        verticalArrangement = Arrangement.spacedBy(profile.spacing),
    ) {
        item(key = "header") {
            Column {
                Text(text = "Header item", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = "Data row N lives at lazy index N + 1 in this sample.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }
            /*
            MarkerCard(
                title = "Header item",
                subtitle = "Data row N lives at lazy index N + 1 in this sample.",
            )
             */
        }

        items(2000, key = { it }) { index ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(profile.rowHeight)
                    .background(
                        color = if (index % 2 == 0) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        shape = MaterialTheme.shapes.medium,
                    )
                    /*.padding(horizontal = 14.dp, vertical = 8.dp)*/,
            ) {
                Text(
                    text = "Data row $index",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black,
                )
            }
        }

        item(key = "footer") {
            MarkerCard(
                title = "Footer item",
                subtitle = "Use this to verify the last element remains reachable after repeated scroll actions.",
            )
        }
    }
}

private fun lazyIndexForData(dataIndex: Int): Int = dataIndex + 1

@Composable
fun MultipleListsSample(onBack: () -> Unit) {
    DemoScaffold(
        screen = DemoScreen.MultipleLists,
        notes = listOf(
            "This screen keeps two independent LazyColumns stacked vertically to catch cross-list interference.",
            "Use each panel's buttons repeatedly and ensure the other list does not jump or repaint incorrectly.",
            "This is also a good small-window smoke because both lists stay visible at once.",
        ),
        onBack = onBack,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IndependentListPanel(
                title = "Top list",
                rowPrefix = "Top",
                modifier = Modifier.weight(1f),
            )
            HorizontalDivider()
            IndependentListPanel(
                title = "Bottom list",
                rowPrefix = "Bottom",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun IndependentListPanel(
    title: String,
    rowPrefix: String,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        ControlStrip {
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(100) } }) {
                Text("100")
            }
            Button(onClick = { scope.launch { listState.animateScrollToItem(299) } }) {
                Text("End")
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(300, key = { it }) { index ->
                SimpleRowCard(
                    title = "$rowPrefix row $index",
                    subtitle = "Independent list state should remain isolated.",
                )
            }
        }
    }
}
