package org.example.lazylistchecklist.samples

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.name

internal actual suspend fun loadProjectFilesEntries(limit: Int): List<ProjectFilesEntry> = withContext(Dispatchers.IO) {
    val home = Paths.get(System.getProperty("user.home"))
    val favoriteCandidates = listOf(
        home.resolve("Documents/LazyListChecklistDemo"),
        Paths.get("/private/tmp/LazyListChecklistDemo"),
        home.resolve("Downloads/KotlinProject"),
        home.resolve("Downloads/LazyListsTesting"),
        home.resolve("compose-multiplatform-core"),
        home.resolve("IdeaProjects"),
        home.resolve("PycharmProjects"),
        home.resolve("feeds-testing"),
        home.resolve("Documents"),
        home.resolve("Downloads"),
        home.resolve("Desktop"),
    )

    val favorites = LinkedHashSet<Path>()
    favoriteCandidates.forEach { candidate ->
        candidate.normalizeRealPathOrNull()?.let(favorites::add)
    }

    val favoriteTarget = minOf(24, limit / 4)
    val normalizedFavorites = favorites.take(favoriteTarget)
    val localTarget = limit - normalizedFavorites.size
    val localEntries = discoverLocalPaths(
        limit = localTarget,
        excluded = normalizedFavorites.toSet(),
        home = home,
    )

    val allEntries = buildList(limit) {
        normalizedFavorites.forEach { path ->
            add(path.toProjectFilesEntry(section = ProjectFilesSection.Favorites, home = home))
        }
        localEntries.forEach { path ->
            add(path.toProjectFilesEntry(section = ProjectFilesSection.Local, home = home))
        }
    }

    if (allEntries.size >= limit) {
        allEntries.take(limit)
    } else {
        allEntries
    }
}

private fun discoverLocalPaths(
    limit: Int,
    excluded: Set<Path>,
    home: Path,
): List<Path> {
    val roots = listOf(
        home.resolve("Documents"),
        home.resolve("Downloads"),
        home.resolve("Desktop"),
        home.resolve("IdeaProjects"),
        home.resolve("PycharmProjects"),
        home.resolve("compose-multiplatform-core"),
        home.resolve("feeds-testing"),
        Paths.get("/private/tmp"),
        home,
    )

    val visitedDirs = mutableSetOf<Path>()
    val results = LinkedHashSet<Path>()
    val queue = ArrayDeque<Pair<Path, Int>>()

    roots.forEach { root ->
        root.normalizeRealPathOrNull()?.let { normalized ->
            queue.addLast(normalized to 0)
        }
    }

    while (queue.isNotEmpty() && results.size < limit && visitedDirs.size < 1600) {
        val (directory, depth) = queue.removeFirst()
        if (!directory.isDirectory() || !visitedDirs.add(directory)) continue

        val children = listDirectory(directory)
            .filterNot { child -> child in excluded || child.fileName.toString().startsWith(".") }
            .filterNot(::isNoisePath)
            .sortedWith(compareBy<Path>({ !it.isDirectory() }, { it.name.lowercase() }))

        for (child in children) {
            if (results.size >= limit) break

            if (isInterestingPath(child)) {
                results.add(child)
            }

            if (child.isDirectory() && depth < 4) {
                queue.addLast(child to (depth + 1))
            }
        }
    }

    return results.toList().take(limit)
}

private fun listDirectory(directory: Path): List<Path> = runCatching {
    Files.list(directory).use { stream -> stream.toList() }
}.getOrElse { emptyList() }

private fun isInterestingPath(path: Path): Boolean {
    if (!path.exists()) return false
    if (path.isDirectory()) return true

    val name = path.fileName.toString().lowercase()
    val extensions = listOf(
        ".kt", ".kts", ".java", ".md", ".txt", ".json", ".xml",
        ".svg", ".png", ".jpg", ".jpeg", ".pdf", ".jar", ".zip",
        ".feed", ".mov", ".py", ".csv", ".log", ".numbers"
    )
    return extensions.any { name.endsWith(it) }
}

private fun isNoisePath(path: Path): Boolean {
    val name = path.fileName.toString()
    return name == ".Trash" ||
        name == ".gradle" ||
        name == ".git" ||
        name == "build" ||
        name == "out" ||
        name == "node_modules" ||
        name == ".idea" ||
        name == ".DS_Store"
}

private fun Path.toProjectFilesEntry(
    section: ProjectFilesSection,
    home: Path,
): ProjectFilesEntry {
    val normalized = normalize()
    return ProjectFilesEntry(
        path = normalized.toString(),
        displayName = normalized.fileName?.toString() ?: normalized.toString(),
        displayPath = normalized.withHomeAbbreviation(home),
        section = section,
        kind = if (normalized.isDirectory()) ProjectFilesEntryKind.Directory else ProjectFilesEntryKind.File,
    )
}

private fun Path.withHomeAbbreviation(home: Path): String {
    val normalizedHome = home.normalize().toString()
    val normalizedPath = normalize().toString()
    return if (normalizedPath.startsWith(normalizedHome)) {
        "~" + normalizedPath.removePrefix(normalizedHome)
    } else {
        normalizedPath
    }
}

private fun Path.normalizeRealPathOrNull(): Path? = runCatching {
    normalize().takeIf { it.exists() }
}.getOrNull()
