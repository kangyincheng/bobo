package com.liveprompter.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.liveprompter.app.domain.model.VoiceType
import com.liveprompter.app.ui.MainUiState
import com.liveprompter.app.ui.MainViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeleprompterScreen(
    viewModel: MainViewModel,
    uiState: MainUiState
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] == true
        hasAudioPermission = permissions[Manifest.permission.RECORD_AUDIO] == true
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission || !hasAudioPermission) {
            permissionLauncher.launch(arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            ))
        }
        viewModel.bindService(context)
    }

    DisposableEffect(Unit) {
        onDispose {
            viewModel.unbindService(context)
        }
    }

    val previewView = remember { PreviewView(context) }

    LaunchedEffect(hasCameraPermission, uiState.settings.useFrontCamera) {
        if (hasCameraPermission) {
            delay(500)
            viewModel.initializeCamera(previewView, uiState.settings.useFrontCamera)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview in background
        if (hasCameraPermission) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.TopCenter)
            )
        }

        // Dark overlay for teleprompter text
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
        )

        // Main content
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top bar (hidden in fullscreen)
            if (!uiState.isFullscreen) {
                TopAppBar(
                    title = { Text("直播提词器") },
                    actions = {
                        IconButton(onClick = { viewModel.toggleFullscreen() }) {
                            Icon(Icons.Default.Fullscreen, contentDescription = "全屏")
                        }
                        IconButton(onClick = { viewModel.toggleSettings() }) {
                            Icon(Icons.Default.Settings, contentDescription = "设置")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Black.copy(alpha = 0.7f),
                        titleContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            }

            // Teleprompter text area
            TeleprompterText(
                text = uiState.scriptText,
                isScrolling = uiState.isScrolling,
                scrollSpeed = uiState.settings.scrollSpeed,
                fontSize = uiState.settings.fontSize,
                textColor = Color(uiState.settings.textColor),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(if (uiState.isFullscreen) 16.dp else 8.dp)
            )

            // Bottom control panel (hidden in fullscreen)
            if (!uiState.isFullscreen) {
                ControlPanel(
                    uiState = uiState,
                    onToggleScroll = { viewModel.toggleScrolling() },
                    onToggleTts = { viewModel.toggleTts() },
                    onToggleRecording = {
                        if (hasCameraPermission && hasAudioPermission) {
                            viewModel.toggleRecording()
                        } else {
                            permissionLauncher.launch(arrayOf(
                                Manifest.permission.CAMERA,
                                Manifest.permission.RECORD_AUDIO
                            ))
                        }
                    },
                    onSwitchCamera = { viewModel.switchCamera() },
                    onToggleEditText = { viewModel.toggleEditText() },
                    onSpeedChange = { viewModel.setScrollSpeed(it) }
                )
            }

            // Fullscreen exit button
            if (uiState.isFullscreen) {
                IconButton(
                    onClick = { viewModel.toggleFullscreen() },
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.5f))
                ) {
                    Icon(
                        Icons.Default.FullscreenExit,
                        contentDescription = "退出全屏",
                        tint = Color.White
                    )
                }
            }
        }

        // Settings panel
        if (uiState.showSettings) {
            SettingsPanel(
                uiState = uiState,
                onDismiss = { viewModel.toggleSettings() },
                onFontSizeChange = { viewModel.setFontSize(it) },
                onScrollSpeedChange = { viewModel.setScrollSpeed(it) },
                onTtsSpeedChange = { viewModel.setTtsSpeed(it) },
                onTtsPitchChange = { viewModel.setTtsPitch(it) },
                onVoiceTypeChange = { viewModel.setVoiceType(it) }
            )
        }

        // Edit text dialog
        if (uiState.showEditText) {
            EditTextDialog(
                text = uiState.scriptText,
                onDismiss = { viewModel.toggleEditText() },
                onSave = { text ->
                    viewModel.updateScriptText(text)
                    viewModel.toggleEditText()
                }
            )
        }
    }
}

