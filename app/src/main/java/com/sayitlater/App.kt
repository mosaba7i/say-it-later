package com.sayitlater

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Paper = Color(0xFFF7F3EC)
private val Ink = Color(0xFF242421)
private val Coral = Color(0xFFEA8B80)
private val PaleCoral = Color(0xFFF2C3B8)
private val Tape = Color(0xFFE8D6B8)
private val Slip = Color(0xFFF1ECE3)
private val Muted = Color(0xFF706B63)
private val Sage = Color(0xFF7C8F72)
private val Hand = FontFamily(Font(R.font.kalam_regular))
private val HandBold = FontFamily(Font(R.font.kalam_bold))

private enum class Page { HOME, RECORD, NEW_MESSAGE, MESSAGES, DETAIL, SETTINGS }
private data class Draft(val path: String, val duration: Long)

@Composable
fun SayItLaterApp() {
    val context = LocalContext.current
    val audio = remember { AudioManager(context) }
    val scope = rememberCoroutineScope()
    var cachedReminders by remember { mutableStateOf<List<Reminder>?>(null) }
    LaunchedEffect(Unit) {
        AppContainer.repository.reminders.collect { cachedReminders = it }
    }
    val reminders = cachedReminders.orEmpty()
    var page by remember { mutableStateOf(Page.HOME) }
    var draft by remember { mutableStateOf<Draft?>(null) }
    var selected by remember { mutableStateOf<Reminder?>(null) }
    var detailOrigin by remember { mutableStateOf(Page.HOME) }
    var recordingPath by remember { mutableStateOf<String?>(null) }
    var recorderStarting by remember { mutableStateOf(false) }
    val globalNotificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }
    val appLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var askedThisForeground by remember { mutableStateOf(false) }
    DisposableEffect(appLifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> {
                    if (!askedThisForeground && Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        val activity = context as? android.app.Activity
                        val permanentlyDenied = activity != null && !androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS) && activity.getSharedPreferences("perm_asked", android.content.Context.MODE_PRIVATE).getBoolean("asked_once", false)
                        if (!permanentlyDenied) {
                            askedThisForeground = true
                            activity?.getSharedPreferences("perm_asked", android.content.Context.MODE_PRIVATE)?.edit()?.putBoolean("asked_once", true)?.apply()
                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                try { globalNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) } catch (_: Exception) {}
                            }
                        }
                    }
                }
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> askedThisForeground = false
                else -> {}
            }
        }
        appLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { appLifecycleOwner.lifecycle.removeObserver(observer) }
    }
    val microphonePermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            recorderStarting = true
            scope.launch {
                recordingPath = withContext(Dispatchers.IO) { audio.start() }
                recorderStarting = false
            }
        }
    }
    val startRecording: () -> Unit = {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            recorderStarting = true
            scope.launch {
                recordingPath = withContext(Dispatchers.IO) { audio.start() }
                recorderStarting = false
            }
            Unit
        } else {
            microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
        }
    }
    val stopRecording: () -> Unit = {
        val path = audio.currentPath
        if (path != null) {
            recorderStarting = true
            scope.launch {
                val duration = withContext(Dispatchers.IO) { audio.stop() }
                recordingPath = null
                recorderStarting = false
                draft = Draft(path, duration)
                page = Page.NEW_MESSAGE
            }
        }
    }

    MaterialTheme(colorScheme = lightColorScheme(background = Paper, surface = Paper, primary = Coral)) {
        BackHandler(enabled = page != Page.HOME || recordingPath != null) {
            if (page == Page.HOME && recordingPath != null) {
                audio.cancelRecording()
                recordingPath = null
            } else {
                page = when (page) {
                    Page.RECORD -> Page.HOME
                    Page.NEW_MESSAGE -> Page.HOME
                    Page.MESSAGES -> Page.HOME
                    Page.DETAIL -> detailOrigin
                    Page.SETTINGS -> Page.HOME
                    Page.HOME -> Page.HOME
                }
            }
        }
        PaperPage {
            AnimatedContent(
                targetState = page,
                transitionSpec = { (slideInHorizontally { it / 4 } + fadeIn(tween(180))) togetherWith (slideOutHorizontally { -it / 4 } + fadeOut(tween(120))) },
                label = "screen"
            ) { current ->
                when (current) {
                    Page.HOME -> HomePage(reminders, cachedReminders == null, audio, recordingPath, recorderStarting, startRecording, stopRecording, { page = Page.MESSAGES }, { page = Page.SETTINGS }) { selected = it; detailOrigin = Page.HOME; page = Page.DETAIL }
                    Page.RECORD -> RecordingPage(audio, recordingPath, { page = Page.HOME }) { path, duration -> recordingPath = null; draft = Draft(path, duration); page = Page.NEW_MESSAGE }
                    Page.NEW_MESSAGE -> draft?.let { NewMessagePage(it, { page = Page.HOME }) { page = Page.HOME } }
                    Page.MESSAGES -> MessagesPage(reminders, { page = Page.HOME }) { selected = it; detailOrigin = Page.MESSAGES; page = Page.DETAIL }
                    Page.DETAIL -> selected?.let { item -> DetailPage(item, { page = detailOrigin }, { selected = it; page = detailOrigin }) { reminder ->
                        AppContainer.scheduler.cancel(reminder.id)
                        kotlinx.coroutines.MainScope().launch { AppContainer.repository.delete(reminder) }
                        page = detailOrigin
                    } }
                    Page.SETTINGS -> SettingsPage { page = Page.HOME }
                }
            }
        }
    }
}

@Composable
private fun PaperPage(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Paper).windowInsetsPadding(WindowInsets.safeDrawing).padding(horizontal = 12.dp, vertical = 10.dp), content = content)
}

@Composable
private fun PageFrame(scrollable: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val scroll = if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier
    Column(Modifier.fillMaxSize().then(scroll).padding(horizontal = 12.dp, vertical = 3.dp), content = content)
}

