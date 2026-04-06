package org.example.lazylistchecklist.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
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
import org.example.lazylistchecklist.ui.MiniGraphic
import org.example.lazylistchecklist.ui.demoPaddingValues

private data class LeftToRightTextRow(
    val id: Int,
    val title: String,
    val primaryLine: String,
    val secondaryLine: String,
)

private data class RightToLeftTextRow(
    val id: Int,
    val title: String,
    val primaryLine: String,
    val secondaryLine: String,
)

private data class RightToLeftColumnRow(
    val id: Int,
    val title: String,
    val subtitle: String,
)

@Composable
fun LeftToRightRowSample(onBack: () -> Unit) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var wideCards by remember { mutableStateOf(false) }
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
        screen = DemoScreen.LeftToRightRow,
        notes = listOf(
            "This screen forces LayoutDirection.Ltr explicitly, so it is the clean companion to the RTL and reverse-layout horizontal checks.",
            "Use it to verify that cards stay ordered from left to right and that the start item is visually on the left edge.",
            "Compare the same wheel, trackpad, and programmatic scroll actions here against the RTL/reverse-layout samples.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Start")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(20) } }) {
                Text("Middle")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(59) } }) {
                Text("End")
            }
            Button(onClick = { scope.launch { listState.animateScrollToItem(40) } }) {
                Text("Animate 40")
            }
            Button(onClick = { wideCards = !wideCards }) {
                Text(if (wideCards) "Wide cards: on" else "Wide cards: off")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Layout direction",
                value = "LTR",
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
            title = "Explicit left-to-right row order",
            subtitle = "Item 0 should begin on the left, later items should extend to the right, and horizontal gestures should feel natural for LTR content.",
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            LazyRow(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp),
                contentPadding = demoPaddingValues(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(60, key = { it }) { index ->
                    Card(
                        modifier = Modifier
                            .width(if (wideCards) 240.dp else 140.dp)
                            .fillMaxHeight(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            MiniGraphic()
                            Text(text = "LTR item $index")
                            Text(
                                text = "Cards should remain ordered left-to-right with item 0 at the visual start.",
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
fun LeftToRightTextSample(onBack: () -> Unit) {
    val rows = remember {
        List(120) { index ->
            LeftToRightTextRow(
                id = index,
                title = "LTR text item $index",
                primaryLine = "/Users/administrator/Projects/Sample-$index/logs/build-$index.txt",
                secondaryLine = "user$index@example.com -> server-$index.local  version=1.$index.0",
            )
        }
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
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
        screen = DemoScreen.LeftToRightText,
        notes = listOf(
            "This screen forces LayoutDirection.Ltr explicitly for text-heavy rows in a plain LazyColumn.",
            "Use it to verify that paths, versions, arrows, punctuation, and mixed alphanumeric text stay readable from left to right.",
            "Compare this with RTL text or mixed-direction screens when checking clipping, cursor movement, and visible ordering.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(40) } }) {
                Text("40")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(rows.lastIndex) } }) {
                Text("End")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Layout direction",
                value = "LTR",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "First visible",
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
            title = "Explicit left-to-right text flow",
            subtitle = "File paths, emails, version strings, and arrows should stay visually left-to-right without punctuation jumping or lines mirroring.",
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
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
                        modifier = Modifier.fillMaxWidth(),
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
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = row.primaryLine,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = row.secondaryLine,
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
fun RightToLeftTextSample(onBack: () -> Unit) {
    val rows = remember {
        List(120) { index ->
            RightToLeftTextRow(
                id = index,
                title = "عنصر نصي $index",
                primaryLine = "المجلد /Users/administrator/Projects/Sample-$index/logs/build-$index.txt",
                secondaryLine = "الإصدار 1.$index.0 - البريد user$index@example.com - الخادم server-$index.local",
            )
        }
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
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
        screen = DemoScreen.RightToLeftText,
        notes = listOf(
            "This screen forces LayoutDirection.Rtl explicitly for text-heavy rows in a plain LazyColumn.",
            "Use it to verify that Arabic-like text, numbers, file paths, punctuation, and mixed alphanumeric strings remain readable in RTL layout.",
            "Compare this directly with 29. Left To Right Text when checking clipping, punctuation placement, and mixed-direction line behavior.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(40) } }) {
                Text("40")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(rows.lastIndex) } }) {
                Text("End")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Layout direction",
                value = "RTL",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "First visible",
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
            title = "Explicit right-to-left text flow",
            subtitle = "Mixed RTL text, numbers, paths, emails, and punctuation should stay stable without mirrored punctuation glitches or broken line ordering.",
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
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
                        modifier = Modifier.fillMaxWidth(),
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
                            Text(
                                text = row.title,
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = row.primaryLine,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = row.secondaryLine,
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
fun RightToLeftColumnSample(onBack: () -> Unit) {
    val rows = remember {
        List(90) { index ->
            RightToLeftColumnRow(
                id = index,
                title = "بطاقة $index",
                subtitle = "صف رأسي باتجاه يمين إلى يسار مع عنصر رسومي ونصوص منظمة.",
            )
        }
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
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
        screen = DemoScreen.RightToLeftColumn,
        notes = listOf(
            "This screen forces LayoutDirection.Rtl explicitly for a structured LazyColumn, not just text flow.",
            "Use it to verify that row content starts from the right edge, secondary content stays on the left side, and vertical scrolling remains normal.",
            "Compare this with 1. Basic Rendering and 30. Right To Left Text to separate general RTL layout issues from text-only issues.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(30) } }) {
                Text("30")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(rows.lastIndex) } }) {
                Text("End")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Layout direction",
                value = "RTL",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "First visible",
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
            title = "Explicit right-to-left column layout",
            subtitle = "The graphic block should appear on the right side of each row, the text block should follow it, and the trailing numeric marker should sit on the left.",
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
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
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MiniGraphic()
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = row.title,
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = row.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = row.id.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}
