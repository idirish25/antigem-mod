package ai.antigem.analytics

import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

/** Exercise the real OkHttp wire format against an in-process, loopback-only service. */
class WorkerClientTest {
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    private val requests = CopyOnWriteArrayList<Triple<String, Set<String>, String>>()
    private val token = "a".repeat(64)
    @Volatile private var status = 204
    private val client = WorkerClient("https://example.invalid", "3.0.0-beta.8", "android") { builder ->
        builder.addInterceptor { chain ->
            val base = "http://127.0.0.1:${server.address.port}/".toHttpUrl()
            val request = chain.request()
            val target = base.newBuilder().encodedPath(request.url.encodedPath)
                .encodedQuery(request.url.encodedQuery).build()
            chain.proceed(request.newBuilder().url(target).build())
        }.build()
    }

    @Before fun start() {
        server.createContext("/") { exchange ->
            val body = exchange.requestBody.bufferedReader().use { it.readText() }
            requests.add(Triple("${exchange.requestMethod} ${exchange.requestURI}",
                exchange.requestHeaders.keys.map { it.lowercase() }.toSet(), body))
            if (status == 503) exchange.responseHeaders.add("Retry-After", "0")
            if (status == 302) exchange.responseHeaders.add("Location", "/redirect")
            exchange.sendResponseHeaders(status, -1)
            exchange.close()
        }
        server.start()
    }

    @After fun stop() { server.stop(0) }

    @Test fun noIdentityNoMetadataAndNoFollowUpsForDeclines() {
        for (code in listOf(204, 302, 429, 503)) {
            status = code
            client.decline()
        }
        assertEquals(4, requests.size)
        for ((path, headers, body) in requests) {
            assertEquals("POST /v1/declined", path)
            assertEquals("", body)
            assertTrue(headers.all { it in setOf("host", "connection", "accept-encoding", "content-length") })
        }
    }

    @Test fun onlyContractFieldsReachNetwork() {
        assertEquals(204, client.checkIn(token))
        assertEquals(204, client.forget(token))
        assertEquals(400, client.checkIn("raw-id"))
        assertEquals(400, client.forget("invalid"))
        assertEquals(2, requests.size)
        assertEquals("POST /v1/check-in", requests.first().first)
        assertEquals("""{"id":"$token","version":"3.0.0-beta.8","platform":"android"}""", requests.first().third)
        assertEquals("POST /v1/forget", requests.last().first)
        assertEquals("""{"id":"$token"}""", requests.last().third)
    }
}
