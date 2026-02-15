package com.agente.kmp.repository

import com.agente.kmp.models.*
import com.agente.kmp.network.NetworkService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ChatRepository {
    val sessions: StateFlow<List<SessionSummary>>
    val currentSession: StateFlow<ChatSession?>
    val connectionState: StateFlow<ConnectionState>
    
    suspend fun connectToServer(config: ServerConfiguration)
    suspend fun disconnectFromServer()
    suspend fun loadSessions()
    suspend fun createNewSession(cwd: String = "/")
    suspend fun loadSession(sessionId: String)
    suspend fun resumeSession(sessionId: String)
    suspend fun sendMessage(content: String)
    suspend fun cancelSession(sessionId: String)
}

enum class ConnectionState {
    DISCONNECTED, CONNECTING, CONNECTED, ERROR
}

data class ChatSession(
    val id: String,
    val title: String? = null,
    val messages: List<ChatMessage> = emptyList(),
    val agentProfile: AgentProfile? = null,
    val isStreaming: Boolean = false
)