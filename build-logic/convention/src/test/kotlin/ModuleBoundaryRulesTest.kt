import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleBoundaryRulesTest {
    private val android = setOf(":app", ":core:data", ":core:designsystem", ":feature:home", ":feature:tools")

    @Test fun featureToFeatureFails() {
        val v = ModuleBoundaryRules.dependencyViolations(mapOf(":feature:home" to setOf(":feature:tools", ":core:model")), android)
        assertEquals(1, v.size)
        assertTrue(v.single().startsWith(":feature:home -> :feature:tools"))
    }

    @Test fun featureToCoreAndAppToFeaturePass() {
        val edges = mapOf(
            ":feature:home" to setOf(":core:model", ":core:designsystem"),
            ":app" to setOf(":feature:home", ":feature:tools", ":core:data"),
        )
        assertEquals(emptyList<String>(), ModuleBoundaryRules.dependencyViolations(edges, android))
    }

    @Test fun coreToFeatureOrAppFails() {
        val v = ModuleBoundaryRules.dependencyViolations(mapOf(":core:data" to setOf(":feature:home", ":app")), android)
        assertEquals(2, v.size)
    }

    @Test fun pureModuleToAndroidModuleFails() {
        val v = ModuleBoundaryRules.dependencyViolations(mapOf(":core:math" to setOf(":core:model", ":core:data")), android)
        assertEquals(listOf(":core:math -> :core:data: a pure JVM module must not depend on an Android module"), v)
    }

    @Test fun androidImportsInPureSourcesFail() {
        val v = ModuleBoundaryRules.androidReferenceViolations(":core:model", mapOf(
            "A.kt" to "package x\nimport android.content.Context\nclass A",
            "B.kt" to "package x\nval f = android.util.Log.d(\"t\", \"m\")",
            "C.kt" to "package x\nimport androidx.compose.runtime.Immutable",
            "D.kt" to "package x\n// android.util.Log is not used here\n/** no android.* imports */\nclass D",
        ))
        assertEquals(listOf("A.kt:2", "B.kt:2", "C.kt:2"), v.map { it.substringAfter(":core:model ").substringBefore(": ") })
    }

    @Test fun androidPluginOnPureModuleFails() {
        assertEquals(1, ModuleBoundaryRules.pluginViolations(setOf(":core:math")).size)
    }
}
