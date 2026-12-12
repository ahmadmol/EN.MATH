/**
 * Module dependency rules from ARCHITECTURE_PLAN section 2. Pure functions so they are unit-tested
 * in build-logic (`:convention:test`) and reused by the `checkModuleBoundaries` task.
 */
object ModuleBoundaryRules {
    /** Modules that must stay plain Kotlin/JVM (KMP-ready): no Android plugin, no android.* code. */
    val PURE_MODULES = listOf(
        ":core:common", ":core:model", ":core:math", ":core:content",
        ":core:learning", ":core:gamification", ":core:navigation",
    )

    private val ANDROID_REFERENCE = Regex("""^\s*import\s+(android|androidx)\.|(?<![\w.])(android|androidx)\.[a-z]+\.""")

    /** [edges] maps a project path to the project paths it depends on. */
    fun dependencyViolations(edges: Map<String, Set<String>>, androidModules: Set<String>): List<String> {
        val violations = mutableListOf<String>()
        edges.toSortedMap().forEach { (from, targets) ->
            targets.sorted().forEach { to ->
                when {
                    from.startsWith(":feature:") && to.startsWith(":feature:") && from != to ->
                        violations += "$from -> $to: a feature module must not depend on another feature module"
                    from.startsWith(":core:") && (to.startsWith(":feature:") || to == ":app") ->
                        violations += "$from -> $to: core modules must not depend on features or :app"
                    from in PURE_MODULES && to in androidModules ->
                        violations += "$from -> $to: a pure JVM module must not depend on an Android module"
                }
            }
        }
        return violations
    }

    /** Pure modules that are configured as Android modules (or not configured as JVM modules). */
    fun pluginViolations(pureModulesUsingAndroid: Set<String>): List<String> =
        pureModulesUsingAndroid.sorted().map { "$it: a pure module must use enmath.jvm.library, not an Android plugin" }

    /** [sources] maps a display path to the file text. Only `//` line comments are skipped. */
    fun androidReferenceViolations(module: String, sources: Map<String, String>): List<String> =
        sources.toSortedMap().flatMap { (path, text) ->
            text.lineSequence().withIndex()
                .filter { (_, line) -> ANDROID_REFERENCE.containsMatchIn(line) && !line.trimStart().startsWith("//") }
                .map { (index, line) -> "$module $path:${index + 1}: android reference in a pure module: ${line.trim()}" }
                .toList()
        }
}
