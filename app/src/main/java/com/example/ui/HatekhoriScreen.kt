package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.AdSettings
import com.example.data.BannerSource
import com.example.model.LearningCategory
import com.example.model.LearningItem
import com.example.model.toBanglaDigit
import com.example.ui.components.AdminLoginDialog
import com.example.ui.components.AdminPanelDialog
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.PopupAdDialog
import com.example.ui.components.TracingCanvas
import com.example.ui.components.VoiceStudioDialog
import com.example.ui.theme.AmberGold
import com.example.ui.theme.AmberLight
import com.example.ui.theme.BrushColors
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.IndigoDeep
import com.example.ui.theme.IndigoSoft
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.OrangeSurface
import com.example.ui.theme.PurplePlayful
import com.example.ui.theme.RosePink
import com.example.ui.theme.RosePinkBright
import com.example.ui.theme.RosePinkContainer
import com.example.ui.theme.RosePinkLight
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.Slate100
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.SurfaceWhite

@Composable
fun HatekhoriScreen(viewModel: HatekhoriViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val pageGradient = Brush.linearGradient(
        colors = listOf(RosePinkContainer, AmberLight.copy(alpha = 0.72f), SkyBlueLight)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(pageGradient)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 800.dp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HeaderSection()

                CategoryTabsRow(
                    selectedCategory = state.currentCategory,
                    onSelectCategory = viewModel::selectCategory
                )

                if (isExpanded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        LetterSelectorCard(
                            category = state.currentCategory,
                            selectedIndex = state.currentIndex,
                            onSelectIndex = viewModel::selectIndex,
                            gridMaxHeight = 520.dp,
                            columns = 4,
                            modifier = Modifier.weight(0.36f)
                        )
                        DrawingWorkspaceCard(
                            state = state,
                            viewModel = viewModel,
                            canvasHeight = 360.dp,
                            modifier = Modifier.weight(0.64f)
                        )
                    }
                } else {
                    DrawingWorkspaceCard(
                        state = state,
                        viewModel = viewModel,
                        canvasHeight = 290.dp,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LetterSelectorCard(
                        category = state.currentCategory,
                        selectedIndex = state.currentIndex,
                        onSelectIndex = viewModel::selectIndex,
                        gridMaxHeight = 240.dp,
                        columns = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                AdBannerSlot(settings = state.adSettings)

                AdminFooterRow(
                    isAuthenticated = state.isAdminAuthenticated,
                    onOpenAdmin = viewModel::openAdminAuthOrPanel,
                    onLogout = viewModel::logoutAdmin
                )
            }
        }

        // Toast Banner
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 26.dp, start = 20.dp, end = 20.dp)
                .navigationBarsPadding()
        ) {
            state.toastMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .shadow(10.dp, RoundedCornerShape(14.dp))
                        .background(Slate900.copy(alpha = 0.92f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    // Dialogs
    if (state.showVoiceModal) {
        VoiceStudioDialog(
            item = state.currentItem,
            hasCustomVoice = state.hasCustomVoice,
            isRecording = state.isRecording,
            recordingSeconds = state.recordingSeconds,
            pendingVoicePath = state.pendingVoicePath,
            isPreviewPlaying = state.isPreviewPlaying,
            onStartRecording = viewModel::startRecording,
            onStopRecording = { viewModel.stopRecording(discard = false) },
            onMicPermissionDenied = viewModel::onMicPermissionDenied,
            onAudioPicked = viewModel::onAudioFilePicked,
            onTogglePreview = viewModel::togglePreviewPlayback,
            onSave = viewModel::savePendingVoice,
            onDelete = viewModel::deleteCustomVoice,
            onDismiss = viewModel::closeVoiceModal
        )
    }

    if (state.showAdminLoginModal) {
        AdminLoginDialog(
            errorText = state.adminLoginError,
            onLogin = viewModel::submitAdminLogin,
            onDismiss = viewModel::closeAdminLoginModal
        )
    }

    if (state.showAdminPanelModal) {
        AdminPanelDialog(
            initialSettings = state.adSettings,
            onSave = viewModel::saveAdSettings,
            onUpdatePassword = viewModel::updateAdminPassword,
            onPreviewPopup = viewModel::previewPopupAd,
            onLogout = viewModel::logoutAdmin,
            onDismiss = viewModel::closeAdminPanel
        )
    }

    if (state.showPopupAdModal) {
        PopupAdDialog(
            title = state.popupPreviewTitle ?: state.adSettings.popupTitle,
            message = state.popupPreviewMessage ?: state.adSettings.popupMessage,
            onDismiss = viewModel::closePopupAd
        )
    }
}

@Composable
private fun HeaderSection() {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.86f),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White, RoundedCornerShape(24.dp))
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = R.drawable.img_header_banner_1797802356297),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.42f,
                modifier = Modifier.matchParentSize()
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .shadow(6.dp, RoundedCornerShape(16.dp))
                        .background(
                            brush = Brush.linearGradient(listOf(RosePinkBright, OrangeAccent)),
                            shape = RoundedCornerShape(16.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "অ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = stringResource(R.string.app_brand_prefix),
                            style = MaterialTheme.typography.headlineSmall,
                            color = Slate800,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.app_brand_suffix),
                            style = MaterialTheme.typography.titleMedium,
                            color = RosePink,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryTabsRow(
    selectedCategory: LearningCategory,
    onSelectCategory: (LearningCategory) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color.White.copy(alpha = 0.88f),
        shadowElevation = 3.dp,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White, RoundedCornerShape(20.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            LearningCategory.entries.forEach { category ->
                val isSelected = category == selectedCategory
                val shape = RoundedCornerShape(14.dp)
                val bgModifier = if (isSelected) {
                    Modifier.background(
                        brush = Brush.horizontalGradient(listOf(RosePinkBright, RosePink)),
                        shape = shape
                    )
                } else {
                    Modifier.background(Slate100.copy(alpha = 0.7f), shape)
                }

                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .clip(shape)
                        .then(bgModifier)
                        .clickable { onSelectCategory(category) }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("tab_${category.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(category.tabLabelRes),
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) Color.White else Slate600,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawingWorkspaceCard(
    state: HatekhoriUiState,
    viewModel: HatekhoriViewModel,
    canvasHeight: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val item = state.currentItem
    val dirInfo = state.currentDirectionInfo

    val hintText = when {
        dirInfo.isCustom -> stringResource(R.string.hint_custom_direction)
        dirInfo.strokes.isNotEmpty() -> stringResource(R.string.hint_default_direction)
        else -> stringResource(R.string.hint_no_direction)
    }

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = Color.White.copy(alpha = 0.96f),
        shadowElevation = 6.dp,
        modifier = modifier.border(1.dp, Color.White, RoundedCornerShape(26.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Active Letter Header + Audio Buttons
            ActiveLetterHeader(
                item = item,
                hintText = hintText,
                hasCustomVoice = state.hasCustomVoice,
                onSpeak = viewModel::speakCurrentLetter,
                onOpenVoiceModal = viewModel::openVoiceModal
            )

            // Custom Direction Edit Mode Banner
            AnimatedVisibility(visible = state.isEditDirectionMode) {
                EditDirectionBanner(
                    strokeCount = state.editorStrokes.size,
                    onClear = viewModel::clearEditorStrokes,
                    onUndo = viewModel::undoEditorStroke,
                    onResetDefault = viewModel::resetToDefaultDirection,
                    onSave = viewModel::saveCustomDirection,
                    onCancel = viewModel::cancelEditDirectionMode
                )
            }

            // Tracing Canvas Stack + Confetti Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(canvasHeight)
            ) {
                TracingCanvas(
                    charText = item.char,
                    guideStrokes = if (state.isEditDirectionMode) state.editorStrokes else dirInfo.strokes,
                    drawnStrokes = state.drawnStrokes,
                    brushColor = state.brushColor,
                    brushSizeDp = state.brushSizeDp,
                    isEraser = state.isEraser,
                    isEditMode = state.isEditDirectionMode,
                    demoTriggerId = state.demoTriggerId,
                    onStrokeCommitted = viewModel::commitDrawnStroke,
                    onEditorStrokeCommitted = viewModel::commitEditorStroke,
                    onDemoFinished = viewModel::clearDemoTrigger,
                    onUserTouchStart = viewModel::clearDemoTrigger,
                    modifier = Modifier.fillMaxSize()
                )

                ConfettiOverlay(
                    visible = state.isCelebrationVisible,
                    praiseText = state.praiseText,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Kids Drawing Toolbar (Hidden during Edit Direction mode)
            AnimatedVisibility(visible = !state.isEditDirectionMode) {
                KidsDrawingToolbar(
                    selectedColor = state.brushColor,
                    brushSize = state.brushSizeDp,
                    isEraser = state.isEraser,
                    isCustomDirection = dirInfo.isCustom,
                    onSelectColor = viewModel::selectBrushColor,
                    onBrushSizeChange = viewModel::setBrushSize,
                    onToggleEraser = viewModel::toggleEraser,
                    onClear = viewModel::clearDrawing,
                    onPlayDemo = viewModel::playDirectionDemo,
                    onOpenDirectionEditor = viewModel::toggleEditDirectionMode
                )
            }

            // Navigation & Celebrate Row
            NavigationActionRow(
                onPrev = viewModel::prevLetter,
                onCelebrate = viewModel::celebrate,
                onNext = viewModel::nextLetter
            )
        }
    }
}

@Composable
private fun ActiveLetterHeader(
    item: LearningItem,
    hintText: String,
    hasCustomVoice: Boolean,
    onSpeak: () -> Unit,
    onOpenVoiceModal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                brush = Brush.horizontalGradient(
                    listOf(IndigoSoft, PurplePlayful.copy(alpha = 0.08f), RosePinkContainer)
                )
            )
            .border(1.dp, IndigoSoft, RoundedCornerShape(18.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .shadow(2.dp, RoundedCornerShape(14.dp))
                    .background(SurfaceWhite, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.emoji, fontSize = 24.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = item.char,
                        style = MaterialTheme.typography.headlineMedium,
                        color = IndigoDeep,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "- ${item.word}",
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate700,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = hintText,
                    style = MaterialTheme.typography.bodySmall,
                    color = Slate500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = onSpeak,
                    colors = ButtonDefaults.buttonColors(containerColor = SkyBlue),
                    shape = RoundedCornerShape(13.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("listen_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_listen),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
                if (hasCustomVoice) {
                    Text(
                        text = stringResource(R.string.badge_custom),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 6.dp, top = 2.dp)
                            .clip(RoundedCornerShape(50))
                            .background(EmeraldGreen)
                            .border(1.dp, Color.White, RoundedCornerShape(50))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }

            Button(
                onClick = onOpenVoiceModal,
                colors = ButtonDefaults.buttonColors(containerColor = PurplePlayful),
                shape = RoundedCornerShape(13.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("custom_voice_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_custom_voice),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EditDirectionBanner(
    strokeCount: Int,
    onClear: () -> Unit,
    onUndo: () -> Unit,
    onResetDefault: () -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(OrangeSurface)
            .border(2.dp, OrangeAccent, RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Draw,
                contentDescription = null,
                tint = OrangeAccent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = stringResource(R.string.editor_banner_text),
                style = MaterialTheme.typography.bodySmall,
                color = Slate800,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "ধাপ: ${strokeCount.toBanglaDigit()}",
                style = MaterialTheme.typography.labelMedium,
                color = Slate800,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(OrangeAccent.copy(alpha = 0.2f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onClear,
                colors = ButtonDefaults.buttonColors(containerColor = RosePink),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("editor_clear_btn")
            ) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.editor_clear_prev), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onUndo,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("editor_undo_btn")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.editor_undo_step), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onResetDefault,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.editor_reset_default), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onSave,
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("editor_save_btn")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(R.string.editor_save), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onCancel,
                colors = ButtonDefaults.buttonColors(containerColor = Slate200, contentColor = Slate700),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Text(stringResource(R.string.editor_cancel), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun KidsDrawingToolbar(
    selectedColor: Color,
    brushSize: Float,
    isEraser: Boolean,
    isCustomDirection: Boolean,
    onSelectColor: (Color) -> Unit,
    onBrushSizeChange: (Float) -> Unit,
    onToggleEraser: () -> Unit,
    onClear: () -> Unit,
    onPlayDemo: () -> Unit,
    onOpenDirectionEditor: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Slate50)
            .border(1.dp, Slate200, RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Color swatches row (48dp touch target around crisp 28dp swatch)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BrushColors.forEachIndexed { idx, color ->
                    val isActive = !isEraser && selectedColor == color
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable { onSelectColor(color) }
                            .testTag("color_swatch_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isActive) 30.dp else 24.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (isActive) 3.dp else 1.5.dp,
                                    color = if (isActive) Color.White else Slate300,
                                    shape = CircleShape
                                )
                                .then(
                                    if (isActive) {
                                        Modifier.shadow(4.dp, CircleShape)
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                }
            }
        }

        // Brush slider + Eraser + Clear
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Brush,
                contentDescription = "ব্রাশের মাপ",
                tint = Slate500,
                modifier = Modifier.size(18.dp)
            )
            Slider(
                value = brushSize,
                onValueChange = onBrushSizeChange,
                valueRange = 8f..40f,
                colors = SliderDefaults.colors(
                    thumbColor = RosePinkBright,
                    activeTrackColor = RosePinkBright
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("brush_size_slider")
            )

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isEraser) AmberLight else SurfaceWhite)
                    .border(
                        width = 1.dp,
                        color = if (isEraser) AmberGold else Slate300,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onToggleEraser() }
                    .padding(horizontal = 10.dp)
                    .testTag("eraser_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CleaningServices,
                        contentDescription = stringResource(R.string.btn_eraser),
                        tint = if (isEraser) Slate900 else Slate700,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.btn_eraser),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isEraser) Slate900 else Slate700
                    )
                }
            }

            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(RosePinkLight)
                    .clickable { onClear() }
                    .padding(horizontal = 10.dp)
                    .testTag("clear_canvas_button"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.btn_clear_all),
                        tint = RosePink,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = stringResource(R.string.btn_clear_all),
                        style = MaterialTheme.typography.labelMedium,
                        color = RosePink
                    )
                }
            }
        }

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Slate200)
        )

        // Direction guide & editor controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onPlayDemo,
                colors = ButtonDefaults.buttonColors(containerColor = AmberGold, contentColor = Slate900),
                shape = RoundedCornerShape(13.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("demo_direction_button")
            ) {
                Icon(Icons.Rounded.Route, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.btn_show_direction),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(modifier = Modifier.weight(1f)) {
                Button(
                    onClick = onOpenDirectionEditor,
                    colors = ButtonDefaults.buttonColors(containerColor = Slate600),
                    shape = RoundedCornerShape(13.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("edit_direction_button")
                ) {
                    Icon(Icons.Rounded.Draw, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.btn_set_direction),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (isCustomDirection) {
                    Text(
                        text = stringResource(R.string.badge_custom),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color.White,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 6.dp, top = 2.dp)
                            .clip(RoundedCornerShape(50))
                            .background(IndigoDeep)
                            .border(1.dp, Color.White, RoundedCornerShape(50))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NavigationActionRow(
    onPrev: () -> Unit,
    onCelebrate: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onPrev,
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            modifier = Modifier
                .weight(0.95f)
                .height(50.dp)
                .testTag("prev_letter_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = null,
                tint = Slate700,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.btn_prev),
                color = Slate700,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1
            )
        }

        Button(
            onClick = onCelebrate,
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldGreen),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            modifier = Modifier
                .weight(1.2f)
                .height(50.dp)
                .testTag("celebrate_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = null,
                tint = AmberLight,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stringResource(R.string.btn_celebrate),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Button(
            onClick = onNext,
            colors = ButtonDefaults.buttonColors(containerColor = IndigoDeep),
            shape = RoundedCornerShape(16.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
            modifier = Modifier
                .weight(0.95f)
                .height(50.dp)
                .testTag("next_letter_button")
        ) {
            Text(
                text = stringResource(R.string.btn_next),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                maxLines = 1
            )
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun LetterSelectorCard(
    category: LearningCategory,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    gridMaxHeight: androidx.compose.ui.unit.Dp,
    columns: Int,
    modifier: Modifier = Modifier
) {
    val list = category.items
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.92f),
        shadowElevation = 5.dp,
        modifier = modifier.border(1.dp, Color.White, RoundedCornerShape(24.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Category,
                        contentDescription = null,
                        tint = RosePink,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(category.gridTitleRes),
                        style = MaterialTheme.typography.titleMedium,
                        color = Slate700,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = "${(selectedIndex + 1).toBanglaDigit()} / ${list.size.toBanglaDigit()}",
                    style = MaterialTheme.typography.labelMedium,
                    color = Slate800,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(AmberLight)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gridMaxHeight),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(list) { index, item ->
                    val isSelected = index == selectedIndex
                    val shape = RoundedCornerShape(14.dp)
                    val bgModifier = if (isSelected) {
                        Modifier.background(
                            brush = Brush.linearGradient(listOf(AmberGold, OrangeAccent)),
                            shape = shape
                        )
                    } else {
                        Modifier.background(Slate50, shape)
                    }
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .clip(shape)
                            .then(bgModifier)
                            .border(
                                width = if (isSelected) 2.dp else 1.5.dp,
                                color = if (isSelected) AmberLight else Slate200,
                                shape = shape
                            )
                            .clickable { onSelectIndex(index) }
                            .testTag("letter_item_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = item.char,
                            fontSize = if (item.char.length > 1) 18.sp else 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Slate700,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdBannerSlot(settings: AdSettings) {
    val bodyText = when (settings.activeBannerSource) {
        BannerSource.NONE -> stringResource(R.string.ad_banner_placeholder)
        BannerSource.ADMOB -> "AdMob Banner ID: ${settings.admobBannerId.ifBlank { "সেট করা হয়নি" }}"
        BannerSource.SPONSOR -> settings.sponsorText.ifBlank { stringResource(R.string.ad_banner_placeholder) }
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.White.copy(alpha = 0.82f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.5.dp, Slate300, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = stringResource(R.string.ad_banner_label),
                style = MaterialTheme.typography.labelSmall,
                color = Slate400
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Slate100)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (settings.activeBannerSource != BannerSource.NONE) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = bodyText,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate500,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminFooterRow(
    isAuthenticated: Boolean,
    onOpenAdmin: () -> Unit,
    onLogout: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onOpenAdmin,
            colors = ButtonDefaults.buttonColors(containerColor = Slate800),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag("admin_auth_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.AdminPanelSettings,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = stringResource(
                    if (isAuthenticated) R.string.admin_panel_btn else R.string.admin_login_btn
                ),
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        if (isAuthenticated) {
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RosePinkLight,
                    contentColor = RosePink
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = stringResource(R.string.admin_logout_btn),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
