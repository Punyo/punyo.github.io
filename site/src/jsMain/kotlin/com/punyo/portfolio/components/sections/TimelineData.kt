package com.punyo.portfolio.components.sections

import androidx.compose.runtime.*
import kotlinx.browser.window
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.await

data class TimelineLink(
    val label: String,
    val url: String,
)

data class TimelineEntry(
    val date: String,
    val title: String,
    val summary: String,
    val points: List<String>,
    val links: List<TimelineLink>,
    /** Work experience, which is also summarized on the home page. */
    val isWork: Boolean = false,
    /** Smaller entries collected under this one. */
    val items: List<TimelineEntry> = emptyList(),
)

sealed interface TimelineState {
    data object Loading : TimelineState
    data class Loaded(val entries: List<TimelineEntry>) : TimelineState
    data object Failed : TimelineState
}

/** Loads `timeline.json`, which is written oldest first, and returns the entries newest first. */
@Composable
fun rememberTimeline(): TimelineState {
    var state by remember { mutableStateOf<TimelineState>(TimelineState.Loading) }

    LaunchedEffect(Unit) {
        state = try {
            val response = window.fetch("/timeline.json").await()
            check(response.ok) { "timeline.json: ${response.status}" }
            TimelineState.Loaded(parseTimelineEntries(response.text().await()))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            console.error(e)
            TimelineState.Failed
        }
    }

    return state
}

private fun parseTimelineEntries(jsonText: String): List<TimelineEntry> {
    return entryListValue(parseJson(jsonText))
}

private fun entryListValue(value: dynamic): List<TimelineEntry> {
    if (!isJsArray(value)) return emptyList()

    return (0 until jsArrayLength(value)).mapNotNull { index ->
        val item = value[index] ?: return@mapNotNull null
        val title = stringValue(item.title)
        if (title.isBlank()) return@mapNotNull null

        TimelineEntry(
            date = stringValue(item.date),
            title = title,
            summary = stringValue(item.summary),
            points = stringListValue(item.points),
            links = linkListValue(item.links),
            isWork = item.work == true,
            items = entryListValue(item.items),
        )
    }.asReversed()
}

@Suppress("UNUSED_PARAMETER")
private fun parseJson(jsonText: String): dynamic = js("JSON.parse(jsonText)")

@Suppress("UNUSED_PARAMETER")
private fun isJsArray(value: dynamic): Boolean = js("Array.isArray(value)")

private fun jsArrayLength(value: dynamic): Int = value.length as Int

private fun stringValue(value: dynamic): String {
    return (value as? String)?.trim().orEmpty()
}

private fun stringListValue(value: dynamic): List<String> {
    if (!isJsArray(value)) return emptyList()

    return (0 until jsArrayLength(value)).mapNotNull { index ->
        stringValue(value[index]).takeIf { it.isNotBlank() }
    }
}

private fun linkListValue(value: dynamic): List<TimelineLink> {
    if (!isJsArray(value)) return emptyList()

    return (0 until jsArrayLength(value)).mapNotNull { index ->
        val item = value[index] ?: return@mapNotNull null
        val label = stringValue(item.label)
        val url = stringValue(item.url)

        if (label.isBlank() || url.isBlank()) {
            null
        } else {
            TimelineLink(label = label, url = url)
        }
    }
}
