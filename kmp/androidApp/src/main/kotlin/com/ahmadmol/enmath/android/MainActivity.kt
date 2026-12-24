package com.ahmadmol.enmath.android

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.lifecycleScope
import com.ahmadmol.enmath.l3.L3App
import com.ahmadmol.enmath.l3.core.EM
import com.ahmadmol.enmath.l3.data.androidContent
import com.ahmadmol.enmath.l3.ex.catalogue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class MainActivity : ComponentActivity() {
    /** the system's "Remove animations" state last applied; null until the first resume */
    private var sysReduced: Boolean? = null
    /** notifications and file pickers; it registers for their results, so it is created with the activity */
    private val phone = PhoneDevice(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        // the Grade 9 draft bank is for testers and teachers: debug builds only, never a release build
        EM.drafts = (applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
        phone.refresh(); EM.device = phone
        // the composition root: inject the device store once per process; a recreated activity keeps the live state
        if (EM.store != null) { setContent { L3App() }; return }
        EM.today = ::localDay
        EM.hour = ::localHour
        val store = DeviceStore.get(applicationContext)
        lifecycleScope.launch {
            // read off the main thread, before the first screen, so the splash already wears the saved theme and stage
            val saved = try {
                withContext(Dispatchers.IO) { store.load() }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (e: Exception) {
                Log.w("L3", "could not read the saved profile; starting fresh", e)
                null
            }
            // the student's log; if it cannot be read, a new one starts from zero rather than showing the demo student's numbers
            val sessions = try {
                withContext(Dispatchers.IO) { store.sessions() }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (e: Exception) {
                Log.w("L3", "could not read the saved progress", e)
                emptyList()
            }
            // nothing saved yet: a new student, without the demo student's gems
            if (saved != null) EM.restore(saved) else EM.wipe()
            EM.startProgress(sessions)
            EM.store = store
            syncMotion()  // after the restore, so the system setting wins over a saved "full"
            setContent { L3App() }
            fillContent()
        }
    }

    /** the content database (specs/content-bank.md): filled again after every install or update; until then the content comes from memory */
    private suspend fun fillContent() {
        EM.content = try {
            withContext(Dispatchers.IO) {
                androidContent(applicationContext, "${packageManager.getPackageInfo(packageName, 0).lastUpdateTime}") { catalogue() }
            }
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (e: Exception) {
            Log.w("L3", "could not fill the content database", e)
            null
        }
    }

    override fun onResume() {
        super.onResume()
        phone.refresh()
        Reminder.clear(this)
        EM.syncDay()  // a new day: today's minutes, quests and the streak
        if (EM.store != null) syncMotion()  // on the first launch it runs once the saved profile is back
    }

    override fun onDestroy() {
        if (EM.device === phone) EM.device = null
        super.onDestroy()
    }

    /**
     * Android's "Remove animations" (animator duration scale 0) turns on the app's reduced motion, the same as the
     * switch in Me › Settings (kmp-ai-kit: respect Reduced Motion). Applied only when the system value changes,
     * so the student's own choice in the app stays until they change the system setting.
     */
    private fun syncMotion() {
        val off = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        if (off == sysReduced) return
        val first = sysReduced == null
        sysReduced = off
        if (off) EM.st.motion = "reduced" else if (!first) EM.st.motion = "full"
    }
}
