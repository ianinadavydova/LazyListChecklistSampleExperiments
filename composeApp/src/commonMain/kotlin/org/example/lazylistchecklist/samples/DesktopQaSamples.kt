package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private data class DesktopQaRow(
    val id: Int,
    val title: String,
    val subtitle: String,
)

private data class AnimatedPlacementRow(
    val id: Int,
    val title: String,
    val accent: Color,
)

private data class ProjectFocusTarget(
    val rowIndex: Int,
    val slot: ProjectFocusSlot,
)

private enum class ProjectFocusSlot(val label: String) {
    Project("Project"),
    Favorite("Favorite"),
    More("More"),
}

private enum class RowOverlayMode(val label: String) {
    Dialog("Dialog"),
    Popup("Popup"),
}

private enum class ReverseLayoutScenario(
    val label: String,
    val description: String,
) {
    ReverseColumn(
        label = "Reverse column",
        description = "Reverse LazyColumn for partial wheel/trackpad scroll and offset checks.",
    ),
    ReverseRow(
        label = "Reverse row",
        description = "Reverse LazyRow for partial horizontal scroll and end-stop checks.",
    ),
    ReverseRowRtl(
        label = "Reverse row RTL",
        description = "Reverse LazyRow inside RTL layout direction for horizontal edge cases.",
    ),
}

