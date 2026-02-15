package com.agente.kmp.repository

import com.agente.kmp.models.*
import com.agente.kmp.network.AcpNetworkServiceImpl
import com.agente.kmp.network.NetworkService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import kotlinx.serialization.json.*

class ChatRepositoryImpl : ChatRepository {
    private val networkService: NetworkService = AcpNetworkServiceImpl()
    
    private val _sessions = MutableStateFlow<List<SessionSummary>>(emptyList())
    override val sessions: StateFlow<List<SessionSummary>> = _sessions.asStateFlow()
    
    private val _currentSession = MutableStateFlow<ChatSession?>(null)
    override val currentSession: StateFlow<ChatSession?> = _currentSession.asStateFlow()
    
    override val connectionState: StateFlow<ConnectionState> = networkService.connectionState.map { state ->
        when (state) {
            com.agente.kmp.network.ConnectionState.DISCONNECTED -> ConnectionState.DISCONNECTED
            com.agente.kmp.network.ConnectionState.CONNECTING -> ConnectionState.CONNECTING
            com.agente.kmp.network.ConnectionState.CONNECTED -> ConnectionState.CONNECTED
            com.agente.kmp.network.ConnectionState.ERROR -> ConnectionState.ERROR
        }
    }.stateIn(
        scope = CoroutineScope(Dispatchers.Default),
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ConnectionState.DISCONNECTED
    )
    
    private var serverConfig: ServerConfiguration? = null
    private val json = Json { ignoreUnknownKeys = true }
    
    init {
        // Listen to incoming messages and update state accordingly
        CoroutineScope(Dispatchers.Main).launch {
            networkService.incomingMessages.collect { message ->
                handleIncomingMessage(message)
            }
        }
    }
    
    override suspend fun connectToServer(config: ServerConfiguration) {
        serverConfig = config
        networkService.connect(config)
    }
    
    override suspend fun disconnectFromServer() {
        networkService.disconnect()
        _currentSession.value = null
    }
    
    override suspend fun loadSessions() {
        val config = serverConfig ?: throw IllegalStateException("Not connected to server")
        val payload = ACPSessionListPayload(workingDirectory = config.workingDirectory)
        (networkService as AcpNetworkServiceImpl).listSessions(payload)
    }
    
    override suspend fun createNewSession(cwd: String) {
        val config = serverConfig ?: throw IllegalStateException("Not connected to server")
        val payload = ACPSessionCreatePayload(
            workingDirectory = cwd,
            mcpServers = emptyList()
        )
        (networkService as AcpNetworkServiceImpl).createSession(payload)
        
        // Initialize a new session in our state
        _currentSession.value = ChatSession(
            id = "", // Will be updated when we receive the session ID from the server
            messages = listOf(),
            isStreaming = true
        )
    }
    
    override suspend fun loadSession(sessionId: String) {
        val config = serverConfig ?: throw IllegalStateException("Not connected to server")
        val payload = ACPSessionLoadPayload(
            sessionId = sessionId,
            workingDirectory = config.workingDirectory
        )
        (networkService as AcpNetworkServiceImpl).loadSession(payload)
    }
    
    override suspend fun resumeSession(sessionId: String) {
        val config = serverConfig ?: throw IllegalStateException("Not connected to server")
        val payload = ACPSessionResumePayload(
            sessionId = sessionId,
            workingDirectory = config.workingDirectory,
            mcpServers = emptyList()
        )
        (networkService as AcpNetworkServiceImpl).resumeSession(payload)
    }
    
    override suspend fun sendMessage(content: String) {
        val currentSess = _currentSession.value
        if (currentSess != null) {
            (networkService as AcpNetworkServiceImpl).sendPrompt(content, currentSess.id)
        } else {
            (networkService as AcpNetworkServiceImpl).sendPrompt(content, null)
        }
    }
    
    override suspend fun cancelSession(sessionId: String) {
        val payload = ACPSessionCancelPayload(sessionId = sessionId)
        (networkService as AcpNetworkServiceImpl).cancelSession(payload)
    }
    
