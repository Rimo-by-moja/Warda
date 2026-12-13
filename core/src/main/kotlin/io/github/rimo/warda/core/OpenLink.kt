package io.github.rimo.warda.core

sealed interface OpenResult {
    /** The video can be played. [metadataAvailable] is false if only the link is known. */
    data class Opened(val videoId: String, val metadataAvailable: Boolean) : OpenResult
    data object Unsupported : OpenResult
    data object NetworkError : OpenResult
    data object Unavailable : OpenResult
}

/** Turns pasted or shared text into a locally saved, playable video. */
class OpenLink(
    private val provider: ContentProvider,
    private val repository: VideoRepository,
    private val clock: () -> Long,
) {
    suspend operator fun invoke(text: String): OpenResult {
        val ref = when (val resolved = provider.resolve(text)) {
            is ResolveResult.Success -> resolved.ref
            ResolveResult.Unsupported -> return OpenResult.Unsupported
            ResolveResult.NetworkError -> return OpenResult.NetworkError
        }
        val metadata = when (val result = provider.metadata(ref)) {
            is MetadataResult.Found -> result.metadata
            MetadataResult.Unavailable -> return OpenResult.Unavailable
            // Metadata is a nice-to-have; the player can still try the video.
            MetadataResult.Failed -> null
        }
        repository.save(ref, metadata ?: VideoMetadata(), clock())
        return OpenResult.Opened(ref.id, metadataAvailable = metadata != null)
    }
}
