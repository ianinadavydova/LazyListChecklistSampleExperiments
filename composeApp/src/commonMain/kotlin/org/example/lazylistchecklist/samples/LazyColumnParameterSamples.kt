package org.example.lazylistchecklist.samples

import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement as LayoutArrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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

private data class LazyColumnParameterRow(
    val id: Int,
    val title: String,
    val subtitle: String,
)

private enum class LazyColumnHappyScenario(val label: String) {
    DefaultExplicit("Default explicit"),
    PaddedCentered("Padded centered"),
    ReverseBottom("Reverse bottom"),
    MixedContent("Mixed content"),
}

private enum class LazyColumnLayoutEdgeScenario(val label: String) {
    AsymmetricPaddingEnd("Asymmetric end"),
    HugeSpacingCenter("Huge spacing"),
    TinyViewport("Tiny viewport"),
    ReverseAsymmetric("Reverse asymmetric"),
}

private enum class LazyColumnInteractionScenario(val label: String) {
    UserScrollDisabled("User scroll off"),
    NoOverscroll("Overscroll null"),
    NoFling("Fling stopped"),
    ReplaceState("Replace state"),
}

private enum class ComplexFlingMode(val label: String) {
    Default("Default fling"),
    Stopped("Stopped fling"),
}

private object StopImmediatelyFlingBehavior : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float = initialVelocity
}

@Composable
fun LazyColumnHappyPathsSample(onBack: () -> Unit) {
    val rows = remember { parameterRows(prefix = "Happy", count = 28) }
    var scenario by remember { mutableStateOf(LazyColumnHappyScenario.DefaultExplicit) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val defaultOverscroll = rememberOverscrollEffect()
    val defaultFling = ScrollableDefaults.flingBehavior()

    DemoScaffold(
        screen = DemoScreen.LazyColumnHappyPaths,
        notes = listOf(
            "Every variant on this screen passes the full LazyColumn parameter list explicitly, even when values match the defaults.",
            "These are intended to be ordinary supported configurations: default explicit values, padded centered items, reverse layout, and mixed content blocks.",
            "Use this as the baseline before moving to the parameter edge-case screens.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            LazyColumnHappyScenario.entries.forEach { choice ->
                Button(onClick = { scenario = choice }) {
                    Text(choice.label)
                }
            }
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(10) } }) {
                Text("10")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(rows.lastIndex) } }) {
                Text("End")
            }
        }

        ParameterMetrics(
            primaryLabel = "Scenario",
            primaryValue = scenario.label,
            listState = listState,
            tertiaryValue = if (defaultOverscroll == null) "null" else "present",
            tertiaryLabel = "Overscroll",
        )

        MarkerCard(
            title = "LazyColumn happy paths",
            subtitle = "Default explicit values, centered narrow items, reverse bottom layout, and mixed content are all shown with the full parameter list.",
        )

        when (scenario) {
            LazyColumnHappyScenario.DefaultExplicit -> {
                ExplicitLazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    state = listState,
                    contentPadding = PaddingValues(0.dp),
                    reverseLayout = false,
                    verticalArrangement = Arrangement.Top,
                    horizontalAlignment = Alignment.Start,
                    flingBehavior = defaultFling,
                    userScrollEnabled = true,
                    overscrollEffect = defaultOverscroll,
                ) {
                    items(rows, key = { it.id }) { row ->
                        ParameterRowCard(
                            row = row,
                            fillWidth = true,
                            accent = Color(0xFFE3F2FD),
                        )
                    }
                }
            }

            LazyColumnHappyScenario.PaddedCentered -> {
                ExplicitLazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 20.dp),
                    reverseLayout = false,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    flingBehavior = defaultFling,
                    userScrollEnabled = true,
                    overscrollEffect = defaultOverscroll,
                ) {
                    items(rows, key = { it.id }) { row ->
                        ParameterRowCard(
                            row = row,
                            fillWidth = false,
                            cardWidth = 240.dp,
                            accent = Color(0xFFFFF3E0),
                        )
                    }
                }
            }

            LazyColumnHappyScenario.ReverseBottom -> {
                ExplicitLazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    state = listState,
                    contentPadding = demoPaddingValues(),
                    reverseLayout = true,
                    verticalArrangement = Arrangement.Bottom,
                    horizontalAlignment = Alignment.Start,
                    flingBehavior = defaultFling,
                    userScrollEnabled = true,
                    overscrollEffect = defaultOverscroll,
                ) {
                    items(rows, key = { it.id }) { row ->
                        ParameterRowCard(
                            row = row,
                            fillWidth = true,
                            accent = Color(0xFFE8F5E9),
                        )
                    }
                }
            }

            LazyColumnHappyScenario.MixedContent -> {
                ExplicitLazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    state = listState,
                    contentPadding = demoPaddingValues(),
                    reverseLayout = false,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.Start,
                    flingBehavior = defaultFling,
                    userScrollEnabled = true,
                    overscrollEffect = defaultOverscroll,
                ) {
                    mixedParameterContent(rows)
                }
            }
        }
    }
}

