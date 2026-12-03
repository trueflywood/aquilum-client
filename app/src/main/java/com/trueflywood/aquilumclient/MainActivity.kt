package com.trueflywood.aquilumclient

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class MainActivity : AppCompatActivity() {
    private lateinit var api: AquilumApi
    private lateinit var status: TextView
    private lateinit var output: TextView
    private lateinit var query: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        api = AquilumApi(this)
        status = findViewById(R.id.status)
        output = findViewById(R.id.output)
        query = findViewById(R.id.query)

        findViewById<Button>(R.id.check).setOnClickListener { checkAquilum() }
        findViewById<Button>(R.id.listTools).setOnClickListener { runCall("list_tools") { api.listTools() } }
        findViewById<Button>(R.id.syncStatus).setOnClickListener { runCall("sync_status") { api.syncStatus() } }
        findViewById<Button>(R.id.search).setOnClickListener {
            val text = query.text?.toString()?.trim().orEmpty()
            if (text.isEmpty()) {
                output.text = "Введите запрос для search_notes"
                return@setOnClickListener
            }
            runCall("search_notes") { api.searchNotes(text) }
        }

        checkAquilum()
    }

    private fun checkAquilum() {
        val discovery = api.discover()
        status.text = discovery.detail
        output.text = if (discovery.found) {
            "Aquilum найден.\npackage=${discovery.packageName}\napi_version=${discovery.apiVersion ?: "?"}\n\nМожно вызывать list_tools / search_notes / sync_status."
        } else {
            "Aquilum не найден.\nУстановите сборку с External API (например 0.3.39) и откройте её хотя бы раз."
        }
    }

    private fun runCall(title: String, block: () -> AquilumApi.Response) {
        output.text = "Вызов $title…"
        lifecycleScope.launch {
            val response = withContext(Dispatchers.IO) { block() }
            output.text = format(title, response)
        }
    }

    private fun format(title: String, response: AquilumApi.Response): String {
        val body = when {
            response.json.isNotBlank() -> pretty(response.json)
            !response.error.isNullOrBlank() -> response.error
            else -> "(пустой ответ)"
        }
        return "$title → ok=${response.ok}\n\n$body"
    }

    private fun pretty(raw: String): String = try {
        val value = JSONObject(raw)
        value.toString(2)
    } catch (_: Exception) {
        raw
    }
}
