package com.hafid.callreminder

import android.app.NotificationManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class CallActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var ring: Ringtone? = null
    private var vib: Vibrator? = null
    private lateinit var tts: TextToSpeech
    private var text = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        setContentView(R.layout.activity_call)

        text = intent.getStringExtra("text") ?: "You have a reminder."
        val id = intent.getIntExtra("id", 1)
        getSystemService(NotificationManager::class.java).cancel(id)
        tts = TextToSpeech(this, this)

        ring = RingtoneManager.getRingtone(this,
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE))
        ring?.isLooping = true
        ring?.play()
        vib = getSystemService(Vibrator::class.java)
        vib?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 1000, 1000), 0))

        val status = findViewById<TextView>(R.id.txtStatus)

        findViewById<Button>(R.id.btnAnswer).setOnClickListener {
            stopRinging()
            status.text = "00:00 • Connected"
            it.isEnabled = false
            findViewById<Button>(R.id.btnDecline).text = "Hang up"
            speak()
        }
        findViewById<Button>(R.id.btnDecline).setOnClickListener {
            stopRinging(); tts.stop(); finish()
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts.language = Locale.ENGLISH   // change to Locale.FRENCH if you prefer
            tts.setSpeechRate(0.95f)
            tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(id: String?) {}
                override fun onError(id: String?) {}
                override fun onDone(id: String?) { if (id == "end") runOnUiThread { finish() } }
            })
        }
    }

    private fun speak() {
        val msg = "Hello Hafid. This is your reminder. $text"
        tts.speak(msg, TextToSpeech.QUEUE_FLUSH, null, "first")
        tts.playSilentUtterance(800, TextToSpeech.QUEUE_ADD, "pause")
        tts.speak("I repeat. $text. Goodbye.", TextToSpeech.QUEUE_ADD, null, "end")
    }

    private fun stopRinging() { ring?.stop(); vib?.cancel() }

    override fun onDestroy() {
        stopRinging(); tts.shutdown(); super.onDestroy()
    }
}