@Composable
fun LazyColumnLayoutEdgesSample(onBack: () -> Unit) {
    val rows = remember { parameterRows(prefix = "Layout", count = 24) }
    var scenario by remember { mutableStateOf(LazyColumnLayoutEdgeScenario.AsymmetricPaddingEnd) }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val defaultOverscroll = rememberOverscrollEffect()
    val defaultFling = ScrollableDefaults.flingBehavior()

    DemoScaffold(
        screen = DemoScreen.LazyColumnLayoutEdges,
        notes = listOf(
            "These variants push the layout-oriented parameters: contentPadding, reverseLayout, verticalArrangement, horizontalAlignment, and modifier viewport size.",
            "The list content stays simple and stable so padding, alignment, and placement are easier to judge.",
            "Use this before the interaction edge cases when the problem looks visual rather than input-related.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            LazyColumnLayoutEdgeScenario.entries.forEach { choice ->
                Button(onClick = { scenario = choice }) {
                    Text(choice.label)
                }
            }
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(8) } }) {
                Text("8")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(rows.lastIndex) } }) {
                Text("End")
            }
        }

        ParameterMetrics(
            primaryLabel = "Scenario",
            primaryValue = scenario.label,
            listState = listState,
            tertiaryLabel = "Modifier",
            tertiaryValue = when (scenario) {
                LazyColumnLayoutEdgeScenario.AsymmetricPaddingEnd -> "padded"
                LazyColumnLayoutEdgeScenario.HugeSpacingCenter -> "full width"
                LazyColumnLayoutEdgeScenario.TinyViewport -> "220.dp height"
                LazyColumnLayoutEdgeScenario.ReverseAsymmetric -> "padded + reverse"
            },
        )

        MarkerCard(
            title = "LazyColumn layout edges",
            subtitle = "Asymmetric padding, end alignment, large spacing, tiny viewport height, and reverse placement are all isolated here.",
        )

        when (scenario) {
            LazyColumnLayoutEdgeScenario.AsymmetricPaddingEnd -> {
                ExplicitLazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 28.dp)
                        .fillMaxWidth()
                        .weight(1f),
                    state = listState,
                    contentPadding = PaddingValues(start = 12.dp, top = 40.dp, end = 64.dp, bottom = 96.dp),
                    reverseLayout = false,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.End,
                    flingBehavior = defaultFling,
                    userScrollEnabled = true,
                    overscrollEffect = defaultOverscroll,
                ) {
                    items(rows, key = { it.id }) { row ->
                        ParameterRowCard(
                            row = row,
                            fillWidth = false,
                            cardWidth = 220.dp,
                            accent = Color(0xFFFFEBEE),
                        )
                    }
                }
            }

            LazyColumnLayoutEdgeScenario.HugeSpacingCenter -> {
                ExplicitLazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
                    reverseLayout = false,
                    verticalArrangement = Arrangement.spacedBy(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    flingBehavior = defaultFling,
                    userScrollEnabled = true,
                    overscrollEffect = defaultOverscroll,
                ) {
                    items(rows, key = { it.id }) { row ->
                        ParameterRowCard(
                            row = row,
                            fillWidth = false,
                            cardWidth = 260.dp,
                            accent = Color(0xFFF3E5F5),
                        )
                    }
                }
            }

            LazyColumnLayoutEdgeScenario.TinyViewport -> {
                ExplicitLazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    state = listState,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    reverseLayout = false,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.Start,
                    flingBehavior = defaultFling,
                    userScrollEnabled = true,
                    overscrollEffect = defaultOverscroll,
                ) {
                    items(rows, key = { it.id }) { row ->
                        ParameterRowCard(
                            row = row,
                            fillWidth = true,
                            accent = Color(0xFFE0F7FA),
                        )
                    }
                }
            }

            LazyColumnLayoutEdgeScenario.ReverseAsymmetric -> {
                ExplicitLazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        .weight(1f),
                    state = listState,
                    contentPadding = PaddingValues(start = 48.dp, top = 20.dp, end = 12.dp, bottom = 60.dp),
                    reverseLayout = true,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End,
                    flingBehavior = defaultFling,
                    userScrollEnabled = true,
                    overscrollEffect = defaultOverscroll,
                ) {
                    items(rows, key = { it.id }) { row ->
                        ParameterRowCard(
                            row = row,
                            fillWidth = false,
                            cardWidth = 220.dp,
                            accent = Color(0xFFE8EAF6),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LazyColumnInteractionEdgesSample(onBack: () -> Unit) {
    val rows = remember { parameterRows(prefix = "Interaction", count = 40) }
    var scenario by remember { mutableStateOf(LazyColumnInteractionScenario.UserScrollDisabled) }
    var stateGeneration by remember { mutableIntStateOf(0) }
    var listState by remember { mutableStateOf(LazyListState(0, 0)) }
    val scope = rememberCoroutineScope()
    val defaultOverscroll = rememberOverscrollEffect()
    val defaultFling = ScrollableDefaults.flingBehavior()

    DemoScaffold(
        screen = DemoScreen.LazyColumnInteractionEdges,
        notes = listOf(
            "These variants target the interaction and control parameters: explicit state object, userScrollEnabled, flingBehavior, and overscrollEffect.",
            "The Replace state action creates a brand-new LazyListState so the state parameter can be tested directly on this screen.",
            "On Desktop, rememberOverscrollEffect() is typically null, so the overscroll modes are still useful mainly to verify explicit parameter handling.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            LazyColumnInteractionScenario.entries.forEach { choice ->
                Button(onClick = { scenario = choice }) {
                    Text(choice.label)
                }
            }
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(15) } }) {
                Text("15")
            }
            Button(
                onClick = {
                    stateGeneration++
                    listState = LazyListState(12, 0)
                },
            ) {
                Text("Replace state")
            }
        }

        ParameterMetrics(
            primaryLabel = "Scenario",
            primaryValue = scenario.label,
            listState = listState,
            tertiaryLabel = "State generation",
            tertiaryValue = stateGeneration.toString(),
        )

        MarkerCard(
            title = "LazyColumn interaction edges",
            subtitle = "Manual scroll disabled, null overscroll, stopped fling, and explicit state replacement are all isolated here.",
        )

        val flingBehavior = when (scenario) {
            LazyColumnInteractionScenario.NoFling -> StopImmediatelyFlingBehavior
            else -> defaultFling
        }
        val overscrollEffect = when (scenario) {
            LazyColumnInteractionScenario.NoOverscroll -> null
            else -> defaultOverscroll
        }
        val userScrollEnabled = scenario != LazyColumnInteractionScenario.UserScrollDisabled

        ExplicitLazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            state = listState,
            contentPadding = demoPaddingValues(),
            reverseLayout = false,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.Start,
            flingBehavior = flingBehavior,
            userScrollEnabled = userScrollEnabled,
            overscrollEffect = overscrollEffect,
        ) {
            item(key = "interaction-header") {
                ParameterHeaderRow(
                    title = when (scenario) {
                        LazyColumnInteractionScenario.UserScrollDisabled -> "Manual scroll disabled"
                        LazyColumnInteractionScenario.NoOverscroll -> "Overscroll parameter set to null"
                        LazyColumnInteractionScenario.NoFling -> "Custom fling stops immediately"
                        LazyColumnInteractionScenario.ReplaceState -> "Replace state to jump to item 12"
                    },
                    subtitle = "Programmatic buttons above should still work in every variant.",
                )
            }
            items(rows, key = { it.id }) { row ->
                ParameterRowCard(
                    row = row,
                    fillWidth = true,
                    accent = Color(0xFFFFF8E1),
                )
            }
        }
    }
}

