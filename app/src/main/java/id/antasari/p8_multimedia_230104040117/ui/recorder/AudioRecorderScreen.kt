package id.antasari.p8_multimedia_230104040117.ui.recorder

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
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
import androidx.core.app.ActivityCompat
import id.antasari.p8_multimedia_230104040117.ui.Screen
import id.antasari.p8_multimedia_230104040117.util.AudioFileData
import id.antasari.p8_multimedia_230104040117.util.FileManagerUtility
import id.antasari.p8_multimedia_230104040117.ui.theme.* // Import tema aesthetic kita
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioRecorderScreen(onBack: () -> Unit, onNavigate: (String) -> Unit) {
    val context = LocalContext.current
    val activity = context as Activity

    // State untuk rekaman
    var isRecording by remember { mutableStateOf(false) }
    var recorder: MediaRecorder? by remember { mutableStateOf(null) }
    var audioFiles by remember { mutableStateOf(loadAudioFiles(context)) }

    // Cek Izin Microphone saat layar dibuka
    LaunchedEffect(Unit) {
        if (ActivityCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(activity, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        }
    }

    // Fungsi Mulai Rekam
    fun startRecording() {
        val fileName = "audio_${System.currentTimeMillis()}.mp4"
        val file = File(context.filesDir, fileName)

        // Setup MediaRecorder
        val newRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }

        try {
            newRecorder.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = newRecorder
            isRecording = true
        } catch (e: Exception) {
            Log.e("Recorder", "Gagal rekam: ${e.message}")
        }
    }

    // Fungsi Stop Rekam
    fun stopRecording() {
        try {
            recorder?.stop()
            recorder?.release()
        } catch (e: Exception) {
            Log.e("Recorder", "Stop error: ${e.message}")
        }
        recorder = null
        isRecording = false
        // Update list file
        audioFiles = loadAudioFiles(context)
    }

    // --- UI PEREKAM ---
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Studio Rekaman", style = MaterialTheme.typography.titleMedium) },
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
                .background(CreamBackground)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))

            // Status Teks
            Text(
                text = if (isRecording) "Sedang Merekam..." else "Siap Merekam Ide?",
                style = MaterialTheme.typography.headlineSmall,
                color = if (isRecording) SoftPinkDark else Color.Gray,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(30.dp))

            // TOMBOL REKAM BESAR (Mic)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(160.dp)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .background(if (isRecording) Color(0xFFFF6B6B) else SoftPinkPrimary) // Merah kalau rekam
                    .clickable {
                        if (isRecording) stopRecording() else startRecording()
                    }
            ) {
                Icon(
                    imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                    contentDescription = "Record",
                    tint = Color.White,
                    modifier = Modifier.size(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isRecording) "Ketuk untuk Stop" else "Ketuk untuk Mulai",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(40.dp))
            Divider(color = Color.LightGray.copy(alpha = 0.3f), thickness = 1.dp)

            // DAFTAR REKAMAN
            Text(
                text = "Hasil Rekaman Kamu",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Start
            )

            // Loop daftar file
            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                if (audioFiles.isEmpty()) {
                    Text("Belum ada rekaman nih, yuk coba rekam!", color = Color.Gray)
                }

                audioFiles.forEach { audioData ->
                    RecordItemCard(
                        data = audioData,
                        onPlay = {
                            // Kirim path file ke Player Screen
                            val encodedPath = Uri.encode(audioData.file.absolutePath)
                            onNavigate(Screen.AudioPlayer.passPath(encodedPath))
                        },
                        onDelete = {
                            FileManagerUtility.deleteFile(audioData.file)
                            audioFiles = loadAudioFiles(context) // Refresh list
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
            Spacer(modifier = Modifier.height(50.dp))
        }
    }
}

// Komponen Kartu File Rekaman
@Composable
fun RecordItemCard(data: AudioFileData, onPlay: () -> Unit, onDelete: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onPlay() }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Icon Play Kecil
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(SoftPinkPrimary.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = SoftPinkDark)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(text = data.file.name, fontWeight = FontWeight.SemiBold, color = TextBlack)
                    Text(
                        text = "${FileManagerUtility.formatDuration(data.durationMs)} • ${data.sizeText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray
                    )
                }
            }
            // Tombol Hapus
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.LightGray)
            }
        }
    }
}

// Helper untuk load file biar kode di atas gak kepanjangan
fun loadAudioFiles(context: Context): List<AudioFileData> {
    return FileManagerUtility.getAllAudioFiles(context).map { file ->
        AudioFileData(
            file = file,
            durationMs = FileManagerUtility.getAudioDuration(context, file),
            sizeText = FileManagerUtility.formatFileSize(file.length())
        )
    }
}