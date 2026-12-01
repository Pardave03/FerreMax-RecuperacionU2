package pe.edu.upeu.clinicamobil

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import pe.edu.upeu.clinicamobil.presentation.despacho.DespachoScreen

/**
 * Actividad principal de la aplicación Android.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DespachoScreen()
        }
    }
}
