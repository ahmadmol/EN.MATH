# SymPy oracle of `:core:math` (E03)

Independent checks of the maths engine with SymPy (Python 3.12, SymPy 1.14). Each script reads the problem in its own
way, never through the Kotlin parser, and exits with status 1 on any mismatch.

| Script | Checks |
|---|---|
| `algebra_check.py` | golden `algebra/*.tsv`: simplify, expand, factor, rationalize, evaluate, excluded values |
| `calculator_check.py` | golden `calculator/*.tsv`: exact value, rounded decimal display, error rows |
| `calculus_check.py` | golden `calculus/*.tsv`: derivatives, limits, antiderivatives, integrals, areas, sequences |
| `grade_check.py` | golden `grade/*.tsv`: verdicts of the grader, misconceptions |
| `graph_check.py` | golden `graph/*.tsv`: domain, variation table, asymptotes, intercepts, inflections |
| `solve_check.py` | golden `solve/*.tsv`: solution sets and systems |
| `sympy_check.py` | **random cases** (AC-E03-03) written by `RandomOracleExport`; reuses the checks above |

## Random oracle (AC-E03-03)

```sh
./gradlew :core:math:test --tests "*RandomOracleExport" -Doracle.export=true
python tools/oracle/sympy_check.py core/math/build/oracle/cases.json
```

The first command writes 10,000 cases (seed 3003) to `core/math/build/oracle/cases.json`; add `-Doracle.seed=N` or
`-Doracle.count=N` for another seed or size (`ORACLE_EXPORT=1` works too). The export test is skipped in normal test
runs. The checker runs one worker per core with a time limit per case (`--timeout`, default 60 s), prints a table per
family (agree / mismatch / engine-unsupported / sympy-timeout / sympy-cannot, and whether each Unsupported is
justified), then lists every mismatch, unjustified Unsupported, undecided case and timeout. `--only solve.` restricts
it to a family prefix and `--report file.json` writes the class of every case.

The golden checkers run without arguments, e.g. `python tools/oracle/solve_check.py`.
