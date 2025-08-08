package com.example.alarmapp

import android.app.*
import android.content.*
import android.os.*
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.radiobutton.MaterialRadioButton
import com.google.android.material.radiogroup.MaterialRadioGroup
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var timePicker: TimePicker
    private lateinit var setAlarmButton: MaterialButton
    private lateinit var radioGroup: MaterialRadioGroup
    private lateinit var youtubeRadio: MaterialRadioButton
    private lateinit var streamRadio: MaterialRadioButton

    private var selectedType: String = "YOUTUBE"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(generateLayout())

        // Request necessary permissions for foreground service
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerForActivityResult(ActivityResultContracts.RequestPermission()) {}.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        setAlarmButton.setOnClickListener {
            val hour = timePicker.hour
            val minute = timePicker.minute

            val calendar = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (before(Calendar.getInstance())) {
                    add(Calendar.DATE, 1)
                }
            }

            val alarmType = if (youtubeRadio.isChecked) "YOUTUBE" else "RADIO"

            scheduleAlarm(calendar.timeInMillis, alarmType)
            Toast.makeText(this, "Alarm set for ${String.format("%02d:%02d", hour, minute)}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun scheduleAlarm(triggerAtMillis: Long, type: String) {
        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra("ALARM_TYPE", type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }

    // Dynamically create a simple Material Design UI
    private fun generateLayout(): LinearLayout {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "Alarm App"
            textSize = 28f
            setPadding(0, 0, 0, 32)
        }
        layout.addView(title)

        timePicker = TimePicker(this).apply {
            setIs24HourView(true)
        }
        layout.addView(timePicker)

        radioGroup = MaterialRadioGroup(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        youtubeRadio = MaterialRadioButton(this).apply {
            text = "YouTube"
            isChecked = true
        }
        streamRadio = MaterialRadioButton(this).apply {
            text = "Radio Stream"
        }
        radioGroup.addView(youtubeRadio)
        radioGroup.addView(streamRadio)
        layout.addView(radioGroup)

        setAlarmButton = MaterialButton(this).apply {
            text = "Set Alarm"
        }
        layout.addView(setAlarmButton)

        return layout
    }
}
