package app.triplay.feature.online.data

import app.triplay.feature.music.playback.StreamHttp
import java.net.HttpURLConnection
import java.net.URL
import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException

/** Minimal HTTP client for the extractor, built on the platform's HttpURLConnection. */
internal class NewPipeDownloader : Downloader() {

    override fun execute(request: Request): Response {
        val connection = URL(request.url()).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = request.httpMethod()
            connection.connectTimeout = TIMEOUT_MS
            connection.readTimeout = TIMEOUT_MS
            connection.setRequestProperty(
                "User-Agent",
                StreamHttp.USER_AGENT,
            )
            request.headers().forEach { (name, values) ->
                values.forEachIndexed { index, value ->
                    if (index == 0) {
                        connection.setRequestProperty(
                            name,
                            value,
                        )
                    } else {
                        connection.addRequestProperty(
                            name,
                            value,
                        )
                    }
                }
            }
            request.dataToSend()?.let { data ->
                connection.doOutput = true
                connection.outputStream.use { it.write(data) }
            }

            val code = connection.responseCode
            if (code == HTTP_TOO_MANY_REQUESTS) {
                throw ReCaptchaException(
                    "reCaptcha challenge requested",
                    request.url(),
                )
            }
            val stream = if (code >=
                HTTP_BAD_REQUEST
            ) {
                connection.errorStream
            } else {
                connection.inputStream
            }
            val body = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            val headers = buildMap {
                connection.headerFields.forEach { (name, values) ->
                    if (name != null) {
                        put(
                            name,
                            values,
                        )
                    }
                }
            }
            return Response(
                code,
                connection.responseMessage.orEmpty(),
                headers,
                body,
                connection.url.toString(),
            )
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 30_000
        const val HTTP_BAD_REQUEST = 400
        const val HTTP_TOO_MANY_REQUESTS = 429
    }
}
