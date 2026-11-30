package com.pyrizedsoftware.pipenotesx

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun PipeNoteBrandLogo(
    modifier: Modifier = Modifier.size(32.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val scaleX = w / 100f
        val scaleY = h / 100f

        withTransform({
            scale(scaleX = scaleX, scaleY = scaleY, pivot = Offset.Zero)
        }) {
            drawRoundRect(
                color = Brand600,
                topLeft = Offset(18f, 16f),
                size = Size(66f, 74f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(25f, 22f),
                size = Size(52f, 62f),
                cornerRadius = CornerRadius(2f, 2f)
            )

            val ringYPositions = listOf(28f, 40f, 52f, 64f, 76f)
            ringYPositions.forEach { y ->
                drawCircle(
                    color = Brand600,
                    radius = 3f,
                    center = Offset(14f, y)
                )
            }

            val lines = listOf(
                Triple(32f, 34f, 68f),
                Triple(42f, 44f, 68f),
                Triple(38f, 54f, 68f),
                Triple(35f, 64f, 68f),
                Triple(38f, 74f, 58f)
            )
            lines.forEach { (startX, y, endX) ->
                drawLine(
                    color = Brand600,
                    start = Offset(startX, y),
                    end = Offset(endX, y),
                    strokeWidth = 3f,
                    cap = StrokeCap.Square
                )
            }
        }
    }
}

@Composable
fun PipeNoteTopBar(
    darkMode: Boolean,
    isPinned: Boolean,
    isLocked: Boolean,
    onOpenSidebar: () -> Unit,
    onToggleZen: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleLock: () -> Unit,
    onOpenExport: () -> Unit,
    onToggleDarkMode: () -> Unit
) {
    val containerColor = if (darkMode) Zinc900 else Color.White
    val borderColor = if (darkMode) Zinc800 else Zinc300
    val iconTint = if (darkMode) Zinc200 else Zinc700

    Surface(
        color = containerColor,
        shape = RectangleShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSidebar,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "Open Menu",
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))
                    PipeNoteBrandLogo(modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = "PipeNote",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            lineHeight = 16.sp,
                            color = if (darkMode) Color.White else Zinc900
                        )
                        Text(
                            text = "STUDIO EDITION",
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            lineHeight = 10.sp,
                            letterSpacing = 1.sp,
                            color = Brand600
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    IconButton(
                        onClick = onToggleZen,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Zen Focus Mode",
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = "Pin Note",
                            tint = if (isPinned) Brand600 else Zinc400,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleLock,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "PIN Lock Note",
                            tint = if (isLocked) Color(0xFFDC2626) else iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onOpenExport,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FileUpload,
                            contentDescription = "Export Note",
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onToggleDarkMode,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (darkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = if (darkMode) Color(0xFFFBBF24) else iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            HorizontalDivider(thickness = 1.dp, color = borderColor)
        }
    }
}

@Composable
fun PipeNoteBottomNavBar(
    darkMode: Boolean,
    markdownActive: Boolean,
    isRecordingAudio: Boolean,
    onOpenFontSheet: () -> Unit,
    onOpenCanvasSheet: () -> Unit,
    onOpenSideIconsSheet: () -> Unit,
    onOpenToolsSheet: () -> Unit,
    onTriggerDictate: () -> Unit,
    onToggleMarkdownPreview: () -> Unit
) {
    val bgColor = if (darkMode) Zinc900 else Color.White
    val borderColor = if (darkMode) Zinc800 else Zinc300

    Surface(
        color = bgColor,
        shape = RectangleShape,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            HorizontalDivider(thickness = 1.dp, color = borderColor)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomNavActionItem(
                    label = "Font",
                    icon = Icons.Default.TextFields,
                    tint = if (darkMode) Zinc400 else Zinc700,
                    onClick = onOpenFontSheet
                )
                BottomNavActionItem(
                    label = "Canvas",
                    icon = Icons.Default.Palette,
                    tint = if (darkMode) Zinc400 else Zinc700,
                    onClick = onOpenCanvasSheet
                )
                BottomNavActionItem(
                    label = "Icons",
                    icon = Icons.Default.Widgets,
                    tint = if (darkMode) Zinc400 else Zinc700,
                    onClick = onOpenSideIconsSheet
                )
                BottomNavActionItem(
                    label = "Tools",
                    icon = Icons.Default.Settings,
                    tint = if (darkMode) Zinc400 else Zinc700,
                    onClick = onOpenToolsSheet
                )
                BottomNavActionItem(
                    label = "Dictate",
                    icon = Icons.Default.Mic,
                    tint = if (isRecordingAudio) Color(0xFFDC2626) else if (darkMode) Zinc400 else Zinc700,
                    onClick = onTriggerDictate
                )
                BottomNavActionItem(
                    label = "MD Source",
                    icon = Icons.Default.Code,
                    tint = if (markdownActive) Brand600 else if (darkMode) Zinc400 else Zinc700,
                    onClick = onToggleMarkdownPreview
                )
            }
        }
    }
}

