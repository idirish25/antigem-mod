package ai.antigem.analytics

import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/** Blocking calls, invoked on the worker dispatcher. No access to account or bridge clients. */
interface AnalyticsClient {
    fun checkIn(id: String): Int
    fun decline()
    fun forget(id: String): Int
}

class WorkerClient internal constructor(
    origin: String,
    private val version: String,
    private val platform: String,
    buildClient: (OkHttpClient.Builder) -> OkHttpClient
) : AnalyticsClient {
    constructor(origin: String, version: String, platform: String) :
        this(origin, version, platform, { it.build() })

    private val base = origin.toHttpUrl().also {
        require(it.isHttps && it.encodedPath == "/" && it.query == null && it.fragment == null &&
            it.username.isEmpty() && it.password.isEmpty())
    }
    private val client by lazy {
        val builder = OkHttpClient.Builder()
            .callTimeout(12, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .retryOnConnectionFailure(false)
            .addNetworkInterceptor { chain ->
                // OkHttp can otherwise follow a 503 with Retry-After: 0 even with connection retries off.
                val request = chain.request()
                if (request.tag(AtomicBoolean::class.java)?.getAndSet(true) == true) {
                    throw IOException("Analytics request already attempted")
                }
                chain.proceed(request.newBuilder().removeHeader("User-Agent").build())
            }
        buildClient(builder)
    }

    override fun checkIn(id: String): Int {
        if (!token.matches(id) || !release.matches(version) || platform !in platforms) return 400
        return post("check-in", """{"id":"$id","version":"$version","platform":"$platform"}""")
    }

    override fun forget(id: String): Int =
        if (token.matches(id)) post("forget", """{"id":"$id"}""") else 400

    override fun decline() {
        post("declined", null)
    }

    private fun post(path: String, json: String?): Int {
        val body = json?.toRequestBody("application/json".toMediaType()) ?: ByteArray(0).toRequestBody()
        val request = Request.Builder().url(base.newBuilder().addPathSegments("v1/$path").build())
            .tag(AtomicBoolean::class.java, AtomicBoolean()).post(body).build()
        return try {
            client.newCall(request).execute().use { it.code }
        } catch (_: IOException) {
            0
        }
    }

    private companion object {
        val platforms = setOf("android", "macos", "linux", "windows")
        val token = Regex("[0-9a-f]{64}")
        const val number = "(0|[1-9][0-9]{0,3})"
        val release = Regex("""$number\.$number\.$number(-(alpha|beta|rc)\.[1-9][0-9]{0,3})?""")
    }
}
