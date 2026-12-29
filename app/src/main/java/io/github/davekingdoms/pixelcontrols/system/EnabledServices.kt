package io.github.davekingdoms.pixelcontrols.system

/**
 * The value of `enabled_accessibility_services`: component names separated by
 * colons, where the class may be shortened ("pkg/.Class").
 */
class EnabledServices(private val value: String?) {
    private val entries: List<String>
        get() = value.orEmpty().split(':').filter { it.isNotBlank() }

    fun contains(packageName: String, className: String): Boolean =
        entries.any { it.fullName() == "$packageName/$className" }

    /** The value that also turns on a service, keeping the others as they are. */
    fun plus(packageName: String, className: String): String =
        if (contains(packageName, className)) {
            value.orEmpty()
        } else {
            (entries + "$packageName/$className").joinToString(":")
        }

    private fun String.fullName(): String {
        val packageName = substringBefore('/')
        val className = substringAfter('/')
        return if (className.startsWith('.')) "$packageName/$packageName$className" else this
    }
}
