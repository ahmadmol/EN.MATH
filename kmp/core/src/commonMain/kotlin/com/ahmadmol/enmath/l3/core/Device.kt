package com.ahmadmol.enmath.l3.core

/**
 * What the app asks of the phone: notifications and the system's file pickers. Declared here beside its consumers; `androidApp`
 * implements it and puts it in [EM.device] (null in desktop renders). Call it from the main thread; results come back there.
 */
interface Device {
    /** notifications may be shown (Compose state: it follows a change made in the system settings) */
    val canNotify: Boolean
    /** the system's permission prompt */
    fun askNotify(done: (Boolean) -> Unit)
    fun openNotifySettings()
    /** the daily reminder at "HH:MM", null = none */
    fun remind(at: String?)
    /** the student picks where to save [text]; false = the save failed, null = they closed the picker */
    fun saveFile(name: String, text: String, done: (Boolean?) -> Unit)
    /** the text of a file the student picks; "" = it cannot be read, null = they closed the picker */
    fun openFile(done: (String?) -> Unit)
}