@Composable
fun TeleprompterText(
    text: String,
    isScrolling: Boolean,
    scrollSpeed: Float,
    fontSize: Int,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    var manualDragOffset by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isScrolling, scrollSpeed, text) {
        if (isScrolling && text.isNotBlank()) {
            val totalScrollAmount = scrollState.maxValue
            val durationMs = ((totalScrollAmount.toFloat() / (scrollSpeed * 50f)) * 1000).toInt()
            val steps = 100
            val stepDelay = durationMs / steps
            val stepSize = totalScrollAmount / steps

            for (i in 0 until steps) {
                scrollState.scrollTo((i * stepSize).toInt())
                kotlinx.coroutines.delay(stepDelay.toLong())
            }
        }
    }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    manualDragOffset -= dragAmount
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .padding(vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = text.ifBlank { "点击编辑按钮输入脚本内容..." },
                fontSize = fontSize.sp,
                color = textColor,
                textAlign = TextAlign.Center,
                lineHeight = (fontSize * 1.8).sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
fun ControlPanel(
    uiState: MainUiState,
    onToggleScroll: () -> Unit,
    onToggleTts: () -> Unit,
    onToggleRecording: () -> Unit,
    onSwitchCamera: () -> Unit,
    onToggleEditText: () -> Unit,
    onSpeedChange: (Float) -> Unit
) {
    Surface(
        color = Color.Black.copy(alpha = 0.8f),
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Speed slider
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Speed, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = uiState.settings.scrollSpeed,
                    onValueChange = onSpeedChange,
                    valueRange = 0.5f..3f,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${String.format("%.1f", uiState.settings.scrollSpeed)}x",
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Control buttons row
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Edit text button
                IconButton(onClick = onToggleEditText) {
                    Icon(Icons.Default.Edit, contentDescription = "编辑文本", tint = Color.White)
                }

                // Scroll button
                IconButton(onClick = onToggleScroll) {
                    Icon(
                        if (uiState.isScrolling) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (uiState.isScrolling) "暂停滚动" else "开始滚动",
                        tint = if (uiState.isScrolling) Color.Green else Color.White
                    )
                }

                // TTS button
                IconButton(onClick = onToggleTts) {
                    Icon(
                        if (uiState.isTtsPlaying) Icons.Default.Stop else Icons.Default.VolumeUp,
                        contentDescription = if (uiState.isTtsPlaying) "停止朗读" else "开始朗读",
                        tint = if (uiState.isTtsPlaying) Color.Red else Color.White
                    )
                }

                // Recording button
                IconButton(onClick = onToggleRecording) {
                    Icon(
                        when {
                            uiState.isRecording && uiState.isPaused -> Icons.Default.PlayArrow
                            uiState.isRecording -> Icons.Default.Pause
                            else -> Icons.Default.Videocam
                        },
                        contentDescription = when {
                            uiState.isRecording && uiState.isPaused -> "继续录像"
                            uiState.isRecording -> "暂停录像"
                            else -> "开始录像"
                        },
                        tint = if (uiState.isRecording) Color.Red else Color.White
                    )
                }

                // Switch camera button
                IconButton(onClick = onSwitchCamera) {
                    Icon(Icons.Default.Cameraswitch, contentDescription = "切换摄像头", tint = Color.White)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPanel(
    uiState: MainUiState,
    onDismiss: () -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onScrollSpeedChange: (Float) -> Unit,
    onTtsSpeedChange: (Float) -> Unit,
    onTtsPitchChange: (Float) -> Unit,
    onVoiceTypeChange: (VoiceType) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.DarkGray
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("设置", fontSize = 20.sp, color = Color.White)

            Spacer(modifier = Modifier.height(16.dp))

            // Font size
            Text("字体大小: ${uiState.settings.fontSize}sp", color = Color.White)
            Slider(
                value = uiState.settings.fontSize.toFloat(),
                onValueChange = { onFontSizeChange(it.toInt()) },
                valueRange = 16f..64f
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Scroll speed
            Text("滚动速度: ${String.format("%.1f", uiState.settings.scrollSpeed)}x", color = Color.White)
            Slider(
                value = uiState.settings.scrollSpeed,
                onValueChange = onScrollSpeedChange,
                valueRange = 0.5f..3f
            )

            Spacer(modifier = Modifier.height(8.dp))

            // TTS speed
            Text("朗读速度: ${String.format("%.1f", uiState.settings.ttsSpeed)}x", color = Color.White)
            Slider(
                value = uiState.settings.ttsSpeed,
                onValueChange = onTtsSpeedChange,
                valueRange = 0.5f..2f
            )

            Spacer(modifier = Modifier.height(8.dp))

            // TTS pitch
            Text("音调: ${String.format("%.1f", uiState.settings.ttsPitch)}", color = Color.White)
            Slider(
                value = uiState.settings.ttsPitch,
                onValueChange = onTtsPitchChange,
                valueRange = 0.5f..2f
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Voice type
            Text("变声: ${uiState.settings.voiceType.name}", color = Color.White)
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier.fillMaxWidth()
            ) {
                VoiceType.entries.forEach { voiceType ->
                    FilterChip(
                        selected = uiState.settings.voiceType == voiceType,
                        onClick = { onVoiceTypeChange(voiceType) },
                        label = {
                            Text(
                                when (voiceType) {
                                    VoiceType.ORIGINAL -> "原声"
                                    VoiceType.DEEP -> "低沉"
                                    VoiceType.HIGH -> "高亢"
                                    VoiceType.ROBOT -> "机器人"
                                }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun EditTextDialog(
    text: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var editedText by remember { mutableStateOf(text) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("编辑脚本内容") },
        text = {
            OutlinedTextField(
                value = editedText,
                onValueChange = { editedText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                placeholder = { Text("输入您的口播脚本...") }
            )
        },
        confirmButton = {
            TextButton(onClick = { onSave(editedText) }) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
