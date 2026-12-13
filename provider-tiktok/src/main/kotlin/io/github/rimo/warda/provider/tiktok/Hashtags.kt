package io.github.rimo.warda.provider.tiktok

internal object Hashtags {
    private val pattern = Regex("""#([\p{L}\p{M}\p{N}_]+)""")

    fun extract(text: String): List<String> =
        pattern.findAll(text).map { it.groupValues[1].lowercase() }.distinct().toList()
}
