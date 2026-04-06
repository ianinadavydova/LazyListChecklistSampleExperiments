package org.example.lazylistchecklist.samples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.SimpleRowCard
import org.example.lazylistchecklist.ui.demoPaddingValues

@Composable
fun PointerEventInspectorSample(onBack: () -> Unit) {
    val rows = remember { List(60) { index -> "Pointer row $index" } }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 20)
    val scope = rememberCoroutineScope()
    val visibleRange by remember(listState) {
        derivedStateOf { pointerVisibleRangeText(listState) }
    }
    var latestType by remember { mutableStateOf("none") }
    var latestScroll by remember { mutableStateOf("(0, 0)") }
    var latestNative by remember { mutableStateOf("none") }
    val history = remember { mutableStateListOf<String>() }

    DemoScaffold(
        screen = DemoScreen.PointerEventInspector,
        notes = listOf(
            "Scroll inside the list with your touchpad or mouse wheel and watch the latest event update live.",
            "This demo shows the Compose-level event type plus scrollDelta for the current app version.",
            "On Desktop, the native column shows the underlying AWT event class so you can tell whether Compose received a MouseWheelEvent from your touchpad gesture.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(20) } }) {
                Text("Middle")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(rows.lastIndex) } }) {
                Text("End")
            }
            Button(onClick = { history.clear() }) {
                Text("Clear log")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Latest type", value = latestType, modifier = Modifier.weight(1f))
            MetricCard(label = "scrollDelta", value = latestScroll, modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Native", value = latestNative, modifier = Modifier.weight(2f))
            MetricCard(
                label = "Interesting events",
                value = history.size.toString(),
                modifier = Modifier.weight(1f),
            )
        }

        MarkerCard(
            title = "What to expect",
            subtitle = "If your touchpad gesture is routed through the Desktop AWT wheel path, you should see type=Scroll, a non-zero scrollDelta, and a MouseWheelEvent in the native column.",
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (!event.isInterestingPointerEvent()) {
                                continue
                            }

                            val totalScroll = event.totalScrollDelta()
                            latestType = event.type.debugLabel()
                            latestScroll = totalScroll.debugLabel()
                            latestNative = pointerEventNativeSummary(event)

                            history.add(
                                0,
                                "${latestType} | scroll=${latestScroll} | native=$latestNative",
                            )
                            if (history.size > 8) {
                                history.removeLast()
                            }
                        }
                    }
                },
            state = listState,
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "instructions") {
                SimpleRowCard(
                    title = "Scroll inside this list",
                    subtitle = "Two-finger touchpad scroll here and watch the Compose event type and raw native wheel event details above.",
                )
            }
            items(rows, key = { it }) { label ->
                SimpleRowCard(
                    title = label,
                    subtitle = "This row is only here to give the list real scrollable content.",
                )
            }
        }

        SimpleRowCard(
            title = "Recent interesting events",
            subtitle = if (history.isEmpty()) {
                "No Scroll event with non-zero scrollDelta captured yet."
            } else {
                history.joinToString(separator = "\n")
            },
            minHeight = 120.dp,
        )
    }
}

private fun PointerEvent.isInterestingPointerEvent(): Boolean {
    return type == PointerEventType.Scroll ||
        totalScrollDelta() != Offset.Zero
}

private fun PointerEvent.totalScrollDelta(): Offset =
    changes.fold(Offset.Zero) { acc, change -> acc + change.scrollDelta }

private fun PointerEventType.debugLabel(): String {
    return when (this) {
        PointerEventType.Scroll -> "Scroll"
        else -> toString()
    }
}

private fun Offset.debugLabel(): String = "(${x.toInt()}, ${y.toInt()})"

private fun pointerVisibleRangeText(
    state: androidx.compose.foundation.lazy.LazyListState,
): String {
    val visible = state.layoutInfo.visibleItemsInfo
    return if (visible.isEmpty()) {
        "none"
    } else {
        "${visible.first().index}..${visible.last().index}"
    }
}

expect fun pointerEventNativeSummary(event: PointerEvent): String
