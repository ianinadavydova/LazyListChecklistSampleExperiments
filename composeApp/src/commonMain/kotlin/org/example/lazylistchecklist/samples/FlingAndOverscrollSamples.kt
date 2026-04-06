package org.example.lazylistchecklist.samples

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.OverscrollEffect
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.ScrollableDefaults
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.overscroll
import androidx.compose.foundation.rememberOverscrollEffect
import androidx.compose.foundation.withoutVisualEffect
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.ControlStrip
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard
import org.example.lazylistchecklist.ui.MetricCard
import org.example.lazylistchecklist.ui.demoPaddingValues

private enum class FlingBehaviorMode(val label: String) {
    Default("Default"),
    Stopped("Stopped"),
    JumpFar("Jump far"),
}

private enum class OverscrollMode(val label: String) {
    PlatformDefault("Platform default"),
    ExplicitNull("Explicit null"),
    CustomOffset("Custom offset"),
}

private enum class OverscrollRenderMode(val label: String) {
    Internal("Internal render"),
    External("External render"),
}

private object StopImmediatelyFlingBehaviorDemo : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float = initialVelocity
}

private object ShortDistanceFlingBehavior : FlingBehavior {
    override suspend fun ScrollScope.performFling(initialVelocity: Float): Float {
        scrollBy((initialVelocity.sign * 1600f).coerceIn(-1600f, 1600f))
        return 0f
    }
}

@Composable
fun FlingBehaviorSample(onBack: () -> Unit) {
    val rows = remember { List(180) { index -> "Fling row $index" } }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = 70)
    var mode by remember { mutableStateOf(FlingBehaviorMode.Default) }
    var lastResult by remember { mutableStateOf("not run") }
    val scope = rememberCoroutineScope()
    val defaultFling = ScrollableDefaults.flingBehavior()
    val visibleRange by remember(listState) {
        derivedStateOf { visibleRangeText(listState) }
    }

    DemoScaffold(
        screen = DemoScreen.FlingBehavior,
        notes = listOf(
            "This screen isolates the LazyColumn flingBehavior parameter instead of bundling it with the wider parameter matrix.",
            "Use the Fling up/down buttons to run the selected FlingBehavior directly from the same initial velocity every time.",
            "The default behavior uses Compose's standard fling implementation; the custom modes either stop immediately or force a short fixed-distance fling.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            FlingBehaviorMode.entries.forEach { choice ->
                Button(onClick = { mode = choice }) {
                    Text(choice.label)
                }
            }
            Button(onClick = {
                scope.launch {
                    listState.scrollToItem(70)
                    lastResult = "reset to row 70"
                }
            }) {
                Text("Reset middle")
            }
            Button(onClick = {
                scope.launch {
                    lastResult = runSelectedFling(
                        listState = listState,
                        flingBehavior = selectedFling(mode, defaultFling),
                        initialVelocity = -22000f,
                    )
                }
            }) {
                Text("Fling up")
            }
            Button(onClick = {
                scope.launch {
                    lastResult = runSelectedFling(
                        listState = listState,
                        flingBehavior = selectedFling(mode, defaultFling),
                        initialVelocity = 22000f,
                    )
                }
            }) {
                Text("Fling down")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Mode", value = mode.label, modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
            MetricCard(label = "Velocity", value = "22000 px/s", modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Last result", value = lastResult, modifier = Modifier.weight(1f))
        }

        MarkerCard(
            title = "Direct flingBehavior check",
            subtitle = "Use Reset middle before every run. Default should travel many rows, Stopped should not move, and Jump far should visibly jump by many cards immediately.",
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            state = listState,
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            flingBehavior = selectedFling(mode, defaultFling),
        ) {
            items(rows, key = { it }) { label ->
                StressRowCard(
                    title = label,
                    subtitle = "Mode: ${mode.label}. Tall rows make fling distance easy to compare.",
                )
            }
        }
    }
}

