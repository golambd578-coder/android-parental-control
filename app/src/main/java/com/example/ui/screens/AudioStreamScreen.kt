package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.AudioStreamHelper
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioStreamScreen(
    childName: String = "Alex",
    audioHelper: AudioStreamHelper,
    onStartStream: () -> Unit,
    onStopStream: () -> Unit,
    onBack: () -> Unit
) {
    val isStreaming by audioHelper.isStreaming.collectAsState()
    val decibels by audioHelper.decibels.collectAsState()
    val amplitudes by audioHelper.amplitudes.collectAsState()
    var isMuted by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            if (isStreaming) {
                onStopStream()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("One-Way Ambient Audio", fontWeight = FontWeight.Bold)
                        Text("$childName's Surroundings", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("audio_stream_back_button")) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceWhite)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Notice
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SoftBlue,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Hearing,
                        contentDescription = null,
                        tint = RoyalBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Transparent Audio Check: Audio streaming is one-way from the child device to parent, with a microphone indicator shown in the child's Android status bar.",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = DeepNavy,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Audio Waveform & Meter Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isStreaming) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top Decibel & Status Indicator
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = SafeGreen
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("AUDIO ACTIVE", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                                }
                            }

                            // Sound Level Category
                            val soundLevelText = when {
                                decibels < 40 -> "Quiet Environment"
                                decibels < 65 -> "Conversational / Moderate"
                                else -> "Loud Environment"
                            }
                            val soundLevelColor = when {
                                decibels < 40 -> SafeGreen
                                decibels < 65 -> WarningAmber
                                else -> AlertRed
                            }

                            Text(
                                text = soundLevelText,
                                color = soundLevelColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        // Center: Decibel Counter & Animated Waveform Bars
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "${"%.1f".format(decibels)} dB",
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    letterSpacing = 1.sp
                                )
                            )

                            Text(
                                text = "Ambient Noise Level",
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 12.sp
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            // 16 Waveform Bars
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                amplitudes.forEach { amp ->
                                    val barHeight = (amp * 90).dp.coerceIn(8.dp, 90.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(barHeight)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(SecondaryBlue, RoyalBlue)
                                                )
                                            )
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isMuted) "Speaker Muted" else "Streaming live sound in real time",
                            color = if (isMuted) WarningAmber else Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.MicOff,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.6f),
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Audio Stream is Off",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Listen to ambient audio to ensure $childName is in a safe environment.",
                            color = Color.White.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bottom Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speaker Mute Button
                IconButton(
                    onClick = { isMuted = !isMuted },
                    enabled = isStreaming,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(if (isMuted) WarningAmberContainer else SoftBlue)
                        .testTag("audio_mute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = "Mute/Unmute",
                        tint = if (isMuted) WarningAmber else RoyalBlue
                    )
                }

                // Main Start / Stop Button
                Button(
                    onClick = {
                        if (isStreaming) onStopStream() else onStartStream()
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isStreaming) AlertRed else RoyalBlue
                    ),
                    modifier = Modifier
                        .height(52.dp)
                        .weight(1f)
                        .testTag("audio_start_stop_button")
                ) {
                    Icon(
                        imageVector = if (isStreaming) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = null,
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isStreaming) "Stop Audio Stream" else "Start Live Audio",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
