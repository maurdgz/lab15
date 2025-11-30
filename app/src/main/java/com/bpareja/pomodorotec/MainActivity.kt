package com.bpareja.pomodorotec

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.activity.viewModels
import com.bpareja.pomodorotec.pomodoro.PomodoroScreen
import com.bpareja.pomodorotec.pomodoro.PomodoroViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: PomodoroViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.updateTimerData()

        setContent {
            PomodoroScreen(viewModel)
        }

        // Crear canal de notificación personalizado tipo GAMER
        createNotificationChannel()

        // Pedir permiso en Android 13+
        requestNotificationPermission()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val notificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // Evitar recrearlo si ya existe
            if (notificationManager.getNotificationChannel(CHANNEL_ID) != null) return

            val channelName = "Pomodoro Gamer"
            val channelDescription = "Notificaciones del temporizador Pomodoro (estilo gamer)"
            val importance = NotificationManager.IMPORTANCE_HIGH

            val channel = NotificationChannel(CHANNEL_ID, channelName, importance).apply {
                description = channelDescription

                // Color azul eléctrico estilo gamer
                lightColor = android.graphics.Color.parseColor("#00A8FF")
                enableLights(true)

                // Vibración personalizada
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 200, 150, 200)

                // Mostrar en la pantalla bloqueada
                lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            }

            notificationManager.createNotificationChannel(channel)
        }
    }


    /**
     * Permiso para enviar notificaciones en Android 13+
     */
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permission = android.Manifest.permission.POST_NOTIFICATIONS

            if (ContextCompat.checkSelfPermission(this, permission)
                != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(permission),
                    REQUEST_CODE
                )
            }
        }
    }


    companion object {
        const val CHANNEL_ID = "pomodoro_gamer_channel"
        private const val REQUEST_CODE = 1001
        const val NOTIFICATION_ID = 777   // est
    }
}
