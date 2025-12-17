package id.antasari.p8_multimedia_230104040117.ui.player

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import id.antasari.p8_multimedia_230104040117.ui.theme.*
import id.antasari.p8_multimedia_230104040117.util.FileManagerUtility
import kotlinx.coroutines.delay
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioPlayerScreen(onBack: () -> Unit, audioPath: String?) {
    val context = LocalContext.current

    // 1. Ambil semua daftar lagu untuk Playlist
    val playlist = remember { FileManagerUtility.getAllAudioFiles(context) }

    // 2. State lagu yang sedang diputar (Default: yang dikirim dari layar sebelumnya)
    var currentFile by remember {
        mutableStateOf(if (audioPath != null) File(audioPath) else playlist.firstOrNull())
    }

    // Setup Player
    val player = remember { ExoPlayer.Builder(context).build() }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableStateOf(0L) }
    var totalDuration by remember { mutableStateOf(0L) }

    // Efek: Ganti lagu saat currentFile berubah
    LaunchedEffect(currentFile) {
        currentFile?.let { file ->
            if (file.exists()) {
                val mediaItem = MediaItem.fromUri(Uri.fromFile(file))
                player.setMediaItem(mediaItem)
                player.prepare()
                player.play()
                isPlaying = true
            }
        }
    }

    // Efek: Update Slider
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPosition = player.currentPosition
            if (player.duration > 0) totalDuration = player.duration
            delay(500)
        }
    }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Aithreey Music", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = CreamBackground)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(CreamBackground),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // --- BAGIAN ATAS: PLAYER ---
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(20.dp)
            ) {
                // Album Art
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(180.dp)
                        .shadow(10.dp, RoundedCornerShape(20.dp))
                        .clip(RoundedCornerShape(20.dp))
                        .background(SoftPinkPrimary)
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(80.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Judul Lagu
                Text(
                    text = currentFile?.name ?: "Pilih Lagu",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextBlack,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Slider & Waktu
                Slider(
                    value = currentPosition.toFloat(),
                    onValueChange = { player.seekTo(it.toLong()); currentPosition = it.toLong() },
                    valueRange = 0f..(totalDuration.coerceAtLeast(1L).toFloat()),
                    colors = SliderDefaults.colors(thumbColor = SoftPinkDark, activeTrackColor = SoftPinkPrimary)
                )

                // Kontrol Play/Pause
                IconButton(
                    onClick = {
                        if (player.isPlaying) { player.pause(); isPlaying = false }
                        else { player.play(); isPlaying = true }
                    },
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(SoftPinkDark)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White
                    )
                }
            }

            Divider(color = Color.LightGray.copy(alpha = 0.5f))

            // --- BAGIAN BAWAH: PLAYLIST ---
            Text(
                text = "Playlist Kamu 🎵",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                color = Color.Gray
            )

            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(bottom = 20.dp)
            ) {
                items(playlist) { audioFile ->
                    val isSelected = audioFile == currentFile

                    // Item List Lagu
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { currentFile = audioFile } // Ganti lagu saat diklik
                            .background(if (isSelected) SoftPinkPrimary.copy(alpha = 0.2f) else Color.Transparent)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Icon kecil kiri
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) SoftPinkPrimary else Color.LightGray.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected && isPlaying) Icons.Default.MusicNote else Icons.Default.Audiotrack,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else Color.Gray
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        // Nama File
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = audioFile.name,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) SoftPinkDark else TextBlack
                            )
                        }

                        // Icon Play kecil kanan (hanya kalau sedang dipilih)
                        if (isSelected && isPlaying) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = SoftPinkPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}