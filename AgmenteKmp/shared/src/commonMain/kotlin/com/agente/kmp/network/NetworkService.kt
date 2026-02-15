package com.agente.kmp.network

import com.agente.kmp.models.*
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

interface NetworkService {
    val connectionState: StateFlow<ConnectionState>
    val incomingMessages: SharedFlow<String>
    
    suspend fun connect(config: ServerConfiguration)
    suspend fun disconnect()
    suspend fun sendMessage(message: String)
    fun isConnected(): Boolean
    
    // ACP-specific methods
    suspend fun initializeACP(payload: ACPInitializationPayload)
    suspend fun createSession(payload: ACPSessionCreatePayload)
    suspend fun listSessions(payload: ACPSessionListPayload)
    suspend fun loadSession(payload: ACPSessionLoadPayload)
    suspend fun resumeSession(payload: ACPSessionResumePayload)
    suspend fun cancelSession(payload: ACPSessionCancelPayload)
    
    // Additional methods for handling different message types
    suspend fun sendPrompt(prompt: String, sessionId: String? = null)
}

enum class ConnectionState {
    DISCONNECTED, CONNECTING, CONNECTED, ERROR
}