@Composable
fun OverscrollEffectSample(onBack: () -> Unit) {
    val rows = remember { List(18) { index -> "Overscroll row $index" } }
    val listState = rememberLazyListState()
    var mode by remember { mutableStateOf(OverscrollMode.PlatformDefault) }
    var renderMode by remember { mutableStateOf(OverscrollRenderMode.Internal) }
    val scope = rememberCoroutineScope()
    val platformOverscroll = rememberOverscrollEffect()
    val customOverscroll = remember(scope) { OffsetOverscrollEffect(scope) }
    val customEventOnlyOverscroll = remember(customOverscroll) { customOverscroll.withoutVisualEffect() }
    val visibleRange by remember(listState) {
        derivedStateOf { visibleRangeText(listState) }
    }

    DemoScaffold(
        screen = DemoScreen.OverscrollEffect,
        notes = listOf(
            "This screen isolates the LazyColumn overscrollEffect parameter.",
            "On Desktop, rememberOverscrollEffect() is usually null, so Platform default and Explicit null often look the same.",
            "Custom offset mode uses a local OverscrollEffect that visibly shifts the list content when you drag or wheel past the top or bottom edge.",
        ),
        onBack = onBack,
    ) {
        ControlStrip {
            OverscrollMode.entries.forEach { choice ->
                Button(onClick = { mode = choice }) {
                    Text(choice.label)
                }
            }
            OverscrollRenderMode.entries.forEach { choice ->
                Button(onClick = { renderMode = choice }) {
                    Text(choice.label)
                }
            }
            Button(onClick = { scope.launch { listState.scrollToItem(0) } }) {
                Text("Top")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(8) } }) {
                Text("Middle")
            }
            Button(onClick = { scope.launch { listState.scrollToItem(rows.lastIndex) } }) {
                Text("End")
            }
            Button(onClick = { scope.launch { customOverscroll.nudge(180f) } }) {
                Text("Pull down")
            }
            Button(onClick = { scope.launch { customOverscroll.nudge(-180f) } }) {
                Text("Pull up")
            }
            Button(onClick = { scope.launch { customOverscroll.release() } }) {
                Text("Release")
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(label = "Mode", value = mode.label, modifier = Modifier.weight(1f))
            MetricCard(label = "Visible range", value = visibleRange, modifier = Modifier.weight(1f))
            MetricCard(
                label = "Platform effect",
                value = if (platformOverscroll == null) "null" else "present",
                modifier = Modifier.weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                label = "Offset",
                value = "${customOverscroll.debugOffset.roundToInt()} px",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                label = "Calls",
                value = "${customOverscroll.applyToScrollCallCount}/${customOverscroll.applyToFlingCallCount}",
                modifier = Modifier.weight(2f),
            )
        }

        MarkerCard(
            title = "Direct overscrollEffect check",
            subtitle = "If Custom offset shows nothing in Internal render but works in External render, that points to LazyColumn not rendering the overscroll node even though the effect itself works.",
        )

        val lazyOverscrollEffect =
            when {
                mode != OverscrollMode.CustomOffset -> selectedOverscroll(mode, platformOverscroll, customOverscroll)
                renderMode == OverscrollRenderMode.Internal -> customOverscroll
                else -> customEventOnlyOverscroll
            }

        val listContent: @Composable () -> Unit = {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = listState,
                contentPadding = PaddingValues(vertical = 18.dp, horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                overscrollEffect = lazyOverscrollEffect,
            ) {
                item(key = "top-marker") {
                    StressRowCard(
                        title = "Top boundary marker",
                        subtitle = "When you are here, keep dragging or wheeling upward to check overscroll.",
                    )
                }
                items(rows, key = { it }) { label ->
                    StressRowCard(
                        title = label,
                        subtitle = "Custom offset mode should paint an obvious top or bottom overlay.",
                    )
                }
                item(key = "bottom-marker") {
                    StressRowCard(
                        title = "Bottom boundary marker",
                        subtitle = "Jump here and push further downward to compare the selected overscroll mode.",
                    )
                }
            }
        }

        if (mode == OverscrollMode.CustomOffset && renderMode == OverscrollRenderMode.External) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp)
                    .overscroll(customOverscroll),
            ) {
                listContent()
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
            ) {
                listContent()
            }
        }
    }
}

private fun selectedFling(
    mode: FlingBehaviorMode,
    defaultFling: FlingBehavior,
): FlingBehavior {
    return when (mode) {
        FlingBehaviorMode.Default -> defaultFling
        FlingBehaviorMode.Stopped -> StopImmediatelyFlingBehaviorDemo
        FlingBehaviorMode.JumpFar -> ShortDistanceFlingBehavior
    }
}

private fun selectedOverscroll(
    mode: OverscrollMode,
    platformOverscroll: OverscrollEffect?,
    customOverscroll: OverscrollEffect,
): OverscrollEffect? {
    return when (mode) {
        OverscrollMode.PlatformDefault -> platformOverscroll
        OverscrollMode.ExplicitNull -> null
        OverscrollMode.CustomOffset -> customOverscroll
    }
}

