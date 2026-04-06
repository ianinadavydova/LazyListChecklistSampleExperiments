package org.example.lazylistchecklist.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.SimpleRowCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private data class ApiListItem(
    val id: Int,
    val label: String,
)

private data class MutableItem(
    val id: Int,
    val label: String,
    val revision: Int,
)

private data class KeyedRow(
    val id: Int,
    val label: String,
)

@Composable
fun DataRenderingApiSample(onBack: () -> Unit) {
    val listState = rememberLazyListState()
    val collection = remember {
        listOf(
            ApiListItem(10, "Alpha"),
            ApiListItem(11, "Beta"),
            ApiListItem(12, "Gamma"),
            ApiListItem(13, "Delta"),
        )
    }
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
        screen = DemoScreen.DataRenderingApi,
        notes = listOf(
            "This sample exists only to exercise the data-rendering API surface without mutation or interaction noise.",
            "Check that item {}, items(count), and items(list) all render in the declared order.",
            "The attached LazyListState is exposed via visible-range metrics above the list.",
        ),
        onBack = onBack,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "firstVisibleItemIndex", value = listState.firstVisibleItemIndex.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Visible lazy range", value = visibleRange, modifier = Modifier.weight(1f))
            MetricCard(label = "Expected order", value = "header -> count -> list -> footer", modifier = Modifier.weight(1f))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "header") {
                MarkerCard(
                    title = "Header via item {}",
                    subtitle = "Single element inserted before the counted block.",
                )
            }

            items(count = 5, key = { "count-$it" }) { index ->
                SimpleRowCard(
                    title = "items(count) row $index",
                    subtitle = "Expected counted row position $index",
                )
            }

            items(collection, key = { it.id }) { item ->
                SimpleRowCard(
                    title = "items(list) ${item.label}",
                    subtitle = "Collection item id=${item.id}",
                )
            }

            item(key = "footer") {
                MarkerCard(
                    title = "Footer via item {}",
                    subtitle = "Final trailing single element.",
                )
            }
        }
    }
}

@Composable
fun DataUpdatesSample(onBack: () -> Unit) {
    var nextId by remember { mutableIntStateOf(1000) }
    var rows by remember {
        mutableStateOf(List(18) { index ->
            MutableItem(id = index, label = "Item $index", revision = 0)
        })
    }
    val listState = rememberLazyListState()

    fun newItem(label: String): MutableItem {
        val item = MutableItem(id = nextId, label = label, revision = 0)
        nextId++
        return item
    }

    DemoScaffold(
        screen = DemoScreen.DataUpdates,
        notes = listOf(
            "Every button performs a single list mutation so you can isolate insert/remove/replace behavior.",
            "Rows expose both id and revision values to make stale rendering obvious.",
            "Keep an eye on scroll position after each mutation, especially when the first visible item changes.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { rows = listOf(newItem("Inserted front")) + rows }) {
                Text("Insert front")
            }
            Button(onClick = {
                val middle = rows.size / 2
                rows = rows.toMutableList().apply { add(middle, newItem("Inserted middle")) }
            }) {
                Text("Insert middle")
            }
            Button(onClick = { rows = rows + newItem("Appended") }) {
                Text("Append")
            }
            Button(onClick = { if (rows.isNotEmpty()) rows = rows.drop(1) }) {
                Text("Remove first")
            }
            Button(onClick = {
                if (rows.isNotEmpty()) {
                    val middle = rows.size / 2
                    rows = rows.filterIndexed { index, _ -> index != middle }
                }
            }) {
                Text("Remove middle")
            }
            Button(onClick = { if (rows.isNotEmpty()) rows = rows.dropLast(1) }) {
                Text("Remove last")
            }
            Button(onClick = {
                rows = List(12) { index ->
                    MutableItem(id = 2000 + index, label = "Replacement $index", revision = 0)
                }
            }) {
                Text("Replace list")
            }
            Button(onClick = {
                val target = rows.size / 2
                rows = rows.mapIndexed { index, item ->
                    if (index == target) {
                        item.copy(label = "${item.label} updated", revision = item.revision + 1)
                    } else {
                        item
                    }
                }
            }) {
                Text("Update middle")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Row count", value = rows.size.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "firstVisibleItemIndex", value = listState.firstVisibleItemIndex.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Next id", value = nextId.toString(), modifier = Modifier.weight(1f))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rows, key = { it.id }) { item ->
                SimpleRowCard(
                    title = "${item.label}  |  id=${item.id}",
                    subtitle = "revision=${item.revision}",
                )
            }
        }
    }
}

