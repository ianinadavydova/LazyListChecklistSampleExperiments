package org.example.lazylistchecklist.samples

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.SimpleRowCard
import org.example.lazylistchecklist.ui.demoPaddingValues

@Composable
fun KeyboardPageScrollSample(onBack: () -> Unit) {
    val listState = rememberLazyListState()
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    DemoScaffold(
        screen = DemoScreen.KeyboardPageScroll,
        notes = listOf(
            "This is intentionally minimal: one LazyColumn with plain items and focusable rows, with no custom key handler.",
            "Built-in Compose Desktop keyboard scrolling covers PageUp and PageDown here when a row has focus.",
            "Arrow keys, Home, and End are not handled by default. Click a row again if focus is lost.",
        ),
        onBack = onBack,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = demoPaddingValues(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(count = 500) { index ->
                SimpleRowCard(
                    modifier = if (index == 0) {
                        Modifier
                            .focusRequester(focusRequester)
                            .focusable()
                    } else {
                        Modifier.focusable()
                    },
                    title = "Item $index",
                    subtitle = if (index == 0) {
                        "Row 0 requests focus on open. Press PageDown to confirm built-in keyboard scrolling without custom key code."
                    } else {
                        "Minimal row for keyboard page-scroll checks."
                    },
                )
            }
        }
    }
}
