package org.example.lazylistchecklist.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.GradientRowCard
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.SimpleRowCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private enum class DatasetChoice(val label: String, val count: Int) {
    Empty("0", 0),
    One("1", 1),
    Five("5", 5),
    Hundred("100", 100),
    Huge("5000", 5000),
}

private data class BasicRow(
    val id: Int,
    val title: String,
    val subtitle: String,
)

internal const val BASIC_RENDERING_LIST_TAG = "basic-rendering-list"

@Composable
fun BasicRenderingSample(onBack: () -> Unit) {
    var dataset by remember { mutableStateOf(DatasetChoice.Five) }
    var longText by remember { mutableStateOf(false) }
    var gradientRows by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val rows = remember(dataset, longText) {
        List(dataset.count) { index ->
            val suffix = if (longText) {
                " This row intentionally uses long text to expose clipping, alignment, and overlap issues in a simple card."
            } else {
                ""
            }
            BasicRow(
                id = index,
                title = "Row $index",
                subtitle = "Declared position $index.$suffix",
            )
        }
    }

    val firstVisibleLabel by remember(listState, rows.size) {
        derivedStateOf {
            val firstDataIndex = listState.layoutInfo.visibleItemsInfo
                .firstOrNull { it.index in 1..rows.size }
                ?.index
                ?.minus(1)
            when {
                rows.isEmpty() -> "no data rows"
                firstDataIndex == null -> "header/footer only"
                else -> "row $firstDataIndex"
            }
        }
    }

    DemoScaffold(
        screen = DemoScreen.BasicRendering,
        notes = listOf(
            "Use this first for initial open, declared order, header/footer placement, content padding, and dataset-size checks.",
            "Switch between 0, 1, 5, 100, and 5000 rows. Try long text and gradient rows separately.",
            "The sample intentionally uses only one LazyColumn with simple cards to keep rendering issues easy to attribute.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            DatasetChoice.entries.forEach { choice ->
                Button(onClick = { dataset = choice }) {
                    Text("Rows ${choice.label}")
                }
            }
            Button(onClick = { longText = !longText }) {
                Text(if (longText) "Long text: on" else "Long text: off")
            }
            Button(onClick = { gradientRows = !gradientRows }) {
                Text(if (gradientRows) "Gradient: on" else "Gradient: off")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Dataset", value = dataset.count.toString(), modifier = Modifier.weight(1f))
            MetricCard(label = "First visible", value = firstVisibleLabel, modifier = Modifier.weight(1f))
            MetricCard(label = "Lazy index", value = listState.firstVisibleItemIndex.toString(), modifier = Modifier.weight(1f))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .testTag(BASIC_RENDERING_LIST_TAG),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "header") {
                MarkerCard(
                    title = "Header item {}",
                    subtitle = "Always expected at the very top before data rows.",
                )
            }

            items(rows, key = { it.id }) { row ->
                if (gradientRows) {
                    GradientRowCard(
                        title = row.title,
                        subtitle = row.subtitle,
                    )
                } else {
                    SimpleRowCard(
                        title = row.title,
                        subtitle = row.subtitle,
                        minHeight = 64.dp,
                    )
                }
            }

            item(key = "footer") {
                MarkerCard(
                    title = "Footer item {}",
                    subtitle = if (rows.isEmpty()) {
                        "With zero rows, footer should appear directly after header."
                    } else {
                        "Footer should remain reachable after the last row."
                    },
                )
            }
        }
    }
}
