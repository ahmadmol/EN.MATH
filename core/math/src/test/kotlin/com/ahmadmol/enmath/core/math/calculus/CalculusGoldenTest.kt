package com.ahmadmol.enmath.core.math.calculus

import org.junit.Test

/** Golden cases of the calculus area; expected values are cross-checked by tools/oracle/calculus_check.py. */
class CalculusGoldenTest {
    private fun run(name: String) {
        val f = GoldenCases.calculus.single { it.name == name }
        Golden.run("calculus", name, f.inputs) { GoldenCases.columns(f, it) }
    }

    @Test fun derivatives() = run("derivatives.tsv")

    @Test fun antiderivatives() = run("antiderivatives.tsv")

    @Test fun antiderivativesWithValue() = run("antiderivative_values.tsv")

    @Test fun definiteIntegrals() = run("definite_integrals.tsv")

    @Test fun areas() = run("areas.tsv")

    @Test fun limits() = run("limits.tsv")

    @Test fun sequenceTerms() = run("seq_terms.tsv")

    @Test fun sequenceRecursive() = run("seq_recursive.tsv")

    @Test fun sequenceKinds() = run("seq_kinds.tsv")

    @Test fun sequenceFromTerms() = run("seq_from_terms.tsv")

    @Test fun sequenceSums() = run("seq_sums.tsv")

    @Test fun sequenceLimits() = run("seq_limits.tsv")

    @Test fun sequenceMonotonicity() = run("seq_monotonicity.tsv")
}
