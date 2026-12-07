package com.ahmadmol.enmath

import android.content.SharedPreferences

/** In-memory preferences shared by previews and device tests. */
internal class Grade9PreviewPreferences : SharedPreferences {
    private val values = mutableMapOf<String, Any?>()
    override fun getAll(): MutableMap<String, *> = values.toMutableMap()
    override fun getString(k: String?, d: String?) = values[k] as? String ?: d
    override fun getStringSet(k: String?, d: MutableSet<String>?) = d
    override fun getInt(k: String?, d: Int) = values[k] as? Int ?: d
    override fun getLong(k: String?, d: Long) = values[k] as? Long ?: d
    override fun getFloat(k: String?, d: Float) = values[k] as? Float ?: d
    override fun getBoolean(k: String?, d: Boolean) = values[k] as? Boolean ?: d
    override fun contains(k: String?) = values.containsKey(k)
    override fun registerOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun unregisterOnSharedPreferenceChangeListener(l: SharedPreferences.OnSharedPreferenceChangeListener?) {}
    override fun edit() = object : SharedPreferences.Editor {
        private val pending = mutableMapOf<String, Any?>()
        private var clear = false
        override fun putString(k: String?, v: String?) = apply { if (k != null) pending[k] = v }
        override fun putStringSet(k: String?, v: MutableSet<String>?) = apply { if (k != null) pending[k] = v }
        override fun putInt(k: String?, v: Int) = apply { if (k != null) pending[k] = v }
        override fun putLong(k: String?, v: Long) = apply { if (k != null) pending[k] = v }
        override fun putFloat(k: String?, v: Float) = apply { if (k != null) pending[k] = v }
        override fun putBoolean(k: String?, v: Boolean) = apply { if (k != null) pending[k] = v }
        override fun remove(k: String?) = apply { if (k != null) pending[k] = null }
        override fun clear() = apply { clear = true }
        override fun commit(): Boolean { if (clear) values.clear(); pending.forEach { (k,v) -> if (v == null) values.remove(k) else values[k] = v }; return true }
        override fun apply() { commit() }
    }
}
