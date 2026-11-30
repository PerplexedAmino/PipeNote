package com.pyrizedsoftware.pipenotesx

import kotlinx.serialization.Serializable

@Serializable
data class ChecklistItem(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String = "",
    val completed: Boolean = false
)

@Serializable
data class CustomFontItem(
    val name: String,
    val base64OrUri: String
)

@Serializable
enum class CanvasTheme(val key: String, val label: String, val description: String) {
    DEFAULT("theme-default", "1. Clean Studio", "Minimal crisp white sheet"),
    LINES("theme-lines", "2. Horizontal Lines", "Ruled notebook lines"),
    GRID("theme-grid", "3. Graph Grid", "Engineering grid paper"),
    DOT("theme-dot", "4. Dot Journal", "Bullet dot matrix");

    companion object {
        fun fromKey(key: String?): CanvasTheme =
            entries.find { it.key == key } ?: DEFAULT
    }
}

@Serializable
enum class LogoFilter(val key: String, val label: String) {
    NONE("none", "Original"),
    MONOCHROME("logo-filter-monochrome", "Monochrome"),
    INVERT("logo-filter-invert", "Inverted"),
    WARM("logo-filter-warm", "Warm Amber"),
    CYBER("logo-filter-cyber", "Cyber Blue"),
    CONTRAST("logo-filter-contrast", "Silhouette");

    companion object {
        fun fromKey(key: String?): LogoFilter =
            entries.find { it.key == key } ?: NONE
    }
}

@Serializable
enum class LogoAlignment(val value: String) {
    LEFT("left"),
    CENTER("center"),
    RIGHT("right");

    companion object {
        fun fromValue(value: String?): LogoAlignment =
            entries.find { it.value == value } ?: RIGHT
    }
}

@Serializable
enum class LogoShape(val value: String) {
    SQUARE("square"),
    CIRCLE("circle");

    companion object {
        fun fromValue(value: String?): LogoShape =
            entries.find { it.value == value } ?: SQUARE
    }
}

@Serializable
enum class NoteFontStyle(val cssClass: String, val displayName: String) {
    SANS("font-sans", "Sans-Serif (Clean)"),
    SERIF("font-serif", "Serif (Editorial)"),
    MONO("font-mono", "Monospace (Code)"),
    HANDWRITING("font-handwriting", "Handwriting (Script)");

    companion object {
        fun fromClass(cssClass: String?): NoteFontStyle =
            entries.find { it.cssClass == cssClass } ?: SANS
    }
}

@Serializable
data class NoteItem(
    val id: String = "n_${System.currentTimeMillis()}",
    val title: String = "Untitled Note",
    val body: String = "",
    val tag: String = "General",
    val titleIcon: String = "ph-pencil-line",
    val pinned: Boolean = false,
    val pinLock: String? = null,
    val themeKey: String = CanvasTheme.DEFAULT.key,
    val fontFamilyKey: String = NoteFontStyle.SANS.cssClass,
    val checklist: List<ChecklistItem> = emptyList(),
    val audioDataBase64: String? = null,
    val updatedAt: String = java.time.Instant.now().toString()
)

@Serializable
data class PipeNotePreferences(
    val activeNoteId: String? = null,
    val darkMode: Boolean = false,
    val customLogoBase64: String? = null,
    val logoFilterKey: String = LogoFilter.NONE.key,
    val logoAlignKey: String = LogoAlignment.RIGHT.value,
    val logoShapeKey: String = LogoShape.SQUARE.value,
    val logoOpacity: Int = 100,
    val customFonts: List<CustomFontItem> = emptyList()
)

data class PipeNoteUiState(
    val notes: List<NoteItem> = emptyList(),
    val activeNoteId: String? = null,
    val filterTag: String = "all",
    val searchQuery: String = "",
    val darkMode: Boolean = false,
    val zenMode: Boolean = false,
    val markdownPreviewActive: Boolean = false,
    val isRecordingAudio: Boolean = false,
    val isPlayingAudio: Boolean = false,
    val iconPickerTarget: String = "title", // "title" or "body"
    val customLogoBase64: String? = null,
    val logoFilter: LogoFilter = LogoFilter.NONE,
    val logoAlign: LogoAlignment = LogoAlignment.RIGHT,
    val logoShape: LogoShape = LogoShape.SQUARE,
    val logoOpacity: Int = 100,
    val customFonts: List<CustomFontItem> = emptyList(),
    val storageUsedKb: Float = 0f,
    val toastMessage: String? = null,
    val showSavedIndicator: Boolean = false
) {
    val activeNote: NoteItem?
        get() = notes.find { it.id == activeNoteId }

    val totalNotesCount: Int
        get() = notes.size

    val pinnedNotesCount: Int
        get() = notes.count { it.pinned }

    val totalWordsCount: Int
        get() = notes.sumOf { note ->
            val plain = note.body
                .replace(Regex("<[^>]*>"), " ")
                .replace("&amp;", "&")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .trim()
            if (plain.isEmpty()) 0 else plain.split(Regex("\\s+")).size
        }
}
