package com.ahmadmol.enmath.l3.sec.tools

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** «Check my work»: the engine decides whether each line follows from the one before. */
class CheckWorkTest {
    @Test fun aCorrectChainFollows() {
        assertEquals(true, followsLine("3(x-2)=2x+5", "3x-6=2x+5"))
        assertEquals(true, followsLine("3x-6=2x+5", "3x-2x=5+6"))
        assertEquals(true, followsLine("3x-2x=5+6", "x=11"))
    }

    @Test fun theSignSlipIsCaught() {
        // the sample's mistake: moving −6 without changing its sign
        assertEquals(false, followsLine("3x-6=2x+5", "3x-2x=5-6"))
    }

    @Test fun beyondLinearAndQuadratic() {
        assertEquals(true, followsLine("(x)/(2)+1=4", "x+2=8"))
        assertEquals(true, followsLine("x^(2)-7x+12=0", "(x-3)(x-4)=0"))
        assertEquals(false, followsLine("x^(2)-7x+12=0", "(x-3)(x+4)=0"))
    }

    @Test fun aLineTheEngineCannotReadIsNotJudged() {
        assertNull(followsLine("3x-6=2x+5", "3x-"))
        assertNull(followsLine("3x-6=2x+5", "2x+5"))
    }

    @Test fun solutionSets() {
        assertEquals("S=\\left\\{11\\right\\}", solutionSetTex("3(x-2)=2x+5"))
        assertEquals("S=\\left\\{-1\\right\\}", solutionSetTex("3x-2x=5-6"))
    }

    @Test fun onlyALineThatGivesXIsTheAnswer() {
        for (l in listOf("x=11", "11=x", "x=-1", "x=(3)/(2)")) assertTrue(isolatesX(l), l)
        for (l in listOf("3x-6=2x+5", "x-11=0", "x=2x-11", "2x=22", "x=", "x")) assertTrue(!isolatesX(l), l)
    }
}
