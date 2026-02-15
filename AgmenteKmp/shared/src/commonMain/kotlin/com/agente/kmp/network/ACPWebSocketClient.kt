package com.agente.kmp.network

import io.ktor.client.*
import io.ktor.client.plugins.websocket.*
import io.ktor.websocket.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import io.ktor.client.plugins.logging.*

class ACPWebSocketClient {
    private val client = HttpClient {
        install(WebSockets)
        install(Logging) {
            logger = Logger.DEFAULT
            level = LogLevel.INFO
        }
    }
    
    private var webSocketSession: WebSocketSession? = null
    private val _incomingMessages = MutableSharedFlow<String>()
    val incomingMessages = _incomingMessages.asSharedFlow()
    
    private var isConnected = false
    
    suspend fun connect(url: String, headers: Map<String, String> = emptyMap()) {
        try {
            client.webSocket(urlString = url, headers = headers) {
                webSocketSession = this
                isConnected = true
                
                // Listen for incoming messages
                for (frame in incoming) {
                    when (frame) {
                        is Frame.Text -> {
                            _incomingMessages.emit(frame.readText())
                        }
                        is Frame.Binary -> {
                            // Handle binary frames if needed
                        }
                        else -> {
                            // Handle other frame types
                        }
                    }
                }
            }
        } catch (e: Exception) {
            isConnected = false
            throw ACPConnectionException("Failed to connect: ${e.message}", e)
        }
    }
    
    suspend fun sendMessage(message: String) {
        if (!isConnected || webSocketSession == null) {
            throw ACPConnectionException("Not connected to WebSocket")
        }
        try {
            webSocketSession?.send(Frame.Text(message))
        } catch (e: Exception) {
            throw ACPConnectionException("Failed to send message: ${e.message}", e)
        }
    }
    
    fun isConnected(): Boolean = isConnected
    
    suspend fun disconnect() {
        try {
            webSocketSession?.close()
            isConnected = false
        } catch (e: Exception) {
            // Log error but don't throw since we're disconnecting anyway
        }
    }
    
    suspend fun sendPing() {
        if (isConnected && webSocketSession != null) {
            webSocketSession?.ping()
        }
    }
}

class ACPConnectionException(message: String, cause: Throwable? = null) : Exception(message, cause)