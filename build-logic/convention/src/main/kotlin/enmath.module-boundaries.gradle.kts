// Root-only plugin: registers `checkModuleBoundaries` (ARCHITECTURE_PLAN section 2, AC-E01-02).
// Fails on feature->feature, core->feature/app, pure->Android dependencies, Android plugins on
// pure modules, and android.* / androidx.* references in pure module sources.
check(project == rootProject) { "enmath.module-boundaries applies to the root project only" }

val boundaries = tasks.register("checkModuleBoundaries") {
    group = "verification"
    description = "Fails when module dependency or purity rules from ARCHITECTURE_PLAN section 2 are broken."
    val pureSources = ModuleBoundaryRules.PURE_MODULES.mapNotNull { path -> findProject(path)?.let { it.path to it.file("src") } }
    pureSources.forEach { (_, dir) -> inputs.dir(dir).optional() }
    val edges = providers.provider {
        subprojects.associate { p ->
            p.path to p.configurations.flatMap { c -> c.dependencies.withType(ProjectDependency::class.java).map { it.path } }
                .filter { it != p.path }.toSet()
        }
    }
    val androidModules = providers.provider {
        subprojects.filter { it.plugins.hasPlugin("com.android.base") }.map { it.path }.toSet()
    }
    val pureNotJvm = providers.provider {
        ModuleBoundaryRules.PURE_MODULES.mapNotNull { findProject(it) }
            .filter { it.plugins.hasPlugin("com.android.base") || !it.plugins.hasPlugin("org.jetbrains.kotlin.jvm") }
            .map { it.path }.toSet()
    }
    doLast {
        val violations = ModuleBoundaryRules.dependencyViolations(edges.get(), androidModules.get()) +
            ModuleBoundaryRules.pluginViolations(pureNotJvm.get()) +
            pureSources.flatMap { (path, dir) ->
                val files = if (dir.exists()) dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") } else emptySequence()
                ModuleBoundaryRules.androidReferenceViolations(path, files.associate { it.relativeTo(dir).invariantSeparatorsPath to it.readText() })
            }
        if (violations.isNotEmpty()) throw GradleException("Module boundary violations:\n" + violations.joinToString("\n"))
        logger.lifecycle("Module boundaries OK (${edges.get().size} modules checked)")
    }
}