@Composable
fun LazyColumnComplexParametersSample(onBack: () -> Unit) {
    val rows = remember { parameterRows(prefix = "Complex", count = 18) }
    var reverseLayout by remember { mutableStateOf(true) }
    var userScrollEnabled by remember { mutableStateOf(true) }
    var flingMode by remember { mutableStateOf(ComplexFlingMode.Default) }
    var stateGeneration by remember { mutableIntStateOf(1) }
    var listState by remember { mutableStateOf(LazyListState(4, 0)) }
    val scope = rememberCoroutineScope()

    DemoScaffold(
        screen = DemoScreen.LazyColumnComplexParameters,
        notes = listOf(
            "This is one combined LazyColumn call where every parameter from the standard signature is passed explicitly in one screen.",
            "It mixes non-default contentPadding, arrangement, alignment, mixed item{} / items(count) / items(list), replaceable state, optional reverse layout, optional disabled user scroll, and selectable fling behavior.",
            "Use this when you want one realistic but parameter-dense list instead of the smaller isolated parameter demos.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { reverseLayout = !reverseLayout }) {
                Text(if (reverseLayout) "reverseLayout: on" else "reverseLayout: off")
            }
            Button(onClick = { userScrollEnabled = !userScrollEnabled }) {
                Text(if (userScrollEnabled) "User scroll: on" else "User scroll: off")
            }
            Button(
                onClick = {
                    flingMode = if (flingMode == ComplexFlingMode.Default) {
                        ComplexFlingMode.Stopped
                    } else {
                        ComplexFlingMode.Default
                    }
                },
            ) {
                Text(flingMode.label)
            }
            Button(
                onClick = {
                    listState = LazyListState(4, 0)
                    stateGeneration += 1
                },
            ) {
                Text("Replace state")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(8) } }) {
                Text("8")
            }
            Button(onClick = { scope.launch { listState.animateScrollToItem(rows.lastIndex + 5) } }) {
                Text("End")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = LayoutArrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Reverse", value = reverseLayout.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "User scroll", value = userScrollEnabled.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Fling", value = flingMode.label, modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = LayoutArrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Visible range", value = visibleRangeText(listState), modifier = Modifier.weight(1f))
            MetricCard(label = "State generation", value = stateGeneration.toString(), modifier = Modifier.weight(1f))
            MetricCard(
                label = "Alignment",
                value = if (reverseLayout) "End + Bottom" else "Center + Top",
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = "All LazyColumn parameters combined",
            subtitle = "One explicit LazyColumn call with modifier, state, contentPadding, reverseLayout, verticalArrangement, horizontalAlignment, flingBehavior, userScrollEnabled, and mixed content all in play.",
        )

        LazyColumn(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .fillMaxWidth()
                .weight(1f),
            state = listState,
            contentPadding = PaddingValues(start = 18.dp, top = 24.dp, end = 42.dp, bottom = 72.dp),
            reverseLayout = reverseLayout,
            verticalArrangement = if (!reverseLayout) {
                Arrangement.spacedBy(10.dp, Alignment.Top)
            } else {
                Arrangement.spacedBy(10.dp, Alignment.Bottom)
            },
            horizontalAlignment = if (reverseLayout) Alignment.End else Alignment.CenterHorizontally,
            flingBehavior = if (flingMode == ComplexFlingMode.Default) {
                ScrollableDefaults.flingBehavior()
            } else {
                StopImmediatelyFlingBehavior
            },
            userScrollEnabled = userScrollEnabled,
        ) {
            item(key = "complex-header") {
                ParameterHeaderRow(
                    title = "Complex header item",
                    subtitle = "Single item block before counted and list-backed content.",
                )
            }
            items(4, key = { "complex-count-$it" }) { index ->
                ParameterRowCard(
                    row = LazyColumnParameterRow(
                        id = index,
                        title = "items(count) block $index",
                        subtitle = "Narrow row to make horizontalAlignment visible.",
                    ),
                    fillWidth = false,
                    cardWidth = 220.dp,
                    accent = Color(0xFFEDE7F6),
                )
            }
            items(rows, key = { it.id }) { row ->
                ParameterRowCard(
                    row = row,
                    fillWidth = false,
                    cardWidth = if (row.id % 2 == 0) 240.dp else 280.dp,
                    accent = if (row.id % 2 == 0) Color(0xFFE0F2F1) else Color(0xFFFFF8E1),
                )
            }
            item(key = "complex-footer") {
                ParameterHeaderRow(
                    title = "Complex footer item",
                    subtitle = "Trailing single item after the list-backed block.",
                )
            }
        }
    }
}

