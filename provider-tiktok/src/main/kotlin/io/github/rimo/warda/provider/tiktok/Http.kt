package io.github.rimo.warda.provider.tiktok

import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class HttpResponse(val status: Int, val body: String, val location: String?)

/** A single request without following redirects. Throws [IOException] on transport errors. */
fun interface HttpFetcher {
    suspend fun get(url: String): HttpResponse
}

class UrlConnectionFetcher(private val userAgent: String) : HttpFetcher {
    override suspend fun get(url: String): HttpResponse = withContext(Dispatchers.IO) {
        val connection = URI(url).toURL().openConnection() as HttpURLConnection
        try {
            connection.instanceFollowRedirects = false
            connection.connectTimeout = TIMEOUT_MILLIS
            connection.readTimeout = TIMEOUT_MILLIS
            connection.setRequestProperty("User-Agent", userAgent)
            val status = connection.responseCode
            val body = if (status in 200..299) connection.inputStream.use(::readLimited) else ""
            HttpResponse(status, body, connection.getHeaderField("Location"))
        } finally {
            connection.disconnect()
        }
    }

    private fun readLimited(stream: InputStream): String {
        val output = ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        while (true) {
            val read = stream.read(buffer)
            if (read < 0) break
            if (output.size() + read > MAX_BODY_BYTES) throw IOException("Response too large")
            output.write(buffer, 0, read)
        }
        return output.toString(Charsets.UTF_8.name())
    }

    private companion object {
        const val TIMEOUT_MILLIS = 10_000
        const val MAX_BODY_BYTES = 512 * 1024
    }
}
