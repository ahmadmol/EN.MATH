package com.ahmadmol.enmath.core.testing

import java.io.File
import java.net.JarURLConnection
import java.nio.file.Files
import java.security.MessageDigest

/**
 * Location and integrity of the S00 legacy-v1 storage fixtures. They are synthetic, byte-exact copies of
 * the on-device SharedPreferences XML and the gems SQLite file (`.gitattributes` keeps them `-text`).
 * E02's LegacyImporter tests read the same files.
 */
object LegacyFixtures {
    const val ROOT = "fixtures/legacy-v1"
    const val MANIFEST = "fixtures/legacy-v1.sha256"

    /**
     * Directory holding [ROOT] on the file system. Inside this module the resources are a directory; other
     * modules' tests (e.g. `:app`) see them inside the `:core:testing` jar, so they are copied byte-for-byte
     * to a temporary directory once per JVM. [digests] then guards the copy as well.
     */
    fun directory(): File = extracted

    private val extracted: File by lazy {
        val url = requireNotNull(LegacyFixtures::class.java.classLoader.getResource(ROOT)) { "$ROOT is not on the classpath" }
        if (url.protocol == "file") return@lazy File(url.toURI())
        val jar = (url.openConnection() as JarURLConnection).apply { useCaches = false }.jarFile
        val target = Files.createTempDirectory("enmath-legacy-v1").toFile()
        jar.use { file ->
            file.entries().asSequence().filter { !it.isDirectory && it.name.startsWith("$ROOT/") }.forEach { entry ->
                val out = File(target, entry.name.removePrefix("$ROOT/")).apply { parentFile.mkdirs() }
                file.getInputStream(entry).use { input -> out.outputStream().use { input.copyTo(it) } }
            }
        }
        target.also { dir -> Runtime.getRuntime().addShutdownHook(Thread { dir.deleteRecursively() }) }
    }

    fun sha256(file: File): String =
        MessageDigest.getInstance("SHA-256").digest(file.readBytes()).joinToString("") { "%02x".format(it) }

    /** Relative path -> SHA-256 for every fixture file, sorted, excluding the README. */
    fun digests(root: File = directory()): Map<String, String> =
        root.walkTopDown().filter { it.isFile && it.name != "README.md" }
            .associate { it.relativeTo(root).invariantSeparatorsPath to sha256(it) }
            .toSortedMap()
}
