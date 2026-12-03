package com.trueflywood.aquilumclient

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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

    private val requestAccess = registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            output.text = "Разрешение ACCESS_API выдано.\nМожно вызывать list_tools / search_notes / sync_status.\n" +
                "В Aquilum должен быть включён «Доступ для приложений»."
            refreshStatus()
        } else {
            output.text = "Разрешение ACCESS_API отклонено.\nБез него ContentProvider.call недоступен."
            refreshStatus()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        applySystemBarInsets(findViewById(R.id.root))

        api = AquilumApi(this)
        status = findViewById(R.id.status)
        output = findViewById(R.id.output)
        query = findViewById(R.id.query)

        findViewById<Button>(R.id.check).setOnClickListener { ensureReadyThen { refreshStatus(explain = true) } }
        findViewById<Button>(R.id.listTools).setOnClickListener {
            ensureReadyThen { runCall("list_tools") { api.listTools() } }
        }
        findViewById<Button>(R.id.syncStatus).setOnClickListener {
            ensureReadyThen { runCall("sync_status") { api.syncStatus() } }
        }
        findViewById<Button>(R.id.search).setOnClickListener {
            val text = query.text?.toString()?.trim().orEmpty()
            if (text.isEmpty()) {
                output.text = "Введите запрос для search_notes"
                return@setOnClickListener
            }
            ensureReadyThen { runCall("search_notes") { api.searchNotes(text) } }
        }

        ensureReadyThen { refreshStatus(explain = true) }
    }

    private fun ensureReadyThen(block: () -> Unit) {
        val discovery = api.discover()
        status.text = discovery.detail
        if (!discovery.found) {
            output.text = "Aquilum не найден.\nУстановите сборку с External API и откройте её хотя бы раз."
            return
        }
        if (!api.hasAccessPermission()) {
            output.text = "Нужно разрешение ACCESS_API (dangerous).\nЗапрашиваю диалог Android…"
            requestAccess.launch(AquilumApi.PERMISSION)
            return
        }
        block()
    }

    private fun refreshStatus(explain: Boolean = false) {
        val discovery = api.discover()
        status.text = buildString {
            append(discovery.detail)
            append(if (api.hasAccessPermission()) " · ACCESS_API=ok" else " · ACCESS_API=нет")
        }
        if (!explain) return
        output.text = if (discovery.found) {
            "Aquilum найден.\npackage=${discovery.packageName}\napi_version=${discovery.apiVersion ?: "?"}\n\n" +
                "1) В Aquilum: MCP → «Доступ для приложений» — включить\n" +
                "2) Здесь: разрешение ACCESS_API — ${if (api.hasAccessPermission()) "есть" else "нет"}\n\n" +
                "Дальше: list_tools / search_notes / sync_status."
        } else {
            "Aquilum не найден.\nУстановите сборку с External API и откройте её хотя бы раз."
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
        JSONObject(raw).toString(2)
    } catch (_: Exception) {
        raw
    }

    private fun applySystemBarInsets(root: View) {
        val baseLeft = root.paddingLeft
        val baseTop = root.paddingTop
        val baseRight = root.paddingRight
        val baseBottom = root.paddingBottom
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars: Insets = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(
                baseLeft + bars.left,
                baseTop + bars.top,
                baseRight + bars.right,
                baseBottom + bars.bottom,
            )
            insets
        }
        ViewCompat.requestApplyInsets(root)
    }
}
