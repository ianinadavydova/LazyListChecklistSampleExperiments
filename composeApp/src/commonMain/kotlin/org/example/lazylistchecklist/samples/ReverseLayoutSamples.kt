package org.example.lazylistchecklist.samples

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private data class SimpleReverseRow(
    val id: Int,
    val title: String,
    val subtitle: String,
)

private enum class SimpleReverseScenario(val label: String) {
    Column("Reverse column"),
    Row("Reverse row"),
    RowRtl("Reverse row RTL"),
}

@Composable
fun SimpleReverseLayoutsSample(onBack: () -> Unit) {
    val rows = remember {
        List(40) { index ->
            SimpleReverseRow(
                id = index,
                title = "Item $index",
                subtitle = "Simple reverse-layout marker $index",
            )
        }
    }
    var scenario by remember { mutableStateOf(SimpleReverseScenario.Column) }
    val columnState = rememberLazyListState()
    val rowState = rememberLazyListState()
    val rtlRowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val activeState = when (scenario) {
        SimpleReverseScenario.Column -> columnState
        SimpleReverseScenario.Row -> rowState
        SimpleReverseScenario.RowRtl -> rtlRowState
    }
    val visibleRange by remember(scenario) {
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
        screen = DemoScreen.SimpleReverseLayouts,
        notes = listOf(
            "This is the minimal reverse-layout companion to 17. Reverse Layout Checks.",
            "It keeps only plain reverse LazyColumn and LazyRow content with simple jump controls and marker items.",
            "Use it when you want a smaller repro before moving to the heavier reverse-layout QA screen.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            SimpleReverseScenario.entries.forEach { choice ->
                Button(onClick = { scenario = choice }) {
                    Text(choice.label)
                }
            }
            Button(onClick = { scope.launch { activeState.scrollToItem(0) } }) {
                Text("Start")
            }
            Button(onClick = { scope.launch { activeState.scrollToItem(10) } }) {
                Text("10")
            }
            Button(onClick = { scope.launch { activeState.scrollToItem(rows.lastIndex) } }) {
                Text("End")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Scenario",
                value = scenario.label,
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "First visible",
                value = activeState.firstVisibleItemIndex.toString(),
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Visible range",
                value = visibleRange,
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = scenario.label,
            subtitle = when (scenario) {
                SimpleReverseScenario.Column -> "Vertical reverse layout with simple rows only."
                SimpleReverseScenario.Row -> "Horizontal reverse layout with simple cards only."
                SimpleReverseScenario.RowRtl -> "Horizontal reverse layout inside explicit RTL layout direction."
            },
        )

        when (scenario) {
            SimpleReverseScenario.Column -> {
                LazyColumn(
                    state = columnState,
                    reverseLayout = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusable()
                        .weight(1f),
                    //contentPadding = demoPaddingValues(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(rows, key = { it.id }) { row ->
                        Card(
                            modifier = Modifier.fillMaxWidth().focusable(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            ),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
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
                }
            }

            SimpleReverseScenario.Row -> {
                LazyRow(
                    state = rowState,
                    reverseLayout = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentPadding = demoPaddingValues(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(rows, key = { it.id }) { row ->
                        SimpleReverseRowCard(row)
                    }
                }
            }

            SimpleReverseScenario.RowRtl -> {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LazyRow(
                        state = rtlRowState,
                        reverseLayout = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        contentPadding = demoPaddingValues(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(rows, key = { it.id }) { row ->
                            SimpleReverseRowCard(row)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SimpleReverseRowCard(row: SimpleReverseRow) {
    Card(
        modifier = Modifier
            .width(180.dp)
            .fillMaxHeight(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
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
