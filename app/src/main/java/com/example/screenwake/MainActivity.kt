package com.example.screenwake

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import android.app.NotificationChannel
import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val picker = findViewById<TimePicker>(R.id.timePicker)
        picker.setIs24HourView(true)
        val status = findViewById<TextView>(R.id.statusText)
        val button = findViewById<Button>(R.id.setButton)

        button.setOnClickListener {
            val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                !alarmManager.canScheduleExactAlarms()
            ) {
                Toast.makeText(this, "アラームの許可をしてください", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                return@setOnClickListener
            }

            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, picker.hour)
                set(Calendar.MINUTE, picker.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(now)) add(Calendar.DAY_OF_YEAR, 1)
            }

            val intent = Intent(this, WakeReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val info = AlarmManager.AlarmClockInfo(target.timeInMillis, pending)
            alarmManager.setAlarmClock(info, pending)

            val text = "%02d:%02d に画面をつけます".format(picker.hour, picker.minute)
            status.text = text
            showOngoingNotification(text)
            Toast.makeText(this, text, Toast.LENGTH_LONG).show()
        }
    }

    private fun showOngoingNotification(text: String) {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            "screen_wake", "ScreenWake", NotificationManager.IMPORTANCE_LOW
        )
        manager.createNotificationChannel(channel)
        val open = PendingIntent.getActivity(
            this, 1, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, "screen_wake")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("ScreenWake")
            .setContentText(text)
            .setOngoing(true)
            .setContentIntent(open)
            .build()
        manager.notify(1, notification)
    }
}
