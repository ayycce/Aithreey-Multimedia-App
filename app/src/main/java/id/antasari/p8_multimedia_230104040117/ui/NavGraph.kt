package id.antasari.p8_multimedia_230104040117.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
// Import screen yang baru kita buat tadi
import id.antasari.p8_multimedia_230104040117.ui.home.HomeScreen
import id.antasari.p8_multimedia_230104040117.ui.recorder.AudioRecorderScreen
import id.antasari.p8_multimedia_230104040117.ui.player.AudioPlayerScreen
import id.antasari.p8_multimedia_230104040117.ui.video.VideoPlayerScreen
import id.antasari.p8_multimedia_230104040117.ui.gallery.CameraGalleryScreen

@Composable
fun AppNavHost(startDestination: String = Screen.Home.route) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {

        // 1. Home
        composable(Screen.Home.route) {
            HomeScreen(onNavigate = { route -> navController.navigate(route) })
        }

        // 2. Audio Recorder
        composable(Screen.AudioRecorder.route) {
            AudioRecorderScreen(
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        // 3. Audio Player (Menerima path file)
        composable(
            route = Screen.AudioPlayer.route,
            arguments = listOf(navArgument("audioPath") { type = NavType.StringType })
        ) { backStackEntry ->
            val path = backStackEntry.arguments?.getString("audioPath")
            AudioPlayerScreen(onBack = { navController.popBackStack() }, audioPath = path)
        }

        // 4. Video Player (Menerima path file)
        composable(
            route = Screen.VideoPlayer.route,
            arguments = listOf(navArgument("videoPath") { type = NavType.StringType })
        ) { backStackEntry ->
            val path = backStackEntry.arguments?.getString("videoPath")
            VideoPlayerScreen(onBack = { navController.popBackStack() }, videoPath = path)
        }

        // 5. Camera & Gallery
        composable(Screen.CameraGallery.route) {
            CameraGalleryScreen(
                onBack = { navController.popBackStack() },
                onNavigate = { route -> navController.navigate(route) }
            )
        }
    }
}