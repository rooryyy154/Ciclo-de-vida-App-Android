package com.example.myapplication

import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView
    private lateinit var tvCounter: TextView
    private lateinit var tvLog: TextView
    private lateinit var btnIncrement: Button
    private lateinit var btnClear: Button

    private var counter = 0
    private val logMessages = mutableListOf<String>()

    companion object {
        private const val TAG = "LifecycleApp"
        private const val KEY_COUNTER = "counter"
        private const val KEY_LOG = "log_messages"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Restaurar estado guardado
        savedInstanceState?.let {
            counter = it.getInt(KEY_COUNTER, 0)
            val savedLog = it.getStringArrayList(KEY_LOG)
            if (savedLog != null) {
                logMessages.addAll(savedLog)
            }
        }

        initViews()
        setupListeners()
        observeLifecycle()

        logEvent("onCreate - Aplicación creada")
    }

    private fun initViews() {
        tvStatus = findViewById(R.id.tvStatus)
        tvCounter = findViewById(R.id.tvCounter)
        tvLog = findViewById(R.id.tvLog)
        btnIncrement = findViewById(R.id.btnIncrement)
        btnClear = findViewById(R.id.btnClear)

        updateUI()
    }

    private fun setupListeners() {
        btnIncrement.setOnClickListener {
            counter++
            updateUI()
            logEvent("Usuario incrementó contador a $counter")
        }

        btnClear.setOnClickListener {
            logMessages.clear()
            updateUI()
            logEvent("Usuario limpió el historial")
        }
    }

    private fun observeLifecycle() {
        lifecycle.addObserver(object : LifecycleEventObserver {
            override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                when (event) {
                    Lifecycle.Event.ON_CREATE -> Log.d(TAG, "Observer: ON_CREATE")
                    Lifecycle.Event.ON_START -> Log.d(TAG, "Observer: ON_START")
                    Lifecycle.Event.ON_RESUME -> Log.d(TAG, "Observer: ON_RESUME")
                    Lifecycle.Event.ON_PAUSE -> Log.d(TAG, "Observer: ON_PAUSE")
                    Lifecycle.Event.ON_STOP -> Log.d(TAG, "Observer: ON_STOP")
                    Lifecycle.Event.ON_DESTROY -> Log.d(TAG, "Observer: ON_DESTROY")
                    else -> {}
                }
            }
        })
    }

    override fun onStart() {
        super.onStart()
        logEvent("onStart - Aplicación visible")
    }

    override fun onResume() {
        super.onResume()
        logEvent("onResume - Aplicación en primer plano")
        tvStatus.text = "Estado: Activa"
    }

    override fun onPause() {
        super.onPause()
        logEvent("onPause - Aplicación perdiendo foco")
        tvStatus.text = "Estado: En pausa"
    }

    override fun onStop() {
        super.onStop()
        logEvent("onStop - Aplicación en segundo plano")
    }

    override fun onRestart() {
        super.onRestart()
        logEvent("onRestart - Aplicación reiniciándose")
    }

    override fun onDestroy() {
        super.onDestroy()
        logEvent("onDestroy - Aplicación destruida")
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_COUNTER, counter)
        outState.putStringArrayList(KEY_LOG, ArrayList(logMessages))
        logEvent("onSaveInstanceState - Estado guardado")
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        logEvent("onRestoreInstanceState - Estado restaurado")
    }

    private fun logEvent(message: String) {
        val timestamp = System.currentTimeMillis()
        val formattedMessage = "[${android.text.format.DateFormat.format("HH:mm:ss", timestamp)}] $message"
        logMessages.add(0, formattedMessage)

        // Mantener solo los últimos 20 eventos
        if (logMessages.size > 20) {
            logMessages.removeAt(logMessages.lastIndex)
        }

        Log.d(TAG, message)
        updateUI()
    }

    private fun updateUI() {
        tvCounter.text = "Contador: $counter"
        tvLog.text = logMessages.joinToString("\n")
    }
}
