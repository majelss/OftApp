package com.example.oftapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.oftapp.data.local.OftAppNotificationHelper
import com.example.oftapp.navigation.AppNavigation
import com.example.oftapp.ui.theme.AccessibilityPreferences
import com.example.oftapp.ui.theme.OftAppTheme

class MainActivity : FragmentActivity() {

    private var pendingExamenDetalleId by mutableStateOf<String?>(null)

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        AccessibilityPreferences.cargar(this)
        OftAppNotificationHelper.crearCanal(this)
        solicitarPermisoNotificacionesSiAplica()
        procesarIntentNotificacion(intent)

        setContent {
            OftAppTheme {
                AppNavigation(
                    pendingExamenDetalleId = pendingExamenDetalleId,
                    onConsumePendingDetalle = { pendingExamenDetalleId = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarIntentNotificacion(intent)
    }

    private fun procesarIntentNotificacion(intent: Intent?) {
        if (intent?.getBooleanExtra(OftAppNotificationHelper.EXTRA_NAVIGATE_DETALLE, false) == true) {
            pendingExamenDetalleId = intent.getStringExtra(OftAppNotificationHelper.EXTRA_EXAMEN_ID)
                ?: "EXAM-2026-001"
            intent.removeExtra(OftAppNotificationHelper.EXTRA_NAVIGATE_DETALLE)
        }
    }

    private fun solicitarPermisoNotificacionesSiAplica() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
