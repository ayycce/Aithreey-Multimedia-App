package id.antasari.p8_multimedia_230104040117.ui.video

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import id.antasari.p8_multimedia_230104040117.ui.theme.*
import id.antasari.p8_multimedia_230104040117.util.FileManagerUtility
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlayerScreen(onBack: () -> Unit, videoPath: String?) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    // State Player
    val player = remember { ExoPlayer.Builder(context).build() }
    var isPlaying by remember { mutableStateOf(true) }

    // State Zoom & Pan Video [cite: 6, 28]
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    // State List Video
    var videoFiles by remember { mutableStateOf(FileManagerUtility.getAllVideoFiles(context)) }
    var currentFile by remember { mutableStateOf(if (videoPath != null) File(videoPath) else null) }

    // Efek 1: Putar Video saat file dipilih/berubah
    LaunchedEffect(currentFile) {
        currentFile?.let { file ->
            val mediaItem = MediaItem.fromUri(Uri.fromFile(file))
            player.setMediaItem(mediaItem)
            player.prepare()
            player.play()
            isPlaying = true

            // Reset Zoom pas ganti video
            scale = 1f; offsetX = 0f; offsetY = 0f
        }
    }

    // Efek 2: Pause otomatis kalau keluar aplikasi (Lifecycle)
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                player.pause()
                isPlaying = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.release() // Wajib release biar memori ga bocor
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Bioskop Mini", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = CreamBackground)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(CreamBackground)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- AREA VIDEO (ZOOMABLE) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .background(Color.Black)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 3f)
                            offsetX += pan.x
                            offsetY += pan.y
                        }
                    }
            ) {
                // AndroidView untuk menampilkan PlayerView (ExoPlayer UI)
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            this.player = player
                            this.useController = false // Kita bikin tombol sendiri biar aesthetic
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- JUDUL & KONTROL ---
            Text(
                text = currentFile?.name ?: "Pilih video di bawah",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextBlack
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Tombol Play/Pause
            IconButton(
                onClick = {
                    if (isPlaying) { player.pause(); isPlaying = false }
                    else { player.play(); isPlaying = true }
                },
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(SoftPinkPrimary)
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(30.dp))
            Divider()

            // --- DAFTAR VIDEO LAIN ---
            Text(
                text = "Koleksi Video",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(20.dp)
            )

            if (videoFiles.isEmpty()) {
                Text("Belum ada video mp4 di folder aplikasi.", color = Color.Gray)
            } else {
                videoFiles.forEach { file ->
                    VideoItemCard(file = file, onClick = { currentFile = file })
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
fun VideoItemCard(file: File, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .height(70.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Videocam, contentDescription = null, tint = SoftPinkDark)
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = file.name, maxLines = 1, color = TextBlack)
        }
    }
}