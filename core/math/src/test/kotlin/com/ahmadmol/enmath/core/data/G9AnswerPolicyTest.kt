package com.ahmadmol.enmath.core.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Exact (BigInteger) checks only: no floating-point sampling. */
class G9AnswerPolicyTest {
    @Test fun equivalentFractionsAreExact() {
        assertTrue(G9AnswerPolicy.equivalentFractions("12/18", "2/3"))
        assertTrue(G9AnswerPolicy.equivalentFractions("6/9", "2/3"))
        assertFalse(G9AnswerPolicy.equivalentFractions("3/2", "2/3"))
    }

    @Test fun classifiesIntegersAndRationals() {
        assertEquals(G9NumberKind.INTEGER, G9AnswerPolicy.classify("12/4"))
        assertEquals(G9NumberKind.RATIONAL, G9AnswerPolicy.classify("2/3"))
    }

    @Test fun answerMatchesTheTargetFractionInAnyForm() {
        assertTrue(G9AnswerPolicy.equivalentToFraction("6/9", 2, 3))
        assertFalse(G9AnswerPolicy.equivalentToFraction("3/2", 2, 3))
    }
}