private suspend fun runSelectedFling(
    listState: LazyListState,
    flingBehavior: FlingBehavior,
    initialVelocity: Float,
) : String {
    val beforeIndex = listState.firstVisibleItemIndex
    val beforeOffset = listState.firstVisibleItemScrollOffset
    listState.scroll(MutatePriority.Default) {
        with(flingBehavior) {
            performFling(initialVelocity)
        }
    }
    return "$beforeIndex:$beforeOffset -> ${listState.firstVisibleItemIndex}:${listState.firstVisibleItemScrollOffset}"
}

private fun visibleRangeText(state: LazyListState): String {
    val visible = state.layoutInfo.visibleItemsInfo
    return if (visible.isEmpty()) {
        "none"
    } else {
        "${visible.first().index}..${visible.last().index}"
    }
}

@Composable
private fun StressRowCard(
    title: String,
    subtitle: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Stable
private class OffsetOverscrollEffect(
    private val scope: CoroutineScope,
) : OverscrollEffect {
    private val overscrollOffset = Animatable(0f)
    private val overlayNode = OverlayNode()
    var debugOffset by mutableFloatStateOf(0f)
        private set
    var applyToScrollCallCount by mutableFloatStateOf(0f)
        private set
    var applyToFlingCallCount by mutableFloatStateOf(0f)
        private set

    override fun applyToScroll(
        delta: Offset,
        source: NestedScrollSource,
        performScroll: (Offset) -> Offset,
    ): Offset {
        applyToScrollCallCount += 1f
        val sameDirection = sign(delta.y) == sign(overscrollOffset.value)
        val consumedByPreScroll =
            if (abs(overscrollOffset.value) > 0.5f && !sameDirection) {
                val previous = overscrollOffset.value
                val next = overscrollOffset.value + delta.y
                if (sign(previous) != sign(next)) {
                    scope.launch { setOffset(0f) }
                    Offset(x = 0f, y = delta.y + previous)
                } else {
                    scope.launch { setOffset(next) }
                    delta.copy(x = 0f)
                }
            } else {
                Offset.Zero
            }

        val leftForScroll = delta - consumedByPreScroll
        val consumedByScroll = performScroll(leftForScroll)
        val overscrollDelta = leftForScroll - consumedByScroll

        if (abs(overscrollDelta.y) > 0.5f && source == NestedScrollSource.UserInput) {
            scope.launch {
                setOffset(overscrollOffset.value + overscrollDelta.y * 0.45f)
            }
        }

        return consumedByPreScroll + consumedByScroll
    }

    override suspend fun applyToFling(
        velocity: Velocity,
        performFling: suspend (Velocity) -> Velocity,
    ) {
        applyToFlingCallCount += 1f
        val consumed = performFling(velocity)
        val remaining = velocity - consumed
        overscrollOffset.animateTo(
            targetValue = 0f,
            initialVelocity = remaining.y,
            animationSpec = spring(),
        ) {
            debugOffset = value
            overlayNode.invalidateDraw()
        }
    }

    override val isInProgress: Boolean
        get() = abs(overscrollOffset.value) > 0.5f

    override val node: DelegatableNode = overlayNode

    private inner class OverlayNode : Modifier.Node(), DrawModifierNode {
        override fun ContentDrawScope.draw() {
            drawContent()

            val amount = debugOffset
            if (amount > 0.5f) {
                val height = amount.coerceIn(0f, size.height / 2f)
                drawRect(
                    color = Color(0xFF26A69A).copy(alpha = 0.72f),
                    topLeft = Offset.Zero,
                    size = Size(size.width, height),
                )
            } else if (amount < -0.5f) {
                val height = (-amount).coerceIn(0f, size.height / 2f)
                drawRect(
                    color = Color(0xFFFF7043).copy(alpha = 0.72f),
                    topLeft = Offset(0f, size.height - height),
                    size = Size(size.width, height),
                )
            }
        }
    }

    suspend fun nudge(deltaY: Float) {
        setOffset(overscrollOffset.value + deltaY)
    }

    suspend fun release() {
        overscrollOffset.animateTo(
            targetValue = 0f,
            animationSpec = spring(),
        ) {
            debugOffset = value
            overlayNode.invalidateDraw()
        }
    }

    private suspend fun setOffset(value: Float) {
        overscrollOffset.snapTo(value.coerceIn(-180f, 180f))
        debugOffset = overscrollOffset.value
        overlayNode.invalidateDraw()
    }
}