    private fun handleIncomingMessage(message: String) {
        try {
            val jsonObject = json.parseToJsonElement(message) as? JsonObject ?: return
            
            // Check if this is a response to a method call
            val method = jsonObject["method"]?.toString()?.removeSurrounding("\"")
            val result = jsonObject["result"]
            val error = jsonObject["error"]
            
            when (method) {
                "session/list" -> {
                    if (result != null) {
                        handleSessionListResponse(result)
                    }
                }
                "session/create", "session/load", "session/resume" -> {
                    if (result != null) {
                        handleSessionResponse(method, result)
                    }
                }
                "chat/send" -> {
                    if (result != null) {
                        handleChatResponse(result)
                    }
                }
                else -> {
                    // Handle other message types
                    handleGeneralMessage(jsonObject)
                }
            }
        } catch (e: Exception) {
            println("Error parsing incoming message: ${e.message}")
        }
    }
    
    private fun handleSessionListResponse(result: JsonElement) {
        try {
            val sessionsArray = (result as? JsonObject)?.get("sessions") as? JsonArray
            if (sessionsArray != null) {
                val sessionSummaries = sessionsArray.mapNotNull { element ->
                    val obj = element as? JsonObject
                    if (obj != null) {
                        SessionSummary(
                            id = obj["id"]?.toString()?.removeSurrounding("\"") ?: "",
                            title = obj["title"]?.toString()?.removeSurrounding("\""),
                            cwd = obj["cwd"]?.toString()?.removeSurrounding("\""),
                            updatedAt = null // Parse date if available
                        )
                    } else null
                }
                _sessions.value = sessionSummaries
            }
        } catch (e: Exception) {
            println("Error handling session list response: ${e.message}")
        }
    }
    
    private fun handleSessionResponse(method: String, result: JsonElement) {
        try {
            val resultObj = result as? JsonObject
            val sessionId = resultObj?.get("sessionId")?.toString()?.removeSurrounding("\"") ?: ""
            
            when (method) {
                "session/create" -> {
                    _currentSession.value = ChatSession(
                        id = sessionId,
                        messages = listOf(),
                        isStreaming = true
                    )
                }
                "session/load", "session/resume" -> {
                    _currentSession.value = ChatSession(
                        id = sessionId,
                        messages = listOf(),
                        isStreaming = true
                    )
                    // Load messages for the session if available in result
                }
            }
        } catch (e: Exception) {
            println("Error handling session response: ${e.message}")
        }
    }
    
    private fun handleChatResponse(result: JsonElement) {
        try {
            // Handle chat response - this would typically contain the assistant's reply
            val currentSess = _currentSession.value
            if (currentSess != null) {
                // Add the response to the current session
                val newMessage = ChatMessage(
                    id = "", // Generate or extract ID
                    role = ChatMessage.Role.ASSISTANT,
                    content = result.toString(), // Extract actual content
                    isStreaming = false
                )
                
                val updatedMessages = currentSess.messages + newMessage
                _currentSession.value = currentSess.copy(
                    messages = updatedMessages,
                    isStreaming = false
                )
            }
        } catch (e: Exception) {
            println("Error handling chat response: ${e.message}")
        }
    }
    
    private fun handleGeneralMessage(jsonObject: JsonObject) {
        // Handle other types of messages that don't fit the standard RPC pattern
        val currentSess = _currentSession.value
        if (currentSess != null) {
            // Process the message based on its content
            val updatedMessages = currentSess.messages + parseMessageFromJson(jsonObject)
            _currentSession.value = currentSess.copy(messages = updatedMessages)
        }
    }
    
    private fun parseMessageFromJson(jsonObj: JsonObject): ChatMessage {
        // Basic parsing - in a real implementation, this would be more sophisticated
        return ChatMessage(
            id = jsonObj["id"]?.toString()?.removeSurrounding("\"") ?: "",
            role = ChatMessage.Role.ASSISTANT,
            content = jsonObj.toString(),
            isStreaming = false
        )
    }
}