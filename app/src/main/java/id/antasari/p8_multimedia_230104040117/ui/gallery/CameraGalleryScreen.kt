package id.antasari.p8_multimedia_230104040117.ui.gallery

import android.Manifest
import android.app.Activity
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.SaveAlt
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel // Import PENTING untuk ViewModel
import id.antasari.p8_multimedia_230104040117.ui.theme.*
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraGalleryScreen(
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
    // Kita suntikkan ViewModel di sini
    viewModel: CameraViewModel = viewModel()
) {
    val context = LocalContext.current

    // PENTING: Ambil gambar dari ViewModel (bukan remember biasa)
    // Supaya saat rotasi layar, gambarnya tetap tersimpan
    val selectedBitmap = viewModel.selectedBitmap

    // State untuk gesture (Zoom/Pan) tetap pakai remember lokal
    // (Gapapa reset kalau rotasi, tinggal zoom ulang)
    var scale by remember { mutableStateOf(1f) }
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    // --- LAUNCHER ---

    // 1. Launcher Kamera (Ambil Foto)
    val takePhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            // SIMPAN KE VIEWMODEL
            viewModel.onBitmapSelected(bitmap)
            // Reset zoom
            scale = 1f; offsetX = 0f; offsetY = 0f
        }
    }

    // 2. Launcher Video (Rekam Video & Copy ke Internal)
    val recordVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val videoUri = result.data?.data
            if (videoUri != null) {
                copyVideoToInternal(context, videoUri)
                Toast.makeText(context, "Video berhasil disimpan! 🎬", Toast.LENGTH_LONG).show()
            }
        }
    }

    // 3. Launcher Izin Kamera
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            takePhotoLauncher.launch()
        } else {
            Toast.makeText(context, "Izin kamera ditolak 😢", Toast.LENGTH_SHORT).show()
        }
    }

    // 4. Launcher Galeri
    val pickMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            // SIMPAN KE VIEWMODEL
            viewModel.onBitmapSelected(bitmap)
            scale = 1f; offsetX = 0f; offsetY = 0f
        }
    }

    // --- UI ---
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Studio Foto & Video", style = MaterialTheme.typography.titleMedium) },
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
            Spacer(modifier = Modifier.height(20.dp))

            // --- MENU PILIHAN ---
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // TOMBOL FOTO
                OptionCard(
                    icon = Icons.Default.CameraAlt,
                    label = "Foto",
                    color = SoftPinkPrimary,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val permissionCheckResult = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                        if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
                            takePhotoLauncher.launch()
                        } else {
                            permissionLauncher.launch(Manifest.permission.CAMERA)
                        }
                    }
                )
                // TOMBOL GALERI
                OptionCard(
                    icon = Icons.Default.AddPhotoAlternate,
                    label = "Galeri",
                    color = Color(0xFFA8D5BA),
                    modifier = Modifier.weight(1f),
                    onClick = { pickMediaLauncher.launch("image/*") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- PREVIEW AREA (Menggunakan selectedBitmap dari ViewModel) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .padding(horizontal = 20.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White)
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale = (scale * zoom).coerceIn(1f, 4f)
                            val maxTranslateX = (scale - 1) * 300
                            val maxTranslateY = (scale - 1) * 300
                            offsetX = (offsetX + pan.x).coerceIn(-maxTranslateX, maxTranslateX)
                            offsetY = (offsetY + pan.y).coerceIn(-maxTranslateY, maxTranslateY)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (selectedBitmap != null) {
                    Image(
                        bitmap = selectedBitmap.asImageBitmap(),
                        contentDescription = "Preview",
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offsetX,
                                translationY = offsetY
                            ),
                        contentScale = ContentScale.Fit
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = Color.LightGray, modifier = Modifier.size(60.dp))
                        Text("Belum ada foto dipilih", color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // --- TOMBOL SIMPAN FOTO ---
            if (selectedBitmap != null) {
                Button(
                    onClick = { saveImageToGallery(context, selectedBitmap) },
                    colors = ButtonDefaults.buttonColors(containerColor = SoftPinkDark),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
                ) {
                    Icon(Icons.Default.SaveAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Simpan ke Galeri HP")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // --- TOMBOL REKAM VIDEO ---
            OutlinedButton(
                onClick = {
                    val permissionCheckResult = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                    if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
                        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
                        recordVideoLauncher.launch(intent)
                    } else {
                        permissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)
            ) {
                Icon(Icons.Default.Videocam, contentDescription = null, tint = SoftPinkDark)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Rekam Video Baru", color = SoftPinkDark)
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }
}

// --- HELPERS (Sama seperti sebelumnya) ---

@Composable
fun OptionCard(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, color: Color, modifier: Modifier, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.2f)),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier.height(80.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null, tint = color.copy(alpha = 1f))
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color.DarkGray, fontWeight = FontWeight.Bold)
        }
    }
}

fun saveImageToGallery(context: Context, bitmap: Bitmap) {
    val filename = "AITHREEY_${System.currentTimeMillis()}.jpg"
    val contentValues = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, filename)
        put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
        put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AithreeyApp")
    }
    val imageUri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
    imageUri?.let { context.contentResolver.openOutputStream(it) }?.use {
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
        Toast.makeText(context, "Foto tersimpan! 💖", Toast.LENGTH_SHORT).show()
    }
}

fun copyVideoToInternal(context: Context, uri: Uri) {
    val inputStream = context.contentResolver.openInputStream(uri)
    val fileName = "video_${System.currentTimeMillis()}.mp4"
    val file = File(context.filesDir, fileName)

    inputStream?.use { input ->
        FileOutputStream(file).use { output ->
            input.copyTo(output)
        }
    }
}