package core.installer.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.*
import android.view.View
import java.security.MessageDigest
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val worker = Executors.newSingleThreadExecutor()
    private var selected: Uri? = null
    private var generation = 0
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 32)
            setBackgroundColor(Color.rgb(16,17,19))
        }
        root.addView(TextView(this).apply { text = "INSTALLER CORE"; textSize = 26f; setTextColor(Color.WHITE) })
        status = TextView(this).apply { text = "Образ не выбран. USB Boot пока недоступен."; textSize = 16f; setTextColor(Color.LTGRAY); setTextIsSelectable(true) }
        root.addView(status)
        fun action(label: String, click: () -> Unit) {
            root.addView(Button(this).apply { text = label; isAllCaps = false; setOnClickListener { click() } })
        }
        action("Выбрать локальный образ") {
            startActivityForResult(Intent(Intent.ACTION_OPEN_DOCUMENT).apply { type = "*/*"; addCategory(Intent.CATEGORY_OPENABLE) }, 100)
        }
        action("Рассчитать SHA-256") { hashImage() }
        action("USB Boot — статус") { Toast.makeText(this, "Не реализовано: требуется проверка ядра телефона", Toast.LENGTH_LONG).show() }
        action("Windows и Office") { Toast.makeText(this, "Установка через Windows Agent пока не подключена", Toast.LENGTH_LONG).show() }
        setContentView(ScrollView(this).apply { addView(root) })
    }
    @Deprecated("Legacy activity result API")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            generation++
            selected = data?.data
            status.text = if (selected == null) "Образ не выбран" else "Файл выбран. Можно рассчитать SHA-256."
        }
    }
    private fun hashImage() {
        val uri = selected ?: return
        val job = ++generation
        status.text = "Расчёт SHA-256..."
        worker.execute {
            val result = runCatching {
                val digest = MessageDigest.getInstance("SHA-256")
                val stream = contentResolver.openInputStream(uri) ?: error("Файл недоступен")
                stream.use { input ->
                    val buffer = ByteArray(1024 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        digest.update(buffer, 0, count)
                    }
                }
                digest.digest().joinToString("") { "%02x".format(it.toInt() and 255) }
            }
            runOnUiThread { if (!isDestroyed && generation == job) status.text = result.fold({ "SHA-256: " + it }, { "Ошибка чтения файла" }) }
        }
    }
    override fun onDestroy() { worker.shutdownNow(); super.onDestroy() }
}
