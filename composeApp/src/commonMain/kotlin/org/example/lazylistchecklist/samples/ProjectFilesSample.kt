package org.example.lazylistchecklist.samples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import lazylistchecklistdemo.composeapp.generated.resources.Res
import lazylistchecklistdemo.composeapp.generated.resources.icon_badge
import lazylistchecklistdemo.composeapp.generated.resources.icon_compass
import lazylistchecklistdemo.composeapp.generated.resources.icon_waves
import org.example.lazylistchecklist.DemoScreen
import org.example.lazylistchecklist.ui.DemoScaffold
import org.example.lazylistchecklist.ui.demoPaddingValues
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

internal enum class ProjectFilesSection {
    Favorites,
    Local,
}

internal enum class ProjectFilesEntryKind {
    Directory,
    File,
}

internal data class ProjectFilesEntry(
    val path: String,
    val displayName: String,
    val displayPath: String,
    val section: ProjectFilesSection,
    val kind: ProjectFilesEntryKind,
)

internal expect suspend fun loadProjectFilesEntries(limit: Int = 300): List<ProjectFilesEntry>

private val panelBackground = Color(0xFF221A2A)
private val panelRowBackground = Color(0xFF2A2033)
private val sectionTextColor = Color(0xFFBDAFCA)
private val nameTextColor = Color(0xFFF4F1F8)
private val pathTextColor = Color(0xFF9F94AD)
private val actionTextColor = Color(0xFFCABFDA)

@Composable
fun ProjectFilesSample(onBack: () -> Unit) {
    val entries by produceState<List<ProjectFilesEntry>?>(initialValue = null) {
        value = loadProjectFilesEntries(limit = 300)
    }

    DemoScaffold(
        screen = DemoScreen.ProjectFiles,
        notes = listOf(
            "This screen mimics a project chooser with a dark list, section headers, and 300 real paths from disk.",
            "Most rows use deterministic gradient icons, while some rows switch to local SVG icons for rendering variety.",
            "The dataset is loaded from the filesystem once and then rendered as one plain LazyColumn with items.",
        ),
        onBack = onBack,
    ) {
        if (entries == null) {
            Surface(
                color = panelBackground,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Loading real paths from disk...",
                        color = nameTextColor,
                        style = MaterialTheme.typography.bodyLarge,
                    )
                }
            }
        } else {
            val favorites = entries.orEmpty().filter { it.section == ProjectFilesSection.Favorites }
            val local = entries.orEmpty().filter { it.section == ProjectFilesSection.Local }

            Surface(
                color = panelBackground,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = demoPaddingValues(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item(key = "favorites-header") {
                        ProjectFilesSectionHeader(title = "Favorites")
                    }
                    items(favorites, key = { it.path }) { entry ->
                        ProjectFilesRow(entry)
                    }
                    item(key = "local-header") {
                        ProjectFilesSectionHeader(title = "Local")
                    }
                    items(local, key = { it.path }) { entry ->
                        ProjectFilesRow(entry)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectFilesSectionHeader(title: String) {
    Text(
        text = title,
        color = sectionTextColor,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
    )
}

@Composable
private fun ProjectFilesRow(entry: ProjectFilesEntry) {
    Card(
        colors = CardDefaults.cardColors(containerColor = panelRowBackground),
        shape = MaterialTheme.shapes.large,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ProjectFilesIcon(entry = entry)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = entry.displayName,
                    color = nameTextColor,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = entry.displayPath,
                    color = pathTextColor,
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (entry.section == ProjectFilesSection.Favorites) {
                Text(
                    text = "*",
                    color = actionTextColor,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(end = 4.dp),
                )
            }

            Text(
                text = "...",
                color = actionTextColor,
                style = MaterialTheme.typography.titleMedium,
            )
        }
    }
}

@Composable
private fun ProjectFilesIcon(entry: ProjectFilesEntry) {
    val hash = entry.path.hashCode()
    if (hash % 6 == 0) {
        val tint = gradientColorsFor(hash).first
        Surface(
            color = tint.copy(alpha = 0.16f),
            shape = MaterialTheme.shapes.medium,
        ) {
            Box(
                modifier = Modifier.size(52.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(svgIconFor(hash)),
                    contentDescription = entry.displayName,
                    tint = tint,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
        return
    }

    val initials = iconLabel(entry)
    val (start, end) = gradientColorsFor(hash)

    Box(
        modifier = Modifier
            .size(52.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(Brush.linearGradient(listOf(start, end))),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun svgIconFor(hash: Int): DrawableResource = when (kotlin.math.abs(hash % 3)) {
    0 -> Res.drawable.icon_badge
    1 -> Res.drawable.icon_compass
    else -> Res.drawable.icon_waves
}

private fun gradientColorsFor(hash: Int): Pair<Color, Color> {
    val palette = listOf(
        Color(0xFF3B82F6) to Color(0xFF06B6D4),
        Color(0xFF8B5CF6) to Color(0xFFEC4899),
        Color(0xFFF97316) to Color(0xFFFACC15),
        Color(0xFF10B981) to Color(0xFF14B8A6),
        Color(0xFF6366F1) to Color(0xFF22C55E),
        Color(0xFFEF4444) to Color(0xFFFB7185),
        Color(0xFF0EA5E9) to Color(0xFF818CF8),
        Color(0xFF14B8A6) to Color(0xFFA3E635),
    )
    return palette[kotlin.math.abs(hash) % palette.size]
}

private fun iconLabel(entry: ProjectFilesEntry): String {
    if (entry.kind == ProjectFilesEntryKind.File) {
        val extension = entry.displayName.substringAfterLast('.', "")
        if (extension.isNotEmpty()) {
            return extension.take(2).uppercase()
        }
    }

    val parts = entry.displayName
        .split(' ', '-', '_', '.')
        .filter { it.isNotBlank() }

    return when {
        parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
        entry.displayName.length >= 2 -> entry.displayName.take(2).uppercase()
        else -> entry.displayName.uppercase()
    }
}