@Composable
private fun BottomNavActionItem(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun CanvasPatternBackground(
    canvasTheme: CanvasTheme,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    Canvas(modifier = modifier.fillMaxSize()) {
        when (canvasTheme) {
            CanvasTheme.DEFAULT -> Unit
            CanvasTheme.LINES -> {
                val stepPx = with(density) { 32.dp.toPx() }
                var y = stepPx
                while (y < size.height) {
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += stepPx
                }
            }
            CanvasTheme.GRID -> {
                val stepPx = with(density) { 24.dp.toPx() }
                var x = stepPx
                while (x < size.width) {
                    drawLine(
                        color = lineColor,
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx()
                    )
                    x += stepPx
                }
                var y = stepPx
                while (y < size.height) {
                    drawLine(
                        color = lineColor,
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.dp.toPx()
                    )
                    y += stepPx
                }
            }
            CanvasTheme.DOT -> {
                val stepPx = with(density) { 20.dp.toPx() }
                val radiusPx = 1.5.dp.toPx()
                var x = stepPx
                while (x < size.width) {
                    var y = stepPx
                    while (y < size.height) {
                        drawCircle(
                            color = lineColor,
                            radius = radiusPx,
                            center = Offset(x, y)
                        )
                        y += stepPx
                    }
                    x += stepPx
                }
            }
        }
    }
}

@Composable
fun CompanyLogoHeaderSlot(
    darkMode: Boolean,
    logoBase64: String?,
    logoFilter: LogoFilter,
    logoAlign: LogoAlignment,
    logoShape: LogoShape,
    logoOpacity: Int,
    onPickLogo: () -> Unit,
    onRemoveLogo: () -> Unit,
    onOpenLogoSettings: () -> Unit
) {
    val horizontalArrangement = when (logoAlign) {
        LogoAlignment.LEFT -> Arrangement.Start
        LogoAlignment.CENTER -> Arrangement.Center
        LogoAlignment.RIGHT -> Arrangement.End
    }

    val containerWidth: Dp = if (logoBase64 != null && logoShape == LogoShape.CIRCLE) 56.dp else 140.dp
    val containerHeight: Dp = 56.dp
    val shape = RectangleShape
    val boxColor = if (darkMode) Zinc900 else Color.White
    val borderColor = if (darkMode) Zinc700 else Zinc300

    val filteredBitmap = remember(logoBase64, logoFilter) {
        decodeFilteredLogoBitmap(logoBase64, logoFilter)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalArrangement = horizontalArrangement
    ) {
        Box(
            modifier = Modifier
                .width(containerWidth)
                .height(containerHeight)
                .background(boxColor)
                .border(BorderStroke(1.dp, borderColor), shape)
                .clickable(onClick = onPickLogo)
                .padding(6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (filteredBitmap != null) {
                Image(
                    bitmap = filteredBitmap,
                    contentDescription = "Company Logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha((logoOpacity / 100f).coerceIn(0.2f, 1f))
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(Brand600)
                            .clickable(onClick = onOpenLogoSettings),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Configure Logo",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .background(Color(0xFFDC2626))
                            .clickable(onClick = onRemoveLogo),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove Logo",
                            tint = Color.White,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Description,
                        contentDescription = null,
                        tint = Brand600,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "COMPANY LOGO",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                        color = if (darkMode) Zinc400 else Zinc600
                    )
                }
            }
        }
    }
}

fun mapIconKeyToVector(iconKey: String): ImageVector {
    return when (iconKey) {
        "ph-android-logo" -> Icons.Default.Android
        "ph-code" -> Icons.Default.Code
        "ph-terminal" -> Icons.Default.Terminal
        "ph-cpu" -> Icons.Default.Memory
        "ph-lightning" -> Icons.Default.Bolt
        "ph-shield-checkered" -> Icons.Default.Security
        else -> Icons.Default.Edit
    }
}

@Composable
fun ActionChecklistSection(
    darkMode: Boolean,
    checklist: List<ChecklistItem>,
    newTaskText: String,
    onNewTaskTextChange: (String) -> Unit,
    onAddTask: () -> Unit,
    onToggleTask: (Int, Boolean) -> Unit,
    onUpdateTaskText: (Int, String) -> Unit,
    onDeleteTask: (Int) -> Unit
) {
    val completedCount = checklist.count { it.completed }
    val totalCount = checklist.size
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
    ) {
        HorizontalDivider(thickness = 1.dp, color = if (darkMode) Zinc800 else Zinc300)
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckBox,
                    contentDescription = null,
                    tint = Brand600,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "ACTION CHECKLIST",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp,
                    color = if (darkMode) Zinc400 else Zinc600
                )
            }

            Surface(
                shape = RectangleShape,
                color = if (darkMode) Zinc800 else Zinc100,
                border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300)
            ) {
                Text(
                    text = "$completedCount/$totalCount",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Zinc500,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp),
            color = Brand600,
            trackColor = if (darkMode) Zinc800 else Zinc200
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            checklist.forEachIndexed { index, item ->
                val rowBg = if (darkMode) Zinc800 else Zinc50
                val rowBorder = if (darkMode) Zinc700 else Zinc300

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg)
                        .border(1.dp, rowBorder, RectangleShape)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = item.completed,
                        onCheckedChange = { checked -> onToggleTask(index, checked) },
                        colors = CheckboxDefaults.colors(checkedColor = Brand600),
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    BasicTextField(
                        value = item.text,
                        onValueChange = { updated -> onUpdateTaskText(index, updated) },
                        textStyle = TextStyle(
                            fontSize = 12.sp,
                            color = if (darkMode) Zinc200 else Zinc800,
                            textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None
                        ),
                        cursorBrush = SolidColor(Brand600),
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (item.completed) 0.5f else 1f)
                    )

                    IconButton(
                        onClick = { onDeleteTask(index) },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Remove Item",
                            tint = Zinc400,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val inputBg = if (darkMode) Zinc900 else Zinc100
            val inputBorder = if (darkMode) Zinc700 else Zinc300

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .background(inputBg)
                    .border(1.dp, inputBorder, RectangleShape)
                    .padding(horizontal = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (newTaskText.isEmpty()) {
                    Text(
                        text = "Add checklist item...",
                        fontSize = 12.sp,
                        color = Zinc500
                    )
                }
                BasicTextField(
                    value = newTaskText,
                    onValueChange = onNewTaskTextChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontSize = 12.sp,
                        color = if (darkMode) Zinc100 else Zinc800
                    ),
                    cursorBrush = SolidColor(Brand600),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Brand600)
                    .clickable(onClick = onAddTask),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Checklist Item",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun PipeNoteSidebarDrawer(
    visible: Boolean,
    uiState: PipeNoteUiState,
    onDismiss: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectTag: (String) -> Unit,
    onSelectNote: (String) -> Unit,
    onOpenCredits: () -> Unit,
    onDeleteActiveNote: () -> Unit,
    onTriggerRestoreJson: () -> Unit
) {
    val tags = remember(uiState.notes) {
        val set = linkedSetOf("General", "Software Credits", "Work", "Ideas", "Personal")
        uiState.notes.forEach { if (it.tag.isNotBlank()) set.add(it.tag) }
        set.toList()
    }

    val filteredNotes = remember(uiState.notes, uiState.searchQuery, uiState.filterTag) {
        uiState.notes
            .sortedWith(
                compareByDescending<NoteItem> { it.pinned }
                    .thenByDescending { it.updatedAt }
            )
            .filter { note ->
                val q = uiState.searchQuery.trim().lowercase()
                val matchesSearch = q.isEmpty() ||
                    note.title.lowercase().contains(q) ||
                    note.body.lowercase().contains(q) ||
                    note.tag.lowercase().contains(q)
                val matchesTag = uiState.filterTag == "all" || note.tag == uiState.filterTag
                matchesSearch && matchesTag
            }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(onClick = onDismiss)
        ) {
            val drawerBg = if (uiState.darkMode) Zinc900 else Color.White
            val headerBg = if (uiState.darkMode) Zinc950 else Zinc50
            val borderColor = if (uiState.darkMode) Zinc800 else Zinc300

            Surface(
                color = drawerBg,
                shape = RectangleShape,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .fillMaxHeight()
                    .clickable(enabled = false, onClick = {})
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(headerBg)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PipeNoteBrandLogo(modifier = Modifier.size(28.dp))
                            Column {
                                Text(
                                    text = "PipeNote Studio",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = if (uiState.darkMode) Color.White else Zinc900
                                )
                                Text(
                                    text = "Local Workspace",
                                    fontSize = 10.sp,
                                    color = Zinc500
                                )
                            }
                        }

                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close Menu",
                                tint = Zinc400,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = borderColor)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (uiState.darkMode) Zinc950 else Zinc100)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DrawerStatCard(
                            label = "NOTES",
                            value = uiState.totalNotesCount.toString(),
                            valueColor = Brand600,
                            darkMode = uiState.darkMode,
                            modifier = Modifier.weight(1f)
                        )
                        DrawerStatCard(
                            label = "PINNED",
                            value = uiState.pinnedNotesCount.toString(),
                            valueColor = Color(0xFFD97706),
                            darkMode = uiState.darkMode,
                            modifier = Modifier.weight(1f)
                        )
                        DrawerStatCard(
                            label = "WORDS",
                            value = uiState.totalWordsCount.toString(),
                            valueColor = if (uiState.darkMode) Zinc300 else Zinc700,
                            darkMode = uiState.darkMode,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(thickness = 1.dp, color = borderColor)

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp)
                            .background(if (uiState.darkMode) Zinc800 else Zinc100)
                            .border(1.dp, if (uiState.darkMode) Zinc700 else Zinc300, RectangleShape)
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = Zinc500,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (uiState.searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search title, content, tag...",
                                        fontSize = 12.sp,
                                        color = Zinc500
                                    )
                                }
                                BasicTextField(
                                    value = uiState.searchQuery,
                                    onValueChange = onSearchChange,
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        fontSize = 12.sp,
                                        color = if (uiState.darkMode) Zinc100 else Zinc800
                                    ),
                                    cursorBrush = SolidColor(Brand600),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TagFilterChip(
                            label = "All",
                            selected = uiState.filterTag == "all",
                            darkMode = uiState.darkMode,
                            onClick = { onSelectTag("all") }
                        )
                        tags.forEach { tag ->
                            TagFilterChip(
                                label = tag,
                                selected = uiState.filterTag == tag,
                                darkMode = uiState.darkMode,
                                onClick = { onSelectTag(tag) }
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "NOTES LIST",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp,
                            color = Zinc500
                        )
                        Text(
                            text = filteredNotes.size.toString(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Brand600
                        )
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsIndexed(filteredNotes, key = { _, item -> item.id }) { _, note ->
                            val isActive = note.id == uiState.activeNoteId
                            val cardBg = if (isActive) {
                                if (uiState.darkMode) Zinc800 else Brand50
                            } else {
                                if (uiState.darkMode) Zinc950 else Color.White
                            }
                            val cardBorder = if (isActive) {
                                Brand600
                            } else {
                                if (uiState.darkMode) Zinc800 else Zinc300
                            }

                            val plainPreview = note.body
                                .replace(Regex("<[^>]*>"), " ")
                                .trim()
                                .ifEmpty { "Empty note..." }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(cardBg)
                                    .border(1.dp, cardBorder, RectangleShape)
                                    .clickable { onSelectNote(note.id) }
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = mapIconKeyToVector(note.titleIcon),
                                            contentDescription = null,
                                            tint = Brand600,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        if (note.pinned) {
                                            Icon(
                                                imageVector = Icons.Default.PushPin,
                                                contentDescription = null,
                                                tint = Brand600,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        if (note.pinLock != null) {
                                            Icon(
                                                imageVector = Icons.Default.Lock,
                                                contentDescription = null,
                                                tint = Color(0xFFDC2626),
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                        Text(
                                            text = note.title.ifBlank { "Untitled Note" },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = if (uiState.darkMode) Zinc100 else Zinc900
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(6.dp))

                                    Surface(
                                        shape = RectangleShape,
                                        color = if (uiState.darkMode) Zinc800 else Zinc100
                                    ) {
                                        Text(
                                            text = note.tag.ifBlank { "General" },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Zinc500,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = plainPreview,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    color = Zinc500
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 1.dp, color = borderColor)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(headerBg)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onOpenCredits,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Brand600,
                                contentColor = Color.White
                            ),
                            shape = RectangleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Credits & About",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Storage Usage",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Zinc500
                            )
                            Text(
                                text = String.format("%.1f KB", uiState.storageUsedKb),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Zinc500
                            )
                        }

                        val barFraction = (uiState.storageUsedKb / 5000f).coerceIn(0.04f, 1f)
                        LinearProgressIndicator(
                            progress = { barFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp),
                            color = Brand600,
                            trackColor = if (uiState.darkMode) Zinc800 else Zinc200
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = onDeleteActiveNote,
                                border = BorderStroke(1.dp, Color(0xFFDC2626)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                                shape = RectangleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Delete", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = onTriggerRestoreJson,
                                border = BorderStroke(1.dp, Brand600),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand600),
                                shape = RectangleShape,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileDownload,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Restore", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerStatCard(
    label: String,
    value: String,
    valueColor: Color,
    darkMode: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (darkMode) Zinc900 else Color.White,
        shape = RectangleShape,
        border = BorderStroke(1.dp, if (darkMode) Zinc800 else Zinc300),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                color = Zinc500
            )
            Text(
                text = value,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = valueColor
            )
        }
    }
}

@Composable
private fun TagFilterChip(
    label: String,
    selected: Boolean,
    darkMode: Boolean,
    onClick: () -> Unit
) {
    val bg = if (selected) Brand600 else if (darkMode) Zinc800 else Zinc100
    val fg = if (selected) Color.White else if (darkMode) Zinc400 else Zinc700
    val border = if (selected) Brand600 else if (darkMode) Zinc700 else Zinc300

    Box(
        modifier = Modifier
            .background(bg)
            .border(1.dp, border, RectangleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun BottomSheetContainer(
    visible: Boolean,
    darkMode: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                Surface(
                    color = if (darkMode) Zinc900 else Color.White,
                    shape = RectangleShape,
                    border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false, onClick = {})
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(3.dp)
                                .background(if (darkMode) Zinc700 else Zinc400)
                                .align(Alignment.CenterHorizontally)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        content()
                    }
                }
            }
        }
    }
}

