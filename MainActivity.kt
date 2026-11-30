package com.pyrizedsoftware.pipenotesx

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Base64
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant
import java.time.LocalDate
import java.util.Locale

private enum class ActiveSheet {
    NONE,
    FONT,
    CANVAS,
    SIDE_ICONS,
    TOOLS,
    LOGO_SETTINGS,
    EXPORT,
    CREDITS,
    DICTATE
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val context = LocalContext.current
            val storageManager = remember { StorageManager(context) }
            val json = remember {
                Json {
                    prettyPrint = true
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                }
            }

            var uiState by remember { mutableStateOf(PipeNoteUiState()) }
            var preferences by remember { mutableStateOf(storageManager.loadPreferences()) }

            var showSidebar by remember { mutableStateOf(false) }
            var activeSheet by remember { mutableStateOf(ActiveSheet.NONE) }
            var unlockedNoteIds by remember { mutableStateOf(setOf<String>()) }
            var showPinDialog by remember { mutableStateOf(false) }
            var newChecklistTaskText by remember { mutableStateOf("") }
            var pendingExportContent by remember { mutableStateOf("") }

            var focusedBlockIndex by remember { mutableIntStateOf(0) }
            var activeCursorOffset by remember { mutableIntStateOf(0) }

            // Dictation states
            var isDictating by remember { mutableStateOf(false) }
            var dictationPartialText by remember { mutableStateOf("") }
            var dictationStatusText by remember { mutableStateOf("Ready to dictate") }
            val speechRecognizer = remember {
                if (SpeechRecognizer.isRecognitionAvailable(context)) {
                    runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
                } else {
                    null
                }
            }

            DisposableEffect(Unit) {
                onDispose {
                    runCatching {
                        speechRecognizer?.destroy()
                        storageManager.stopAudio()
                    }
                }
            }

            fun showToast(msg: String) {
                uiState = uiState.copy(toastMessage = msg)
            }

            fun persistNotes(updatedNotes: List<NoteItem>, newActiveId: String? = uiState.activeNoteId) {
                storageManager.saveNotes(updatedNotes)
                val usedKb = storageManager.getStorageUsedKb()
                uiState = uiState.copy(
                    notes = updatedNotes,
                    activeNoteId = newActiveId,
                    storageUsedKb = usedKb,
                    showSavedIndicator = true
                )
                if (preferences.activeNoteId != newActiveId) {
                    preferences = preferences.copy(activeNoteId = newActiveId)
                    storageManager.savePreferences(preferences)
                }
            }

            fun updateActiveNote(transform: (NoteItem) -> NoteItem) {
                val current = uiState.activeNote ?: return
                val updated = transform(current).copy(updatedAt = Instant.now().toString())
                val updatedList = uiState.notes.map { if (it.id == updated.id) updated else it }
                persistNotes(updatedList, updated.id)
            }

