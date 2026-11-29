package com.harsha.myapplication.data

import java.text.DateFormat
import java.util.Date

const val DEFAULT_CATEGORY = "Uncategorized"

/** A folder every user starts with. */
data class DefaultFolder(val name: String, val colorArgb: Int)

/**
 * Folders created on first launch. Their colours are deliberately deeper than the pastel swatches
 * offered for new folders (see FolderPalette / FolderEditPalette), and different from each other,
 * so a default folder is never mistaken for one the user made. After the first launch they are
 * ordinary folders: they can be renamed, recoloured and deleted.
 */
val DEFAULT_FOLDERS = listOf(
    DefaultFolder("Personal Study", 0xFF5C6BC0.toInt()), // indigo
    DefaultFolder("Meetings", 0xFF26A69A.toInt()),       // deep teal
    DefaultFolder("Daily Text", 0xFFEF6C5B.toInt()),     // coral
)

/**
 * A saved note. Immutable; every edit produces a new copy.
 *
 * [content] is plain text (list markers such as "• " or "1. " are part of it).
 * Rich-text styling lives next to it in [formatting] so old notes without any styling keep working.
 */
data class NoteItem(
    val id: Int,
    val title: String,
    val content: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val category: String = DEFAULT_CATEGORY,
    /** JSON array of style spans (bold, colour, size, ...). Empty string = no styling. */
    val formatting: String = "",
    /** 0 = start, 1 = center, 2 = end. */
    val alignment: Int = 0,
    /** File names of attached images (resolved by [NoteImages]). */
    val images: List<String> = emptyList()
) {
    /**
     * [content] without the invisible placeholders that mark inline images.
     * Use this (not [content]) for list previews and search.
     */
    val previewText: String
        get() = content.replace("\uFFFC", "").trim()

    /** Human readable "last edited" label, localised to the device. */
    val date: String
        get() = formatNoteDate(updatedAt)
}

/** One date format for the whole app (list, editor header, new notes). */
fun formatNoteDate(millis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(millis))

/** What the editor hands back when the user saves. */
data class NoteDraft(
    val title: String,
    val content: String,
    val category: String,
    val formatting: String,
    val alignment: Int,
    val images: List<String>
)