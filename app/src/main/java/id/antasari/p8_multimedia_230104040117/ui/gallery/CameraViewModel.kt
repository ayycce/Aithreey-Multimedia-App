package id.antasari.p8_multimedia_230104040117.ui.gallery

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class CameraViewModel : ViewModel() {
    // Ini tempat penyimpanan foto yang "KEBAL" rotasi layar
    var selectedBitmap by mutableStateOf<Bitmap?>(null)
        private set // Cuma boleh diubah lewat fungsi di bawah

    fun onBitmapSelected(bitmap: Bitmap?) {
        selectedBitmap = bitmap
    }
}