@Composable
fun StableKeysSample(onBack: () -> Unit) {
    var useStableKeys by remember { mutableStateOf(true) }
    var rows by remember {
        mutableStateOf(List(30) { index -> KeyedRow(id = index, label = "Row $index") })
    }
    val listState = rememberLazyListState()
    val keyFactory: ((KeyedRow) -> Any)? = if (useStableKeys) {
        { row -> row.id }
    } else {
        null
    }

    DemoScaffold(
        screen = DemoScreen.StableKeys,
        notes = listOf(
            "Check one row, type into it, then reorder the list. With stable keys on, that state should stay attached to the same row id.",
            "Switch stable keys off to see how easy it is for row-local state to attach to the wrong item after reorder.",
            "This sample intentionally keeps local state inside each row instead of hoisting it so key behavior stays visible.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { useStableKeys = !useStableKeys }) {
                Text(if (useStableKeys) "Stable keys: on" else "Stable keys: off")
            }
            Button(onClick = { rows = rows.reversed() }) {
                Text("Reverse")
            }
            Button(onClick = {
                rows = if (rows.isEmpty()) rows else rows.drop(1) + rows.first()
            }) {
                Text("Rotate")
            }
            Button(onClick = { rows = rows.shuffled() }) {
                Text("Shuffle")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Stable keys", value = useStableKeys.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "firstVisibleItemIndex", value = listState.firstVisibleItemIndex.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "Row count", value = rows.size.toString(), modifier = Modifier.weight(1f))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(items = rows, key = keyFactory) { row ->
                StatefulKeyRow(row = row)
            }
        }
    }
}

@Composable
private fun StatefulKeyRow(row: KeyedRow) {
    var checked by rememberSaveable { mutableStateOf(false) }
    var text by rememberSaveable { mutableStateOf("") }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Checkbox(
                    checked = checked,
                    onCheckedChange = { checked = it },
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = "${row.label}  |  id=${row.id}")
                    Text(
                        text = "Local state should follow this id when stable keys are enabled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Row-local text") },
            )
        }
    }
}

@Composable
fun InteractiveRowsSample(onBack: () -> Unit) {
    val clickCount = remember { mutableStateMapOf<Int, Int>() }
    val checkedById = remember { mutableStateMapOf<Int, Boolean>() }
    val textById = remember { mutableStateMapOf<Int, String>() }
    val rows = remember { List(40) { it } }

    DemoScaffold(
        screen = DemoScreen.InteractiveRows,
        notes = listOf(
            "This sample keeps interaction state hoisted in the parent so every row is deterministic and isolated.",
            "Use it to check button clicks, checkbox ownership, text-field isolation, and keyboard focus traversal.",
            "No reordering or async loading is involved here, on purpose.",
        ),
        onBack = onBack,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(rows, key = { it }) { rowId ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(text = "Interactive row $rowId")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Button(
                                onClick = {
                                    clickCount[rowId] = (clickCount[rowId] ?: 0) + 1
                                },
                            ) {
                                Text("Clicks ${clickCount[rowId] ?: 0}")
                            }
                            Checkbox(
                                checked = checkedById[rowId] ?: false,
                                onCheckedChange = { checkedById[rowId] = it },
                            )
                        }
                        OutlinedTextField(
                            value = textById[rowId] ?: "",
                            onValueChange = { textById[rowId] = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Row $rowId input") },
                        )
                    }
                }
            }
        }
    }
}