@Composable
private fun Header(title: String, onBack: (() -> Unit)? = null, trailing: @Composable (() -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Ink) }
        Text(title, fontFamily = Hand, fontSize = 25.sp, color = Ink, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
private fun HomePage(items: List<Reminder>, loading: Boolean, audio: AudioManager, recordingPath: String?, recorderStarting: Boolean, record: () -> Unit, stop: () -> Unit, messages: () -> Unit, settings: () -> Unit, open: (Reminder) -> Unit) {
    val context = LocalContext.current
    val maxDuration = remember { context.getSharedPreferences("say_it_later", android.content.Context.MODE_PRIVATE).getInt("max_recording_minutes", 5) * 60_000L }
    var elapsed by remember { mutableLongStateOf(0L) }
    var playingId by remember { mutableStateOf<Long?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(recordingPath) { while (recordingPath != null) { elapsed = audio.elapsed(); delay(100) } }
    LaunchedEffect(playingId) {
        while (playingId != null) {
            playbackProgress = audio.playbackProgress()
            delay(16)
        }
        playbackProgress = 0f
    }
    val notificationDenied = remember { mutableStateOf(Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    androidx.compose.runtime.DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                notificationDenied.value = Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    var showHomeRationale by remember { mutableStateOf(false) }
    var isHomePermanentlyDenied by remember { mutableStateOf(false) }
    val homeActivity = context as? android.app.Activity
    val homePermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
        notificationDenied.value = !granted
        if (!granted && Build.VERSION.SDK_INT >= 33) {
            isHomePermanentlyDenied = homeActivity?.let { androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.POST_NOTIFICATIONS).not() } ?: false
            showHomeRationale = true
        }
    }
    if (showHomeRationale && Build.VERSION.SDK_INT >= 33) {
        AlertDialog(
            onDismissRequest = { showHomeRationale = false },
            title = { Text("Enable notifications?", fontFamily = Hand, fontSize = 18.sp, color = Ink) },
            text = { Text("Reminders need notifications to play your voice. Please allow.", fontFamily = Hand, fontSize = 14.sp, color = Muted) },
            confirmButton = {
                Row {
                    if (!isHomePermanentlyDenied) TextButton(onClick = { showHomeRationale = false; homePermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Allow", fontFamily = HandBold, color = Coral) }
                    TextButton(onClick = { showHomeRationale = false; context.startActivity(android.content.Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }) { Text("Settings", fontFamily = Hand, color = Ink) }
                }
            },
            dismissButton = { TextButton(onClick = { showHomeRationale = false }) { Text("Later", fontFamily = Hand, color = Muted) } },
            containerColor = Paper, titleContentColor = Ink, textContentColor = Ink
        )
    }
    PageFrame(scrollable = false) {
        Header("Say It Later", trailing = { HintIconButton("Settings", settings) { Icon(Icons.Default.Settings, null, tint = Ink) } })
        if (notificationDenied.value) {
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFE8E5)).border(1.dp, Color(0xFFC8524B).copy(alpha = 0.3f), RoundedCornerShape(8.dp)).clickable { homePermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Close, null, tint = Color(0xFFC8524B), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text("Notifications off — tap to allow", fontFamily = Hand, fontSize = 13.sp, color = Color(0xFFC8524B), modifier = Modifier.weight(1f))
                TextButton(onClick = { context.startActivity(android.content.Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)) }, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) { Text("Settings", fontFamily = HandBold, fontSize = 12.sp, color = Ink) }
            }
            Spacer(Modifier.height(6.dp))
        }
        Text("notify yourself with your own sound", fontFamily = Hand, fontSize = 14.sp, color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 2.dp))
        Scribble(Modifier.width(180.dp).height(14.dp).align(Alignment.CenterHorizontally))
        DoodleTopBand()
        Column(Modifier.fillMaxWidth()) {
            SectionLabel("upcoming", onAdd = messages)
            when {
                loading -> HomeSkeleton()
                items.none { it.scheduledAt >= System.currentTimeMillis() } -> Text("Say something now.\nWe'll give it back to you later.", fontFamily = Hand, fontSize = 17.sp, color = Muted, modifier = Modifier.padding(18.dp))
                else -> items.filter { it.scheduledAt >= System.currentTimeMillis() }.take(2).forEach { reminder ->
                    ReminderSlip(reminder, { open(reminder) }, playingId == reminder.id, if (playingId == reminder.id) playbackProgress else 0f, { audio.seekPlayback(it) }) {
                        if (playingId == reminder.id) {
                            audio.stopPlayback()
                            playingId = null
                        } else {
                            audio.stopPlayback()
                            playingId = reminder.id
                            audio.play(reminder.audioPath) { playingId = null }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = messages) { Text("all messages", fontFamily = Hand, color = Ink, fontSize = 16.sp) }
            Text("private · offline", fontFamily = Hand, fontSize = 13.sp, color = Muted, modifier = Modifier.padding(top = 12.dp))
        }
        Spacer(Modifier.weight(1f))
        Box(Modifier.fillMaxWidth().height(176.dp)) {
            Image(painterResource(R.drawable.doodle_plant), null, Modifier.size(74.dp).align(Alignment.BottomStart).offset(x = 4.dp, y = (-4).dp))
            Image(painterResource(R.drawable.doodle_notebook), null, Modifier.size(62.dp).align(Alignment.BottomEnd).offset(x = (-6).dp, y = (-8).dp))
            Image(painterResource(R.drawable.doodle_sparkle_star), null, Modifier.size(30.dp).align(Alignment.TopStart).offset(x = 8.dp, y = 10.dp))
            Image(painterResource(R.drawable.doodle_mic_accents), null, Modifier.size(250.dp).align(Alignment.TopCenter).offset(y = (-28).dp))
            MicButton(modifier = Modifier.align(Alignment.Center), recording = recordingPath != null, progress = (elapsed.toFloat() / maxDuration).coerceIn(0f, 1f), onClick = { if (!recorderStarting) { if (audio.currentPath == null) record() else stop() } })
        }
        Box(Modifier.fillMaxWidth().height(40.dp), contentAlignment = Alignment.Center) {
            if (recordingPath == null) {
                Text(if (recorderStarting) "one moment" else "tap to record", fontFamily = Hand, fontSize = 17.sp, color = Ink)
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(formatDuration(elapsed), fontFamily = HandBold, fontSize = 26.sp)
                    Spacer(Modifier.width(8.dp))
                    FlashingDot()
                }
            }
        }
    }
}

@Composable
private fun DoodleTopBand() {
    Box(Modifier.fillMaxWidth().height(70.dp)) {
        Image(painterResource(R.drawable.doodle_clouds), null, Modifier.width(90.dp).align(Alignment.BottomStart).offset(x = 2.dp, y = (-4).dp))
        Image(painterResource(R.drawable.doodle_heart), null, Modifier.size(42.dp).align(Alignment.CenterEnd).offset(x = (-30).dp, y = 6.dp))
    }
}

@Composable
private fun StopButton(modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(modifier.size(66.dp).clip(CircleShape).background(Paper).border(1.dp, Ink.copy(.75f), CircleShape).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Box(Modifier.size(18.dp).clip(RoundedCornerShape(2.dp)).background(Coral))
    }
}

@Composable
private fun HoldRecordIndicator(modifier: Modifier = Modifier, progress: Float) {
    Box(modifier.size(112.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Slip, size.minDimension / 2)
            drawArc(Coral, -90f, progress * 360f, false, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(Ink.copy(.55f), size.minDimension / 2 - 2.dp.toPx(), style = Stroke(1.dp.toPx()))
        }
        Icon(Icons.Default.Pause, "Recording is active", tint = Ink)
    }
}

@Composable
private fun HomeSkeleton() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(3) {
            Row(Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(5.dp)).background(Slip.copy(alpha = .75f)).border(1.dp, Ink.copy(alpha = .1f), RoundedCornerShape(5.dp)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).clip(CircleShape).background(Tape))
                Spacer(Modifier.width(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.width(if (it == 1) 115.dp else 145.dp).height(10.dp).clip(RoundedCornerShape(3.dp)).background(Muted.copy(alpha = .16f)))
                    Box(Modifier.width(80.dp).height(7.dp).clip(RoundedCornerShape(3.dp)).background(Muted.copy(alpha = .11f)))
                }
            }
        }
    }
}

