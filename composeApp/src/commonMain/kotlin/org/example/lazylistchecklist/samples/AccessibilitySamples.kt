package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.demoPaddingValues

private data class ScreenReaderRow(
    val index: Int,
)

@Composable
fun ScreenReaderRowsSample(onBack: () -> Unit) {
    val rows = remember { List(120) { ScreenReaderRow(index = it) } }
    var selectedIndex by remember { mutableIntStateOf(-1) }

    DemoScaffold(
        screen = DemoScreen.ScreenReaderRows,
        notes = listOf(
            "This sample stays intentionally small: one LazyColumn, items(rows), merged row semantics, and a simple click action.",
            "Each row exposes a contentDescription like Item 42, is focusable, and is marked as a button.",
            "Use keyboard navigation or a screen reader to verify row traversal, announcements, and activation.",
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
            items(rows, key = { it.index }) { row ->
                val isSelected = row.index == selectedIndex

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.secondaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            shape = MaterialTheme.shapes.medium,
                        )
                        .semantics(mergeDescendants = true) {
                            contentDescription = "Item ${row.index}"
                            role = Role.Button
                        }
                        .focusable()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = "Item: ${row.index}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }
    }
}
