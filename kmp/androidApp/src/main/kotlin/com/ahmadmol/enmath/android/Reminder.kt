package com.ahmadmol.enmath.android

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import com.ahmadmol.enmath.l3.core.Note
import com.ahmadmol.enmath.l3.core.Store
import com.ahmadmol.enmath.l3.core.noteFor
import com.ahmadmol.enmath.l3.core.remindMinute
import com.ahmadmol.enmath.l3.data.androidStore
import java.util.Calendar
import java.util.TimeZone
import kotlin.concurrent.thread

/** one store per process: the activity and the reminder read and write the same database */
object DeviceStore {
    private var s: Store? = null
    @Synchronized fun get(c: Context): Store = s ?: androidStore(c.applicationContext).also { s = it }
}

internal fun localDay(): Long = System.currentTimeMillis().let { (it + TimeZone.getDefault().getOffset(it)).floorDiv(86_400_000L) }
internal fun localHour(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

/** the daily reminder (specs/reminders.md): one inexact alarm a day; what it says is decided when it rings ([noteFor]) */
object Reminder {
    private const val ID = 1
    private const val CHANNEL = "study"

    fun allowed(c: Context): Boolean = c.getSystemService(NotificationManager::class.java).areNotificationsEnabled() &&
        (Build.VERSION.SDK_INT < 33 || c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)

    private fun ring(c: Context) = PendingIntent.getBroadcast(c, ID, Intent(c, ReminderReceiver::class.java).setAction(ReminderReceiver.RING), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

    /** the next alarm at [at], today or tomorrow; null = none */
    fun schedule(c: Context, at: String?) {
        val alarms = c.getSystemService(AlarmManager::class.java)
        if (at == null) { alarms.cancel(ring(c)); return }
        val m = remindMinute(at)
        val t = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, m / 60); set(Calendar.MINUTE, m % 60); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            // a minute of slack, so the alarm that has just rung is not set again for today
            if (timeInMillis <= System.currentTimeMillis() + 60_000) add(Calendar.DAY_OF_YEAR, 1)
        }
        // inexact: it needs no special permission, and still arrives while the phone is idle
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, t.timeInMillis, ring(c))
    }

    fun show(c: Context, note: Note, arabic: Boolean) {
        if (!allowed(c)) return
        val nm = c.getSystemService(NotificationManager::class.java)
        val builder = if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(NotificationChannel(CHANNEL, if (arabic) "تذكير الدراسة" else "Study reminder", NotificationManager.IMPORTANCE_DEFAULT))
            Notification.Builder(c, CHANNEL)
        } else @Suppress("DEPRECATION") Notification.Builder(c)
        val open = c.packageManager.getLaunchIntentForPackage(c.packageName) ?: return
        nm.notify(
            ID,
            builder.setSmallIcon(R.drawable.ic_note).setColor(0xFF0B7A66.toInt()).setContentTitle(note.title).setContentText(note.text)
                .setStyle(Notification.BigTextStyle().bigText(note.text)).setAutoCancel(true).setCategory(Notification.CATEGORY_REMINDER)
                .setContentIntent(PendingIntent.getActivity(c, ID, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)).build(),
        )
    }

    /** the student opened the app: the reminder has done its work */
    fun clear(c: Context) = c.getSystemService(NotificationManager::class.java).cancel(ID)
}

/** the alarm, and the moments Android forgets or moves alarms: a restart, an app update, a clock change */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext
        val ring = intent.action == RING
        val pending = goAsync()
        thread {
            try {
                val store = DeviceStore.get(app)
                val saved = store.load()
                if (saved != null) {
                    val now = Calendar.getInstance()
                    if (ring) noteFor(saved, store.sessions(), localDay(), now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE))?.let { Reminder.show(app, it, saved.lang == "ar") }
                    Reminder.schedule(app, if (saved.remind && saved.onboarded && Reminder.allowed(app)) saved.remindAt else null)
                }
            } catch (e: Exception) {
                Log.w("L3", "the reminder could not be prepared", e)
            } finally {
                pending.finish()
            }
        }
    }

    companion object { const val RING = "com.ahmadmol.enmath.REMIND" }
}
