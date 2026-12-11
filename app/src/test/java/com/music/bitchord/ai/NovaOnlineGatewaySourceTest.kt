package com.music.bitchord.ai

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class NovaOnlineGatewaySourceTest {
    private lateinit var server: MockWebServer
    private lateinit var client: HttpClient

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        client = HttpClient(OkHttp)
    }

    @After
    fun tearDown() {
        client.close()
        server.shutdown()
    }

    @Test
    fun streamsOpenAiCompatibleServerSentEvents() = runBlocking {
        server.enqueue(
            MockResponse()
                .setHeader("Content-Type", "text/event-stream")
                .setBody(
                    "data: {\"choices\":[{\"delta\":{\"content\":\"Namaste \"}}]}\n\n" +
                        "data: {\"choices\":[{\"delta\":{\"content\":\"NOVA\"}}]}\n\n" +
                        "data: [DONE]\n\n",
                ),
        )
        val source = NovaOnlineGatewaySource(server.url("/").toString(), client)

        val chunks = source.streamReply(listOf(NovaAiMessage("user", "Hello"))).toList()

        assertEquals(listOf("Namaste ", "NOVA"), chunks)
        val request = server.takeRequest()
        assertEquals("/v1/chat/completions", request.path)
        assertEquals("POST", request.method)
        assertTrue(request.getHeader("Content-Type")!!.startsWith("application/json"))
        assertTrue(request.body.readUtf8().contains("\"stream\":true"))
        assertFalse(request.getHeader("Authorization").orEmpty().isNotBlank())
    }

    @Test
    fun refusesNonHttpsGateway() = runBlocking {
        val source = NovaOnlineGatewaySource("http://example.invalid", client)

        assertFalse(source.isConfigured())
    }

    @Test
    fun reportsHttpFailureBeforeAnyToken() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(503).setBody("temporarily unavailable"))
        val source = NovaOnlineGatewaySource(server.url("/").toString(), client)

        val failure = runCatching {
            source.streamReply(listOf(NovaAiMessage("user", "Hello"))).toList()
        }.exceptionOrNull()

        assertTrue(failure is IllegalStateException)
        assertTrue(failure!!.message.orEmpty().contains("503"))
    }
}