@Composable
fun CreditsSheetContent(
    darkMode: Boolean,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PipeNoteBrandLogo(modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Created by Pyrized Software",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = Brand600
        )
        Text(
            text = "PIPENOTE OFFICIAL STUDIO",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp,
            color = Zinc500
        )

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            color = if (darkMode) Zinc800 else Zinc50,
            shape = RectangleShape,
            border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Android,
                    contentDescription = null,
                    tint = Color(0xFF16A34A),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Pyrized Software is founded by Indie Developer PerplexedAmino (Mattheus Francis Creencia) in the year of 2026. It's a studio that provides free and open source software for Android users.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = if (darkMode) Zinc300 else Zinc700
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Surface(
            color = if (darkMode) Zinc800 else Zinc50,
            shape = RectangleShape,
            border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = null,
                    tint = Brand600,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "He's a Filipino Teenager Born in 2013, He Is a MNNHS Student That Is a Kotlin Intermediate Coder, Website Making Expert, Professional UI / UX Designer and Electronics Addict.",
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = if (darkMode) Zinc300 else Zinc700
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (darkMode) Zinc100 else Zinc900,
                contentColor = if (darkMode) Zinc900 else Color.White
            ),
            shape = RectangleShape,
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
        ) {
            Text(text = "Close", fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun FormatSheetContent(
    darkMode: Boolean,
    currentFontKey: String,
    customFonts: List<CustomFontItem>,
    onSelectFontKey: (String) -> Unit,
    onUploadFontClick: () -> Unit,
    onApplyFormatToken: (String) -> Unit
) {
    val context = LocalContext.current
    var dropdownExpanded by remember { mutableStateOf(false) }

    val activeLabel = remember(currentFontKey, customFonts) {
        if (currentFontKey.startsWith("custom-imported-font-")) {
            val idx = currentFontKey.removePrefix("custom-imported-font-").toIntOrNull()
            idx?.let { customFonts.getOrNull(it)?.name } ?: "Custom Font"
        } else {
            NoteFontStyle.fromClass(currentFontKey).displayName
        }
    }

    val activePreviewFamily = remember(currentFontKey, customFonts) {
        resolveNoteFontFamily(currentFontKey, customFonts, context.cacheDir)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "TYPOGRAPHY & CUSTOM FONTS",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = Zinc500
            )

            Surface(
                shape = RectangleShape,
                color = if (darkMode) Zinc800 else Brand50,
                border = BorderStroke(1.dp, if (darkMode) Zinc700 else Brand200),
                modifier = Modifier.clickable(onClick = onUploadFontClick)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.UploadFile,
                        contentDescription = null,
                        tint = Brand600,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Upload Font (.ttf/.otf)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Brand600
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Font Style",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (darkMode) Zinc400 else Zinc600
        )
        Spacer(modifier = Modifier.height(6.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            Surface(
                color = if (darkMode) Zinc800 else Zinc100,
                shape = RectangleShape,
                border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { dropdownExpanded = true }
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
                            imageVector = Icons.Default.TextFields,
                            contentDescription = null,
                            tint = Brand600,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = activeLabel,
                            fontFamily = activePreviewFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (darkMode) Zinc100 else Zinc800
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Zinc500
                    )
                }
            }

            DropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false },
                containerColor = if (darkMode) Zinc900 else Color.White
            ) {
                NoteFontStyle.entries.forEach { preset ->
                    val family = getExplicitFontFamily(preset)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = preset.displayName,
                                fontFamily = family,
                                fontSize = 13.sp,
                                color = if (darkMode) Zinc100 else Zinc800
                            )
                        },
                        onClick = {
                            onSelectFontKey(preset.cssClass)
                            dropdownExpanded = false
                        }
                    )
                }

                customFonts.forEachIndexed { idx, font ->
                    val customFamily = remember(idx, font) {
                        resolveNoteFontFamily("custom-imported-font-$idx", customFonts, context.cacheDir)
                    }
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = font.name,
                                fontFamily = customFamily,
                                fontSize = 13.sp,
                                color = Brand600
                            )
                        },
                        onClick = {
                            onSelectFontKey("custom-imported-font-$idx")
                            dropdownExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Live Text Formatting",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (darkMode) Zinc400 else Zinc600
        )
        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FormatActionButton(
                icon = Icons.Default.FormatBold,
                label = "B",
                darkMode = darkMode,
                modifier = Modifier.weight(1f),
                onClick = { onApplyFormatToken("**Bold**") }
            )
            FormatActionButton(
                icon = Icons.Default.FormatItalic,
                label = "I",
                darkMode = darkMode,
                modifier = Modifier.weight(1f),
                onClick = { onApplyFormatToken("*Italic*") }
            )
            FormatActionButton(
                icon = Icons.Default.FormatUnderlined,
                label = "U",
                darkMode = darkMode,
                modifier = Modifier.weight(1f),
                onClick = { onApplyFormatToken("<u>Underline</u>") }
            )
            FormatActionButton(
                icon = Icons.Default.FormatStrikethrough,
                label = "S",
                darkMode = darkMode,
                modifier = Modifier.weight(1f),
                onClick = { onApplyFormatToken("~~Strike~~") }
            )
        }
    }
}

