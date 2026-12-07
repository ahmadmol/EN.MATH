package com.ahmadmol.enmath.core.data

import android.content.SharedPreferences

/** Serializes the final ownership check and commit with profile activation and logout. */
internal class StudentSession(
    private val current: () -> LearningState,
    private val monitor: Any = Any(),
) {
    fun commit(scope: StudentScope, editor: () -> SharedPreferences.Editor): Boolean? {
        val staged = runCatching(editor).getOrNull() ?: return false
        return synchronized(monitor) {
            if (!StudentCatalog.accepts(current(), scope)) null
            else runCatching { staged.commit() }.getOrDefault(false)
        }
    }
}
