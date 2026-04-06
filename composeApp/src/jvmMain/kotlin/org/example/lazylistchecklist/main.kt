package org.example.lazylistchecklist

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import java.io.File

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "LazyList Checklist Demo",
        state = rememberWindowState(
            width = 1400.dp,
            height = 940.dp,
        ),
    ) {
        App(
            currentRendererLabel = window.renderApi.name,
            onRendererSelected = { selection ->
                relaunchWithRenderer(selection)
                exitApplication()
            },
        )
    }
}

private fun relaunchWithRenderer(selection: RendererSelection) {
    val javaBinary = File(System.getProperty("java.home"), "bin/java").absolutePath
    val classpath = System.getProperty("java.class.path")
    val workingDirectory = File(System.getProperty("user.dir"))
    val command = mutableListOf(
        javaBinary,
    )

    selection.envValue?.let { renderApi ->
        command += "-Dskiko.renderApi=$renderApi"
    }

    command += listOf(
        "-cp",
        classpath,
        "org.example.lazylistchecklist.MainKt",
    )

    ProcessBuilder(command).apply {
        directory(workingDirectory)

        val env = environment()
        if (selection.envValue == null) {
            env.remove("SKIKO_RENDER_API")
        } else {
            env["SKIKO_RENDER_API"] = selection.envValue
        }

        start()
    }
}
