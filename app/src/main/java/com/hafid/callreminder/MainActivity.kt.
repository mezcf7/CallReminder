package com.hafid.callreminder

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.speech.RecognizerIntent
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var txt: EditText
    private var hour = 10
    private var minute = 0

    private val speech = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val words = r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        if (!words.isNullOrEmpty()) txt.setText(words[0])
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        txt = findViewById(R.id.txtReminder)

        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        AlarmReceiver.createChannel(this)

        findViewById<Button>(R.id.btnSpeak).setOnClickListener {
            val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Say your reminder")
            speech.launch(i)
        }

        val btnTime = findViewById<Button>(R.id.btnTime)
        btnTime.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                hour = h; minute = m
                btnTime.text = String.format("Time: %02d:%02d", h, m)
            }, hour, minute, true).show()
        }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val c = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute); set(Calendar.SECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }
            schedule(c.timeInMillis)
        }

        findViewById<Button>(R.id.btnTest).setOnClickListener {
            schedule(System.currentTimeMillis() + 10_000)
        }
    }

    private fun schedule(at: Long) {
        val text = txt.text.toString().ifBlank { "You have a reminder." }
        val am = getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= 31 && !am.canScheduleExactAlarms()) {
            startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
            return
        }
        val id = (at / 1000).toInt()
        val i = Intent(this, AlarmReceiver::class.java).putExtra("text", text).putExtra("id", id)
        val pi = PendingIntent.getBroadcast(this, id, i,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        Toast.makeText(this, "Call scheduled", Toast.LENGTH_SHORT).show()
    }
}