@Composable
private fun FormatActionButton(
    icon: ImageVector,
    label: String,
    darkMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = if (darkMode) Zinc800 else Zinc100,
        shape = RectangleShape,
        border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
        modifier = modifier
            .height(38.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (darkMode) Zinc200 else Zinc700,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun CanvasSheetContent(
    darkMode: Boolean,
    selectedThemeKey: String,
    onSelectTheme: (CanvasTheme) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "PAPER & CANVAS BACKGROUND THEMES",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = Zinc500
        )
        Spacer(modifier = Modifier.height(10.dp))

        val themes = CanvasTheme.entries
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CanvasThemeCard(
                    theme = themes[0],
                    selected = selectedThemeKey == themes[0].key,
                    darkMode = darkMode,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTheme(themes[0]) }
                )
                CanvasThemeCard(
                    theme = themes[1],
                    selected = selectedThemeKey == themes[1].key,
                    darkMode = darkMode,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTheme(themes[1]) }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CanvasThemeCard(
                    theme = themes[2],
                    selected = selectedThemeKey == themes[2].key,
                    darkMode = darkMode,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTheme(themes[2]) }
                )
                CanvasThemeCard(
                    theme = themes[3],
                    selected = selectedThemeKey == themes[3].key,
                    darkMode = darkMode,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectTheme(themes[3]) }
                )
            }
        }
    }
}

