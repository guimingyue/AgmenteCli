package com.agente.kmp.viewmodel

import com.agente.kmp.models.ServerConfiguration
import com.agente.kmp.repository.ChatRepository
import com.agente.kmp.repository.ChatRepositoryImpl
import com.agente.kmp.repository.ChatSession
import com.agente.kmp.repository.ConnectionState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ChatViewModel {
    private val repository: ChatRepository = ChatRepositoryImpl()
    
    val sessions: StateFlow<List<com.agente.kmp.models.SessionSummary>> = repository.sessions
    val currentSession: StateFlow<ChatSession?> = repository.currentSession
    val connectionState: StateFlow<ConnectionState> = repository.connectionState
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()
    
    private var connectionJob: Job? = null
    
    fun connectToServer(config: ServerConfiguration) {
        connectionJob?.cancel()
        connectionJob = CoroutineScope(Dispatchers.Main).launch {
            _isLoading.value = true
            _error.value = null
            try {
                repository.connectToServer(config)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun disconnectFromServer() {
        CoroutineScope(Dispatchers.Main).launch {
            repository.disconnectFromServer()
        }
    }
    
    fun loadSessions() {
        if (repository.connectionState.value != ConnectionState.CONNECTED) return
        
        CoroutineScope(Dispatchers.Main).launch {
            _isLoading.value = true
            try {
                repository.loadSessions()
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun createNewSession(cwd: String = "/") {
        if (repository.connectionState.value != ConnectionState.CONNECTED) return
        
        CoroutineScope(Dispatchers.Main).launch {
            _isLoading.value = true
            try {
                repository.createNewSession(cwd)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun loadSession(sessionId: String) {
        if (repository.connectionState.value != ConnectionState.CONNECTED) return
        
        CoroutineScope(Dispatchers.Main).launch {
            _isLoading.value = true
            try {
                repository.loadSession(sessionId)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun resumeSession(sessionId: String) {
        if (repository.connectionState.value != ConnectionState.CONNECTED) return
        
        CoroutineScope(Dispatchers.Main).launch {
            _isLoading.value = true
            try {
                repository.resumeSession(sessionId)
            } catch (e: Exception) {
                _error.value = e.message
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun sendMessage(content: String) {
        if (repository.connectionState.value != ConnectionState.CONNECTED) return
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                repository.sendMessage(content)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
    
    fun cancelSession(sessionId: String) {
        if (repository.connectionState.value != ConnectionState.CONNECTED) return
        
        CoroutineScope(Dispatchers.Main).launch {
            try {
                repository.cancelSession(sessionId)
            } catch (e: Exception) {
                _error.value = e.message
            }
        }
    }
}