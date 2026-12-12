package com.ahmadmol.enmath.qa

import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.ahmadmol.enmath.ENMathApplication
import com.ahmadmol.enmath.core.data.DataGraph
import com.ahmadmol.enmath.core.data.store.DeletionRequest
import com.ahmadmol.enmath.core.model.store.Profile
import com.ahmadmol.enmath.core.model.store.ProfileId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * QA tool, not product UI: compiled into debug and w1Qa only (app/build.gradle.kts, `qaDataBuildTypes`), never
 * release or benchmark, and not linked from any production screen (DECISIONS 2026-12-09, decision 3).
 *
 *   adb shell am start -n com.ahmadmol.enmath.w1qa/com.ahmadmol.enmath.qa.QaProfileDataActivity
 *
 * Lists the Room profiles and drives [com.ahmadmol.enmath.core.data.store.ProfileDataPorter]:
 * - Export writes the porter's JSON to a document the tester picks (SAF CreateDocument).
 * - Import reads one (SAF OpenDocument). The porter always creates a new, inactive profile; never merges, never gems.
 * - Delete needs two confirmations: the summary (events, tasks, files, gems), then the exact display name typed.
 *   Deleting the active profile needs an extra acknowledgement.
 * Every storage call runs on Dispatchers.IO from lifecycleScope. Logs (tag ENMATH_QA_DATA) carry id prefixes, no names.
 */
class QaProfileDataActivity : ComponentActivity() {
    private class Entry(val profile: Profile, val active: Boolean)

    private class Deletion(val request: DeletionRequest, val active: Boolean)

    private var rows by mutableStateOf<List<Entry>>(emptyList())
    private var status by mutableStateOf("…")
    private var busy by mutableStateOf(false)
    private var deletion by mutableStateOf<Deletion?>(null)
    private var exportId: String? = null