@Composable
private fun CanvasThemeCard(
    theme: CanvasTheme,
    selected: Boolean,
    darkMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val borderColor = if (selected) Brand600 else if (darkMode) Zinc700 else Zinc300
    val bgColor = if (darkMode) Zinc800 else Zinc50

    Box(
        modifier = modifier
            .height(64.dp)
            .background(bgColor)
            .border(if (selected) 2.dp else 1.dp, borderColor, RectangleShape)
            .clickable(onClick = onClick)
    ) {
        CanvasPatternBackground(
            canvasTheme = theme,
            lineColor = if (darkMode) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f)
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = theme.label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (darkMode) Zinc100 else Zinc800
            )
            Text(
                text = theme.description,
                fontSize = 9.sp,
                color = Zinc500
            )
        }
    }
}

@Composable
fun SideIconsSheetContent(
    darkMode: Boolean,
    target: String,
    onSelectTarget: (String) -> Unit,
    onSelectIconKey: (String) -> Unit
) {
    val iconOptions = listOf(
        "ph-android-logo" to Color(0xFF16A34A),
        "ph-code" to Color(0xFF2563EB),
        "ph-terminal" to Color(0xFF7C3AED),
        "ph-cpu" to Color(0xFFD97706),
        "ph-lightning" to Color(0xFFCA8A04),
        "ph-shield-checkered" to Color(0xFF059669)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SIDE ICON LIBRARY",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = Zinc500
            )

            Row(
                modifier = Modifier
                    .background(if (darkMode) Zinc800 else Zinc100)
                    .border(1.dp, if (darkMode) Zinc700 else Zinc300, RectangleShape)
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                val isTitleTarget = target == "title"
                Box(
                    modifier = Modifier
                        .background(if (isTitleTarget) Brand600 else Color.Transparent)
                        .clickable { onSelectTarget("title") }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Title Icon",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isTitleTarget) Color.White else Zinc500
                    )
                }

                Box(
                    modifier = Modifier
                        .background(if (!isTitleTarget) Brand600 else Color.Transparent)
                        .clickable { onSelectTarget("body") }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Body Icon",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (!isTitleTarget) Color.White else Zinc500
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            iconOptions.forEach { (key, tint) ->
                Surface(
                    color = if (darkMode) Zinc800 else Zinc50,
                    shape = RectangleShape,
                    border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clickable { onSelectIconKey(key) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = mapIconKeyToVector(key),
                            contentDescription = key,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ToolsSheetContent(
    darkMode: Boolean,
    isRecordingAudio: Boolean,
    onInsertTable: () -> Unit,
    onToggleRecordAudio: () -> Unit,
    onInsertQuote: () -> Unit,
    onInsertCode: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "POWER INSERT TOOLS",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = Zinc500
        )

        ToolRowItem(
            icon = Icons.Default.TableChart,
            iconTint = Brand600,
            title = "Insert Quick Data Table (3x3)",
            trailing = "+",
            darkMode = darkMode,
            onClick = onInsertTable
        )

        ToolRowItem(
            icon = Icons.Default.Mic,
            iconTint = Color(0xFFDC2626),
            title = if (isRecordingAudio) "Stop Voice Memo Recording" else "Record Micro Voice Memo",
            trailing = if (isRecordingAudio) "REC" else "Audio",
            trailingTint = if (isRecordingAudio) Color(0xFFDC2626) else Zinc500,
            darkMode = darkMode,
            onClick = onToggleRecordAudio
        )

        ToolRowItem(
            icon = Icons.Default.FormatQuote,
            iconTint = Color(0xFF9333EA),
            title = "Insert Blockquote",
            trailing = "+",
            darkMode = darkMode,
            onClick = onInsertQuote
        )

        ToolRowItem(
            icon = Icons.Default.Code,
            iconTint = Color(0xFF2563EB),
            title = "Insert Code Block",
            trailing = "+",
            darkMode = darkMode,
            onClick = onInsertCode
        )
    }
}

@Composable
private fun ToolRowItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    trailing: String,
    trailingTint: Color = Zinc500,
    darkMode: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (darkMode) Zinc800 else Zinc100,
        shape = RectangleShape,
        border = BorderStroke(1.dp, if (darkMode) Zinc700 else Zinc300),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (darkMode) Zinc100 else Zinc800
                )
            }
            Text(
                text = trailing,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = trailingTint
            )
        }
    }
}