            // Fallback system speech activity launcher when inline SpeechRecognizer hits OEM restrictions
            val systemSpeechFallbackLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.StartActivityForResult()
            ) { result ->
                isDictating = false
                if (result.resultCode == Activity.RESULT_OK) {
                    val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                    val spoken = matches?.firstOrNull().orEmpty()
                    if (spoken.isNotBlank()) {
                        dictationPartialText = spoken
                        dictationStatusText = "Transcript captured"
                        updateActiveNote { note ->
                            val sep = if (note.body.isBlank() || note.body.endsWith(" ") || note.body.endsWith("\n")) "" else " "
                            note.copy(body = note.body + sep + spoken)
                        }
                        showToast("Dictation added")
                        activeSheet = ActiveSheet.NONE
                    }
                } else {
                    dictationStatusText = "Dictation cancelled"
                }
            }

            fun launchSystemSpeechIntent() {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your note...")
                }
                runCatching {
                    systemSpeechFallbackLauncher.launch(intent)
                }.onFailure {
                    dictationStatusText = "No speech service installed on device"
                }
            }

            fun startCustomDictation() {
                dictationPartialText = ""
                activeSheet = ActiveSheet.DICTATE

                if (speechRecognizer == null) {
                    dictationStatusText = "Opening system voice input..."
                    launchSystemSpeechIntent()
                    return
                }

                dictationStatusText = "Listening..."
                isDictating = true

                speechRecognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        isDictating = true
                        dictationStatusText = "Listening..."
                    }

                    override fun onBeginningOfSpeech() {
                        dictationStatusText = "Transcribing speech..."
                    }

                    override fun onRmsChanged(rmsdB: Float) {}
                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        isDictating = false
                        dictationStatusText = "Processing..."
                    }

                    override fun onError(error: Int) {
                        isDictating = false
                        // Error 7 = No match, Error 6 = Speech timeout; otherwise fallback to system dialog
                        if (error == SpeechRecognizer.ERROR_NO_MATCH || error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                            dictationStatusText = "No speech detected. Tap Mic to try again."
                        } else {
                            dictationStatusText = "Switching to system voice input..."
                            launchSystemSpeechIntent()
                        }
                    }

                    override fun onResults(results: Bundle?) {
                        isDictating = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        val spoken = matches?.firstOrNull().orEmpty()
                        if (spoken.isNotBlank()) {
                            dictationPartialText = spoken
                            dictationStatusText = "Completed"
                            updateActiveNote { note ->
                                val sep = if (note.body.isBlank() || note.body.endsWith(" ") || note.body.endsWith("\n")) "" else " "
                                note.copy(body = note.body + sep + spoken)
                            }
                            showToast("Dictation inserted")
                            activeSheet = ActiveSheet.NONE
                        } else {
                            dictationStatusText = "No text recognized. Tap Mic to retry."
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {
                        val partial = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                        if (!partial.isNullOrBlank()) {
                            dictationPartialText = partial
                        }
                    }

                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })

                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                }

                runCatching {
                    speechRecognizer.startListening(intent)
                }.onFailure {
                    isDictating = false
                    launchSystemSpeechIntent()
                }
            }

            fun stopCustomDictation() {
                runCatching { speechRecognizer?.stopListening() }
                isDictating = false
                dictationStatusText = "Stopped"
            }

            fun beginVoiceMemoRecording() {
                if (uiState.isPlayingAudio) {
                    storageManager.stopAudio()
                    uiState = uiState.copy(isPlayingAudio = false)
                }
                val file = storageManager.startRecording()
                if (file != null) {
                    uiState = uiState.copy(isRecordingAudio = true)
                    showToast("Recording voice memo")
                } else {
                    showToast("Microphone busy or unavailable")
                }
            }

            fun finishVoiceMemoRecording() {
                val audioBase64 = storageManager.stopRecording()
                uiState = uiState.copy(isRecordingAudio = false)
                if (!audioBase64.isNullOrBlank()) {
                    updateActiveNote { it.copy(audioDataBase64 = audioBase64) }
                    showToast("Voice memo saved")
                } else {
                    showToast("Recording too short")
                }
            }

            fun createNewNote() {
                val currentTheme = uiState.activeNote?.themeKey ?: CanvasTheme.DEFAULT.key
                val currentFont = uiState.activeNote?.fontFamilyKey ?: NoteFontStyle.SANS.cssClass
                val newNote = NoteItem(
                    id = "n_${System.currentTimeMillis()}",
                    title = "Untitled Note",
                    body = "",
                    tag = "General",
                    titleIcon = "ph-pencil-line",
                    themeKey = currentTheme,
                    fontFamilyKey = currentFont,
                    updatedAt = Instant.now().toString()
                )
                val updatedList = listOf(newNote) + uiState.notes
                persistNotes(updatedList, newNote.id)
                showToast("New note created")
            }

            fun deleteActiveNote() {
                val targetId = uiState.activeNoteId ?: return
                val remaining = uiState.notes.filterNot { it.id == targetId }
                val nextId = remaining.firstOrNull()?.id
                persistNotes(remaining, nextId)
                showSidebar = false
                showToast("Note deleted")
            }

            LaunchedEffect(Unit) {
                var loadedNotes = storageManager.loadNotes()
                val loadedPrefs = storageManager.loadPreferences()
                preferences = loadedPrefs

                val resolvedActiveId = if (loadedNotes.isEmpty()) {
                    val welcome = storageManager.createWelcomeNote()
                    loadedNotes = listOf(welcome)
                    storageManager.saveNotes(loadedNotes)
                    val updatedPrefs = loadedPrefs.copy(activeNoteId = welcome.id)
                    preferences = updatedPrefs
                    storageManager.savePreferences(updatedPrefs)
                    welcome.id
                } else {
                    loadedPrefs.activeNoteId?.takeIf { id -> loadedNotes.any { it.id == id } }
                        ?: loadedNotes.first().id
                }

                uiState = uiState.copy(
                    notes = loadedNotes,
                    activeNoteId = resolvedActiveId,
                    darkMode = loadedPrefs.darkMode,
                    customLogoBase64 = loadedPrefs.customLogoBase64,
                    logoFilter = LogoFilter.fromKey(loadedPrefs.logoFilterKey),
                    logoAlign = LogoAlignment.fromValue(loadedPrefs.logoAlignKey),
                    logoShape = LogoShape.fromValue(loadedPrefs.logoShapeKey),
                    logoOpacity = loadedPrefs.logoOpacity,
                    customFonts = loadedPrefs.customFonts,
                    storageUsedKb = storageManager.getStorageUsedKb()
                )
            }

            LaunchedEffect(uiState.toastMessage) {
                if (uiState.toastMessage != null) {
                    delay(2000)
                    uiState = uiState.copy(toastMessage = null)
                }
            }

            LaunchedEffect(uiState.showSavedIndicator) {
                if (uiState.showSavedIndicator) {
                    delay(1200)
                    uiState = uiState.copy(showSavedIndicator = false)
                }
            }

            val dictatePermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    startCustomDictation()
                } else {
                    // Even if inline mic permission is denied, Android's system voice dialog can still work
                    activeSheet = ActiveSheet.DICTATE
                    dictationStatusText = "Opening system speech input..."
                    launchSystemSpeechIntent()
                }
            }

            val audioPermLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { granted ->
                if (granted) {
                    beginVoiceMemoRecording()
                } else {
                    showToast("Allow Microphone in App Settings to record")
                }
            }

            val logoPickerLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri: Uri? ->
                if (uri != null) {
                    runCatching {
                        contentResolver.openInputStream(uri)?.use { stream ->
                            val base64 = Base64.encodeToString(stream.readBytes(), Base64.NO_WRAP)
                            preferences = preferences.copy(customLogoBase64 = base64)
                            storageManager.savePreferences(preferences)
                            uiState = uiState.copy(customLogoBase64 = base64)
                            showToast("Company logo updated")
                        }
                    }.onFailure {
                        showToast("Failed to load image")
                    }
                }
            }

            val fontPickerLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri: Uri? ->
                if (uri != null) {
                    runCatching {
                        contentResolver.openInputStream(uri)?.use { stream ->
                            val base64 = Base64.encodeToString(stream.readBytes(), Base64.NO_WRAP)
                            val fontIndex = preferences.customFonts.size
                            val newFont = CustomFontItem(
                                name = "Custom Font ${fontIndex + 1}",
                                base64OrUri = base64
                            )
                            val updatedFonts = preferences.customFonts + newFont
                            preferences = preferences.copy(customFonts = updatedFonts)
                            storageManager.savePreferences(preferences)
                            uiState = uiState.copy(customFonts = updatedFonts)
                            updateActiveNote { it.copy(fontFamilyKey = "custom-imported-font-$fontIndex") }
                            showToast("Custom font imported")
                        }
                    }.onFailure {
                        showToast("Invalid font file")
                    }
                }
            }

            val exportDocumentLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.CreateDocument("*/*")
            ) { uri: Uri? ->
                if (uri != null) {
                    runCatching {
                        contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(pendingExportContent.toByteArray(Charsets.UTF_8))
                        }
                        showToast("Exported successfully")
                    }.onFailure {
                        showToast("Export failed")
                    }
                }
            }

            val restoreJsonLauncher = rememberLauncherForActivityResult(
                ActivityResultContracts.OpenDocument()
            ) { uri: Uri? ->
                if (uri != null) {
                    runCatching {
                        contentResolver.openInputStream(uri)?.use { stream ->
                            val raw = stream.bufferedReader().readText()
                            val imported = json.decodeFromString<List<NoteItem>>(raw)
                            if (imported.isNotEmpty()) {
                                persistNotes(imported, imported.first().id)
                                showSidebar = false
                                showToast("Restored ${imported.size} notes")
                            } else {
                                showToast("Backup file is empty")
                            }
                        }
                    }.onFailure {
                        showToast("Invalid JSON backup")
                    }
                }
            }

            PipeNoteTheme(darkTheme = uiState.darkMode) {
                val activeNote = uiState.activeNote
                val isNoteLockedForViewing = activeNote?.pinLock != null && !unlockedNoteIds.contains(activeNote.id)

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding(),
                        containerColor = if (uiState.darkMode) Zinc950 else Zinc100,
                        topBar = {
                            if (!uiState.zenMode) {
                                PipeNoteTopBar(
                                    darkMode = uiState.darkMode,
                                    isPinned = activeNote?.pinned == true,
                                    isLocked = activeNote?.pinLock != null,
                                    onOpenSidebar = { showSidebar = true },
                                    onToggleZen = { uiState = uiState.copy(zenMode = true) },
                                    onTogglePin = {
                                        updateActiveNote { it.copy(pinned = !it.pinned) }
                                        showToast(if (activeNote?.pinned == true) "Note unpinned" else "Note pinned")
                                    },
                                    onToggleLock = {
                                        if (activeNote != null) {
                                            showPinDialog = true
                                        }
                                    },
                                    onOpenExport = {
                                        if (activeNote != null) {
                                            activeSheet = ActiveSheet.EXPORT
                                        }
                                    },
                                    onToggleDarkMode = {
                                        val nextDark = !uiState.darkMode
                                        preferences = preferences.copy(darkMode = nextDark)
                                        storageManager.savePreferences(preferences)
                                        uiState = uiState.copy(darkMode = nextDark)
                                    }
                                )
                            }
                        },
                        bottomBar = {
                            if (!uiState.zenMode && activeNote != null && !isNoteLockedForViewing) {
                                PipeNoteBottomNavBar(
                                    darkMode = uiState.darkMode,
                                    markdownActive = uiState.markdownPreviewActive,
                                    isRecordingAudio = uiState.isRecordingAudio || isDictating,
                                    onOpenFontSheet = { activeSheet = ActiveSheet.FONT },
                                    onOpenCanvasSheet = { activeSheet = ActiveSheet.CANVAS },
                                    onOpenSideIconsSheet = { activeSheet = ActiveSheet.SIDE_ICONS },
                                    onOpenToolsSheet = { activeSheet = ActiveSheet.TOOLS },
                                    onTriggerDictate = {
                                        val hasPerm = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasPerm) {
                                            startCustomDictation()
                                        } else {
                                            dictatePermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    },
                                    onToggleMarkdownPreview = {
                                        uiState = uiState.copy(markdownPreviewActive = !uiState.markdownPreviewActive)
                                    }
                                )
                            }
                        },
                        floatingActionButton = {
                            if (!uiState.zenMode) {
                                FloatingActionButton(
                                    onClick = { createNewNote() },
                                    containerColor = Brand600,
                                    contentColor = Color.White,
                                    shape = RoundedCornerShape(4.dp),
                                    elevation = FloatingActionButtonDefaults.elevation(
                                        defaultElevation = 0.dp,
                                        pressedElevation = 0.dp
                                    )
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = "Create New Note")
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            if (activeNote == null) {
                                EmptyWorkspaceView(
                                    darkMode = uiState.darkMode,
                                    onCreateNew = { createNewNote() }
                                )
                            } else if (isNoteLockedForViewing) {
                                LockedNoteOverlay(
                                    darkMode = uiState.darkMode,
                                    noteTitle = activeNote.title,
                                    onUnlockClick = { showPinDialog = true }
                                )
                            } else {
                                val paperStyle = rememberCanvasPaperStyle(
                                    themeKey = activeNote.themeKey,
                                    darkMode = uiState.darkMode
                                )
                                val noteFontFamily = remember(activeNote.fontFamilyKey, uiState.customFonts) {
                                    resolveNoteFontFamily(
                                        fontKey = activeNote.fontFamilyKey,
                                        customFonts = uiState.customFonts,
                                        cacheDir = context.cacheDir
                                    )
                                }

                                Surface(
                                    color = paperStyle.sheetColor,
                                    shape = RectangleShape,
                                    border = BorderStroke(1.dp, paperStyle.borderColor),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        CanvasPatternBackground(
                                            canvasTheme = paperStyle.canvasTheme,
                                            lineColor = paperStyle.patternLineColor
                                        )

                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .verticalScroll(rememberScrollState())
                                                .padding(16.dp)
                                        ) {
                                            CompanyLogoHeaderSlot(
                                                darkMode = uiState.darkMode,
                                                logoBase64 = uiState.customLogoBase64,
                                                logoFilter = uiState.logoFilter,
                                                logoAlign = uiState.logoAlign,
                                                logoShape = uiState.logoShape,
                                                logoOpacity = uiState.logoOpacity,
                                                onPickLogo = { logoPickerLauncher.launch(arrayOf("image/*")) },
                                                onRemoveLogo = {
                                                    preferences = preferences.copy(customLogoBase64 = null)
                                                    storageManager.savePreferences(preferences)
                                                    uiState = uiState.copy(customLogoBase64 = null)
                                                    showToast("Logo removed")
                                                },
                                                onOpenLogoSettings = { activeSheet = ActiveSheet.LOGO_SETTINGS }
                                            )

                                            // Tag selector row (flat rectangular tabs)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .horizontalScroll(rememberScrollState()),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                val presetTags = listOf("General", "Work", "Ideas", "Personal", "Software Credits")
                                                presetTags.forEach { tagName ->
                                                    val selected = activeNote.tag == tagName
                                                    Surface(
                                                        shape = RoundedCornerShape(3.dp),
                                                        color = if (selected) Brand600 else if (uiState.darkMode) Zinc800 else Zinc100,
                                                        border = BorderStroke(
                                                            1.dp,
                                                            if (selected) Brand600 else if (uiState.darkMode) Zinc700 else Zinc300
                                                        ),
                                                        modifier = Modifier.clickable {
                                                            updateActiveNote { it.copy(tag = tagName) }
                                                        }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Tag,
                                                                contentDescription = null,
                                                                tint = if (selected) Color.White else Zinc400,
                                                                modifier = Modifier.size(11.dp)
                                                            )
                                                            Text(
                                                                text = tagName,
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (selected) Color.White else if (uiState.darkMode) Zinc300 else Zinc700
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(14.dp))

                                            // Title Row with Side Icon
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(3.dp),
                                                    color = if (uiState.darkMode) Zinc800 else Brand50,
                                                    border = BorderStroke(1.dp, if (uiState.darkMode) Zinc700 else Brand200),
                                                    modifier = Modifier
                                                        .size(36.dp)
                                                        .clickable {
                                                            uiState = uiState.copy(iconPickerTarget = "title")
                                                            activeSheet = ActiveSheet.SIDE_ICONS
                                                        }
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = mapIconKeyToVector(activeNote.titleIcon),
                                                            contentDescription = "Note Title Icon",
                                                            tint = Brand600,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }

                                                Box(modifier = Modifier.weight(1f)) {
                                                    if (activeNote.title.isEmpty()) {
                                                        Text(
                                                            text = "Note Title...",
                                                            fontSize = 20.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontFamily = noteFontFamily,
                                                            color = Zinc400
                                                        )
                                                    }
                                                    BasicTextField(
                                                        value = activeNote.title,
                                                        onValueChange = { updatedTitle ->
                                                            updateActiveNote { it.copy(title = updatedTitle) }
                                                        },
                                                        singleLine = true,
                                                        textStyle = TextStyle(
                                                            fontSize = 20.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontFamily = noteFontFamily,
                                                            color = paperStyle.textColor
                                                        ),
                                                        cursorBrush = SolidColor(Brand600),
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))
                                            HorizontalDivider(thickness = 1.dp, color = paperStyle.borderColor)
                                            Spacer(modifier = Modifier.height(12.dp))

                                            // Active Recording Status Strip (Clean, no pulse animations)
                                            if (uiState.isRecordingAudio) {
                                                Surface(
                                                    color = if (uiState.darkMode) Zinc800 else Zinc100,
                                                    shape = RoundedCornerShape(3.dp),
                                                    border = BorderStroke(1.dp, Brand600),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(bottom = 12.dp)
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Mic,
                                                                contentDescription = null,
                                                                tint = Brand600,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Column {
                                                                Text(
                                                                    text = "Recording Voice Memo",
                                                                    fontSize = 12.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    color = if (uiState.darkMode) Zinc100 else Zinc900
                                                                )
                                                                Text(
                                                                    text = "Tap Stop to attach audio to this note",
                                                                    fontSize = 11.sp,
                                                                    color = Zinc500
                                                                )
                                                            }
                                                        }
                                                        Button(
                                                            onClick = { finishVoiceMemoRecording() },
                                                            colors = ButtonDefaults.buttonColors(
                                                                containerColor = Brand600,
                                                                contentColor = Color.White
                                                            ),
                                                            shape = RoundedCornerShape(3.dp)
                                                        ) {
                                                            Text("Stop & Save", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                }
                                            }

                                            // Voice Memo Player Bar
                                            if (!activeNote.audioDataBase64.isNullOrBlank()) {
                                                VoiceMemoCard(
                                                    darkMode = uiState.darkMode,
                                                    isPlaying = uiState.isPlayingAudio,
                                                    onPlay = {
                                                        storageManager.playAudio(activeNote.audioDataBase64)
                                                        uiState = uiState.copy(isPlayingAudio = true)
                                                    },
                                                    onPause = {
                                                        storageManager.pauseAudio()
                                                        uiState = uiState.copy(isPlayingAudio = false)
                                                    },
                                                    onStop = {
                                                        storageManager.stopAudio()
                                                        uiState = uiState.copy(isPlayingAudio = false)
                                                    },
                                                    onDeleteAudio = {
                                                        storageManager.stopAudio()
                                                        uiState = uiState.copy(isPlayingAudio = false)
                                                        updateActiveNote { it.copy(audioDataBase64 = null) }
                                                        showToast("Voice memo removed")
                                                    }
                                                )
                                                Spacer(modifier = Modifier.height(12.dp))
                                            }

                                            if (uiState.markdownPreviewActive) {
                                                Surface(
                                                    color = if (uiState.darkMode) Zinc950 else Zinc100,
                                                    shape = RoundedCornerShape(3.dp),
                                                    border = BorderStroke(1.dp, if (uiState.darkMode) Zinc700 else Zinc300),
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .heightIn(min = 220.dp)
                                                ) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Text(
                                                            text = "RAW MARKDOWN SOURCE",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Brand600
                                                        )
                                                        Spacer(modifier = Modifier.height(8.dp))
                                                        BasicTextField(
                                                            value = activeNote.body,
                                                            onValueChange = { updatedBody ->
                                                                updateActiveNote { it.copy(body = updatedBody) }
                                                            },
                                                            textStyle = TextStyle(
                                                                fontSize = 13.sp,
                                                                lineHeight = 20.sp,
                                                                fontFamily = FontFamily.Monospace,
                                                                color = paperStyle.textColor
                                                            ),
                                                            cursorBrush = SolidColor(Brand600),
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .heightIn(min = 200.dp)
                                                        )
                                                    }
                                                }
                                            } else {
                                                LiveDynamicStudioEditor(
                                                    rawBody = activeNote.body,
                                                    darkMode = uiState.darkMode,
                                                    textColor = paperStyle.textColor,
                                                    borderColor = paperStyle.borderColor,
                                                    fontFamily = noteFontFamily,
                                                    focusedBlockIndex = focusedBlockIndex,
                                                    activeCursorOffset = activeCursorOffset,
                                                    onFocusCursorChanged = { blockIdx, cursorOffset ->
                                                        focusedBlockIndex = blockIdx
                                                        activeCursorOffset = cursorOffset
                                                    },
                                                    onBodyChanged = { updatedBody ->
                                                        updateActiveNote { it.copy(body = updatedBody) }
                                                    }
                                                )
                                            }

                                            ActionChecklistSection(
                                                darkMode = uiState.darkMode,
                                                checklist = activeNote.checklist,
                                                newTaskText = newChecklistTaskText,
                                                onNewTaskTextChange = { newChecklistTaskText = it },
                                                onAddTask = {
                                                    val trimmed = newChecklistTaskText.trim()
                                                    if (trimmed.isNotEmpty()) {
                                                        val newItem = ChecklistItem(text = trimmed, completed = false)
                                                        updateActiveNote { it.copy(checklist = it.checklist + newItem) }
                                                        newChecklistTaskText = ""
                                                    }
                                                },
                                                onToggleTask = { idx, checked ->
                                                    updateActiveNote { note ->
                                                        val updatedList = note.checklist.mapIndexed { i, item ->
                                                            if (i == idx) item.copy(completed = checked) else item
                                                        }
                                                        note.copy(checklist = updatedList)
                                                    }
                                                },
                                                onUpdateTaskText = { idx, updatedText ->
                                                    updateActiveNote { note ->
                                                        val updatedList = note.checklist.mapIndexed { i, item ->
                                                            if (i == idx) item.copy(text = updatedText) else item
                                                        }
                                                        note.copy(checklist = updatedList)
                                                    }
                                                },
                                                onDeleteTask = { idx ->
                                                    updateActiveNote { note ->
                                                        val updatedList = note.checklist.filterIndexed { i, _ -> i != idx }
                                                        note.copy(checklist = updatedList)
                                                    }
                                                }
                                            )

                                            Spacer(modifier = Modifier.height(72.dp))
                                        }
                                    }
                                }
                            }

                            if (uiState.zenMode) {
                                Surface(
                                    shape = RoundedCornerShape(3.dp),
                                    color = Brand600,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(12.dp)
                                        .clickable { uiState = uiState.copy(zenMode = false) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FullscreenExit,
                                            contentDescription = "Exit Zen Mode",
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Exit Zen",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }

                    PipeNoteSidebarDrawer(
                        visible = showSidebar,
                        uiState = uiState,
                        onDismiss = { showSidebar = false },
                        onSearchChange = { q -> uiState = uiState.copy(searchQuery = q) },
                        onSelectTag = { tag -> uiState = uiState.copy(filterTag = tag) },
                        onSelectNote = { selectedId ->
                            uiState = uiState.copy(activeNoteId = selectedId)
                            preferences = preferences.copy(activeNoteId = selectedId)
                            storageManager.savePreferences(preferences)
                            showSidebar = false
                        },
                        onOpenCredits = {
                            showSidebar = false
                            activeSheet = ActiveSheet.CREDITS
                        },
                        onDeleteActiveNote = { deleteActiveNote() },
                        onTriggerRestoreJson = {
                            restoreJsonLauncher.launch(arrayOf("application/json", "*/*"))
                        }
                    )

                    BottomSheetContainer(
                        visible = activeSheet != ActiveSheet.NONE,
                        darkMode = uiState.darkMode,
                        onDismiss = {
                            if (activeSheet == ActiveSheet.DICTATE) {
                                stopCustomDictation()
                            }
                            activeSheet = ActiveSheet.NONE
                        }
                    ) {
                        when (activeSheet) {
                            ActiveSheet.NONE -> Unit

                            ActiveSheet.DICTATE -> {
                                BasicDictationPanel(
                                    darkMode = uiState.darkMode,
                                    isListening = isDictating,
                                    statusText = dictationStatusText,
                                    transcriptText = dictationPartialText,
                                    onStartOrRetry = { startCustomDictation() },
                                    onUseSystemMic = { launchSystemSpeechIntent() },
                                    onInsertText = {
                                        stopCustomDictation()
                                        if (dictationPartialText.isNotBlank()) {
                                            updateActiveNote { note ->
                                                val sep = if (note.body.isBlank() || note.body.endsWith(" ") || note.body.endsWith("\n")) "" else " "
                                                note.copy(body = note.body + sep + dictationPartialText)
                                            }
                                            showToast("Dictation inserted")
                                        }
                                        activeSheet = ActiveSheet.NONE
                                    },
                                    onCancel = {
                                        stopCustomDictation()
                                        activeSheet = ActiveSheet.NONE
                                    }
                                )
                            }

                            ActiveSheet.FONT -> {
                                FormatSheetContent(
                                    darkMode = uiState.darkMode,
                                    currentFontKey = activeNote?.fontFamilyKey ?: NoteFontStyle.SANS.cssClass,
                                    customFonts = uiState.customFonts,
                                    onSelectFontKey = { key ->
                                        updateActiveNote { it.copy(fontFamilyKey = key) }
                                    },
                                    onUploadFontClick = {
                                        fontPickerLauncher.launch(arrayOf("*/*"))
                                    },
                                    onApplyFormatToken = { token ->
                                        updateActiveNote { note ->
                                            val prefix = if (note.body.isEmpty() || note.body.endsWith("\n") || note.body.endsWith(" ")) "" else " "
                                            note.copy(body = note.body + prefix + token)
                                        }
                                        activeSheet = ActiveSheet.NONE
                                        showToast("Formatting applied")
                                    }
                                )
                            }

                            ActiveSheet.CANVAS -> {
                                CanvasSheetContent(
                                    darkMode = uiState.darkMode,
                                    selectedThemeKey = activeNote?.themeKey ?: CanvasTheme.DEFAULT.key,
                                    onSelectTheme = { chosenTheme ->
                                        updateActiveNote { it.copy(themeKey = chosenTheme.key) }
                                        activeSheet = ActiveSheet.NONE
                                    }
                                )
                            }

                            ActiveSheet.SIDE_ICONS -> {
                                SideIconsSheetContent(
                                    darkMode = uiState.darkMode,
                                    target = uiState.iconPickerTarget,
                                    onSelectTarget = { target ->
                                        uiState = uiState.copy(iconPickerTarget = target)
                                    },
                                    onSelectIconKey = { iconKey ->
                                        if (uiState.iconPickerTarget == "title") {
                                            updateActiveNote { it.copy(titleIcon = iconKey) }
                                        } else {
                                            updateActiveNote { note ->
                                                val tagSnippet = if (note.body.isEmpty() || note.body.endsWith(" ") || note.body.endsWith("\n")) {
                                                    "[$iconKey] "
                                                } else {
                                                    " [$iconKey] "
                                                }
                                                note.copy(body = note.body + tagSnippet)
                                            }
                                            showToast("Body icon inserted")
                                        }
                                        activeSheet = ActiveSheet.NONE
                                    }
                                )
                            }

                            ActiveSheet.TOOLS -> {
                                ToolsSheetContent(
                                    darkMode = uiState.darkMode,
                                    isRecordingAudio = uiState.isRecordingAudio,
                                    onInsertTable = {
                                        val tableTemplate = "\n| Col 1 | Col 2 | Col 3 |\n| --- | --- | --- |\n| Item A | Item B | Item C |\n"
                                        updateActiveNote { it.copy(body = it.body + tableTemplate) }
                                        activeSheet = ActiveSheet.NONE
                                        showToast("Table inserted")
                                    },
                                    onToggleRecordAudio = {
                                        if (uiState.isRecordingAudio) {
                                            finishVoiceMemoRecording()
                                            activeSheet = ActiveSheet.NONE
                                        } else {
                                            val hasPerm = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (hasPerm) {
                                                beginVoiceMemoRecording()
                                                activeSheet = ActiveSheet.NONE
                                            } else {
                                                audioPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    },
                                    onInsertQuote = {
                                        updateActiveNote { it.copy(body = it.body + "\n> Inspiring studio quote...\n") }
                                        activeSheet = ActiveSheet.NONE
                                        showToast("Blockquote inserted")
                                    },
                                    onInsertCode = {
                                        updateActiveNote { it.copy(body = it.body + "\n```\nfun greet(name: String) {\n    // Print greeting\n    val msg = \"Hello, PipeNote\"\n}\n```\n") }
                                        activeSheet = ActiveSheet.NONE
                                        showToast("Code block inserted")
                                    }
                                )
                            }

                            ActiveSheet.LOGO_SETTINGS -> {
                                LogoCustomizationSheetContent(
                                    darkMode = uiState.darkMode,
                                    currentFilter = uiState.logoFilter,
                                    currentAlign = uiState.logoAlign,
                                    currentShape = uiState.logoShape,
                                    opacity = uiState.logoOpacity,
                                    onSelectFilter = { filter ->
                                        preferences = preferences.copy(logoFilterKey = filter.key)
                                        storageManager.savePreferences(preferences)
                                        uiState = uiState.copy(logoFilter = filter)
                                    },
                                    onSelectAlign = { align ->
                                        preferences = preferences.copy(logoAlignKey = align.value)
                                        storageManager.savePreferences(preferences)
                                        uiState = uiState.copy(logoAlign = align)
                                    },
                                    onSelectShape = { shape ->
                                        preferences = preferences.copy(logoShapeKey = shape.value)
                                        storageManager.savePreferences(preferences)
                                        uiState = uiState.copy(logoShape = shape)
                                    },
                                    onOpacityChange = { op ->
                                        preferences = preferences.copy(logoOpacity = op)
                                        storageManager.savePreferences(preferences)
                                        uiState = uiState.copy(logoOpacity = op)
                                    }
                                )
                            }

                            ActiveSheet.EXPORT -> {
                                val targetNote = activeNote
                                ExportSheetContent(
                                    darkMode = uiState.darkMode,
                                    onExportTxt = {
                                        if (targetNote != null) {
                                            val plain = targetNote.body.replace("<br>", "\n").replace(Regex("<[^>]*>"), "")
                                            pendingExportContent = "${targetNote.title}\n\n$plain"
                                            activeSheet = ActiveSheet.NONE
                                            exportDocumentLauncher.launch("${targetNote.title.ifBlank { "note" }}.txt")
                                        }
                                    },
                                    onExportMd = {
                                        if (targetNote != null) {
                                            val plain = targetNote.body.replace("<br>", "\n").replace(Regex("<[^>]*>"), "")
                                            pendingExportContent = "# ${targetNote.title}\n\n$plain"
                                            activeSheet = ActiveSheet.NONE
                                            exportDocumentLauncher.launch("${targetNote.title.ifBlank { "note" }}.md")
                                        }
                                    },
                                    onExportHtml = {
                                        if (targetNote != null) {
                                            pendingExportContent = """
                                                <!DOCTYPE html>
                                                <html><head><meta charset="utf-8"><title>${targetNote.title}</title></head>
                                                <body style="font-family:sans-serif;max-width:720px;margin:40px auto;">
                                                <h1>${targetNote.title}</h1>
                                                <div>${targetNote.body}</div>
                                                </body></html>
                                            """.trimIndent()
                                            activeSheet = ActiveSheet.NONE
                                            exportDocumentLauncher.launch("${targetNote.title.ifBlank { "note" }}.html")
                                        }
                                    },
                                    onExportPrint = {
                                        if (targetNote != null) {
                                            val plain = targetNote.body.replace("<br>", "\n").replace(Regex("<[^>]*>"), "")
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, targetNote.title)
                                                putExtra(Intent.EXTRA_TEXT, "${targetNote.title}\n\n$plain")
                                            }
                                            activeSheet = ActiveSheet.NONE
                                            startActivity(Intent.createChooser(shareIntent, "Share Note"))
                                        }
                                    },
                                    onExportJson = {
                                        pendingExportContent = json.encodeToString(uiState.notes)
                                        activeSheet = ActiveSheet.NONE
                                        exportDocumentLauncher.launch("pipenote-backup-${LocalDate.now()}.json")
                                    }
                                )
                            }

                            ActiveSheet.CREDITS -> {
                                CreditsSheetContent(
                                    darkMode = uiState.darkMode,
                                    onClose = { activeSheet = ActiveSheet.NONE }
                                )
                            }
                        }
                    }

                    if (showPinDialog && activeNote != null) {
                        PinLockModalDialog(
                            existingPin = activeNote.pinLock,
                            isCurrentlyUnlocked = unlockedNoteIds.contains(activeNote.id),
                            onDismiss = { showPinDialog = false },
                            onUnlockSuccess = {
                                unlockedNoteIds = unlockedNoteIds + activeNote.id
                                showPinDialog = false
                                showToast("Note unlocked")
                            },
                            onSetNewPin = { newPin ->
                                updateActiveNote { it.copy(pinLock = newPin) }
                                unlockedNoteIds = unlockedNoteIds + activeNote.id
                                showPinDialog = false
                                showToast("PIN lock enabled")
                            },
                            onRemovePin = {
                                updateActiveNote { it.copy(pinLock = null) }
                                showPinDialog = false
                                showToast("PIN lock removed")
                            }
                        )
                    }

                    if (uiState.toastMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(3.dp),
                            color = if (uiState.darkMode) Zinc800 else Zinc900,
                            border = BorderStroke(1.dp, Brand600),
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 84.dp)
                        ) {
                            Text(
                                text = uiState.toastMessage.orEmpty(),
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// EDITOR BLOCK PARSER & RENDERER (FIXED BODY ICONS + CLEAN CODE BLOCK)
// ============================================================================

private sealed class EditorBlock {
    data class TextBlock(val lines: List<String>) : EditorBlock()
    data class TableBlock(val headers: List<String>, val rows: List<List<String>>) : EditorBlock()
    data class CodeBlock(val code: String) : EditorBlock()
    data class QuoteBlock(val quote: String) : EditorBlock()
}

private val BODY_ICON_DEFINITIONS: Map<String, Pair<ImageVector, Color>> = mapOf(
    "ph-android-logo" to (Icons.Default.Android to Color(0xFF16A34A)),
    "ph-code" to (Icons.Default.Code to Color(0xFF2563EB)),
    "ph-terminal" to (Icons.Default.Terminal to Color(0xFF7C3AED)),
    "ph-cpu" to (Icons.Default.Memory to Color(0xFFD97706)),
    "ph-lightning" to (Icons.Default.Bolt to Color(0xFFCA8A04)),
    "ph-shield-checkered" to (Icons.Default.Security to Color(0xFF059669))
)

private val BODY_ICON_REGEX = Regex("\\[(ph-[a-z0-9-]+)]")

private fun parseBodyIntoBlocks(rawBody: String): List<EditorBlock> {
    val normalized = rawBody.replace("<br>", "\n")
    if (normalized.isEmpty()) return listOf(EditorBlock.TextBlock(listOf("")))

    val lines = normalized.lines()
    val blocks = mutableListOf<EditorBlock>()
    val currentTextLines = mutableListOf<String>()
    var i = 0

    fun flushText() {
        if (currentTextLines.isNotEmpty()) {
            blocks.add(EditorBlock.TextBlock(currentTextLines.toList()))
            currentTextLines.clear()
        }
    }

    while (i < lines.size) {
        val trimmed = lines[i].trim()
        if (trimmed.startsWith("```")) {
            flushText()
            val codeLines = mutableListOf<String>()
            i++
            while (i < lines.size && !lines[i].trim().startsWith("```")) {
                codeLines.add(lines[i])
                i++
            }
            blocks.add(EditorBlock.CodeBlock(codeLines.joinToString("\n")))
        } else if (trimmed.startsWith("|") && trimmed.endsWith("|")) {
            flushText()
            val allRows = mutableListOf<List<String>>()
            while (i < lines.size && lines[i].trim().startsWith("|") && lines[i].trim().endsWith("|")) {
                val cells = lines[i].trim().removePrefix("|").removeSuffix("|").split("|").map { it.trim() }
                val isSep = cells.all { it.matches(Regex("^:?-{2,}:?$")) }
                if (!isSep) {
                    allRows.add(cells)
                }
                i++
            }
            i--
            val headers = allRows.firstOrNull() ?: listOf("Col 1", "Col 2", "Col 3")
            val dataRows = if (allRows.size > 1) allRows.drop(1) else listOf(List(headers.size) { "" })
            blocks.add(EditorBlock.TableBlock(headers, dataRows))
        } else if (trimmed.startsWith(">")) {
            flushText()
            blocks.add(EditorBlock.QuoteBlock(trimmed.removePrefix(">").trimStart()))
        } else {
            currentTextLines.add(lines[i])
        }
        i++
    }
    flushText()
    if (blocks.isEmpty()) {
        blocks.add(EditorBlock.TextBlock(listOf("")))
    }
    return blocks
}

private fun serializeBlocksToBody(blocks: List<EditorBlock>): String {
    return blocks.joinToString("\n") { block ->
        when (block) {
            is EditorBlock.TextBlock -> block.lines.joinToString("\n")
            is EditorBlock.CodeBlock -> "```\n${block.code}\n```"
            is EditorBlock.QuoteBlock -> "> ${block.quote}"
            is EditorBlock.TableBlock -> {
                val headerLine = "| " + block.headers.joinToString(" | ") + " |"
                val sepLine = "| " + block.headers.joinToString(" | ") { "---" } + " |"
                val rowLines = block.rows.joinToString("\n") { row ->
                    "| " + row.joinToString(" | ") + " |"
                }
                "$headerLine\n$sepLine\n$rowLines"
            }
        }
    }
}

/**
 * Formats bold, italic, underline, strikethrough, and hides raw [ph-...] tags when rendered as visual badges.
 */
private class LiveStudioVisualTransformation : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val origToTrans = IntArray(raw.length + 1)
        val transToOrigList = mutableListOf<Int>()

        val result = buildAnnotatedString {
            var idx = 0
            while (idx < raw.length) {
                // Hide [ph-...] token inside the text field since it renders as a crisp icon chip above
                if (raw[idx] == '[') {
                    val closeBracket = raw.indexOf(']', idx + 1)
                    if (closeBracket != -1) {
                        val candidate = raw.substring(idx + 1, closeBracket)
                        if (BODY_ICON_DEFINITIONS.containsKey(candidate)) {
                            val transStart = this.length
                            for (k in idx..closeBracket) {
                                origToTrans[k] = transStart
                            }
                            idx = closeBracket + 1
                            continue
                        }
                    }
                }

                // Bold **...**
                if (raw.startsWith("**", idx)) {
                    val closeIdx = raw.indexOf("**", idx + 2)
                    if (closeIdx != -1) {
                        val transStart = this.length
                        origToTrans[idx] = transStart
                        origToTrans[idx + 1] = transStart
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                        for (k in (idx + 2) until closeIdx) {
                            origToTrans[k] = this.length
                            append(raw[k])
                            transToOrigList.add(k)
                        }
                        pop()
                        val transEnd = this.length
                        origToTrans[closeIdx] = transEnd
                        origToTrans[closeIdx + 1] = transEnd
                        idx = closeIdx + 2
                        continue
                    } else {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                        for (k in idx until raw.length) {
                            origToTrans[k] = this.length
                            append(raw[k])
                            transToOrigList.add(k)
                        }
                        pop()
                        idx = raw.length
                        continue
                    }
                }

                // Italic *...*
                if (raw[idx] == '*' && !raw.startsWith("**", idx)) {
                    var closeIdx = -1
                    var search = idx + 1
                    while (search < raw.length) {
                        if (raw[search] == '*' && !raw.startsWith("**", search)) {
                            closeIdx = search
                            break
                        }
                        search++
                    }
                    if (closeIdx != -1) {
                        origToTrans[idx] = this.length
                        pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                        for (k in (idx + 1) until closeIdx) {
                            origToTrans[k] = this.length
                            append(raw[k])
                            transToOrigList.add(k)
                        }
                        pop()
                        origToTrans[closeIdx] = this.length
                        idx = closeIdx + 1
                        continue
                    } else {
                        pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                        for (k in idx until raw.length) {
                            origToTrans[k] = this.length
                            append(raw[k])
                            transToOrigList.add(k)
                        }
                        pop()
                        idx = raw.length
                        continue
                    }
                }

                // Underline <u>...</u>
                if (raw.startsWith("<u>", idx)) {
                    val closeIdx = raw.indexOf("</u>", idx + 3)
                    if (closeIdx != -1) {
                        val transStart = this.length
                        for (u in 0..2) origToTrans[idx + u] = transStart
                        pushStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                        for (k in (idx + 3) until closeIdx) {
                            origToTrans[k] = this.length
                            append(raw[k])
                            transToOrigList.add(k)
                        }
                        pop()
                        val transEnd = this.length
                        for (u in 0..3) origToTrans[closeIdx + u] = transEnd
                        idx = closeIdx + 4
                        continue
                    } else {
                        pushStyle(SpanStyle(textDecoration = TextDecoration.Underline))
                        for (k in idx until raw.length) {
                            origToTrans[k] = this.length
                            append(raw[k])
                            transToOrigList.add(k)
                        }
                        pop()
                        idx = raw.length
                        continue
                    }
                }

                // Strikethrough ~~...~~
                if (raw.startsWith("~~", idx)) {
                    val closeIdx = raw.indexOf("~~", idx + 2)
                    if (closeIdx != -1) {
                        val transStart = this.length
                        origToTrans[idx] = transStart
                        origToTrans[idx + 1] = transStart
                        pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                        for (k in (idx + 2) until closeIdx) {
                            origToTrans[k] = this.length
                            append(raw[k])
                            transToOrigList.add(k)
                        }
                        pop()
                        val transEnd = this.length
                        origToTrans[closeIdx] = transEnd
                        origToTrans[closeIdx + 1] = transEnd
                        idx = closeIdx + 2
                        continue
                    } else {
                        pushStyle(SpanStyle(textDecoration = TextDecoration.LineThrough))
                        for (k in idx until raw.length) {
                            origToTrans[k] = this.length
                            append(raw[k])
                            transToOrigList.add(k)
                        }
                        pop()
                        idx = raw.length
                        continue
                    }
                }

                origToTrans[idx] = this.length
                append(raw[idx])
                transToOrigList.add(idx)
                idx++
            }
            origToTrans[raw.length] = this.length
            transToOrigList.add(raw.length)
        }

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val safe = offset.coerceIn(0, raw.length)
                return origToTrans[safe]
            }

            override fun transformedToOriginal(offset: Int): Int {
                val safe = offset.coerceIn(0, transToOrigList.size - 1)
                return transToOrigList[safe]
            }
        }

        return TransformedText(result, mapping)
    }
}

