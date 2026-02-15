package com.agente.kmp.models

import kotlinx.serialization.Serializable
import kotlinx.datetime.LocalDateTime

@Serializable
data class ServerConfiguration(
    val id: String = "",
    val name: String = "",
    val scheme: String = "ws",
    val host: String = "",
    val token: String = "",
    val cfAccessClientId: String = "",
    val cfAccessClientSecret: String = "",
    val workingDirectory: String = "/",
    val serverType: ServerType = ServerType.ACP
)

@Serializable
enum class ServerType {
    ACP,
    CODEX_APP_SERVER
}

@Serializable
data class SessionSummary(
    val id: String,
    val title: String? = null,
    val cwd: String? = null,
    val updatedAt: LocalDateTime? = null
)

@Serializable
data class ChatMessage(
    val id: String = "",
    val role: Role,
    val content: String = "",
    val isStreaming: Boolean = false,
    val segments: List<AssistantSegment> = emptyList(),
    val images: List<ChatImageData> = emptyList(),
    val isError: Boolean = false
) {
    @Serializable
    enum class Role {
        USER, ASSISTANT, SYSTEM
    }
}

@Serializable
data class AssistantSegment(
    val id: String = "",
    val kind: Kind,
    val text: String = "",
    val toolCall: ToolCallDisplay? = null
) {
    @Serializable
    enum class Kind {
        MESSAGE, THOUGHT, TOOL_CALL
    }
}

@Serializable
data class ToolCallDisplay(
    val toolCallId: String? = null,
    val title: String = "",
    val kind: String? = null,
    val status: String? = null,
    val output: String? = null,
    val permissionOptions: List<PermissionOption>? = null,
    val acpPermissionRequestId: String? = null,
    val permissionRequestId: String? = null,
    val approvalRequestId: String? = null,
    val approvalKind: String? = null,
    val approvalReason: String? = null,
    val approvalCommand: String? = null,
    val approvalCwd: String? = null
)

@Serializable
data class PermissionOption(
    val id: String,
    val label: String
)

@Serializable
data class ChatImageData(
    val mimeType: String,
    val base64Data: String,
    val sizeDescription: String
)

@Serializable
data class AgentProfile(
    val name: String,
    val version: String? = null,
    val capabilities: AgentCapabilities = AgentCapabilities(),
    val displayName: String = "",
    val requiresUnescapedSlashesInJSONRPC: Boolean = false,
    val modes: List<AgentModeOption> = emptyList()
)

@Serializable
data class AgentCapabilities(
    val listSessions: Boolean = false,
    val loadSession: Boolean = false,
    val resumeSession: Boolean = false,
    val promptCapabilities: PromptCapabilities = PromptCapabilities()
)

@Serializable
data class PromptCapabilities(
    val image: Boolean = false
)

@Serializable
data class AgentModeOption(
    val id: String,
    val name: String,
    val description: String? = null
)

@Serializable
data class LogLine(
    val id: String = "",
    val timestamp: LocalDateTime,
    val message: String
)

@Serializable
data class ACPInitializationPayload(
    val protocolVersion: Int,
    val clientName: String,
    val clientVersion: String,
    val clientCapabilities: Map<String, Any> = mapOf()
)

@Serializable
data class ACPSessionCreatePayload(
    val workingDirectory: String,
    val mcpServers: List<String> = emptyList()
)

@Serializable
data class ACPSessionLoadPayload(
    val sessionId: String,
    val workingDirectory: String
)

@Serializable
data class ACPSessionListPayload(
    val workingDirectory: String
)

@Serializable
data class ACPSessionResumePayload(
    val sessionId: String,
    val workingDirectory: String,
    val mcpServers: List<String> = emptyList()
)

@Serializable
data class ACPSessionCancelPayload(
    val sessionId: String
)

@Serializable
data class ACPPermissionRequest(
    val id: String,
    val method: String,
    val params: Map<String, Any>
)