@Composable
private fun SectionLabel(label: String, onAdd: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontFamily = Hand, fontSize = 19.sp, color = Ink, modifier = Modifier.weight(1f))
        HintIconButton("All messages", onAdd) { Icon(Icons.Default.Add, null, tint = Ink) }
    }
}

@Composable
private fun ReminderSlip(reminder: Reminder, open: () -> Unit, playing: Boolean = false, progress: Float = 0f, onSeek: (Float) -> Unit = {}, play: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(5.dp)).background(Slip)
            .border(1.dp, Ink.copy(alpha = .22f), RoundedCornerShape(5.dp)).clickable(onClick = open).padding(9.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(if (reminder.status == "PAST") Sage else Coral))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(reminder.title, fontFamily = HandBold, fontSize = 16.sp, color = Ink)
                Text(formatDate(reminder.scheduledAt), fontSize = 12.sp, color = Ink)
            }
            HintIconButton(if (playing) "Stop ${reminder.title}" else "Play ${reminder.title}", play) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Ink) }
        }
        if (playing) Box(Modifier.fillMaxWidth().padding(top = 5.dp).height(14.dp).pointerInput(playing) {
            detectDragGestures(
                onDragStart = { onSeek((it.x / size.width).coerceIn(0f, 1f)) },
                onDrag = { change, _ -> change.consume(); onSeek((change.position.x / size.width).coerceIn(0f, 1f)) }
            )
        }) {
            Box(Modifier.fillMaxWidth().height(2.dp).align(Alignment.CenterStart).background(Ink.copy(.12f)))
            Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(2.dp).background(Coral))
        }
    }
}

@Composable
private fun MicButton(modifier: Modifier = Modifier, recording: Boolean = false, progress: Float = 0f, onClick: (() -> Unit)? = null, onPress: (() -> Unit)? = null, onRelease: (() -> Unit)? = null) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (pressed) .94f else 1f, spring(), label = "mic press")
    val pulse by rememberInfiniteTransition(label = "recording halo").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "recording pulse"
    )
    Box(
        modifier.size(150.dp).scale(scale).pointerInput(Unit) {
            detectTapGestures(onPress = {
                pressed = true
                onPress?.invoke()
                try {
                    awaitRelease()
                    (onRelease ?: onClick)?.invoke()
                } finally {
                    pressed = false
                }
            })
        }, contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (recording) {
                drawCircle(Coral, size.minDimension / 2.55f)
                drawCircle(Ink.copy(alpha = .8f), size.minDimension / 2.55f, style = Stroke(1.2.dp.toPx()))
                drawArc(Ink.copy(alpha = .65f), -90f, progress * 360f, false, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(Ink.copy(alpha = .18f * (1f - pulse)), size.minDimension / 2.55f + pulse * 8.dp.toPx(), style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            } else {
                drawCircle(Coral, size.minDimension / 2.55f)
                drawCircle(Ink.copy(alpha = .7f), size.minDimension / 2.55f, style = Stroke(1.dp.toPx()))
                drawCircle(Ink.copy(alpha = .5f), size.minDimension / 2.35f, style = Stroke(1.dp.toPx()))
            val roughRing = Path().apply {
                moveTo(size.width * .20f, size.height * .50f)
                cubicTo(size.width * .20f, size.height * .27f, size.width * .38f, size.height * .17f, size.width * .56f, size.height * .20f)
                cubicTo(size.width * .77f, size.height * .23f, size.width * .84f, size.height * .41f, size.width * .81f, size.height * .58f)
                cubicTo(size.width * .78f, size.height * .77f, size.width * .60f, size.height * .84f, size.width * .40f, size.height * .80f)
                cubicTo(size.width * .22f, size.height * .77f, size.width * .17f, size.height * .62f, size.width * .20f, size.height * .50f)
            }
            drawPath(roughRing, Ink.copy(alpha = .28f), style = Stroke(1.dp.toPx(), cap = StrokeCap.Round))
            }
        }
        if (recording) {
            Box(Modifier.size(19.dp).clip(RoundedCornerShape(2.dp)).background(Paper))
        } else {
            MicGlyph()
        }
    }
}

@Composable
private fun FlashingDot() {
    val opacity by rememberInfiniteTransition(label = "recording dot").animateFloat(
        initialValue = .35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "recording dot opacity"
    )
    Box(Modifier.size(10.dp).alpha(opacity).clip(CircleShape).background(Coral))
}

