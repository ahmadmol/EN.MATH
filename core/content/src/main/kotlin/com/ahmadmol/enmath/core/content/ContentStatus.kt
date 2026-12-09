package com.ahmadmol.enmath.core.content

/**
 * Review states of an item (R-MATH-01, D-010). Release builds publish only [PUBLISHED].
 * E04 builds the schema v2 pipeline on top of this.
 */
enum class ContentStatus {
    DRAFT,
    AUTO_VERIFIED,
    PEDAGOGY_REVIEWED,
    PUBLISHED;

    val releasable: Boolean get() = this == PUBLISHED
}
