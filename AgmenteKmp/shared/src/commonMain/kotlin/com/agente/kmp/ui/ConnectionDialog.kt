package com.agente.kmp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.agente.kmp.models.ServerConfiguration
import com.agente.kmp.models.ServerType

@Composable
fun ConnectionDialog(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    onConnect: (ServerConfiguration) -> Unit
) {
    if (!isVisible) return

    var serverType by remember { mutableStateOf(ServerType.ACP) }
    var name by remember { mutableStateOf("Local Agent") }
    var scheme by remember { mutableStateOf("ws") }
    var host by remember { mutableStateOf("localhost:8080") }
    var token by remember { mutableStateOf("") }
    var cfAccessClientId by remember { mutableStateOf("") }
    var cfAccessClientSecret by remember { mutableStateOf("") }
    var workingDirectory by remember { mutableStateOf("/") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Connect to Server") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Server Type Selection
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RadioButton(
                        selected = serverType == ServerType.ACP,
                        onClick = { serverType = ServerType.ACP }
                    )
                    Text("ACP", modifier = Modifier.align(Alignment.CenterVertically))
                    
                    RadioButton(
                        selected = serverType == ServerType.CODEX_APP_SERVER,
                        onClick = { serverType = ServerType.CODEX_APP_SERVER }
                    )
                    Text("Codex App Server", modifier = Modifier.align(Alignment.CenterVertically))
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Connection Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = "$scheme://$host",
                    onValueChange = { 
                        // Parse scheme and host from input
                        val parts = it.split("://")
                        if (parts.size == 2) {
                            scheme = parts[0]
                            host = parts[1]
                        } else {
                            host = it
                        }
                    },
                    label = { Text("Host (e.g., ws://localhost:8080)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = token,
                    onValueChange = { token = it },
                    label = { Text("Token (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = cfAccessClientId,
                    onValueChange = { cfAccessClientId = it },
                    label = { Text("CF Access Client ID (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = cfAccessClientSecret,
                    onValueChange = { cfAccessClientSecret = it },
                    label = { Text("CF Access Client Secret (optional)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = workingDirectory,
                    onValueChange = { workingDirectory = it },
                    label = { Text("Working Directory") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val config = ServerConfiguration(
                        id = System.currentTimeMillis().toString(), // Generate unique ID
                        name = name,
                        scheme = scheme,
                        host = host,
                        token = token,
                        cfAccessClientId = cfAccessClientId,
                        cfAccessClientSecret = cfAccessClientSecret,
                        workingDirectory = workingDirectory,
                        serverType = serverType
                    )
                    onConnect(config)
                }
            ) {
                Text("Connect")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}