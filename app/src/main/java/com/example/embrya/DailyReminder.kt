package com.example.embrya

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import com.example.embrya.util.DateUtils
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import java.util.Calendar

private const val CHANNEL = "routine"

private fun Context.alarmToken(id: Long, flag: Int): PendingIntent? =
    PendingIntent.getBroadcast(this, 0, Intent(this, DailyReminder::class.java)
        .setAction("routine.$id").putExtra("user", id), PendingIntent.FLAG_IMMUTABLE or flag)

@Composable
fun ReminderToggle(id: Long) {
    val context = LocalContext.current
    var active by remember(id) { mutableStateOf(context.alarmToken(id, PendingIntent.FLAG_NO_CREATE) != null) }
    val manager = context.getSystemService(AlarmManager::class.java)
    fun enable() {
        val morning = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DATE, 1)
        }
        manager.setInexactRepeating(AlarmManager.RTC_WAKEUP, morning.timeInMillis,
            AlarmManager.INTERVAL_DAY, requireNotNull(context.alarmToken(id, PendingIntent.FLAG_UPDATE_CURRENT)))
        active = true
    }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) enable() else Toast.makeText(context, "Izin notifikasi belum diberikan.", Toast.LENGTH_SHORT).show()
    }
    TextButton(onClick = {
        if (active) {
            context.alarmToken(id, PendingIntent.FLAG_NO_CREATE)?.let {
                manager.cancel(it)
                it.cancel()
            }
            active = false
        } else if (Build.VERSION.SDK_INT >= 33) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
        else enable()
    }) { Text(if (active) "Matikan pengingat pagi" else "Aktifkan pengingat tiap pagi") }
}

class DailyReminder : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("user", -1)
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = (context.applicationContext as EmbryaApplication).container
                if (app.sessionManager.currentUserIdFlow.first() != id ||
                    app.dao.getSupplementLog(id, DateUtils.todayEpochDay())?.sudahDiminum == true) return@launch
                val manager = context.getSystemService(NotificationManager::class.java)
                if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
                    NotificationChannel(CHANNEL, "Pengingat harian", NotificationManager.IMPORTANCE_DEFAULT))
                if (Build.VERSION.SDK_INT >= 33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) return@launch
                val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE)
                manager.notify(1, NotificationCompat.Builder(context, CHANNEL)
                    .setSmallIcon(android.R.drawable.ic_popup_reminder).setContentTitle("Embrya")
                    .setContentText("Buka beranda untuk memeriksa catatan hari ini.")
                    .setContentIntent(open).setAutoCancel(true).build())
            } catch (e: Exception) {
                android.util.Log.w("DailyReminder", "Pengingat tidak tersedia", e)
            } finally {
                pending.finish()
            }
        }
    }
}
