package io.github.rimo.warda.provider.tiktok

import io.github.rimo.warda.core.ContentProvider
import io.github.rimo.warda.core.Logger
import io.github.rimo.warda.core.MetadataResult
import io.github.rimo.warda.core.ResolveResult
import io.github.rimo.warda.core.VideoMetadata
import io.github.rimo.warda.core.VideoRef
import java.io.IOException
import java.net.URI
import java.net.URLEncoder
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Uses only what TikTok documents for embedding: shared links and the public oEmbed endpoint.
 * No private endpoints and no page scraping.
 */
class TikTokContentProvider(
    private val http: HttpFetcher,
    private val logger: Logger,
) : ContentProvider {

    override suspend fun resolve(text: String): ResolveResult =
        when (val link = TikTokLinks.find(text)) {
            null -> ResolveResult.Unsupported
            is TikTokLink.Post -> ResolveResult.Success(link.ref)
            is TikTokLink.Short -> follow(link.url)
        }

    /** Reads redirect headers only, and only ever requests TikTok hosts. */
    private suspend fun follow(start: String): ResolveResult {
        var url = start
        repeat(MAX_REDIRECTS) {
            val response = try {
                http.get(url)
            } catch (e: IOException) {
                logger.warn("Could not follow a short link", e)
                return ResolveResult.NetworkError
            }
            if (response.status !in 300..399) return ResolveResult.Unsupported
            val location = response.location ?: return ResolveResult.Unsupported
            val target = runCatching { URI(url).resolve(location) }.getOrNull()
                ?: return ResolveResult.Unsupported
            when (val link = TikTokLinks.parse(target.toString())) {
                is TikTokLink.Post -> return ResolveResult.Success(link.ref)
                is TikTokLink.Short -> url = link.url
                null -> return ResolveResult.Unsupported
            }
        }
        return ResolveResult.Unsupported
    }

    override suspend fun metadata(ref: VideoRef): MetadataResult {
        val query = URLEncoder.encode(ref.url, Charsets.UTF_8.name())
        val response = try {
            http.get("$OEMBED_ENDPOINT?url=$query")
        } catch (e: IOException) {
            logger.warn("oEmbed request failed", e)
            return MetadataResult.Failed
        }
        return when (response.status) {
            200 -> parseOEmbed(response.body)?.let(MetadataResult::Found) ?: MetadataResult.Failed
            // oEmbed does not document its errors, so only "not found" is treated as final.
            404 -> MetadataResult.Unavailable
            else -> MetadataResult.Failed
        }
    }

    private fun parseOEmbed(body: String): VideoMetadata? {
        val root = runCatching { Json.parseToJsonElement(body) }.getOrNull() as? JsonObject
            ?: return null
        fun text(key: String): String? =
            (root[key] as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull
                ?.takeIf { it.isNotBlank() }

        val caption = text("title")
        return VideoMetadata(
            caption = caption,
            authorName = text("author_name"),
            authorHandle = text("author_unique_id"),
            hashtags = caption?.let(Hashtags::extract).orEmpty(),
        )
    }

    private companion object {
        const val OEMBED_ENDPOINT = "https://www.tiktok.com/oembed"
        const val MAX_REDIRECTS = 5
    }
}
