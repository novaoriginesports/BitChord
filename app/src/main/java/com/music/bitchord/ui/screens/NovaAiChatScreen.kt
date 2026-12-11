package com.music.bitchord.ui.screens

import androidx.compose.foundation.background
import com.music.bitchord.ai.NovaAiModelCatalog
import com.music.bitchord.ai.NovaModelDownloadManager
import com.music.bitchord.ai.NovaModelDownloadState
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.flow.collect
import com.music.bitchord.BuildConfig
import com.music.bitchord.ai.NovaAiMessage
import com.music.bitchord.ai.NovaAiChatHistory
import com.music.bitchord.ai.NovaOnlineGatewaySource
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * NOVA AI chat surface. Online streaming uses the NOVA-managed gateway when a
 * public HTTPS URL is supplied at build time. The local model download is kept
 * separate until its native inference runtime is available.
 */
@Composable
fun NovaAiChatScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var prompt by rememberSaveable { mutableStateOf("") }
    var chatMessages by remember(context) { mutableStateOf(NovaAiChatHistory.load(context)) }
    var sending by remember { mutableStateOf(false) }
    var sendError by remember { mutableStateOf<String?>(null) }
    val gatewayUrl = BuildConfig.NOVA_AI_GATEWAY_URL
    val httpClient = remember { HttpClient(OkHttp) }
    val onlineSource = remember(gatewayUrl, httpClient) {
        NovaOnlineGatewaySource(gatewayUrl, httpClient)
    }
    DisposableEffect(httpClient) {
        onDispose { httpClient.close() }
    }
    val downloadManager = remember(context) { NovaModelDownloadManager(context) }
    val downloadState by downloadManager.state.collectAsState()
    val downloadScope = rememberCoroutineScope()
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    val isDownloading = downloadState is NovaModelDownloadState.Downloading
    val isModelReady = downloadState is NovaModelDownloadState.Ready
    LaunchedEffect(downloadManager) {
        downloadManager.refreshInstalledModel(NovaAiModelCatalog.qwen25_05bInstructQ4Km)
    }
    val background = MaterialTheme.colorScheme.background
    val accent = Color(0xFFB89AFF)

    Surface(modifier = modifier.fillMaxSize(), color = background) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF211638),
                            background,
                            background,
                        ),
                    ),
                )
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 28.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NOVA AI",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                    )
                    Text(
                        text = "Your personal music companion",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (chatMessages.isNotEmpty()) {
                    TextButton(
                        enabled = !sending,
                        onClick = {
                            chatMessages = emptyList()
                            NovaAiChatHistory.clear(context)
                            sendError = null
                        },
                    ) { Text("Clear") }
                }
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(accent.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                    )
                }
            }

            Spacer(Modifier.size(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(accent.copy(alpha = 0.14f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Text(
                        text = "Meet your music AI",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Ask for moods, artists, playlists and music discovery ideas.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("NOVA AI modes", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Online chat uses NOVA gateway when deployed. Offline model download is available, but local answering still needs the native inference runtime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("NOVA local model", fontWeight = FontWeight.SemiBold)
                    Text(
                        "Qwen 2.5 • 0.5B • Q4_K_M • 491 MB",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    when (val state = downloadState) {
                        is NovaModelDownloadState.Downloading -> {
                            val progress = (state.receivedBytes.toFloat() / state.totalBytes)
                                .coerceIn(0f, 1f)
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Text(
                                "Downloading ${(progress * 100).toInt()}% • " +
                                    "${state.receivedBytes / (1024 * 1024)} / " +
                                    "${state.totalBytes / (1024 * 1024)} MB",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        is NovaModelDownloadState.Ready -> {
                            Text(
                                "Model file downloaded and SHA-256 verified. Offline chat runtime is not connected yet.",
                                color = Color(0xFF65C98B),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        is NovaModelDownloadState.Failed -> {
                            Text(
                                "Download failed: ${state.reason}",
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        NovaModelDownloadState.Idle -> {
                            Text(
                                "Download once to keep the model in NOVA's private storage. Wi-Fi recommended.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Button(
                        onClick = {
                            downloadJob = downloadScope.launch {
                                try {
                                    downloadManager.download(NovaAiModelCatalog.qwen25_05bInstructQ4Km)
                                } finally {
                                    downloadJob = null
                                }
                            }
                        },
                        enabled = !isDownloading && !isModelReady,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                    ) {
                        Text(
                            when {
                                isModelReady -> "Model file verified • runtime pending"
                                downloadState is NovaModelDownloadState.Failed -> "Retry model download"
                                else -> "Download AI model • 491 MB"
                            },
                            color = Color(0xFF17121F),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (isDownloading) {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { downloadJob?.cancel() },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text("Cancel download")
                        }
                    }
                }
            }

            if (chatMessages.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    chatMessages.forEach { message ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (message.role == "user") accent.copy(alpha = 0.18f)
                                else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = message.content.ifBlank { "…" },
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }
                }
            }
            sendError?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            if (gatewayUrl.isBlank()) {
                Text(
                    "NOVA online gateway is awaiting deployment. No provider key is needed in the app.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            OutlinedTextField(
                value = prompt,
                onValueChange = { prompt = it },
                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                enabled = gatewayUrl.isNotBlank() && !sending,
                placeholder = { Text("Message NOVA AI…") },
                trailingIcon = {
                    IconButton(
                        enabled = gatewayUrl.isNotBlank() && prompt.isNotBlank() && !sending,
                        onClick = {
                            val userText = prompt.trim()
                            if (userText.isNotEmpty()) {
                                if (userText.length > 16_000) {
                                    sendError = "Message is too long. Keep it under 16,000 characters."
                                } else {
                                    prompt = ""
                                    sendError = null
                                    val history = (chatMessages + NovaAiMessage("user", userText)).takeLast(40)
                                    chatMessages = history + NovaAiMessage("assistant", "")
                                    NovaAiChatHistory.save(context, history)
                                    sending = true
                                    downloadScope.launch {
                                    try {
                                        onlineSource.streamReply(history).collect { token ->
                                            val last = chatMessages.lastOrNull()
                                            if (last?.role == "assistant") {
                                                chatMessages = chatMessages.dropLast(1) +
                                                    last.copy(content = last.content + token)
                                            }
                                        }
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (failure: Exception) {
                                        sendError = failure.message ?: "NOVA AI request failed."
                                        if (chatMessages.lastOrNull()?.let { it.role == "assistant" && it.content.isBlank() } == true) {
                                            chatMessages = chatMessages.dropLast(1)
                                        }
                                    } finally {
                                        NovaAiChatHistory.save(context, chatMessages)
                                        sending = false
                                    }
                                    }
                                }
                            }
                        },
                    ) {
                        if (sending) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Send, contentDescription = "Send message")
                        }
                    }
                },
                shape = RoundedCornerShape(24.dp),
                singleLine = true,
            )
            Text(
                text = if (gatewayUrl.isBlank()) "ONLINE GATEWAY NOT DEPLOYED" else "NOVA ONLINE",
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 24.dp, top = 8.dp),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                letterSpacing = 1.2.sp,
            )
        }
    }
}