@Composable
fun LogoCustomizationSheetContent(
    darkMode: Boolean,
    currentFilter: LogoFilter,
    currentAlign: LogoAlignment,
    currentShape: LogoShape,
    opacity: Int,
    onSelectFilter: (LogoFilter) -> Unit,
    onSelectAlign: (LogoAlignment) -> Unit,
    onSelectShape: (LogoShape) -> Unit,
    onOpacityChange: (Int) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = null,
                tint = Brand600,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "DYNAMIC LOGO CUSTOMIZATION",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.8.sp,
                color = Zinc500
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Color & Monochrome Filters",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (darkMode) Zinc400 else Zinc600
        )
        Spacer(modifier = Modifier.height(6.dp))

        val filters = LogoFilter.entries
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            filters.chunked(3).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    rowItems.forEach { filter ->
                        val isSelected = currentFilter == filter
                        Surface(
                            color = if (isSelected) Brand600 else if (darkMode) Zinc800 else Zinc50,
                            shape = RectangleShape,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) Brand600 else if (darkMode) Zinc700 else Zinc300
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectFilter(filter) }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = filter.label,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else if (darkMode) Zinc200 else Zinc800
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Alignment",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (darkMode) Zinc400 else Zinc600
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (darkMode) Zinc700 else Zinc300, RectangleShape)
                ) {
                    AlignSegmentButton(
                        icon = Icons.AutoMirrored.Filled.FormatAlignLeft,
                        selected = currentAlign == LogoAlignment.LEFT,
                        darkMode = darkMode,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectAlign(LogoAlignment.LEFT) }
                    )
                    AlignSegmentButton(
                        icon = Icons.Default.FormatAlignCenter,
                        selected = currentAlign == LogoAlignment.CENTER,
                        darkMode = darkMode,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectAlign(LogoAlignment.CENTER) }
                    )
                    AlignSegmentButton(
                        icon = Icons.AutoMirrored.Filled.FormatAlignRight,
                        selected = currentAlign == LogoAlignment.RIGHT,
                        darkMode = darkMode,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectAlign(LogoAlignment.RIGHT) }
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Corner Shape",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (darkMode) Zinc400 else Zinc600
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (darkMode) Zinc700 else Zinc300, RectangleShape)
                ) {
                    ShapeSegmentButton(
                        text = "Box",
                        selected = currentShape == LogoShape.SQUARE,
                        darkMode = darkMode,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectShape(LogoShape.SQUARE) }
                    )
                    ShapeSegmentButton(
                        text = "Circle",
                        selected = currentShape == LogoShape.CIRCLE,
                        darkMode = darkMode,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectShape(LogoShape.CIRCLE) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Logo Opacity",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (darkMode) Zinc400 else Zinc600
            )
            Text(
                text = "$opacity%",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (darkMode) Zinc400 else Zinc600
            )
        }

        Slider(
            value = opacity.toFloat(),
            onValueChange = { onOpacityChange(it.toInt()) },
            valueRange = 20f..100f,
            colors = SliderDefaults.colors(
                thumbColor = Brand600,
                activeTrackColor = Brand600
            )
        )
    }
}

