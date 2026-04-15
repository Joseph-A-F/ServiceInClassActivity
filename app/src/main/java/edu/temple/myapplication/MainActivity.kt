package edu.temple.myapplication

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private val defaultValue: Int = 10000
    private lateinit var timerTextView: TextView
    lateinit var timerBinder: TimerService.TimerBinder
    var isConnected: Boolean = false


    var serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(
            p0: ComponentName?,
            service: IBinder?
        ) {
            timerBinder = service as TimerService.TimerBinder
            timerBinder.setHandler(timerHandler)
            isConnected = true
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            isConnected = false
        }

    }

    val timerHandler = Handler(Looper.getMainLooper()) {
        timerTextView.text = it.what.toString()
        true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        timerTextView = findViewById<TextView>(R.id.textView)

        bindService(
            Intent(this, TimerService::class.java),
            serviceConnection,
            BIND_AUTO_CREATE
        )
//
//        findViewById<Button>(R.id.startButton).setOnClickListener {
//            if (isConnected) timerBinder.start(1000)
//        }
//
//        findViewById<Button>(R.id.stopButton).setOnClickListener {
//            if (isConnected) timerBinder.pause()
//        }

    }

    override fun onDestroy() {
        super.onDestroy()
        unbindService(serviceConnection)
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {

        return when (item.itemId) {
            R.id.action_start -> {
                val savedValue = timerBinder.getSavedValue() ?: -1
                val startValue = if (savedValue != -1) savedValue else
                    defaultValue
                timerBinder.start(startValue)
                true
            }

            R.id.action_stop -> {
                timerBinder.pause()
                true
            }

            else -> false
        }
    }
}