@Composable
private fun ParameterMetrics(
    primaryLabel: String,
    primaryValue: String,
    listState: LazyListState,
    tertiaryLabel: String,
    tertiaryValue: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = LayoutArrangement.spacedBy(12.dp),
    ) {
        MetricCard(
            label = primaryLabel,
            value = primaryValue,
            modifier = Modifier.weight(1f),
        )
        MetricCard(
            label = "Visible range",
            value = visibleRangeText(listState),
            modifier = Modifier.weight(1f),
        )
        MetricCard(
            label = tertiaryLabel,
            value = tertiaryValue,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ExplicitLazyColumn(
    modifier: Modifier,
    state: LazyListState,
    contentPadding: PaddingValues,
    reverseLayout: Boolean,
    verticalArrangement: Arrangement.Vertical,
    horizontalAlignment: Alignment.Horizontal,
    flingBehavior: FlingBehavior,
    userScrollEnabled: Boolean,
    overscrollEffect: OverscrollEffect?,
    content: LazyListScope.() -> Unit,
) {
    LazyColumn(
        modifier = modifier,
        state = state,
        contentPadding = contentPadding,
        reverseLayout = reverseLayout,
        verticalArrangement = verticalArrangement,
        horizontalAlignment = horizontalAlignment,
        flingBehavior = flingBehavior,
        userScrollEnabled = userScrollEnabled,
        overscrollEffect = overscrollEffect,
        content = content,
    )
}

private fun LazyListScope.mixedParameterContent(rows: List<LazyColumnParameterRow>) {
    item(key = "header") {
        ParameterHeaderRow(
            title = "Single header item",
            subtitle = "This screen mixes item { }, items(count), items(list), and a footer in one LazyColumn content lambda.",
        )
    }
    items(8, key = { "count-$it" }) { index ->
        ParameterRowCard(
            row = LazyColumnParameterRow(
                id = index,
                title = "items(count) row $index",
                subtitle = "Created from items(count) in the content lambda.",
            ),
            fillWidth = true,
            accent = Color(0xFFEDE7F6),
        )
    }
    items(rows.take(10), key = { "list-${it.id}" }) { row ->
        ParameterRowCard(
            row = row.copy(title = "items(list) ${row.title}"),
            fillWidth = true,
            accent = Color(0xFFE0F2F1),
        )
    }
    item(key = "footer") {
        ParameterHeaderRow(
            title = "Single footer item",
            subtitle = "Footer item after mixed content blocks.",
        )
    }
}

@Composable
private fun ParameterHeaderRow(
    title: String,
    subtitle: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = LayoutArrangement.spacedBy(4.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun ParameterRowCard(
    row: LazyColumnParameterRow,
    fillWidth: Boolean,
    accent: Color,
    cardWidth: androidx.compose.ui.unit.Dp = 220.dp,
) {
    Card(
        modifier = if (fillWidth) Modifier.fillMaxWidth() else Modifier.width(cardWidth),
        colors = CardDefaults.cardColors(
            containerColor = accent,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = LayoutArrangement.spacedBy(4.dp),
        ) {
            Text(
                text = row.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = row.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private fun parameterRows(prefix: String, count: Int): List<LazyColumnParameterRow> =
    List(count) { index ->
        LazyColumnParameterRow(
            id = index,
            title = "$prefix row $index",
            subtitle = "Parameter coverage marker $index for LazyColumn happy-path and edge-case checks.",
        )
    }

private fun visibleRangeText(listState: LazyListState): String {
    val visible = listState.layoutInfo.visibleItemsInfo
    return if (visible.isEmpty()) {
        "none"
    } else {
        "${visible.first().index}..${visible.last().index}"
    }
}
