package org.example.lazylistchecklist.samples

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.MarkerCard

@Composable
fun LazyListIntOverflowCrashSample(onBack: () -> Unit) {
    var showCrashRepro by remember { mutableStateOf(false) }

    DemoScaffold(
        screen = DemoScreen.LazyListIntOverflowCrash,
        notes = listOf(
            "This screen stays safe until you press the trigger button.",
            "The repro shape is one item { } followed by items(count = Int.MAX_VALUE) in the same LazyColumn.",
            "If Compose crashes, it means the total lazy item count overflowed Int instead of being rejected or saturated safely.",
        ),
        onBack = onBack,
    ) {
        if (!showCrashRepro) {
            MarkerCard(
                title = "Interval-count overflow repro",
                subtitle = "Press the trigger button to compose item { } plus items(Int.MAX_VALUE).",
            )

            Button(onClick = { showCrashRepro = true }) {
                Text("Trigger crash repro")
            }
        } else {
            LazyColumn {
                item { Text("Header") }
                items(Int.MAX_VALUE) { }
            }
        }
    }
}
