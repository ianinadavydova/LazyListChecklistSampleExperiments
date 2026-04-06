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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private data class PlainFocusRow(
    val id: Int,
    val title: String,
    val path: String,
)

private data class PlainFocusTarget(
    val rowIndex: Int,
    val slot: PlainFocusSlot,
)

private enum class PlainFocusSlot(val label: String) {
    Project("Project"),
    Favorite("Favorite"),
    More("More"),
}

@Composable
fun PlainLazyColumnFocusSample(onBack: () -> Unit) {
    val rows = remember {
        List(120) { index ->
            PlainFocusRow(
                id = index,
                title = "LazyListChecklistDemo $index",
                path = "~/Projects/LazyListChecklistDemo-$index",
            )
        }
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 8)
    var requestedFocus by remember {
        mutableStateOf(PlainFocusTarget(rowIndex = 10, slot = PlainFocusSlot.Project))
    }
    var focusedTarget by remember { mutableStateOf<PlainFocusTarget?>(null) }
    var dynamicFavoriteVisibility by remember { mutableStateOf(true) }
    val visibleRange by remember {
        derivedStateOf {
            val visibleItems = listState.layoutInfo.visibleItemsInfo
            if (visibleItems.isEmpty()) {
                "none"
            } else {
                "${visibleItems.first().index}..${visibleItems.last().index}"
            }
        }
    }

    DemoScaffold(
        screen = DemoScreen.PlainLazyColumnFocus,
        notes = listOf(
            "This is the smallest project-like focus repro in the app: one plain LazyColumn, one plain Row per item, and no custom list wrappers.",
            "Each row has three targets: the main project area, a star that appears only on hover or focus, and a stable menu button.",
            "Start on row 10 project, press Tab, and watch whether the first row that appears outside the viewport keeps focus on the project area or skips to the right-side actions.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { dynamicFavoriteVisibility = !dynamicFavoriteVisibility }) {
                Text(if (dynamicFavoriteVisibility) "Dynamic star: on" else "Dynamic star: off")
            }
            Button(
                onClick = {
                    requestedFocus = PlainFocusTarget(rowIndex = 10, slot = PlainFocusSlot.Project)
                },
            ) {
                Text("Focus row 10 project")
            }
            Button(
                onClick = {
                    requestedFocus = PlainFocusTarget(
                        rowIndex = listState.layoutInfo.visibleItemsInfo.firstOrNull()?.index ?: 0,
                        slot = PlainFocusSlot.Project,
                    )
                },
            ) {
                Text("Focus first visible")
            }
            Button(
                onClick = {
                    requestedFocus = PlainFocusTarget(
                        rowIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0,
                        slot = PlainFocusSlot.Project,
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
            title = "Plain LazyColumn repro",
            subtitle = "Compare this with 25. Project Focus Traversal. This screen removes the custom row wrappers and keeps only the minimal focus structure.",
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
                val rowHasFocus = focusedTarget?.rowIndex == row.id
                val showFavoriteAction = !dynamicFavoriteVisibility || isHovered || rowHasFocus
                val isProjectFocused = focusedTarget == PlainFocusTarget(row.id, PlainFocusSlot.Project)
                val isFavoriteFocused = focusedTarget == PlainFocusTarget(row.id, PlainFocusSlot.Favorite)
                val isMoreFocused = focusedTarget == PlainFocusTarget(row.id, PlainFocusSlot.More)

                LaunchedEffect(requestedFocus) {
                    if (requestedFocus.rowIndex != row.id) return@LaunchedEffect

                    when (requestedFocus.slot) {
                        PlainFocusSlot.Project -> projectFocusRequester.requestFocus()
                        PlainFocusSlot.Favorite -> favoriteFocusRequester.requestFocus()
                        PlainFocusSlot.More -> moreFocusRequester.requestFocus()
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = MaterialTheme.colorScheme.surface,
                            shape = MaterialTheme.shapes.large,
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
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
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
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
                                    focusedTarget = PlainFocusTarget(row.id, PlainFocusSlot.Project)
                                }
                            }
                            .focusable()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(text = row.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = row.path,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    if (showFavoriteAction) {
                        PlainFocusChip(
                            label = "*",
                            description = "Favorite ${row.id}",
                            isFocused = isFavoriteFocused,
                            focusRequester = favoriteFocusRequester,
                            onFocused = {
                                focusedTarget = PlainFocusTarget(row.id, PlainFocusSlot.Favorite)
                            },
                        )
                    }

                    PlainFocusChip(
                        label = "...",
                        description = "More ${row.id}",
                        isFocused = isMoreFocused,
                        focusRequester = moreFocusRequester,
                        onFocused = {
                            focusedTarget = PlainFocusTarget(row.id, PlainFocusSlot.More)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun PlainFocusChip(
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
            .onFocusChanged {
                if (it.isFocused) {
                    onFocused()
                }
            }
            .focusable()
            .clickable { }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
    }
}
