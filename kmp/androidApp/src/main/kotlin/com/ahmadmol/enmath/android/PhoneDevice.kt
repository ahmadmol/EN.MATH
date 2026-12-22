package com.ahmadmol.enmath.android

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.ahmadmol.enmath.l3.core.Device
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** [Device] on Android: the permission prompt and the system's file pickers. Create it with the activity (it registers for results). */
class PhoneDevice(private val a: ComponentActivity) : Device {
    override var canNotify by mutableStateOf(false)
        private set

    /** the results wait here, outside the activity: a picker may outlive it */
    private companion object Waiting {
        var asked: ((Boolean) -> Unit)? = null
        var saved: ((Boolean?) -> Unit)? = null
        var opened: ((String?) -> Unit)? = null
        var text = ""
        const val MAX = 20_000_000
    }

    /** the student may have changed it in the system settings */
    fun refresh() { canNotify = Reminder.allowed(a) }

    private val ask = a.registerForActivityResult(ActivityResultContracts.RequestPermission()) { refresh(); asked?.invoke(canNotify); asked = null }

    private val create = a.registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val done = saved; val body = text; saved = null; text = ""
        if (uri == null) done?.invoke(null) else a.lifecycleScope.launch {
            val ok = try { withContext(Dispatchers.IO) { write(uri, body) }; true } catch (e: Exception) { Log.w("L3", "backup not saved", e); false }
            done?.invoke(ok)
        }
    }

    private val open = a.registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val done = opened; opened = null
        if (uri == null) done?.invoke(null) else a.lifecycleScope.launch {
            val body = try { withContext(Dispatchers.IO) { read(uri) } } catch (e: Exception) { Log.w("L3", "backup not read", e); "" }
            done?.invoke(body)
        }
    }

    // "wt": a file that is replaced is cut first, so nothing of the old one stays behind
    private fun write(uri: Uri, body: String) = checkNotNull(a.contentResolver.openOutputStream(uri, "wt")).use { it.write(body.toByteArray()) }
    private fun read(uri: Uri): String = checkNotNull(a.contentResolver.openInputStream(uri)).use { s ->
        val out = java.io.ByteArrayOutputStream(); val buf = ByteArray(64 * 1024)
        while (true) { val n = s.read(buf); if (n < 0) break; out.write(buf, 0, n); check(out.size() <= MAX) { "not a backup: too large" } }
        out.toString("UTF-8")
    }

    override fun askNotify(done: (Boolean) -> Unit) {
        refresh()
        if (canNotify || Build.VERSION.SDK_INT < 33) { done(canNotify); return }
        asked = done
        ask.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    override fun openNotifySettings() {
        val app = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", a.packageName, null))
        val to = if (Build.VERSION.SDK_INT >= 26) Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, a.packageName) else app
        try { a.startActivity(to) } catch (e: Exception) { try { a.startActivity(app) } catch (e: Exception) { Log.w("L3", "no settings screen", e) } }
    }

    override fun remind(at: String?) = Reminder.schedule(a.applicationContext, at)

    override fun saveFile(name: String, text: String, done: (Boolean?) -> Unit) {
        saved = done; Waiting.text = text
        try { create.launch(name) } catch (e: Exception) { Log.w("L3", "no file picker", e); saved = null; Waiting.text = ""; done(false) }
    }

    override fun openFile(done: (String?) -> Unit) {
        opened = done
        // some file managers do not know the type of a .json file
        try { open.launch(arrayOf("application/json", "text/*", "application/octet-stream")) } catch (e: Exception) { Log.w("L3", "no file picker", e); opened = null; done("") }
    }
}