@Composable
fun ReverseLayoutChecksSample(onBack: () -> Unit) {
    val rows = remember {
        List(40) { index ->
            DesktopQaRow(
                id = index,
                title = "Item $index",
                subtitle = "Stable marker $index for reverse-layout position checks.",
            )
        }
    }
    var scenario by remember { mutableStateOf(ReverseLayoutScenario.ReverseColumn) }
    val columnState = rememberLazyListState()
    val rowState = rememberLazyListState()
    val rtlRowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val activeState = when (scenario) {
        ReverseLayoutScenario.ReverseColumn -> columnState
        ReverseLayoutScenario.ReverseRow -> rowState
        ReverseLayoutScenario.ReverseRowRtl -> rtlRowState
    }

    DemoScaffold(
        screen = DemoScreen.ReverseLayoutChecks,
        notes = listOf(
            "Use small manual scroll gestures here. The point is to catch wrong sign, wrong offset, or wrong end-stop behavior in reverse layout.",
            "Switch between vertical, horizontal, and RTL horizontal scenarios without changing the row data.",
            "Watch firstVisibleItemIndex, firstVisibleItemScrollOffset, and marker order while you scroll in small increments.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            ReverseLayoutScenario.entries.forEach { choice ->
                Button(onClick = { scenario = choice }) {
                    Text(choice.label)
                }
            }
            Button(onClick = { scope.launch { activeState.scrollToItem(0) } }) {
                Text("scrollTo 0")
            }
            Button(onClick = { scope.launch { activeState.scrollToItem(10) } }) {
                Text("scrollTo 10")
            }
            Button(onClick = { scope.launch { activeState.scrollToItem(rows.lastIndex) } }) {
                Text("scrollTo end")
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
            title = scenario.label,
            subtitle = scenario.description,
        )

        when (scenario) {
            ReverseLayoutScenario.ReverseColumn -> {
                LazyColumn(
                    state = columnState,
                    reverseLayout = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = demoPaddingValues(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(rows, key = { it.id }) { row ->
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                            ),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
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
            }

            ReverseLayoutScenario.ReverseRow -> {
                LazyRow(
                    state = rowState,
                    reverseLayout = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = demoPaddingValues(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(rows, key = { it.id }) { row ->
                        ReverseLayoutHorizontalCard(row)
                    }
                }
            }

            ReverseLayoutScenario.ReverseRowRtl -> {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LazyRow(
                        state = rtlRowState,
                        reverseLayout = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentPadding = demoPaddingValues(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(rows, key = { it.id }) { row ->
                            ReverseLayoutHorizontalCard(row)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReverseLayoutHorizontalCard(row: DesktopQaRow) {
    Card(
        modifier = Modifier
            .width(180.dp)
            .height(120.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(text = row.title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = row.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun FocusEdgeTraversalSample(onBack: () -> Unit) {
    val rows = remember { List(200) { it } }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 90)
    val scope = rememberCoroutineScope()
    var focusedIndex by remember { mutableIntStateOf(-1) }
    var activatedIndex by remember { mutableIntStateOf(-1) }
    var requestedFocusIndex by remember { mutableIntStateOf(93) }

    DemoScaffold(
        screen = DemoScreen.FocusEdgeTraversal,
        notes = listOf(
            "Scroll to the middle, focus the last visible row, then keep pressing the arrow key in the same direction.",
            "This is aimed at beyond-bounds focus issues where focus sticks, disappears, or needs two key presses at the viewport edge.",
            "Rows are focusable and clickable, but the list logic stays simple: one LazyColumn and items(rows).",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(
                onClick = {
                    scope.launch {
                        listState.scrollToItem(90)
                        requestedFocusIndex = 93
                    }
                },
            ) {
                Text("Reset to 90")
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
            MetricCard(
                label = "Focused row",
                value = if (focusedIndex >= 0) focusedIndex.toString() else "none",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Activated row",
                value = if (activatedIndex >= 0) activatedIndex.toString() else "none",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "firstVisibleItemIndex",
                value = listState.firstVisibleItemIndex.toString(),
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = "Focus row ${if (requestedFocusIndex >= 0) requestedFocusIndex else "none"}",
            subtitle = "After focusing the last visible row, use keyboard navigation to walk past the viewport edge.",
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rows, key = { it }) { rowIndex ->
                val focusRequester = remember { FocusRequester() }
                val isFocused = rowIndex == focusedIndex
                val isActivated = rowIndex == activatedIndex

                LaunchedEffect(requestedFocusIndex) {
                    if (requestedFocusIndex == rowIndex) {
                        focusRequester.requestFocus()
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = when {
                                isFocused -> MaterialTheme.colorScheme.secondaryContainer
                                isActivated -> MaterialTheme.colorScheme.tertiaryContainer
                                else -> MaterialTheme.colorScheme.surface
                            },
                            shape = MaterialTheme.shapes.medium,
                        )
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Focusable item $rowIndex"
                            role = Role.Button
                        }
                        .focusRequester(focusRequester)
                        .onFocusChanged { if (it.isFocused) focusedIndex = rowIndex }
                        .focusable()
                        .clickable { activatedIndex = rowIndex }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "Focusable item $rowIndex",
                        style = MaterialTheme.typography.bodyLarge,
                        color = when {
                            isFocused -> MaterialTheme.colorScheme.onSecondaryContainer
                            isActivated -> MaterialTheme.colorScheme.onTertiaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectFocusTraversalSample(onBack: () -> Unit) {
    val rows = remember {
        List(120) { index ->
            DesktopQaRow(
                id = index,
                title = "LazyListChecklistDemo $index",
                subtitle = "~/Projects/LazyListChecklistDemo-$index",
            )
        }
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 8)
    var requestedFocus by remember {
        mutableStateOf(ProjectFocusTarget(rowIndex = 10, slot = ProjectFocusSlot.Project))
    }
    var focusedTarget by remember { mutableStateOf<ProjectFocusTarget?>(null) }
    var dynamicFavoriteVisibility by remember { mutableStateOf(true) }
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
        screen = DemoScreen.ProjectFocusTraversal,
        notes = listOf(
            "This screen mimics a project list row with one main project action and two trailing actions on the right.",
            "Start with the project area focused, then press Tab until the first row outside the initial viewport becomes visible.",
            "Watch whether focus lands on the next row's project area or jumps straight to the trailing actions.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { dynamicFavoriteVisibility = !dynamicFavoriteVisibility }) {
                Text(if (dynamicFavoriteVisibility) "Dynamic favorite: on" else "Dynamic favorite: off")
            }
            Button(
                onClick = {
                    requestedFocus = ProjectFocusTarget(rowIndex = 10, slot = ProjectFocusSlot.Project)
                },
            ) {
                Text("Focus row 10 project")
            }
            Button(
                onClick = {
                    requestedFocus = ProjectFocusTarget(
                        rowIndex = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.index ?: 0,
                        slot = ProjectFocusSlot.Project,
                    )
                },
            ) {
                Text("Focus first visible")
            }
            Button(
                onClick = {
                    requestedFocus = ProjectFocusTarget(
                        rowIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0,
                        slot = ProjectFocusSlot.Project,
                    )
                },
            ) {
                Text("Focus last visible")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Focused slot",
                value = focusedTarget?.let { "row ${it.rowIndex} ${it.slot.label}" } ?: "none",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "firstVisibleItemIndex",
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
            title = "Tab across the viewport edge",
            subtitle = "With dynamic favorite on, the star appears only while a row is hovered or focused. Tab from row 10 project across the viewport edge and watch whether focus skips to trailing actions.",
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                val projectFocusRequester = remember { FocusRequester() }
                val favoriteFocusRequester = remember { FocusRequester() }
                val moreFocusRequester = remember { FocusRequester() }
                val projectInteractionSource = remember { MutableInteractionSource() }
                val isHovered by projectInteractionSource.collectIsHoveredAsState()
                val isProjectFocused = focusedTarget == ProjectFocusTarget(row.id, ProjectFocusSlot.Project)
                val isFavoriteFocused = focusedTarget == ProjectFocusTarget(row.id, ProjectFocusSlot.Favorite)
                val isMoreFocused = focusedTarget == ProjectFocusTarget(row.id, ProjectFocusSlot.More)
                val rowHasFocus = focusedTarget?.rowIndex == row.id
                val showFavoriteAction = !dynamicFavoriteVisibility || isHovered || rowHasFocus

                LaunchedEffect(requestedFocus) {
                    if (requestedFocus.rowIndex != row.id) return@LaunchedEffect

                    when (requestedFocus.slot) {
                        ProjectFocusSlot.Project -> projectFocusRequester.requestFocus()
                        ProjectFocusSlot.Favorite -> favoriteFocusRequester.requestFocus()
                        ProjectFocusSlot.More -> moreFocusRequester.requestFocus()
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = MaterialTheme.shapes.large,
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
                                .width(44.dp)
                                .height(44.dp)
                                .background(
                                    color = if (row.id % 2 == 0) Color(0xFF7C83FD) else Color(0xFF5EC2B7),
                                    shape = MaterialTheme.shapes.medium,
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (row.id % 2 == 0) "LL" else "PJ",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    color = if (isProjectFocused) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    },
                                    shape = MaterialTheme.shapes.medium,
                                )
                                .semantics {
                                    contentDescription = "Project ${row.id}"
                                    role = Role.Button
                                }
                                .clickable(
                                    interactionSource = projectInteractionSource,
                                    indication = null,
                                ) { }
                                .focusRequester(projectFocusRequester)
                                .onFocusChanged {
                                    if (it.isFocused) {
                                        focusedTarget = ProjectFocusTarget(row.id, ProjectFocusSlot.Project)
                                    }
                                }
                                .focusable()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(text = row.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = row.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (showFavoriteAction) {
                            ProjectActionChip(
                                label = "*",
                                description = "Favorite ${row.id}",
                                isFocused = isFavoriteFocused,
                                focusRequester = favoriteFocusRequester,
                                onFocused = {
                                    focusedTarget = ProjectFocusTarget(row.id, ProjectFocusSlot.Favorite)
                                },
                            )
                        }

                        ProjectActionChip(
                            label = "...",
                            description = "More ${row.id}",
                            isFocused = isMoreFocused,
                            focusRequester = moreFocusRequester,
                            onFocused = {
                                focusedTarget = ProjectFocusTarget(row.id, ProjectFocusSlot.More)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectActionChip(
    label: String,
    description: String,
    isFocused: Boolean,
    focusRequester: FocusRequester,
    onFocused: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(
                color = if (isFocused) {
                    MaterialTheme.colorScheme.tertiaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
                shape = MaterialTheme.shapes.small,
            )
            .semantics {
                contentDescription = description
                role = Role.Button
            }
            .focusRequester(focusRequester)
            .onFocusChanged { if (it.isFocused) onFocused() }
            .focusable()
            .clickable { }
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = if (isFocused) {
                MaterialTheme.colorScheme.onTertiaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            style = MaterialTheme.typography.titleMedium,
        )
    }
}

@Composable
fun AnimatedPlacementSample(onBack: () -> Unit) {
    val seedRows = remember { animatedPlacementSeedRows() }
    var rows by remember { mutableStateOf(seedRows) }
    val listState = rememberLazyListState()

    DemoScaffold(
        screen = DemoScreen.AnimatedPlacement,
        notes = listOf(
            "This sample uses stable keys plus animateItem() so you can reorder the same rows repeatedly.",
            "Press the reorder buttons several times and watch for jumps, overlaps, wrong final positions, or disappearing rows.",
            "The list stays simple on purpose: one LazyColumn and a few deterministic reorder actions.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { rows = rows.reversed() }) {
                Text("Reverse")
            }
            Button(
                onClick = {
                    if (rows.isNotEmpty()) {
                        rows = rows.drop(1) + rows.first()
                    }
                },
            ) {
                Text("Rotate left")
            }
            Button(
                onClick = {
                    if (rows.size >= 2) {
                        rows = rows.toMutableList().apply {
                            val first = first()
                            this[0] = last()
                            this[lastIndex] = first
                        }
                    }
                },
            ) {
                Text("Swap ends")
            }
            Button(
                onClick = {
                    rows = rows.chunked(4).reversed().flatten()
                },
            ) {
                Text("Reverse groups")
            }
            Button(onClick = { rows = seedRows }) {
                Text("Reset")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Row count", value = rows.size.toString(), modifier = Modifier.weight(1f))
            MetricCard(
                label = "firstVisibleItemIndex",
                value = listState.firstVisibleItemIndex.toString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Top row id",
                value = rows.firstOrNull()?.id?.toString() ?: "none",
                modifier = Modifier.weight(1f),
            )
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                Card(
                    modifier = Modifier
                        .animateItem()
                        .fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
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
                                .width(8.dp)
                                .height(40.dp)
                                .background(row.accent, shape = MaterialTheme.shapes.small),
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

@Composable
fun RecreatedStateSample(onBack: () -> Unit) {
    val rows = remember { List(300) { it } }
    var listState by remember { mutableStateOf(LazyListState()) }
    var stateVersion by remember { mutableIntStateOf(1) }
    var showTextFields by remember { mutableStateOf(true) }
    var enableDynamicModifier by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    DemoScaffold(
        screen = DemoScreen.RecreatedState,
        notes = listOf(
            "This screen targets past desktop regressions around recreating LazyListState and mixing in row-local dynamic modifiers.",
            "Toggle the row-0 pointerInput modifier and the text-field mode, then recreate the state and verify scrolling still works.",
            "The content intentionally mirrors the reduced skiko tests: simple rows, optional BasicTextField content, and one dynamic modifier.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(
                onClick = {
                    listState = LazyListState()
                    stateVersion += 1
                },
            ) {
                Text("Recreate state")
            }
            Button(onClick = { showTextFields = !showTextFields }) {
                Text(if (showTextFields) "Text fields: on" else "Text fields: off")
            }
            Button(onClick = { enableDynamicModifier = !enableDynamicModifier }) {
                Text(if (enableDynamicModifier) "Dynamic row 0: on" else "Dynamic row 0: off")
            }
            Button(onClick = { scope.launch { listState.animateScrollToItem(120) } }) {
                Text("animate 120")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "State version", value = stateVersion.toString(), modifier = Modifier.weight(1f))
            MetricCard(
                label = "firstVisibleItemIndex",
                value = listState.firstVisibleItemIndex.toString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Mode",
                value = if (showTextFields) "BasicTextField" else "Plain text",
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = "Recreate the state, then scroll again",
            subtitle = "If desktop state/input wiring regresses, scrolling often stops working after the state object is replaced.",
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rows, key = { it }) { rowIndex ->
                val dynamicModifier =
                    if (enableDynamicModifier && rowIndex == 0) {
                        Modifier.pointerInput(enableDynamicModifier) {}
                    } else {
                        Modifier
                    }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(dynamicModifier),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "Row $rowIndex",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        if (showTextFields) {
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
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                            )
                        } else {
                            Text(
                                text = "Plain row content for scroll-only checks.",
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

private fun animatedPlacementSeedRows(): List<AnimatedPlacementRow> {
    val accents = listOf(
        Color(0xFF2563EB),
        Color(0xFF0F766E),
        Color(0xFFB45309),
        Color(0xFF7C3AED),
    )

    return List(24) { index ->
        AnimatedPlacementRow(
            id = index,
            title = "Animated row $index",
            accent = accents[index % accents.size],
        )
    }
}

@Composable
fun RowDialogsAndPopupsSample(onBack: () -> Unit) {
    val rows = remember {
        List(120) { index ->
            DesktopQaRow(
                id = index,
                title = "Overlay row $index",
                subtitle = "Click to open a row dialog or anchored popup.",
            )
        }
    }
    var overlayMode by remember { mutableStateOf(RowOverlayMode.Dialog) }
    var dialogRowId by remember { mutableIntStateOf(-1) }
    var popupRowId by remember { mutableIntStateOf(-1) }

    fun openOverlay(rowId: Int) {
        if (overlayMode == RowOverlayMode.Dialog) {
            dialogRowId = rowId
            popupRowId = -1
        } else {
            popupRowId = rowId
            dialogRowId = -1
        }
    }

    DemoScaffold(
        screen = DemoScreen.RowDialogsAndPopups,
        notes = listOf(
            "Rows stay simple: one LazyColumn, items(rows), and a row click that opens an overlay.",
            "Switch between AlertDialog and row-anchored Popup mode, then click items near the top, middle, and bottom of the viewport.",
            "Use this to catch desktop issues around overlays opened from lazy-list items while scrolling, resizing, or reopening different rows.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            RowOverlayMode.entries.forEach { mode ->
                Button(onClick = { overlayMode = mode }) {
                    Text(mode.label)
                }
            }
            Button(
                onClick = {
                    dialogRowId = -1
                    popupRowId = -1
                },
            ) {
                Text("Close overlay")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Mode", value = overlayMode.label, modifier = Modifier.weight(1f))
            MetricCard(
                label = "Dialog row",
                value = if (dialogRowId >= 0) dialogRowId.toString() else "none",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Popup row",
                value = if (popupRowId >= 0) popupRowId.toString() else "none",
                modifier = Modifier.weight(1f),
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rows, key = { it.id }) { row ->
                val popupOpen = popupRowId == row.id

                Box(modifier = Modifier.fillMaxWidth()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { openOverlay(row.id) },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(text = row.title, style = MaterialTheme.typography.bodyLarge)
                            Text(
                                text = row.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (popupOpen) {
                        Popup(
                            alignment = Alignment.TopStart,
                            offset = IntOffset(24, 20),
                            onDismissRequest = { popupRowId = -1 },
                            properties = PopupProperties(
                                focusable = true,
                                dismissOnClickOutside = true,
                            ),
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(240.dp)
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "Popup for row ${row.id}",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = "This popup is anchored to the clicked lazy-list item.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                    Button(onClick = { popupRowId = -1 }) {
                                        Text("Close popup")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (dialogRowId >= 0) {
            AlertDialog(
                onDismissRequest = { dialogRowId = -1 },
                title = { Text("Dialog for row $dialogRowId") },
                text = {
                    Text("This dialog was opened from a lazy-list item click.")
                },
                confirmButton = {
                    Button(onClick = { dialogRowId = -1 }) {
                        Text("Close dialog")
                    }
                },
            )
        }
    }
}
