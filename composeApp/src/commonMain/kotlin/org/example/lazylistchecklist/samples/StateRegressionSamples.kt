package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private enum class InteractiveRegressionMode(val label: String) {
    TextFields("BasicTextField rows"),
    DynamicModifier("Dynamic row 0 modifier"),
}

@Composable
fun StateReinitScrollRegressionSample(onBack: () -> Unit) {
    var rowCount by remember { mutableIntStateOf(0) }
    var stateVersion by remember { mutableIntStateOf(1) }
    var listState by remember { mutableStateOf(LazyListState()) }
    val rows by remember(rowCount) {
        derivedStateOf { List(rowCount) { index -> "Regression row $index" } }
    }
    val scope = rememberCoroutineScope()
    val visibleRange by remember(listState) {
        derivedStateOf { visibleRange(listState) }
    }

    DemoScaffold(
        screen = DemoScreen.StateReinitScrollRegression,
        notes = listOf(
            "This mirrors compose-multiplatform issue #3551: replace LazyListState after the previous dataset was not scrollable, then try mouse wheel or trackpad scrolling.",
            "Follow the original repro path: press 10 items, then 100 items, then try wheel scrolling. On affected desktop builds the scrollbar still moves while wheel scrolling stops.",
            "The list viewport is fixed so 10 rows fit and 100 rows definitely require scrolling.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(
                onClick = {
                    rowCount = 10
                    listState = LazyListState()
                    stateVersion += 1
                },
            ) {
                Text("10 items")
            }
            Button(
                onClick = {
                    rowCount = 100
                    listState = LazyListState()
                    stateVersion += 1
                },
            ) {
                Text("100 items")
            }
            Button(
                onClick = {
                    rowCount = 0
                    listState = LazyListState()
                    stateVersion += 1
                },
            ) {
                Text("Empty")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(
                onClick = {
                    if (rowCount > 0) {
                        scope.launch { listState.animateScrollToItem((rowCount - 1).coerceAtLeast(0)) }
                    }
                },
            ) {
                Text("End")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Rows", value = rowCount.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "State version", value = stateVersion.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
        }

        MarkerCard(
            title = "Issue #3551 repro shape",
            subtitle = "If the old regression returns, scrolling by wheel/trackpad stops after the 10 -> 100 replacement path, while the desktop scrollbar keeps working.",
        )

        StateRegressionLazyListBox(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = demoPaddingValues(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                items(rows) { label ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    ) {
                        Text(
                            text = label,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun InteractiveContentRegressionSample(onBack: () -> Unit) {
    val rows = remember { List(1000) { it } }
    var mode by remember { mutableStateOf(InteractiveRegressionMode.TextFields) }
    var stateVersion by remember { mutableIntStateOf(1) }
    var listState by remember { mutableStateOf(LazyListState()) }
    val scope = rememberCoroutineScope()
    val visibleRange by remember(listState) {
        derivedStateOf { visibleRange(listState) }
    }

    DemoScaffold(
        screen = DemoScreen.InteractiveContentRegression,
        notes = listOf(
            "This screen mirrors the reduced desktop Skiko tests for lazy lists with alternating BasicTextField rows and with one dynamic pointerInput modifier on row 0.",
            "Switch between the two modes and verify wheel or trackpad scrolling still works. Use Recreate state to combine the content shape with state replacement as well.",
            "The content stays intentionally minimal and close to the regression tests: no reordering, no async work, and one simple mode switch.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            InteractiveRegressionMode.entries.forEach { choice ->
                Button(onClick = { mode = choice }) {
                    Text(choice.label)
                }
            }
            Button(
                onClick = {
                    listState = LazyListState()
                    stateVersion += 1
                },
            ) {
                Text("Recreate state")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.animateScrollToItem(150) } }) {
                Text("animate 150")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Mode", value = mode.label, modifier = Modifier.weight(1f))
            MetricCard(label = "State version", value = stateVersion.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
        }

        MarkerCard(
            title = "Skiko lazy-list regression content",
            subtitle = "BasicTextField rows and a single dynamic modifier on row 0 are both known desktop regression shapes for scroll/input handling.",
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            //contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rows, key = { it }) { rowIndex ->
                when (mode) {
                    InteractiveRegressionMode.TextFields -> {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                        ) {
                            BasicTextField(
                                value = "Text $rowIndex",
                                onValueChange = {},
                                enabled = rowIndex % 2 == 0,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant,
                                        shape = MaterialTheme.shapes.small,
                                    )
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                            )
                        }
                    }

                    InteractiveRegressionMode.DynamicModifier -> {
                        val modifier =
                            if (rowIndex == 0) {
                                Modifier.pointerInput(mode) {}
                            } else {
                                Modifier
                            }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(modifier)
                                .height(96.dp)
                                .background(
                                    if (rowIndex % 2 == 0) Color(0xFFE3F2FD) else Color(0xFFFFF3E0),
                                    shape = MaterialTheme.shapes.medium,
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                text = if (rowIndex == 0) {
                                    "Row 0 has pointerInput(Unit){}"
                                } else {
                                    "Plain row $rowIndex"
                                },
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun visibleRange(state: LazyListState): String {
    val visible = state.layoutInfo.visibleItemsInfo
    return if (visible.isEmpty()) {
        "none"
    } else {
        "${visible.first().index}..${visible.last().index}"
    }
}

@Composable
expect fun StateRegressionLazyListBox(
    state: LazyListState,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
)
