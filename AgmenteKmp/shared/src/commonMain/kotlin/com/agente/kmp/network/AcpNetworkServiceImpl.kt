package com.agente.kmp.network

import com.agente.kmp.models.*
import io.ktor.client.*
import io.ktor.client.plugins.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import io.ktor.client.plugins.logging.*

class AcpNetworkServiceImpl : NetworkService {
    private val client = HttpClient {
        install(WebSockets)
        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.INFO
        }
    }

    private var webSocketSession: WebSocketSession? = null
    private val _connectionState = MutableStateFlow(ConnectionState.DISCONNECTED)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()
    
    private val _incomingMessages = MutableSharedFlow<String>()
    override val incomingMessages: SharedFlow<String> = _incomingMessages.asSharedFlow()

    private var isConnected = false
    private val json = Json { encodeDefaults = true }

    override suspend fun connect(config: ServerConfiguration) {
        _connectionState.value = ConnectionState.CONNECTING
        try {
            val url = "${config.scheme}://${config.host}"
            val headers = mutableMapOf<String, String>()
            
            if (config.token.isNotEmpty()) {
                headers["Authorization"] = "Bearer ${config.token}"
            }
            
            if (config.cfAccessClientId.isNotEmpty() && config.cfAccessClientSecret.isNotEmpty()) {
                headers["CF-Access-Client-ID"] = config.cfAccessClientId
                headers["CF-Access-Client-Secret"] = config.cfAccessClientSecret
            }
            
            client.webSocket(urlString = url, headers = headers) {
                webSocketSession = this
                isConnected = true
                _connectionState.value = ConnectionState.CONNECTED

                // Listen for incoming messages
                for (frame in incoming) {
                    when (frame) {
                        is Frame.Text -> {
                            _incomingMessages.emit(frame.readText())
                        }
                        is Frame.Binary -> {
                            // Handle binary frames if needed
                        }
                        is Frame.Close -> {
                            isConnected = false
                            _connectionState.value = ConnectionState.DISCONNECTED
                            break
                        }
                        else -> {
                            // Handle other frame types
                        }
                    }
                }
            }
        } catch (e: Exception) {
            isConnected = false
            _connectionState.value = ConnectionState.ERROR
            throw ACPConnectionException("Failed to connect: ${e.message}", e)
        }
    }

    override suspend fun disconnect() {
        try {
            webSocketSession?.close()
            isConnected = false
            _connectionState.value = ConnectionState.DISCONNECTED
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.ERROR
        }
    }

    override suspend fun sendMessage(message: String) {
        if (!isConnected || webSocketSession == null) {
            throw ACPConnectionException("Not connected to WebSocket")
        }
        try {
            webSocketSession?.send(Frame.Text(message))
        } catch (e: Exception) {
            throw ACPConnectionException("Failed to send message: ${e.message}", e)
        }
    }

    override fun isConnected(): Boolean = isConnected

    override suspend fun initializeACP(payload: ACPInitializationPayload) {
        val message = json.encodeToString(payload)
        sendMessage(message)
    }

    override suspend fun createSession(payload: ACPSessionCreatePayload) {
        val message = """{"method":"session/create","params":${json.encodeToString(payload)}}"""
        sendMessage(message)
    }

    override suspend fun listSessions(payload: ACPSessionListPayload) {
        val message = """{"method":"session/list","params":${json.encodeToString(payload)}}"""
        sendMessage(message)
    }

    override suspend fun loadSession(payload: ACPSessionLoadPayload) {
        val message = """{"method":"session/load","params":${json.encodeToString(payload)}}"""
        sendMessage(message)
    }

    override suspend fun resumeSession(payload: ACPSessionResumePayload) {
        val message = """{"method":"session/resume","params":${json.encodeToString(payload)}}"""
        sendMessage(message)
    }

    override suspend fun cancelSession(payload: ACPSessionCancelPayload) {
        val message = """{"method":"session/cancel","params":${json.encodeToString(payload)}}"""
        sendMessage(message)
    }

    override suspend fun sendPrompt(prompt: String, sessionId: String?) {
        val params = if (sessionId != null) {
            """{"prompt":"$prompt","sessionId":"$sessionId"}"""
        } else {
            """{"prompt":"$prompt"}"""
        }
        val message = """{"method":"chat/send","params":$params}"""
        sendMessage(message)
    }
}