    private val createDocument = registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        val id = exportId
        exportId = null
        if (uri != null && id != null) export(ProfileId(id), uri)
    }
    private val openDocument = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) import(uri) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        exportId = savedInstanceState?.getString(KEY_EXPORT) // the picker may outlive this activity instance
        setContent { MaterialTheme { Surface(Modifier.fillMaxSize()) { Screen() } } }
        work("تحميل") { "${it.profiles.profiles().size} ملف" }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(KEY_EXPORT, exportId)
    }

    /** Runs [action] on Dispatchers.IO (one at a time), then reloads the list and shows the outcome. */
    private fun work(label: String, action: suspend (DataGraph) -> String) {
        if (busy) return
        busy = true
        status = "$label…"
        lifecycleScope.launch {
            val outcome = withContext(Dispatchers.IO) {
                runCatching {
                    val graph = (application as ENMathApplication).graph()
                    graph.import?.await() // the legacy mirror finishes first, so the list matches the files
                    val data = checkNotNull(graph.data) { "Room unavailable (enmath.db from a newer version, or failed to open)" }
                    val message = action(data)
                    val active = setOfNotNull(data.profiles.activeScope()?.profileId?.value, graph.repository.state.value.user?.localId)
                    message to data.profiles.profiles().map { Entry(it, it.id.value in active) }
                }
            }
            outcome.onSuccess { (message, list) ->
                rows = list
                status = message
            }.onFailure {
                // Truncated, and never logged: a JSON parse error can quote the whole file (student data).
                status = "$label: ${it.javaClass.simpleName}: ${it.message?.take(120)}"
                Log.w(TAG, "$label failed: ${it.javaClass.name}")
            }
            outcome.onSuccess { Log.i(TAG, status) }
            busy = false
        }
    }

    private fun export(id: ProfileId, uri: Uri) = work("تصدير") { data ->
        val json = data.porter.export(id)
        checkNotNull(contentResolver.openOutputStream(uri, "wt")) { "Cannot write the document" }.use { it.write(json.toByteArray(Charsets.UTF_8)) }
        "صُدِّر ${short(id)}: ${json.length} حرفًا"
    }

    private fun import(uri: Uri) = work("استيراد") { data ->
        val json = checkNotNull(contentResolver.openInputStream(uri)) { "Cannot read the document" }.use { it.readBytes().toString(Charsets.UTF_8) }
        val id = data.porter.import(json)
        "استُورد ملف جديد ${short(id)} (غير نشط، بلا جواهر ولا ملفات محفوظة)"
    }

    private fun requestDeletion(row: Entry) = work("طلب الحذف") { data ->
        val request = data.porter.requestDeletion(row.profile.id)
        withContext(Dispatchers.Main) { deletion = Deletion(request, row.active) }
        "بانتظار التأكيد لحذف ${short(row.profile.id)}"
    }

    private fun confirmDeletion(request: DeletionRequest) {
        deletion = null
        work("حذف") { data ->
            // Once confirmed, a deletion always completes, even if this activity is recreated meanwhile.
            withContext(NonCancellable) { data.porter.confirmDeletion(request) }
            "حُذف ${short(request.profileId)}"
        }
    }

    @Composable
    private fun Screen() {
        Column(Modifier.safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("QA · بيانات الطالب: تصدير، استيراد، حذف", style = MaterialTheme.typography.titleMedium)
            Text("أداة اختبار في نسخة QA فقط، وليست جزءًا من واجهة التطبيق.", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(enabled = !busy, onClick = { openDocument.launch(arrayOf("application/json", "*/*")) }) { Text("استيراد ملف…") }
                OutlinedButton(enabled = !busy, onClick = { work("تحديث") { "${it.profiles.profiles().size} ملف" } }) { Text("تحديث") }
            }
            Text(status, style = MaterialTheme.typography.bodyMedium)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(rows, key = { it.profile.id.value }) { row -> ProfileCard(row) }
            }
        }
        deletion?.let { DeletionDialogs(it) }
    }

    @Composable
    private fun ProfileCard(row: Entry) {
        val p = row.profile
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(p.displayName, style = MaterialTheme.typography.titleSmall)
                Text(
                    listOfNotNull(p.stage.name, "زائر".takeIf { p.isGuest }, "id ${short(p.id)}", "● نشط".takeIf { row.active }).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(enabled = !busy, onClick = {
                        exportId = p.id.value
                        createDocument.launch("enmath-profile-${short(p.id)}.json")
                    }) { Text("تصدير") }
                    OutlinedButton(enabled = !busy, onClick = { requestDeletion(row) }) { Text("حذف…") }
                }
            }
        }
    }

    @Composable
    private fun DeletionDialogs(d: Deletion) {
        val s = d.request.summary
        var second by remember(d) { mutableStateOf(false) }
        var acknowledged by remember(d) { mutableStateOf(false) }
        var typed by remember(d) { mutableStateOf("") }
        val cancel: @Composable () -> Unit = { TextButton(onClick = { deletion = null }) { Text("إلغاء") } }
        if (!second) {
            AlertDialog(
                onDismissRequest = { deletion = null },
                title = { Text("حذف «${s.displayName}»؟ (1 من 2)") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("يُحذف نهائيًا: ${s.events} حدث تعلّم، ${s.tasks} مهمة، ${s.files} ملف محفوظ، الجواهر: ${s.gems ?: "لا حساب"}.")
                        Text("ويُحذف معه نسخته القديمة وحساب جواهره فقط. الملفات الأخرى والإعدادات المشتركة لا تتغير.")
                        if (d.active) {
                            Text("تحذير: هذا هو الملف النشط الآن، وسيخرج التطبيق منه.", color = MaterialTheme.colorScheme.error)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = acknowledged, onCheckedChange = { acknowledged = it })
                                Text("فهمت، أريد حذف الملف النشط")
                            }
                        }
                    }
                },
                confirmButton = { TextButton(enabled = !d.active || acknowledged, onClick = { second = true }) { Text("متابعة") } },
                dismissButton = cancel
            )
        } else {
            AlertDialog(
                onDismissRequest = { deletion = null },
                title = { Text("تأكيد أخير (2 من 2)") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("اكتب اسم الملف كما هو تمامًا: ${s.displayName}")
                        OutlinedTextField(value = typed, onValueChange = { typed = it }, singleLine = true)
                    }
                },
                confirmButton = {
                    TextButton(enabled = typed == s.displayName, onClick = { confirmDeletion(d.request) }) {
                        Text("احذف نهائيًا", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = cancel
            )
        }
    }

    private companion object {
        const val TAG = "ENMATH_QA_DATA"
        const val KEY_EXPORT = "qa_export_profile"

        fun short(id: ProfileId) = id.value.take(8)
    }
}
