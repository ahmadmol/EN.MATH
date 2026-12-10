// :core:math [pure JVM] - Math engine (E03). Holds the exact grade-9 answer policy moved from :app in E01.
plugins { id("enmath.jvm.library") }

dependencies {
    api(project(":core:model"))
}

// Random SymPy oracle (AC-E03-03, tools/oracle/sympy_check.py): `-Doracle.export=true` (or ORACLE_EXPORT=1) makes
// RandomOracleExport write build/oracle/cases.json; `-Doracle.seed=` and `-Doracle.count=` are passed on as well.
tasks.withType<Test>().configureEach {
    val keys = listOf("oracle.export", "oracle.seed", "oracle.count")
    keys.forEach { key -> providers.systemProperty(key).orNull?.let { systemProperty(key, it) } }
    val export = providers.systemProperty("oracle.export").orNull == "true" ||
        providers.environmentVariable("ORACLE_EXPORT").orNull in setOf("1", "true")
    if (export) outputs.upToDateWhen { false }
}