/**
 * Syntax highlighter for code blocks using a clean gray panel with purple, blue, orange, and gray tokens.
 */
private class CodeSyntaxVisualTransformation(
    private val darkMode: Boolean
) : VisualTransformation {

    private val keywords = setOf(
        "fun", "val", "var", "class", "object", "interface", "return",
        "if", "else", "when", "for", "while", "package", "import",
        "private", "public", "override", "data", "sealed", "true", "false", "null"
    )

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val purpleColor = if (darkMode) Color(0xFFC084FC) else Color(0xFF7E22CE)
        val blueColor = if (darkMode) Color(0xFF60A5FA) else Color(0xFF1D4ED8)
        val amberColor = if (darkMode) Color(0xFFFB923C) else Color(0xFFC2410C)
        val commentColor = if (darkMode) Color(0xFF9CA3AF) else Color(0xFF6B7280)
        val defaultColor = if (darkMode) Zinc100 else Zinc800

        val highlighted = buildAnnotatedString {
            var i = 0
            while (i < raw.length) {
                // Single-line comment //
                if (raw.startsWith("//", i)) {
                    val lineEnd = raw.indexOf('\n', i).let { if (it == -1) raw.length else it }
                    pushStyle(SpanStyle(color = commentColor, fontStyle = FontStyle.Italic))
                    append(raw.substring(i, lineEnd))
                    pop()
                    i = lineEnd
                    continue
                }

                // Double-quoted string "..."
                if (raw[i] == '"') {
                    var endQuote = i + 1
                    while (endQuote < raw.length && raw[endQuote] != '"' && raw[endQuote] != '\n') {
                        endQuote++
                    }
                    if (endQuote < raw.length && raw[endQuote] == '"') endQuote++
                    pushStyle(SpanStyle(color = amberColor))
                    append(raw.substring(i, endQuote))
                    pop()
                    i = endQuote
                    continue
                }

                // Identifiers / Keywords / Types
                if (raw[i].isLetter() || raw[i] == '_') {
                    var endWord = i + 1
                    while (endWord < raw.length && (raw[endWord].isLetterOrDigit() || raw[endWord] == '_')) {
                        endWord++
                    }
                    val word = raw.substring(i, endWord)
                    val tokenColor = when {
                        keywords.contains(word) -> purpleColor
                        word.first().isUpperCase() -> blueColor
                        else -> defaultColor
                    }
                    pushStyle(SpanStyle(color = tokenColor, fontWeight = if (keywords.contains(word)) FontWeight.Bold else FontWeight.Normal))
                    append(word)
                    pop()
                    i = endWord
                    continue
                }

                // Numbers
                if (raw[i].isDigit()) {
                    var endNum = i + 1
                    while (endNum < raw.length && (raw[endNum].isDigit() || raw[endNum] == '.')) {
                        endNum++
                    }
                    pushStyle(SpanStyle(color = blueColor))
                    append(raw.substring(i, endNum))
                    pop()
                    i = endNum
                    continue
                }

                pushStyle(SpanStyle(color = defaultColor))
                append(raw[i])
                pop()
                i++
            }
        }

        return TransformedText(highlighted, OffsetMapping.Identity)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LiveDynamicStudioEditor(
    rawBody: String,
    darkMode: Boolean,
    textColor: Color,
    borderColor: Color,
    fontFamily: FontFamily,
    focusedBlockIndex: Int,
    activeCursorOffset: Int,
    onFocusCursorChanged: (blockIdx: Int, cursorOffset: Int) -> Unit,
    onBodyChanged: (String) -> Unit
) {
    val blocks = remember(rawBody) { parseBodyIntoBlocks(rawBody) }
    val visualTransformation = remember { LiveStudioVisualTransformation() }
    val codeSyntaxTransformation = remember(darkMode) { CodeSyntaxVisualTransformation(darkMode) }

    val activeTextBlock = blocks.getOrNull(focusedBlockIndex) as? EditorBlock.TextBlock
    val activeBlockText = activeTextBlock?.lines?.joinToString("\n").orEmpty()
    val safeCursor = activeCursorOffset.coerceIn(0, activeBlockText.length)
    val textBeforeCursor = activeBlockText.substring(0, safeCursor)
    val showFormatBar = textBeforeCursor.endsWith("*") ||
        textBeforeCursor.endsWith("~") ||
        textBeforeCursor.endsWith("<")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 220.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (showFormatBar) {
            Surface(
                color = if (darkMode) Zinc800 else Zinc100,
                shape = RoundedCornerShape(3.dp),
                border = BorderStroke(1.dp, Brand600),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Format:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Brand600
                    )

                    val suggestions = listOf(
                        Triple("*Italic*", FontStyle.Italic, FontWeight.Normal),
                        Triple("**Bold**", FontStyle.Normal, FontWeight.Bold),
                        Triple("<u>Underline</u>", FontStyle.Normal, FontWeight.Normal),
                        Triple("~~Strike~~", FontStyle.Normal, FontWeight.Normal)
                    )

                    suggestions.forEach { (snippet, style, weight) ->
                        Surface(
                            shape = RoundedCornerShape(2.dp),
                            color = if (darkMode) Zinc900 else Color.White,
                            border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
                            modifier = Modifier.clickable {
                                if (activeTextBlock != null) {
                                    var trimStart = safeCursor
                                    while (trimStart > 0 && (activeBlockText[trimStart - 1] == '*' || activeBlockText[trimStart - 1] == '~' || activeBlockText[trimStart - 1] == '<')) {
                                        trimStart--
                                    }
                                    val replaced = activeBlockText.substring(0, trimStart) + snippet + activeBlockText.substring(safeCursor)
                                    val updatedBlocks = blocks.mapIndexed { idx, blk ->
                                        if (idx == focusedBlockIndex) EditorBlock.TextBlock(replaced.lines()) else blk
                                    }
                                    onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                }
                            }
                        ) {
                            Text(
                                text = snippet,
                                fontSize = 11.sp,
                                fontStyle = style,
                                fontWeight = weight,
                                textDecoration = when {
                                    snippet.startsWith("<u>") -> TextDecoration.Underline
                                    snippet.startsWith("~~") -> TextDecoration.LineThrough
                                    else -> TextDecoration.None
                                },
                                color = if (darkMode) Zinc100 else Zinc800,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }

        blocks.forEachIndexed { blockIndex, block ->
            when (block) {
                is EditorBlock.TextBlock -> {
                    val blockString = block.lines.joinToString("\n")
                    // Extract inserted body icons ([ph-...]) so they render visibly as real Vector Icons
                    val matchedIcons = remember(blockString) {
                        BODY_ICON_REGEX.findAll(blockString)
                            .mapNotNull { match ->
                                val key = match.groupValues[1]
                                BODY_ICON_DEFINITIONS[key]?.let { pair -> key to pair }
                            }
                            .toList()
                    }

                    var tfv by remember(blockIndex, blockString) {
                        mutableStateOf(
                            TextFieldValue(
                                text = blockString,
                                selection = TextRange(
                                    if (focusedBlockIndex == blockIndex) activeCursorOffset.coerceIn(0, blockString.length) else blockString.length
                                )
                            )
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Render actual visible vector icons for any body icons inserted in this paragraph
                        if (matchedIcons.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                matchedIcons.forEachIndexed { iconIdx, (iconKey, iconPair) ->
                                    Surface(
                                        shape = RoundedCornerShape(3.dp),
                                        color = if (darkMode) Zinc800 else Zinc100,
                                        border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = iconPair.first,
                                                contentDescription = iconKey,
                                                tint = iconPair.second,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Remove Icon",
                                                tint = Zinc400,
                                                modifier = Modifier
                                                    .size(12.dp)
                                                    .clickable {
                                                        // Remove this occurrence of [iconKey] from blockString
                                                        val targetToken = "[$iconKey]"
                                                        var occurrence = 0
                                                        var pos = blockString.indexOf(targetToken)
                                                        while (pos != -1 && occurrence < iconIdx) {
                                                            pos = blockString.indexOf(targetToken, pos + targetToken.length)
                                                            occurrence++
                                                        }
                                                        if (pos != -1) {
                                                            val endPos = (pos + targetToken.length).let {
                                                                if (it < blockString.length && blockString[it] == ' ') it + 1 else it
                                                            }
                                                            val cleaned = blockString.removeRange(pos, endPos)
                                                            val updatedBlocks = blocks.mapIndexed { idx, blk ->
                                                                if (idx == blockIndex) EditorBlock.TextBlock(cleaned.lines()) else blk
                                                            }
                                                            onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                                        }
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (blockIndex == 0 && blocks.size == 1 && tfv.text.isEmpty()) {
                                Text(
                                    text = "Start writing... Type * for italic, ** for bold, or use the toolbar below.",
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    fontFamily = fontFamily,
                                    color = Zinc400
                                )
                            }
                            BasicTextField(
                                value = tfv,
                                onValueChange = { updatedTfv ->
                                    tfv = updatedTfv
                                    onFocusCursorChanged(blockIndex, updatedTfv.selection.end)
                                    val updatedBlocks = blocks.mapIndexed { idx, blk ->
                                        if (idx == blockIndex) EditorBlock.TextBlock(updatedTfv.text.lines()) else blk
                                    }
                                    onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                },
                                visualTransformation = visualTransformation,
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    fontFamily = fontFamily,
                                    color = textColor
                                ),
                                cursorBrush = SolidColor(Brand600),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { focusState ->
                                        if (focusState.isFocused) {
                                            onFocusCursorChanged(blockIndex, tfv.selection.end)
                                        }
                                    }
                            )
                        }
                    }
                }

                is EditorBlock.TableBlock -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, borderColor, RectangleShape)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (darkMode) Zinc800 else Zinc100)
                        ) {
                            block.headers.forEachIndexed { colIdx, headerText ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(0.5.dp, borderColor)
                                        .padding(8.dp)
                                ) {
                                    BasicTextField(
                                        value = headerText,
                                        onValueChange = { newHeader ->
                                            val newHeaders = block.headers.mapIndexed { c, h -> if (c == colIdx) newHeader else h }
                                            val updatedBlocks = blocks.mapIndexed { idx, blk ->
                                                if (idx == blockIndex) block.copy(headers = newHeaders) else blk
                                            }
                                            onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                        },
                                        textStyle = TextStyle(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = fontFamily,
                                            color = Brand600
                                        ),
                                        cursorBrush = SolidColor(Brand600),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        block.rows.forEachIndexed { rowIdx, rowCells ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                rowCells.forEachIndexed { colIdx, cellText ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .border(0.5.dp, borderColor)
                                            .padding(8.dp)
                                    ) {
                                        BasicTextField(
                                            value = cellText,
                                            onValueChange = { newCell ->
                                                val newRows = block.rows.mapIndexed { r, row ->
                                                    if (r == rowIdx) {
                                                        row.mapIndexed { c, cell -> if (c == colIdx) newCell else cell }
                                                    } else row
                                                }
                                                val updatedBlocks = blocks.mapIndexed { idx, blk ->
                                                    if (idx == blockIndex) block.copy(rows = newRows) else blk
                                                }
                                                onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                            },
                                            textStyle = TextStyle(
                                                fontSize = 12.sp,
                                                fontFamily = fontFamily,
                                                color = textColor
                                            ),
                                            cursorBrush = SolidColor(Brand600),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (darkMode) Zinc800 else Zinc100)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "+ Add Row",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Brand600,
                                modifier = Modifier.clickable {
                                    val emptyRow = List(block.headers.size) { "New" }
                                    val updatedBlocks = blocks.mapIndexed { idx, blk ->
                                        if (idx == blockIndex) block.copy(rows = block.rows + listOf(emptyRow)) else blk
                                    }
                                    onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                }
                            )
                            Text(
                                text = "Remove Table",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFDC2626),
                                modifier = Modifier.clickable {
                                    val updatedBlocks = blocks.filterIndexed { idx, _ -> idx != blockIndex }
                                    onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                }
                            )
                        }
                    }
                }

                is EditorBlock.CodeBlock -> {
                    // Clean Gray Panel with Purple/Blue/Orange Syntax Highlighted Code
                    Surface(
                        color = if (darkMode) Zinc800 else Zinc100,
                        shape = RoundedCornerShape(3.dp),
                        border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "CODE SNIPPET",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (darkMode) Zinc400 else Zinc600
                                )
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Remove Code Block",
                                    tint = Zinc500,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clickable {
                                            val updatedBlocks = blocks.filterIndexed { idx, _ -> idx != blockIndex }
                                            onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                        }
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(
                                thickness = 1.dp,
                                color = if (darkMode) Zinc700 else Zinc200
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            BasicTextField(
                                value = block.code,
                                onValueChange = { newCode ->
                                    val updatedBlocks = blocks.mapIndexed { idx, blk ->
                                        if (idx == blockIndex) EditorBlock.CodeBlock(newCode) else blk
                                    }
                                    onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                },
                                visualTransformation = codeSyntaxTransformation,
                                textStyle = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = if (darkMode) Zinc100 else Zinc800
                                ),
                                cursorBrush = SolidColor(Brand600),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                is EditorBlock.QuoteBlock -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (darkMode) Zinc800 else Zinc100)
                            .border(1.dp, if (darkMode) Zinc700 else Zinc200, RectangleShape)
                            .padding(vertical = 8.dp, horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(22.dp)
                                .background(Brand600)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        BasicTextField(
                            value = block.quote,
                            onValueChange = { newQuote ->
                                val updatedBlocks = blocks.mapIndexed { idx, blk ->
                                    if (idx == blockIndex) EditorBlock.QuoteBlock(newQuote) else blk
                                }
                                onBodyChanged(serializeBlocksToBody(updatedBlocks))
                            },
                            textStyle = TextStyle(
                                fontSize = 13.sp,
                                fontStyle = FontStyle.Italic,
                                fontFamily = fontFamily,
                                color = textColor
                            ),
                            cursorBrush = SolidColor(Brand600),
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove Quote",
                            tint = Zinc400,
                            modifier = Modifier
                                .size(14.dp)
                                .clickable {
                                    val updatedBlocks = blocks.filterIndexed { idx, _ -> idx != blockIndex }
                                    onBodyChanged(serializeBlocksToBody(updatedBlocks))
                                }
                        )
                    }
                }
            }
        }
    }
}

// ============================================================================
// BASIC WHITE & SHADED DICTATION PANEL (NO PULSE ANIMATIONS OR SHADOWS)
// ============================================================================

@Composable
private fun BasicDictationPanel(
    darkMode: Boolean,
    isListening: Boolean,
    statusText: String,
    transcriptText: String,
    onStartOrRetry: () -> Unit,
    onUseSystemMic: () -> Unit,
    onInsertText: () -> Unit,
    onCancel: () -> Unit
) {
    val panelBg = if (darkMode) Zinc900 else Color.White
    val shadedBg = if (darkMode) Zinc800 else Zinc100
    val borderColor = if (darkMode) Zinc700 else Zinc300
    val primaryText = if (darkMode) Zinc100 else Zinc900

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(panelBg)
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Voice Dictation",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryText
                )
                Text(
                    text = statusText,
                    fontSize = 12.sp,
                    color = if (isListening) Brand600 else Zinc500
                )
            }

            // Basic Square Orange Mic Button
            Button(
                onClick = onStartOrRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brand600,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(3.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Mic,
                    contentDescription = "Start Microphone",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isListening) "Listening" else "Speak",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Shaded Transcript Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 84.dp)
                .background(shadedBg)
                .border(1.dp, borderColor, RectangleShape)
                .padding(12.dp),
            contentAlignment = Alignment.TopStart
        ) {
            Text(
                text = transcriptText.ifBlank { "Spoken text will appear here. Tap Speak or System Mic to begin." },
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = if (transcriptText.isBlank()) Zinc500 else primaryText
            )
        }

        // Action Controls Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onCancel,
                border = BorderStroke(1.dp, borderColor),
                shape = RoundedCornerShape(3.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Text("Cancel", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Zinc500)
            }

            OutlinedButton(
                onClick = onUseSystemMic,
                border = BorderStroke(1.dp, borderColor),
                shape = RoundedCornerShape(3.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Text("System Mic", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = primaryText)
            }

            Button(
                onClick = onInsertText,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Brand600,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(3.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Text("Insert Text", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun EmptyWorkspaceView(
    darkMode: Boolean,
    onCreateNew: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Description,
            contentDescription = null,
            tint = Zinc400,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No Note Selected",
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            color = if (darkMode) Zinc100 else Zinc800
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Create a new note or choose one from the menu",
            fontSize = 12.sp,
            color = Zinc500
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onCreateNew,
            colors = ButtonDefaults.buttonColors(containerColor = Brand600, contentColor = Color.White),
            shape = RoundedCornerShape(3.dp),
            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Create Note", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

@Composable
private fun LockedNoteOverlay(
    darkMode: Boolean,
    noteTitle: String,
    onUnlockClick: () -> Unit
) {
    Surface(
        color = if (darkMode) Zinc900 else Color.White,
        shape = RectangleShape,
        border = BorderStroke(1.dp, if (darkMode) Zinc800 else Zinc300),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(if (darkMode) Zinc800 else Zinc100)
                    .border(1.dp, if (darkMode) Zinc700 else Zinc300, RectangleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Locked Note",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = noteTitle.ifBlank { "Protected Note" },
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (darkMode) Zinc100 else Zinc900
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "This note is protected with a PIN lock.",
                fontSize = 12.sp,
                color = Zinc500
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onUnlockClick,
                colors = ButtonDefaults.buttonColors(containerColor = Brand600, contentColor = Color.White),
                shape = RoundedCornerShape(3.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp, 0.dp)
            ) {
                Text("Enter PIN to Unlock", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun VoiceMemoCard(
    darkMode: Boolean,
    isPlaying: Boolean,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onDeleteAudio: () -> Unit
) {
    Surface(
        color = if (darkMode) Zinc800 else Zinc100,
        shape = RoundedCornerShape(3.dp),
        border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = if (isPlaying) onPause else onPlay,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause Audio" else "Play Audio",
                        tint = Brand600
                    )
                }
                IconButton(
                    onClick = onStop,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop Audio",
                        tint = if (darkMode) Zinc300 else Zinc700
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isPlaying) "Playing Voice Memo" else "Voice Memo Attached",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (darkMode) Zinc100 else Zinc800
                )
            }

            IconButton(
                onClick = onDeleteAudio,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove Voice Memo",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun PinLockModalDialog(
    existingPin: String?,
    isCurrentlyUnlocked: Boolean,
    onDismiss: () -> Unit,
    onUnlockSuccess: () -> Unit,
    onSetNewPin: (String) -> Unit,
    onRemovePin: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(4.dp),
        title = {
            Text(
                text = when {
                    existingPin == null -> "Set Note PIN Lock"
                    isCurrentlyUnlocked -> "Manage Note PIN Lock"
                    else -> "Unlock Protected Note"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = when {
                        existingPin == null -> "Enter a 4+ digit PIN to protect this note."
                        isCurrentlyUnlocked -> "This note is currently locked with a PIN."
                        else -> "Enter your PIN to view and edit this note."
                    },
                    fontSize = 12.sp
                )
                if (existingPin == null || !isCurrentlyUnlocked) {
                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = {
                            pinInput = it
                            errorMsg = null
                        },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        label = { Text("PIN Code") }
                    )
                }
                if (errorMsg != null) {
                    Text(
                        text = errorMsg!!,
                        color = Color(0xFFDC2626),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        },
        confirmButton = {
            if (existingPin == null) {
                Button(
                    onClick = {
                        if (pinInput.length < 4) {
                            errorMsg = "PIN must be at least 4 characters"
                        } else {
                            onSetNewPin(pinInput)
                        }
                    },
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Brand600)
                ) {
                    Text("Set PIN")
                }
            } else if (!isCurrentlyUnlocked) {
                Button(
                    onClick = {
                        if (pinInput == existingPin) {
                            onUnlockSuccess()
                        } else {
                            errorMsg = "Incorrect PIN"
                        }
                    },
                    shape = RoundedCornerShape(3.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Brand600)
                ) {
                    Text("Unlock")
                }
            } else {
                OutlinedButton(
                    onClick = onRemovePin,
                    shape = RoundedCornerShape(3.dp),
                    border = BorderStroke(1.dp, Color(0xFFDC2626)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626))
                ) {
                    Text("Remove PIN Lock")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}