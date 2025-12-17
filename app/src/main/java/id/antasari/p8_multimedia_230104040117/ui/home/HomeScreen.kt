package id.antasari.p8_multimedia_230104040117.ui.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.antasari.p8_multimedia_230104040117.R // Pastikan R ini import dari package kamu
import id.antasari.p8_multimedia_230104040117.ui.Screen
import id.antasari.p8_multimedia_230104040117.ui.theme.SoftPinkPrimary
import id.antasari.p8_multimedia_230104040117.ui.theme.SoftPinkDark
import id.antasari.p8_multimedia_230104040117.ui.theme.CreamBackground
import id.antasari.p8_multimedia_230104040117.ui.theme.SurfaceWhite

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    // Agar layar bisa di-scroll kalau HP dimiringkan (Landscape) [cite: 1282]
    val scrollState = rememberScrollState()

    // Gradasi background header: Pink lembut ke agak gelap
    val gradient = Brush.verticalGradient(
        listOf(SoftPinkPrimary, SoftPinkDark)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground) // Background utama Cream
            .verticalScroll(scrollState) // Aktifkan scroll [cite: 1291]
    ) {
        // --- HEADER AREA ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp) // Header agak tinggi buat background
                .background(gradient),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(32.dp))

                // LOGO AITHREEY (Bulat) [cite: 1307]
                Image(
                    painter = painterResource(id = R.drawable.logo_aithreey), // Ganti nama file sesuai yang kamu punya
                    contentDescription = "Logo Aithreey",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color.White) // Kasih border putih dikit biar rapi
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Judul Aplikasi
                Text(
                    text = "Aithreey Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "Multimedia Playground",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        // --- CONTENT AREA (Cards) ---
        Column(
            modifier = Modifier
                .padding(horizontal = 20.dp)
                .offset(y = (-40).dp) // Efek kartu naik ke atas header (Overlap)
        ) {

            // 1. HERO CARD (Gambar Besar) [cite: 1325]
            HeroCard()

            Spacer(modifier = Modifier.height(16.dp))

            // 2. MENU GRID (Tombol-tombol) [cite: 1334]
            // Baris 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MenuCard(
                    icon = Icons.Default.Mic,
                    title = "Rekam Suara",
                    color = Color(0xFFFFC8DD), // Pink pastel
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.AudioRecorder.route) } // Navigasi ke Recorder [cite: 1350]
                )
                MenuCard(
                    icon = Icons.Default.PlayArrow,
                    title = "Putar Audio",
                    color = Color(0xFFBDE0FE), // Biru pastel
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.AudioPlayer.route) } // Navigasi ke Audio Player
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Baris 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MenuCard(
                    icon = Icons.Default.Videocam,
                    title = "Putar Video",
                    color = Color(0xFFD8E2DC), // Abu-hijau soft
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.VideoPlayer.route) } // Navigasi ke Video Player
                )
                MenuCard(
                    icon = Icons.Default.CameraAlt,
                    title = "Kamera & Galeri",
                    color = Color(0xFFFFE5D9), // Peach soft
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigate(Screen.CameraGallery.route) } // Navigasi ke Camera
                )
            }
        }

        // --- FOOTER ---
        // Penanda hak cipta biar kelihatan profesional [cite: 1377]
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Crafted with ❤️ by Aisyah Safitri",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
            Text(
                text = "NIM: 230104040117",
                style = MaterialTheme.typography.labelSmall,
                color = Color.LightGray
            )
        }
    }
}

// Komponen Kartu Besar (Hero) [cite: 1404]
@Composable
fun HeroCard() {
    Card(
        shape = RoundedCornerShape(24.dp), // Sudut lebih tumpul biar soft
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Box {
            Image(
                painter = painterResource(id = R.drawable.hero_knitting), // Ganti nama file sesuai banner kamu
                contentDescription = "Hero Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Overlay gelap dikit biar teks terbaca kalau ada
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f))
            )
        }
    }
}

// Komponen Tombol Menu [cite: 1422]
@Composable
fun MenuCard(
    icon: ImageVector,
    title: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .height(140.dp)
            .then(modifier)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Lingkaran background icon warna-warni pastel
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.DarkGray,
                    modifier = Modifier.size(28.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = Color.DarkGray
            )
        }
    }
}