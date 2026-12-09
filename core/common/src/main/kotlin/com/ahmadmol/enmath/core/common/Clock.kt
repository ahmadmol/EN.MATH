package com.ahmadmol.enmath.core.common

/**
 * Injected time source (ARCHITECTURE_PLAN section 3.1): rules never call System.currentTimeMillis()
 * directly. E01 adds the seam only; engines adopt it in E02-E05.
 */
fun interface Clock {
    fun nowMillis(): Long

    companion object {
        val System: Clock = Clock { java.lang.System.currentTimeMillis() }
        fun fixed(at: Long): Clock = Clock { at }
    }
}
