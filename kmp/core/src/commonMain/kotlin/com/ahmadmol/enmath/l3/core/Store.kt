package com.ahmadmol.enmath.l3.core

/**
 * What survives closing the app (specs/profile-persistence.md): the student's profile and the app's settings.
 * The domain model: `:data` maps it to and from its rows, and screens keep reading `EM.st`.
 */
data class Saved(
    val onboarded: Boolean,
    /** the name the student typed; null = none typed (a demo profile shows the demo name) */
    val name: String?,
    val stage: String,
    val avatar: Map<String, String>,
    val gems: Map<String, Int>,
    val owned: Map<String, List<String>>,
    val goal: Map<String, Int>,
    val examMonth: Int,
    val examDay: Int,
    val examUnknown: Boolean,
    val remind: Boolean,
    val remindAt: String,
    val theme: String,
    val lang: String,
    val textScale: Float,
    val motion: String,
    val sound: Boolean,
    val haptics: Boolean,
    /** small choices kept as text ([St.prefs]) */
    val prefs: Map<String, String> = emptyMap(),
)

/**
 * Local storage of [Saved], declared here beside its consumer ([EM]); `:data` implements it and the app's composition
 * root injects it into [EM.store]. All calls block: call them off the main thread.
 */
interface Store {
    fun load(): Saved?
    fun save(s: Saved)
    /** the log of finished activities, oldest first (specs/progress-persistence.md) */
    fun sessions(): List<Session>
    fun add(s: Session)
    /** deletes the log ("Delete all data"); the profile is overwritten by the next [save] */
    fun clear()
    /** replaces everything at once (a restored backup): all of it is written, or nothing */
    fun replaceAll(s: Saved, log: List<Session>)
}
