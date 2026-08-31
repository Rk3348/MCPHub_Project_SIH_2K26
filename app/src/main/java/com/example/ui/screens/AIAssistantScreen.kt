package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.MessageSender
import com.example.i18n.AppTranslations
import com.example.ui.navigation.MCPHubScreen
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ForestGreenDark
import com.example.ui.theme.ForestGreenPrimary
import com.example.ui.theme.HarvestGold
import com.example.ui.theme.LimeBright
import com.example.ui.theme.MintGreenLight
import com.example.ui.viewmodel.MCPHubUiState
import com.example.ui.viewmodel.MCPHubViewModel
import com.example.ui.viewmodel.VoiceState

@Composable
fun AIAssistantScreen(
    uiState: MCPHubUiState,
    viewModel: MCPHubViewModel,
    onNavigate: (MCPHubScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val lang = uiState.currentLanguage

    val quickQuestions = when (AppTranslations.normalizeLang(lang)) {
        "hi" -> listOf(
            "किस मंडी में प्याज का भाव सबसे ज्यादा है?",
            "नासिक और पुणे के प्याज भाव की तुलना करें।",
            "हालिया प्याज भाव का रुझान दिखाएं।",
            "आज किस फसल का भाव सबसे अधिक है?",
            "आज की मंडी स्थिति समझाएं।"
        )
        "mr" -> listOf(
            "कोणत्या बाजार समितीत कांद्याला सर्वाधिक भाव आहे?",
            "नाशिक आणि पुणे बाजार समितीच्या कांदा दरांची तुलना करा.",
            "कांद्याच्या दरातील अलीकडील कल दाखवा.",
            "आज कोणत्या पिकाला सर्वाधिक भाव आहे?",
            "आजची बाजार स्थिती समजावून सांगा."
        )
        else -> listOf(
            "Which market has the highest onion price?",
            "Compare Nashik and Pune onion prices.",
            "Show the recent onion price trend.",
            "Which crop has the highest current price?",
            "Explain today's market situation."
        )
    }

    LaunchedEffect(uiState.chatMessages.size) {
        listState.animateScrollToItem((uiState.chatMessages.size - 1).coerceAtLeast(0))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAF7))
            .testTag("ai_assistant_screen")
    ) {
        // Top Header with Voice Language Badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ForestGreenDark)
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(LimeBright),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Psychology,
                        contentDescription = null,
                        tint = ForestGreenDark,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = AppTranslations.aiTitle(lang),
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(HarvestGold)
                                .padding(horizontal = 4.dp, vertical = 1.dp)
                        ) {
                            Text("GEMINI AI", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                        }
                    }
                    Text(
                        text = AppTranslations.voiceLanguageLabel(lang),
                        fontSize = 11.sp,
                        color = LimeBright
                    )
                }

                // Start New Chat Button
                Surface(
                    onClick = { viewModel.startNewChat() },
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.15f),
                    modifier = Modifier.testTag("ai_new_chat_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = AppTranslations.newChat(lang),
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = AppTranslations.newChat(lang),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Active Voice Status Banner (Listening / Speaking / Error)
        AnimatedVisibility(visible = uiState.voiceState != VoiceState.IDLE) {
            VoiceStatusBanner(
                voiceState = uiState.voiceState,
                lang = lang,
                errorMessage = uiState.voiceErrorMessage,
                onStop = { viewModel.toggleVoiceRecording() }
            )
        }

        // Quick Suggestion Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickQuestions.forEach { question ->
                Surface(
                    onClick = { viewModel.sendChatMessage(question) },
                    shape = RoundedCornerShape(16.dp),
                    color = MintGreenLight,
                    border = BorderStroke(1.dp, ForestGreenPrimary.copy(alpha = 0.3f)),
                    modifier = Modifier.height(32.dp)
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = question,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = ForestGreenDark
                        )
                    }
                }
            }
        }

        // Chat Message List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.chatMessages) { msg ->
                ChatBubble(
                    msg = msg,
                    lang = lang,
                    isSpeaking = uiState.speakingMessageId == msg.id,
                    onSpeakClick = { viewModel.speakMessage(msg.id) },
                    onPromptClick = { viewModel.sendChatMessage(it) }
                )
            }

            if (uiState.isAiThinking) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ForestGreenPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = AppTranslations.aiThinking(lang),
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }
        }

        // Chat Input & Voice Action Bar
        Surface(
            color = Color.White,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, CardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Multilingual Voice Button (5 States)
                IconButton(
                    onClick = { viewModel.toggleVoiceRecording() },
                    modifier = Modifier
                        .testTag("ai_voice_toggle_btn")
                        .size(44.dp)
                ) {
                    val isListening = uiState.voiceState == VoiceState.LISTENING
                    val isSpeaking = uiState.voiceState == VoiceState.SPEAKING
                    val isError = uiState.voiceState == VoiceState.ERROR

                    val btnBg = when {
                        isListening -> Color(0xFFFEE2E2)
                        isSpeaking -> Color(0xFFFEF3C7)
                        isError -> Color(0xFFFFEDD5)
                        else -> MintGreenLight
                    }

                    val iconTint = when {
                        isListening -> Color(0xFFDC2626)
                        isSpeaking -> Color(0xFFD97706)
                        isError -> Color(0xFFEA580C)
                        else -> ForestGreenPrimary
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(btnBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                isListening -> Icons.Default.MicOff
                                isSpeaking -> Icons.Default.VolumeUp
                                isError -> Icons.Default.Warning
                                else -> Icons.Default.Mic
                            },
                            contentDescription = when {
                                isListening -> AppTranslations.voiceStop(lang)
                                isSpeaking -> AppTranslations.voiceStopSpeaking(lang)
                                else -> AppTranslations.voiceSpeak(lang)
                            },
                            tint = iconTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                OutlinedTextField(
                    value = uiState.inputChatText,
                    onValueChange = { viewModel.updateChatInput(it) },
                    placeholder = {
                        Text(
                            text = when (uiState.voiceState) {
                                VoiceState.LISTENING -> AppTranslations.voiceListening(lang)
                                VoiceState.PROCESSING -> AppTranslations.voiceProcessing(lang)
                                else -> AppTranslations.aiInputPlaceholder(lang)
                            },
                            fontSize = 13.sp,
                            color = Color(0xFF94A3B8)
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ForestGreenPrimary,
                        unfocusedBorderColor = CardBorder
                    ),
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = { viewModel.sendChatMessage(uiState.inputChatText) },
                    enabled = uiState.inputChatText.isNotBlank() && !uiState.isAiThinking,
                    modifier = Modifier.testTag("ai_send_msg_btn")
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(if (uiState.inputChatText.isNotBlank()) ForestGreenPrimary else Color(0xFFCBD5E1)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoiceStatusBanner(
    voiceState: VoiceState,
    lang: String,
    errorMessage: String?,
    onStop: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    val bgColor = when (voiceState) {
        VoiceState.LISTENING -> Color(0xFFFEF2F2)
        VoiceState.SPEAKING -> Color(0xFFFFFBEB)
        VoiceState.PROCESSING -> Color(0xFFF0FDF4)
        VoiceState.ERROR -> Color(0xFFFFF1F2)
        else -> Color.Transparent
    }

    val contentColor = when (voiceState) {
        VoiceState.LISTENING -> Color(0xFFDC2626)
        VoiceState.SPEAKING -> Color(0xFFD97706)
        VoiceState.PROCESSING -> ForestGreenPrimary
        VoiceState.ERROR -> Color(0xFFE11D48)
        else -> Color.Black
    }

    Surface(
        color = bgColor,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.3f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .scale(if (voiceState == VoiceState.LISTENING || voiceState == VoiceState.SPEAKING) pulseScale else 1f)
                        .clip(CircleShape)
                        .background(contentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (voiceState) {
                            VoiceState.LISTENING -> Icons.Default.GraphicEq
                            VoiceState.SPEAKING -> Icons.Default.VolumeUp
                            VoiceState.PROCESSING -> Icons.Default.Psychology
                            else -> Icons.Default.Warning
                        },
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column {
                    Text(
                        text = when (voiceState) {
                            VoiceState.LISTENING -> AppTranslations.voiceListening(lang)
                            VoiceState.SPEAKING -> AppTranslations.voiceSpeaking(lang)
                            VoiceState.PROCESSING -> AppTranslations.voiceProcessing(lang)
                            VoiceState.ERROR -> errorMessage ?: AppTranslations.voiceNoSpeechDetected(lang)
                            else -> ""
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                    Text(
                        text = AppTranslations.voiceLanguageLabel(lang),
                        fontSize = 10.sp,
                        color = contentColor.copy(alpha = 0.8f)
                    )
                }
            }

            Surface(
                onClick = onStop,
                shape = RoundedCornerShape(8.dp),
                color = contentColor.copy(alpha = 0.15f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Stop,
                        contentDescription = "Stop",
                        tint = contentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = AppTranslations.voiceStop(lang),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    msg: ChatMessage,
    lang: String,
    isSpeaking: Boolean,
    onSpeakClick: () -> Unit,
    onPromptClick: (String) -> Unit
) {
    val isUser = msg.sender == MessageSender.USER

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(horizontal = if (isUser) 24.dp else 0.dp)
        ) {
            if (!isUser) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MintGreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🤖", fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Surface(
                shape = RoundedCornerShape(
                    topStart = 16.dp,
                    topEnd = 16.dp,
                    bottomStart = if (isUser) 16.dp else 4.dp,
                    bottomEnd = if (isUser) 4.dp else 16.dp
                ),
                color = if (isUser) ForestGreenPrimary else Color.White,
                border = if (isUser) null else BorderStroke(1.dp, CardBorder),
                shadowElevation = if (isUser) 1.dp else 2.dp,
                modifier = Modifier.widthIn(max = 310.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = msg.text,
                        fontSize = 13.sp,
                        color = if (isUser) Color.White else Color(0xFF1E293B),
                        lineHeight = 19.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Read Aloud / TTS Playback button for AI answers
                        if (!isUser) {
                            Surface(
                                onClick = onSpeakClick,
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSpeaking) Color(0xFFFEF3C7) else MintGreenLight,
                                border = BorderStroke(0.5.dp, ForestGreenPrimary.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                        contentDescription = if (isSpeaking) AppTranslations.voiceStopSpeaking(lang) else AppTranslations.voiceReadAloud(lang),
                                        tint = if (isSpeaking) Color(0xFFD97706) else ForestGreenDark,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = if (isSpeaking) AppTranslations.voiceStopSpeaking(lang) else AppTranslations.voiceReadAloud(lang),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isSpeaking) Color(0xFFD97706) else ForestGreenDark
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Text(
                            text = msg.timestamp,
                            fontSize = 10.sp,
                            color = if (isUser) Color.White.copy(alpha = 0.7f) else Color(0xFF94A3B8)
                        )
                    }
                }
            }
        }

        // Suggested action buttons attached to AI message
        if (!isUser && msg.suggestedPrompts.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Column(
                modifier = Modifier.padding(start = 40.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                msg.suggestedPrompts.forEach { prompt ->
                    Surface(
                        onClick = { onPromptClick(prompt) },
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, MintGreenLight)
                    ) {
                        Text(
                            text = "💡 $prompt",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = ForestGreenPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}
