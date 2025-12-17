package id.antasari.p8_multimedia_230104040117.ui

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AudioRecorder : Screen("audio_recorder")
    object CameraGallery : Screen("camera_gallery")

    // Rute yang butuh kirim data (Path File)
    object AudioPlayer : Screen("audio_player/{audioPath}") {
        fun passPath(encodedPath: String) = "audio_player/$encodedPath"
    }

    object VideoPlayer : Screen("video_player/{videoPath}") {
        fun passPath(encodedPath: String) = "video_player/$encodedPath"
    }
}