package com.ahmadmol.enmath.core.di

import android.content.Context
import com.ahmadmol.enmath.core.data.LearningRepository
import com.ahmadmol.enmath.core.data.LocalDemoRepository
import com.ahmadmol.enmath.core.data.StudentStores

/**
 * Composition root (E01, AC-E01-03). One per process, owned by [com.ahmadmol.enmath.ENMathApplication]
 * and built off the main thread the first time the UI asks for it (it reads local storage).
 *
 * [repository] is the session API every screen already uses and [stores] the typed per-student stores.
 * Both are views of the same [local] object today; nothing else holds a reference to the concrete type.
 */
class AppGraph internal constructor(internal val local: LocalDemoRepository) {
    val repository: LearningRepository get() = local
    val stores: StudentStores get() = local

    companion object {
        fun create(context: Context): AppGraph = AppGraph(LocalDemoRepository(context.applicationContext))
    }
}
