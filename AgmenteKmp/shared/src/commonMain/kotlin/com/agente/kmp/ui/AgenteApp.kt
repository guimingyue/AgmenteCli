package com.agente.kmp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.agente.kmp.models.ChatMessage
import com.agente.kmp.models.ServerConfiguration
import com.agente.kmp.models.ServerType
import com.agente.kmp.viewmodel.ChatViewModel

@Composable
fun AgenteApp() {
    val viewModel = remember { ChatViewModel() }
    val connectionState by viewModel.connectionState.collectAsState()
    val sessions by viewModel.sessions.collectAsState()
    val currentSession by viewModel.currentSession.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    
    var showConnectionDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Top
    ) {
        TopBar(
            connectionState = connectionState, 
            onConnectClick = { showConnectionDialog = true }
        )
        
        ConnectionDialog(
            isVisible = showConnectionDialog,
            onDismiss = { showConnectionDialog = false },
            onConnect = { config ->
                viewModel.connectToServer(config)
                showConnectionDialog = false
            }
        )
        
        if (error != null) {
            ErrorBanner(error = error!!, onDismiss = { 
                // Clear error
            })
        }
        
        if (currentSession == null) {
            // Show session selection screen
            SessionScreen(
                sessions = sessions,
                isLoading = isLoading,
                onRefresh = { viewModel.loadSessions() },
                onCreateNewSession = { viewModel.createNewSession() },
                onLoadSession = { sessionId -> viewModel.loadSession(sessionId) }
            )
        } else {
            // Show chat screen
            ChatScreen(
                session = currentSession!!,
                onSendMessage = { message -> viewModel.sendMessage(message) },
                onBack = { 
                    // Reset current session
                }
            )
        }
    }
}

@Composable
fun TopBar(connectionState: com.agente.kmp.repository.ConnectionState, onConnectClick: () -> Unit) {
    TopAppBar(
        title = { Text("Agente") },
        actions = {
            Button(
                onClick = onConnectClick,
                enabled = connectionState != com.agente.kmp.repository.ConnectionState.CONNECTING
            ) {
                Text(
                    when (connectionState) {
                        com.agente.kmp.repository.ConnectionState.DISCONNECTED -> "Connect"
                        com.agente.kmp.repository.ConnectionState.CONNECTING -> "Connecting..."
                        com.agente.kmp.repository.ConnectionState.CONNECTED -> "Connected"
                        com.agente.kmp.repository.ConnectionState.ERROR -> "Error"
                    }
                )
            }
        }
    )
}

@Composable
fun ErrorBanner(error: String, onDismiss: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = error,
                color = MaterialTheme.colorScheme.onError,
                style = MaterialTheme.typography.bodyMedium
            )
            IconButton(onClick = onDismiss) {
                Text("Dismiss")
            }
        }
    }
}

@Composable
fun SessionScreen(
    sessions: List<com.agente.kmp.models.SessionSummary>,
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onCreateNewSession: () -> Unit,
    onLoadSession: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Button(onClick = onRefresh) {
                Text("Refresh")
            }
            Button(onClick = onCreateNewSession) {
                Text("New Session")
            }
        }
        
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sessions) { session ->
                    SessionItem(
                        session = session,
                        onClick = { onLoadSession(session.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun SessionItem(
    session: com.agente.kmp.models.SessionSummary,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = session.title ?: "Untitled Session",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (session.cwd != null) {
                Text(
                    text = "Working Directory: ${session.cwd}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (session.updatedAt != null) {
                Text(
                    text = "Updated: ${session.updatedAt}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ChatScreen(
    session: com.agente.kmp.repository.ChatSession,
    onSendMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Messages list
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(session.messages) { message ->
                MessageItem(message = message)
            }
        }
        
        // Input area
        MessageInput(
            onSendMessage = onSendMessage,
            isSending = session.isStreaming
        )
    }
}

@Composable
fun MessageItem(message: ChatMessage) {
    val alignment = if (message.role == ChatMessage.Role.USER) {
        Alignment.End
    } else {
        Alignment.Start
    }

    val backgroundColor = if (message.role == ChatMessage.Role.USER) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = if (message.role == ChatMessage.Role.USER) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.role == ChatMessage.Role.USER) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {
        Card(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .defaultMinSize(minHeight = 40.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundColor)
        ) {
            Column(
                modifier = Modifier.padding(12.dp)
            ) {
                // Display message content
                Text(
                    text = message.content,
                    color = contentColor,
                    style = MaterialTheme.typography.bodyMedium
                )

                // Display segments (thoughts, tool calls, etc.)
                message.segments.forEach { segment ->
                    when (segment.kind) {
                        com.agente.kmp.models.AssistantSegment.Kind.MESSAGE -> {
                            Text(
                                text = segment.text,
                                color = contentColor,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        com.agente.kmp.models.AssistantSegment.Kind.THOUGHT -> {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Text(
                                        text = "🤔 Thinking...",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = segment.text,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                        com.agente.kmp.models.AssistantSegment.Kind.TOOL_CALL -> {
                            segment.toolCall?.let { toolCall ->
                                ToolCallItem(toolCall = toolCall)
                            }
                        }
                    }
                }

                // Show loading indicator if message is streaming
                if (message.isStreaming) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                    )
                }

                // Show error indicator if message has error
                if (message.isError) {
                    Text(
                        text = "❌ Error processing message",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun ToolCallItem(toolCall: com.agente.kmp.models.ToolCallDisplay) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = toolCall.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            if (toolCall.output != null) {
                Text(
                    text = toolCall.output,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun MessageInput(
    onSendMessage: (String) -> Unit,
    isSending: Boolean
) {
    var message by remember { mutableStateOf("") }
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = message,
            onValueChange = { message = it },
            modifier = Modifier.weight(1f),
            placeholder = { Text("Type your message...") },
            enabled = !isSending,
            singleLine = false,
            maxLines = 4
        )
        
        IconButton(
            onClick = {
                if (message.isNotBlank() && !isSending) {
                    onSendMessage(message)
                    message = ""
                }
            },
            enabled = message.isNotBlank() && !isSending
        ) {
            Icon(
                imageVector = Icons.Default.Send,
                contentDescription = "Send message"
            )
        }
    }
}