@Composable
private fun AlignSegmentButton(
    icon: ImageVector,
    selected: Boolean,
    darkMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .background(if (selected) Brand600 else if (darkMode) Zinc800 else Zinc100)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) Color.White else if (darkMode) Zinc200 else Zinc700,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun ShapeSegmentButton(
    text: String,
    selected: Boolean,
    darkMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(34.dp)
            .background(if (selected) Brand600 else if (darkMode) Zinc800 else Zinc100)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else if (darkMode) Zinc200 else Zinc700
        )
    }
}

@Composable
fun ExportSheetContent(
    darkMode: Boolean,
    onExportTxt: () -> Unit,
    onExportMd: () -> Unit,
    onExportHtml: () -> Unit,
    onExportPrint: () -> Unit,
    onExportJson: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "EXPORT DOCUMENT FORMAT",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp,
            color = Zinc500
        )

        ToolRowItem(
            icon = Icons.Default.Description,
            iconTint = Brand600,
            title = "Plain Text File (.txt)",
            trailing = "",
            darkMode = darkMode,
            onClick = onExportTxt
        )
        ToolRowItem(
            icon = Icons.Default.Code,
            iconTint = Color(0xFF2563EB),
            title = "Markdown Document (.md)",
            trailing = "",
            darkMode = darkMode,
            onClick = onExportMd
        )
        ToolRowItem(
            icon = Icons.Default.Code,
            iconTint = Color(0xFF16A34A),
            title = "HTML Document (.html)",
            trailing = "",
            darkMode = darkMode,
            onClick = onExportHtml
        )
        ToolRowItem(
            icon = Icons.Default.Print,
            iconTint = Color(0xFFD97706),
            title = "Print / Share Summary",
            trailing = "",
            darkMode = darkMode,
            onClick = onExportPrint
        )
        ToolRowItem(
            icon = Icons.Default.ContentCopy,
            iconTint = Color(0xFF9333EA),
            title = "PipeNote JSON Backup (.json)",
            trailing = "",
            darkMode = darkMode,
            onClick = onExportJson
        )
    }
}