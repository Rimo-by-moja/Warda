package io.github.rimo.warda.provider.tiktok

import io.github.rimo.warda.core.PostKind
import io.github.rimo.warda.core.VideoRef
import java.net.URI

/** A TikTok link found in text: either a post, or a short link that still has to be followed. */
sealed interface TikTokLink {
    data class Post(val ref: VideoRef) : TikTokLink
    data class Short(val url: String) : TikTokLink
}

object TikTokLinks {
    private val urlInText = Regex("""(?i)\b(?:https?://)?(?:www\.|m\.|vm\.|vt\.)?tiktok\.com/[^\s<>"']*""")
    private val hosts = setOf("tiktok.com", "www.tiktok.com", "m.tiktok.com")
    private val shortHosts = setOf("vm.tiktok.com", "vt.tiktok.com")
    private val postId = Regex("""\d{5,25}""")
    private val handle = Regex("""@[A-Za-z0-9_.]*""")

    fun find(text: String): TikTokLink? =
        urlInText.findAll(text).firstNotNullOfOrNull { match ->
            // A match preceded by these is part of another address, such as evil.com/tiktok.com/...
            val before = text.getOrNull(match.range.first - 1)
            if (before != null && before in "./@-_=?&#:") null else parse(match.value)
        }

    fun parse(candidate: String): TikTokLink? {
        val trimmed = candidate.trim().trimEnd('.', ',', ';', ')', ']', '!')
        val withScheme = if ("://" in trimmed) trimmed else "https://$trimmed"
        val uri = runCatching { URI(withScheme) }.getOrNull() ?: return null
        if (uri.scheme?.lowercase() !in setOf("http", "https")) return null
        if (uri.userInfo != null || uri.port != -1) return null
        val host = uri.host?.lowercase() ?: return null
        val path = uri.path.orEmpty().split('/').filter { it.isNotEmpty() }

        if (host in shortHosts) {
            return path.singleOrNull()?.let { TikTokLink.Short("https://$host/$it/") }
        }
        if (host !in hosts) return null
        if (path.size == 2 && path[0] == "t") {
            return TikTokLink.Short("https://www.tiktok.com/t/${path[1]}/")
        }
        return post(path)?.let { TikTokLink.Post(it) }
    }

    private fun post(path: List<String>): VideoRef? {
        // /@handle/video/{id} and /@handle/photo/{id}
        if (path.size == 3 && handle.matches(path[0])) {
            val kind = when (path[1]) {
                "video" -> PostKind.VIDEO
                "photo" -> PostKind.PHOTO
                else -> return null
            }
            return ref(path[2], kind, path[0])
        }
        // /player/v1/{id}, /embed/v2/{id}, /embed/{id}, /v/{id}.html
        val id = when {
            path.size == 3 && path[0] in setOf("player", "embed") -> path[2]
            path.size == 2 && path[0] == "embed" -> path[1]
            path.size == 2 && path[0] == "v" -> path[1].removeSuffix(".html")
            else -> return null
        }
        return ref(id, PostKind.VIDEO, "@")
    }

    private fun ref(id: String, kind: PostKind, handle: String): VideoRef? {
        if (!postId.matches(id)) return null
        val segment = if (kind == PostKind.PHOTO) "photo" else "video"
        // Rebuilt from validated parts, so tracking parameters are dropped.
        return VideoRef(id, kind, "https://www.tiktok.com/$handle/$segment/$id")
    }
}
