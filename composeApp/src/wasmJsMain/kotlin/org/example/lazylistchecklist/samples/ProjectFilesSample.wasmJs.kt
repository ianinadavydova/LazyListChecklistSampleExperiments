package org.example.lazylistchecklist.samples

import kotlinx.coroutines.delay

internal actual suspend fun loadProjectFilesEntries(limit: Int): List<ProjectFilesEntry> {
    delay(50)

    val favoritesCount = minOf(24, limit / 5)
    val localCount = (limit - favoritesCount).coerceAtLeast(0)

    val favorites = List(favoritesCount) { index ->
        ProjectFilesEntry(
            path = "/browser-demo/favorites/project-$index",
            displayName = "BrowserProject$index",
            displayPath = "/browser-demo/favorites/project-$index",
            section = ProjectFilesSection.Favorites,
            kind = ProjectFilesEntryKind.Directory,
        )
    }

    val local = List(localCount) { index ->
        val normalized = index + favoritesCount
        val isDirectory = normalized % 4 != 0
        ProjectFilesEntry(
            path = if (isDirectory) {
                "/browser-demo/local/item-$normalized"
            } else {
                "/browser-demo/local/item-$normalized.txt"
            },
            displayName = if (isDirectory) {
                "Item$normalized"
            } else {
                "item-$normalized.txt"
            },
            displayPath = if (isDirectory) {
                "/browser-demo/local/item-$normalized"
            } else {
                "/browser-demo/local/item-$normalized.txt"
            },
            section = ProjectFilesSection.Local,
            kind = if (isDirectory) ProjectFilesEntryKind.Directory else ProjectFilesEntryKind.File,
        )
    }

    return favorites + local
}