@Composable
private fun MicGlyph() {
    Canvas(Modifier.size(74.dp)) {
        val p = Path().apply { moveTo(size.width * .50f, size.height * .18f); cubicTo(size.width * .36f, size.height * .18f, size.width * .36f, size.height * .52f, size.width * .50f, size.height * .52f); cubicTo(size.width * .64f, size.height * .52f, size.width * .64f, size.height * .18f, size.width * .50f, size.height * .18f); moveTo(size.width * .28f, size.height * .43f); cubicTo(size.width * .28f, size.height * .72f, size.width * .72f, size.height * .72f, size.width * .72f, size.height * .43f); moveTo(size.width * .50f, size.height * .72f); lineTo(size.width * .50f, size.height * .86f); moveTo(size.width * .35f, size.height * .86f); lineTo(size.width * .65f, size.height * .86f) }
        drawPath(p, Ink, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun Scribble(modifier: Modifier = Modifier) {
    Canvas(modifier) { drawLine(Ink.copy(alpha = .65f), Offset(0f, size.height / 2), Offset(size.width, size.height / 2), 1.dp.toPx(), StrokeCap.Round) }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun HintIconButton(label: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState()
    ) {
        IconButton(onClick = onClick, content = icon)
    }
}

@Composable
private fun RecordingPage(audio: AudioManager, initialPath: String?, back: () -> Unit, done: (String, Long) -> Unit) {
    var path by remember { mutableStateOf(initialPath) }
    var paused by remember { mutableStateOf(false) }
    var elapsed by remember { mutableLongStateOf(0L) }
    DisposableEffect(Unit) {
        onDispose { if (audio.currentPath != null) audio.cancelRecording() }
    }
    LaunchedEffect(path, paused) { while (path != null && !paused) { elapsed = audio.elapsed(); delay(100) } }
    PageFrame(scrollable = false) {
        Header("Recording", back, trailing = { IconButton(back) { Icon(Icons.Default.Close, "Cancel", tint = Ink) } })
        Spacer(Modifier.height(60.dp))
        if (path == null) {
            Text("waiting for microphone permission", fontFamily = Hand, fontSize = 18.sp, color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            Row(Modifier.align(Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(9.dp).clip(CircleShape).background(Coral)); Spacer(Modifier.width(7.dp)); Text(if (paused) "Paused" else "Recording...", fontFamily = HandBold, fontSize = 21.sp) }
            Spacer(Modifier.height(32.dp)); Waveform(Modifier.fillMaxWidth().height(76.dp), animated = true)
            Text(formatDuration(elapsed), fontFamily = HandBold, fontSize = 30.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(22.dp))
            MicButton(modifier = Modifier.align(Alignment.CenterHorizontally), recording = true, onClick = { done(path!!, audio.stop()) })
            PauseButton(paused, Modifier.align(Alignment.CenterHorizontally)) { if (paused) audio.resume() else audio.pause(); paused = !paused }
        }
    }
}

@Composable
private fun PauseButton(paused: Boolean, modifier: Modifier = Modifier, buttonSize: androidx.compose.ui.unit.Dp = 54.dp, progress: Float = 0f, onClick: () -> Unit) {
    Box(modifier.size(buttonSize).clickable(onClick = onClick), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Slip, size.minDimension / 2)
            drawArc(Coral, -90f, progress * 360f, false, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(Ink.copy(.55f), size.minDimension / 2 - 2.dp.toPx(), style = Stroke(1.dp.toPx()))
        }
        AnimatedContent(targetState = paused, label = "pause state") { isPaused ->
            Icon(if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause, if (isPaused) "Resume recording" else "Pause recording", tint = Ink)
        }
    }
}

@Composable
private fun Waveform(modifier: Modifier = Modifier, animated: Boolean = false) {
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(animated) { while (animated) { tick++; delay(130) } }
    Canvas(modifier) {
        val mid = size.height / 2
        repeat(43) { index ->
            val x = index * size.width / 43f
            val wave = kotlin.math.abs(kotlin.math.sin((index + tick) * .62))
            val height = (8f + wave * 26f).dp.toPx()
            drawLine(Ink, Offset(x, mid - height), Offset(x, mid + height), 1.5.dp.toPx(), StrokeCap.Round)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KeyboardFirstTimePickerDialog(initialMillis: Long, onDismiss: () -> Unit, onConfirm: (Long) -> Unit) {
    val cal = Calendar.getInstance().apply { timeInMillis = initialMillis }
    val state = rememberTimePickerState(initialHour = cal.get(Calendar.HOUR_OF_DAY), initialMinute = cal.get(Calendar.MINUTE), is24Hour = false)
    var showDial by remember { mutableStateOf(false) }
    val pickerColors = TimePickerDefaults.colors(
        clockDialColor = Slip,
        clockDialSelectedContentColor = Paper,
        clockDialUnselectedContentColor = Ink,
        selectorColor = Coral,
        containerColor = Paper,
        timeSelectorSelectedContainerColor = Coral,
        timeSelectorSelectedContentColor = Paper,
        timeSelectorUnselectedContainerColor = Slip,
        timeSelectorUnselectedContentColor = Ink,
        periodSelectorSelectedContainerColor = Coral,
        periodSelectorSelectedContentColor = Paper,
        periodSelectorUnselectedContainerColor = Slip,
        periodSelectorUnselectedContentColor = Ink,
        periodSelectorBorderColor = Ink.copy(alpha = 0.3f)
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select time", fontFamily = Hand, fontSize = 20.sp, color = Ink) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (showDial) {
                    TimePicker(state = state, colors = pickerColors, modifier = Modifier.background(Paper))
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        DraggableWheel(value = state.hour % 24, range = 0..23, isHour = true, onChange = { state.hour = it })
                        Text(":", fontFamily = HandBold, fontSize = 24.sp, color = Ink)
                        DraggableWheel(value = state.minute, range = 0..59, isHour = false, onChange = { state.minute = it })
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(start = 4.dp)) {
                            val isAm = state.hour < 12
                            TextButton(onClick = { if (!isAm) state.hour = (state.hour - 12 + 24) % 24 }, enabled = true, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                                Text("AM", fontFamily = HandBold, fontSize = 15.sp, color = if (isAm) Paper else Ink, modifier = Modifier.background(if (isAm) Coral else Slip, CircleShape).border(1.dp, Ink.copy(alpha = 0.2f), CircleShape).padding(horizontal = 12.dp, vertical = 5.dp))
                            }
                            TextButton(onClick = { if (isAm) state.hour = (state.hour + 12) % 24 }, enabled = true, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                                Text("PM", fontFamily = HandBold, fontSize = 15.sp, color = if (!isAm) Paper else Ink, modifier = Modifier.background(if (!isAm) Coral else Slip, CircleShape).border(1.dp, Ink.copy(alpha = 0.2f), CircleShape).padding(horizontal = 12.dp, vertical = 5.dp))
                            }
                        }
                    }
                    Text("tap or hold arrows to adjust", fontFamily = Hand, fontSize = 12.sp, color = Muted, modifier = Modifier.padding(top = 6.dp))
                }
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = { showDial = !showDial }) {
                    Icon(if (showDial) Icons.Default.Edit else Icons.Default.Schedule, null, tint = Ink, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (showDial) "Switch to keyboard" else "Switch to clock", fontFamily = Hand, color = Ink)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val result = Calendar.getInstance().apply { timeInMillis = initialMillis; set(Calendar.HOUR_OF_DAY, state.hour); set(Calendar.MINUTE, state.minute); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
                onConfirm(result)
            }) { Text("OK", fontFamily = HandBold, color = Ink) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", fontFamily = Hand, color = Muted) } },
        containerColor = Paper,
        titleContentColor = Ink,
        textContentColor = Ink
    )
}

@Composable
private fun DraggableWheel(value: Int, range: IntRange, isHour: Boolean, onChange: (Int) -> Unit) {
    fun format(v: Int): String = if (isHour) {
        val h = v % 24
        val disp = when { h == 0 -> 12; h > 12 -> h - 12; else -> h }
        "%02d".format(disp)
    } else "%02d".format(v)
    fun inc() {
        if (isHour) {
            val isAm = value < 12
            val base = if (isAm) 0 else 12
            val disp = when { value % 12 == 0 -> 12; else -> value % 12 }
            val nextDisp = if (disp >= 12) 1 else disp + 1
            val next = base + if (nextDisp == 12) 0 else nextDisp
            onChange(next)
        } else {
            val next = if (value >= range.last) range.first else value + 1; onChange(next)
        }
    }
    fun dec() {
        if (isHour) {
            val isAm = value < 12
            val base = if (isAm) 0 else 12
            val disp = when { value % 12 == 0 -> 12; else -> value % 12 }
            val prevDisp = if (disp <= 1) 12 else disp - 1
            val prev = base + if (prevDisp == 12) 0 else prevDisp
            onChange(prev)
        } else {
            val prev = if (value <= range.first) range.last else value - 1; onChange(prev)
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.background(Slip, RoundedCornerShape(12.dp)).border(1.2.dp, Ink.copy(alpha = 0.22f), RoundedCornerShape(12.dp)).padding(vertical = 6.dp, horizontal = 6.dp)) {
        HoldArrowButton(onHold = { inc() }, modifier = Modifier.size(52.dp)) { Icon(Icons.Default.KeyboardArrowUp, null, tint = Ink, modifier = Modifier.size(30.dp)) }
        Box(
            Modifier.width(72.dp).height(46.dp).clip(RoundedCornerShape(8.dp)).background(Paper).border(1.2.dp, Ink.copy(alpha = 0.18f), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center
        ) {
            Text(format(value), fontFamily = HandBold, fontSize = 26.sp, color = Ink)
        }
        HoldArrowButton(onHold = { dec() }, modifier = Modifier.size(52.dp)) { Icon(Icons.Default.KeyboardArrowDown, null, tint = Ink, modifier = Modifier.size(30.dp)) }
    }
}

@Composable
private fun HoldArrowButton(onHold: () -> Unit, modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val latestOnHold by rememberUpdatedState(onHold)
    Box(
        modifier = modifier.clip(CircleShape).background(Slip).border(1.dp, Ink.copy(alpha = 0.15f), CircleShape).pointerInput(Unit) {
            detectTapGestures(
                onPress = {
                    kotlinx.coroutines.coroutineScope {
                        var isLong = false
                        val job = launch {
                            kotlinx.coroutines.delay(280)
                            isLong = true
                            while (true) { latestOnHold(); kotlinx.coroutines.delay(28) }
                        }
                        tryAwaitRelease()
                        job.cancel()
                        if (!isLong) latestOnHold()
                    }
                }
            )
        }, contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun NewMessagePage(draft: Draft, back: () -> Unit, saved: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showRationale by remember { mutableStateOf(false) }
    var isPermanentlyDenied by remember { mutableStateOf(false) }
    val activity = context as? android.app.Activity
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted && Build.VERSION.SDK_INT >= 33) {
            isPermanentlyDenied = activity?.let { androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.POST_NOTIFICATIONS).not() } ?: false
            showRationale = true
        }
    }
    var title by remember { mutableStateOf("") }
    var scheduled by remember { mutableStateOf<Long?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var timePickerInitial by remember { mutableStateOf<Long?>(null) }
    fun nowTruncated(): Long = Calendar.getInstance().apply { timeInMillis = System.currentTimeMillis(); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
    fun tomorrowTruncated(): Long = Calendar.getInstance().apply { timeInMillis = System.currentTimeMillis() + 86_400_000; set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
    fun showDatePickerForCustom() {
        val cal = Calendar.getInstance().apply { timeInMillis = scheduled ?: System.currentTimeMillis() }
        android.app.DatePickerDialog(context, { _, y, m, d ->
            val now = Calendar.getInstance()
            val base = Calendar.getInstance().apply { set(y, m, d, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
            timePickerInitial = base
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }
    timePickerInitial?.let { initial ->
        KeyboardFirstTimePickerDialog(initialMillis = initial, onDismiss = { timePickerInitial = null }, onConfirm = { picked ->
            scheduled = picked
            error = null
            timePickerInitial = null
        })
    }
    if (showRationale && Build.VERSION.SDK_INT >= 33) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text("Enable notifications?", fontFamily = Hand, fontSize = 18.sp, color = Ink) },
            text = { Text("Say It Later needs notifications to play your voice at the scheduled time. Without it the reminder will be silent.", fontFamily = Hand, fontSize = 14.sp, color = Muted) },
            confirmButton = {
                Row {
                    if (!isPermanentlyDenied) TextButton(onClick = { showRationale = false; notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Allow", fontFamily = HandBold, color = Coral) }
                    TextButton(onClick = {
                        showRationale = false
                        context.startActivity(android.content.Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                    }) { Text("Settings", fontFamily = Hand, color = Ink) }
                }
            },
            dismissButton = { TextButton(onClick = { showRationale = false }) { Text("Later", fontFamily = Hand, color = Muted) } },
            containerColor = Paper,
            titleContentColor = Ink,
            textContentColor = Ink
        )
    }
    PageFrame(scrollable = false) {
        Header("New Message", back)
        Spacer(Modifier.height(12.dp))
        Playback(draft.path, draft.duration)
        Spacer(Modifier.height(12.dp)); Text("title", fontFamily = Hand, fontSize = 16.sp)
        OutlinedTextField(title, { title = it.take(50); if (error != null) error = null }, Modifier.fillMaxWidth(), textStyle = TextStyle(fontFamily = Hand, fontSize = 17.sp), singleLine = true, label = { Text("what should you remember?", fontFamily = Hand, color = Muted) }, isError = error != null && title.trim().isEmpty())
        Spacer(Modifier.height(12.dp)); Text("when should it play?", fontFamily = Hand, fontSize = 16.sp)
        DateChoice("Today", scheduled != null && isSameDay(scheduled!!, System.currentTimeMillis())) { timePickerInitial = nowTruncated() }
        DateChoice("Tomorrow", scheduled != null && isSameDay(scheduled!!, System.currentTimeMillis() + 86_400_000)) { timePickerInitial = tomorrowTruncated() }
        DateChoice("Pick date & time", scheduled != null && !isSameDay(scheduled!!, System.currentTimeMillis()) && !isSameDay(scheduled!!, System.currentTimeMillis() + 86_400_000)) { showDatePickerForCustom() }
        if (scheduled != null) Text("selected: ${formatDate(scheduled!!)}", fontFamily = Hand, fontSize = 12.sp, color = Sage, modifier = Modifier.padding(top = 4.dp))
        if (error != null) Text(error!!, fontFamily = Hand, fontSize = 13.sp, color = Color(0xFFC8524B), modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.weight(1f))
        SaveButton(modifier = Modifier.align(Alignment.CenterHorizontally), enabled = !saving) {
            scope.launch {
                if (title.trim().isEmpty()) { error = "Please add a title before saving"; return@launch }
                if (scheduled == null) { error = "Please choose when it should play — Today, Tomorrow or Pick date & time"; return@launch }
                saving = true
                val time = scheduled!!
                if (time <= System.currentTimeMillis()) { error = "Can't schedule in the past — pick a future time"; saving = false; return@launch }
                val conflict = withContext(Dispatchers.IO) { AppContainer.repository.hasConflict(time) }
                if (conflict) { error = "Another message is already set for this time — pick a different time"; saving = false; return@launch }
                val uri = withContext(Dispatchers.IO) { AudioManager(context).publish(draft.path, title) }
                val reminder = Reminder(title.trim(), uri, time, draft.duration)
                withContext(Dispatchers.IO) { AppContainer.repository.save(reminder) }
                AppContainer.scheduler.schedule(reminder)
                if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                saved()
            }
        }
        Text(if (saving) "saving..." else "tap to save", fontFamily = Hand, fontSize = 17.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp))
    }
}

@Composable
private fun SaveButton(modifier: Modifier = Modifier, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier.size(130.dp).clip(CircleShape)
            .background(if (enabled) Coral else Slip).border(1.dp, Ink.copy(.7f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Save, "Save message", tint = if (enabled) Paper else Muted, modifier = Modifier.size(42.dp))
    }
}

@Composable
private fun DateChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(RoundedCornerShape(4.dp)).background(if (selected) PaleCoral else Slip).clickable(onClick = onClick).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontFamily = Hand, fontSize = 17.sp, modifier = Modifier.weight(1f)); if (selected) Icon(Icons.Default.Check, "Selected", tint = Ink)
    }
}

@Composable
private fun Playback(path: String, duration: Long) {
    val context = LocalContext.current
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var playing by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var total by remember { mutableLongStateOf(duration.coerceAtLeast(1L)) }
    LaunchedEffect(playing) {
        while (playing) {
            position = player?.currentPosition?.toLong() ?: position
            delay(16)
        }
    }
    DisposableEffect(Unit) { onDispose { player?.release() } }
    fun togglePlayback() {
        val current = player
        if (current == null) {
            runCatching {
                MediaPlayer().apply {
                    if (path.startsWith("content://")) setDataSource(context, Uri.parse(path)) else setDataSource(path)
                    prepare()
                    total = duration.toLong().coerceAtLeast(this.duration.toLong())
                    setOnCompletionListener { playing = false; position = 0; seekTo(0); release(); player = null }
                    start()
                    player = this
                    playing = true
                }
            }
        } else if (current.isPlaying) {
            current.pause()
            playing = false
        } else {
            current.start()
            playing = true
        }
    }
    Column(Modifier.fillMaxWidth().background(Slip).border(1.dp, Ink.copy(.2f), RoundedCornerShape(5.dp))) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            HintIconButton(if (playing) "Pause recording" else "Play recording", ::togglePlayback) { Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, null, tint = Ink) }
            Text("your recording", fontFamily = Hand, fontSize = 16.sp, modifier = Modifier.weight(1f))
            Text(formatDuration(total), fontSize = 12.sp, color = Ink)
        }
        ScrubBar(position.toFloat() / total.toFloat(), player != null) { progress -> position = (progress * total).toLong(); player?.seekTo(position.toInt()) }
    }
}

@Composable
private fun ScrubBar(progress: Float, enabled: Boolean, onSeek: (Float) -> Unit) {
    Box(Modifier.fillMaxWidth().height(14.dp).pointerInput(enabled) {
        if (enabled) detectDragGestures(
            onDragStart = { onSeek((it.x / size.width).coerceIn(0f, 1f)) },
            onDrag = { change, _ -> change.consume(); onSeek((change.position.x / size.width).coerceIn(0f, 1f)) }
        )
    }) {
        Box(Modifier.fillMaxWidth().height(2.dp).align(Alignment.CenterStart).background(Ink.copy(.12f)))
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(2.dp).align(Alignment.CenterStart).background(Coral))
    }
}

@Composable
private fun MessagesPage(items: List<Reminder>, back: () -> Unit, open: (Reminder) -> Unit) {
    val context = LocalContext.current
    val audio = remember { AudioManager(context) }
    var playingId by remember { mutableStateOf<Long?>(null) }
    var playbackProgress by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(playingId) {
        while (playingId != null) {
            playbackProgress = audio.playbackProgress()
            delay(16)
        }
        playbackProgress = 0f
    }
    fun toggle(reminder: Reminder) {
        if (playingId == reminder.id) {
            audio.stopPlayback()
            playingId = null
        } else {
            audio.stopPlayback()
            playingId = reminder.id
            audio.play(reminder.audioPath) { playingId = null }
        }
    }
    PageFrame {
        Header("All Messages", back)
        Text("upcoming", fontFamily = Hand, fontSize = 20.sp)
        items.filter { it.status == "UPCOMING" }.forEach { reminder -> ReminderSlip(reminder, { open(reminder) }, playingId == reminder.id, if (playingId == reminder.id) playbackProgress else 0f, { audio.seekPlayback(it) }) { toggle(reminder) } }
        Spacer(Modifier.height(20.dp))
        Text("past", fontFamily = Hand, fontSize = 20.sp)
        items.filter { it.status == "PAST" }.forEach { reminder -> ReminderSlip(reminder, { open(reminder) }, playingId == reminder.id, if (playingId == reminder.id) playbackProgress else 0f, { audio.seekPlayback(it) }) { toggle(reminder) } }
    }
}

@Composable
private fun DetailPage(item: Reminder, back: () -> Unit, changed: (Reminder) -> Unit, delete: (Reminder) -> Unit) {
    val context = LocalContext.current
    val audio = remember { AudioManager(context) }
    val scope = rememberCoroutineScope()
    var showRationale by remember { mutableStateOf(false) }
    var isPermanentlyDenied by remember { mutableStateOf(false) }
    val activity = context as? android.app.Activity
    val notificationPermission = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted && Build.VERSION.SDK_INT >= 33) {
            isPermanentlyDenied = activity?.let { androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.POST_NOTIFICATIONS).not() } ?: false
            showRationale = true
        }
    }
    var title by remember(item.id) { mutableStateOf(item.title) }
    var newScheduled by remember(item.id) { mutableLongStateOf(item.scheduledAt) }
    var error by remember { mutableStateOf<String?>(null) }
    var saving by remember { mutableStateOf(false) }
    var timePickerInitial by remember { mutableStateOf<Long?>(null) }
    fun showDatePickerForCustom() {
        val cal = Calendar.getInstance().apply { timeInMillis = newScheduled }
        android.app.DatePickerDialog(context, { _, y, m, d ->
            val now = Calendar.getInstance()
            val base = Calendar.getInstance().apply { set(y, m, d, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
            timePickerInitial = base
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
    }
    timePickerInitial?.let { initial ->
        KeyboardFirstTimePickerDialog(initialMillis = initial, onDismiss = { timePickerInitial = null }, onConfirm = { picked ->
            newScheduled = picked
            error = null
            timePickerInitial = null
        })
    }
    if (showRationale && Build.VERSION.SDK_INT >= 33) {
        AlertDialog(
            onDismissRequest = { showRationale = false },
            title = { Text("Enable notifications?", fontFamily = Hand, fontSize = 18.sp, color = Ink) },
            text = { Text("Rescheduled reminders need notifications to play your voice. Please allow.", fontFamily = Hand, fontSize = 14.sp, color = Muted) },
            confirmButton = {
                Row {
                    if (!isPermanentlyDenied) TextButton(onClick = { showRationale = false; notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Allow", fontFamily = HandBold, color = Coral) }
                    TextButton(onClick = {
                        showRationale = false
                        context.startActivity(android.content.Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                    }) { Text("Settings", fontFamily = Hand, color = Ink) }
                }
            },
            dismissButton = { TextButton(onClick = { showRationale = false }) { Text("Later", fontFamily = Hand, color = Muted) } },
            containerColor = Paper,
            titleContentColor = Ink,
            textContentColor = Ink
        )
    }
    PageFrame(scrollable = false) {
        Header("Message Options", back, trailing = { IconButton({ delete(item) }) { Icon(Icons.Default.DeleteOutline, "Delete", tint = Color(0xFFC8524B)) } })
        Spacer(Modifier.height(12.dp)); Text(title, fontFamily = Hand, fontSize = 22.sp, modifier = Modifier.align(Alignment.CenterHorizontally)); Text(formatDate(item.scheduledAt), fontSize = 13.sp, color = Muted, modifier = Modifier.align(Alignment.CenterHorizontally)); Spacer(Modifier.height(12.dp)); Playback(item.audioPath, item.durationMs)
        Spacer(Modifier.height(14.dp)); OutlinedTextField(title, { title = it.take(50); error = null }, Modifier.fillMaxWidth(), textStyle = TextStyle(fontFamily = Hand, fontSize = 17.sp), singleLine = true, label = { Text("edit title", fontFamily = Hand, color = Muted) }, isError = error != null && title.trim().isEmpty())
        Spacer(Modifier.height(14.dp)); Text("reschedule", fontFamily = Hand, fontSize = 17.sp, color = Ink)
        DateChoice("Today", isSameDay(newScheduled, System.currentTimeMillis())) { timePickerInitial = Calendar.getInstance().apply { timeInMillis = System.currentTimeMillis(); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis }
        DateChoice("Tomorrow", isSameDay(newScheduled, System.currentTimeMillis() + 86_400_000)) { timePickerInitial = Calendar.getInstance().apply { timeInMillis = System.currentTimeMillis() + 86_400_000; set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis }
        DateChoice("Pick date & time", !isSameDay(newScheduled, System.currentTimeMillis()) && !isSameDay(newScheduled, System.currentTimeMillis() + 86_400_000)) { showDatePickerForCustom() }
        if (newScheduled != item.scheduledAt) Text("new time: ${formatDate(newScheduled)}", fontFamily = Hand, fontSize = 12.sp, color = Sage, modifier = Modifier.padding(top = 4.dp))
        if (error != null) Text(error!!, fontFamily = Hand, fontSize = 13.sp, color = Color(0xFFC8524B), modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(10.dp))
        TextButton({
            if (title.trim().isEmpty()) { error = "Please add a title"; return@TextButton }
            if (newScheduled <= System.currentTimeMillis()) { error = "Can't reschedule to the past — pick a future time"; return@TextButton }
            saving = true
            scope.launch {
                val isTimeChanged = newScheduled != item.scheduledAt
                if (isTimeChanged) {
                    val conflict = withContext(Dispatchers.IO) { AppContainer.repository.hasConflictExcluding(newScheduled, item.id) }
                    if (conflict) { error = "Another message is already at this time — pick a different time"; saving = false; return@launch }
                }
                val newTitle = title.trim().ifBlank { item.title }
                val updated = item.copy(title = newTitle, scheduledAt = newScheduled)
                withContext(Dispatchers.IO) { AppContainer.repository.reschedule(updated, newTitle, newScheduled) }
                if (isTimeChanged) {
                    AppContainer.scheduler.cancel(item.id)
                    AppContainer.scheduler.schedule(updated.copy(status = "UPCOMING"))
                } else {
                    withContext(Dispatchers.IO) { AppContainer.repository.update(updated, newTitle, newScheduled) }
                }
                changed(updated.copy(scheduledAt = newScheduled, title = newTitle, status = "UPCOMING"))
                if (isTimeChanged && Build.VERSION.SDK_INT >= 33 && androidx.core.content.ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                saving = false
            }
        }, Modifier.fillMaxWidth(), enabled = !saving) { Text(if (saving) "saving..." else "save changes", fontFamily = Hand, fontSize = 16.sp, color = Ink) }
        TextButton({ delete(item) }, Modifier.fillMaxWidth()) { Text("delete message", fontFamily = Hand, fontSize = 16.sp, color = Color(0xFFC8524B)) }
    }
}

@Composable
private fun SettingsPage(back: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("say_it_later", android.content.Context.MODE_PRIVATE) }
    var quality by remember { mutableStateOf(prefs.getString("recording_quality", "Standard") ?: "Standard") }
    var maxMinutes by remember { mutableStateOf(prefs.getInt("max_recording_minutes", 5).toString()) }
    var vibrateEnabled by remember { mutableStateOf(prefs.getBoolean("vibrate_enabled", true)) }
    val micState = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    val notificationState = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    PageFrame(scrollable = false) {
        Header("Settings", back)
        Text("permissions", fontFamily = Hand, fontSize = 21.sp)
        SettingLine("Microphone", if (micState) "allowed" else "open app permissions") { context.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:${context.packageName}"))) }
        SettingLine("Notifications", if (notificationState) "allowed" else "open app permissions") { context.startActivity(android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS, android.net.Uri.parse("package:${context.packageName}"))) }
        SettingLine("Vibrate on notification", if (vibrateEnabled) "on" else "off") {
            vibrateEnabled = !vibrateEnabled
            prefs.edit().putBoolean("vibrate_enabled", vibrateEnabled).apply()
            if (Build.VERSION.SDK_INT >= 26) {
                val nm = context.getSystemService(android.app.NotificationManager::class.java)
                val channelId = if (vibrateEnabled) "active_voice_reminder_v5" else "active_voice_reminder_v5_silent"
                val importance = if (vibrateEnabled) android.app.NotificationManager.IMPORTANCE_HIGH else android.app.NotificationManager.IMPORTANCE_DEFAULT
                nm.createNotificationChannel(android.app.NotificationChannel(channelId, "Voice reminders", importance).apply {
                    setSound(null, null)
                    enableVibration(vibrateEnabled)
                    vibrationPattern = if (vibrateEnabled) longArrayOf(0, 300, 200, 300) else longArrayOf(0)
                    enableLights(false)
                    description = "Say It Later voice reminders"
                })
                android.util.Log.d("VIBRATE", "toggled to $vibrateEnabled, recreated $channelId vibrate=${nm.getNotificationChannel(channelId)?.shouldVibrate()} importance=${nm.getNotificationChannel(channelId)?.importance}")
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("recording", fontFamily = Hand, fontSize = 21.sp)
        SettingLine("Quality", "$quality · AAC") {
            quality = if (quality == "Standard") "High" else "Standard"
            prefs.edit().putString("recording_quality", quality).apply()
        }
        SettingLine("Maximum length", "$maxMinutes minutes") {
            maxMinutes = when (maxMinutes) { "1" -> "5"; "5" -> "15"; else -> "1" }
            prefs.edit().putInt("max_recording_minutes", maxMinutes.toInt()).apply()
        }
        SettingLine("Saved recordings", "Music / Say It Later")
        Spacer(Modifier.height(14.dp))
        Text("Say It Later", fontFamily = HandBold, fontSize = 24.sp)
        Text("notify yourself with your own sound", fontFamily = Hand, fontSize = 14.sp, color = Muted)
        Text("No account. No cloud. No uploads.", fontSize = 13.sp, color = Muted, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable private fun SettingLine(label: String, value: String, onClick: (() -> Unit)? = null) { val rowModifier = if (onClick == null) Modifier else Modifier.clickable(onClick = onClick); Row(rowModifier.fillMaxWidth().padding(vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) { Text(label, fontFamily = Hand, fontSize = 17.sp, modifier = Modifier.weight(1f)); Text(value, fontSize = 12.sp, color = Muted) } }

private fun chooseTime(base: Long, keepTime: Boolean): Long = Calendar.getInstance().apply { timeInMillis = base; if (!keepTime) { set(Calendar.HOUR_OF_DAY, 20); set(Calendar.MINUTE, 30) }; set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
private fun isSameDay(a: Long, b: Long): Boolean = DateUtils.isToday(a) && DateUtils.isToday(b) || startOfDay(a) == startOfDay(b)
private fun startOfDay(time: Long) = Calendar.getInstance().apply { timeInMillis = time; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
private fun formatDate(time: Long) = SimpleDateFormat("EEE · h:mm a", Locale.getDefault()).format(Date(time))
private fun formatDuration(ms: Long) = "%02d:%02d".format(Locale.US, ms / 60000, ms / 1000 % 60)
