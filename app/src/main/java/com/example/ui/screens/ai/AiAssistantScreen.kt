package com.example.ui.screens.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.GeminiContentService
import com.example.data.model.SocialPlatform
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun AiAssistantScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var topicPrompt by remember { mutableStateOf("How to scale content output with smart batching") }
    var selectedTone by remember { mutableStateOf("Engaging & Punchy") }
    var selectedTargetPlatform by remember { mutableStateOf(SocialPlatform.INSTAGRAM) }
    var isGenerating by remember { mutableStateOf(false) }

    var generatedResult by remember { mutableStateOf<String?>(null) }
    var generatedIdeas by remember { mutableStateOf<List<String>>(emptyList()) }
    var generatedTags by remember { mutableStateOf<List<String>>(emptyList()) }

    val tones = listOf("Engaging & Punchy", "Professional / B2B", "Storytelling / Vulnerable", "Viral / High Energy", "Educational")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF050505))
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        item {
            Column {
                Text(
                    text = "GENERATIVE CREATOR LAB",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "AI Content Lab",
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Generator Card
        item {
            SleekCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 28.dp,
                backgroundColor = Color.White.copy(alpha = 0.04f),
                borderColor = Color.White.copy(alpha = 0.08f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Content Strategy & Prompt",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = topicPrompt,
                        onValueChange = { topicPrompt = it },
                        label = { Text("Topic, Theme, or Hook") },
                        placeholder = { Text("e.g. 5 mindset shifts for high-earning freelancers...") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BrandPrimary,
                            unfocusedBorderColor = DarkBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )

                    // Target Platform for AI
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Target Channel:", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SocialPlatform.entries) { platform ->
                                val isSelected = selectedTargetPlatform == platform
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(if (isSelected) platform.brandColor else Color.White.copy(alpha = 0.04f))
                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(100.dp))
                                        .clickable { selectedTargetPlatform = platform }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    PlatformBadge(platform = platform, size = 16.dp, showLabel = true, isSelected = isSelected)
                                }
                            }
                        }
                    }

                    // Tone selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Tone & Style:", color = TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(tones) { tone ->
                                val isSelected = selectedTone == tone
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(if (isSelected) BrandPrimary else Color.White.copy(alpha = 0.04f))
                                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(100.dp))
                                        .clickable { selectedTone = tone }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(tone, color = if (isSelected) Color.White else TextMuted, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                    }

                    // Generate Actions Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SleekButton(
                            text = if (isGenerating) "Generating..." else "Write Full Post ✨",
                            isLoading = isGenerating,
                            onClick = {
                                if (topicPrompt.isNotBlank()) {
                                    isGenerating = true
                                    coroutineScope.launch {
                                        val caption = GeminiContentService.generateCaption(topicPrompt, selectedTone, selectedTargetPlatform)
                                        val tags = GeminiContentService.generateHashtags(topicPrompt)
                                        generatedResult = caption
                                        generatedTags = tags
                                        isGenerating = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(1.2f)
                        )

                        Box(
                            modifier = Modifier
                                .weight(0.8f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(Color.White.copy(alpha = 0.06f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                                .clickable(enabled = !isGenerating) {
                                    if (topicPrompt.isNotBlank()) {
                                        isGenerating = true
                                        coroutineScope.launch {
                                            val ideas = GeminiContentService.generatePostIdeas(topicPrompt)
                                            generatedIdeas = ideas
                                            isGenerating = false
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("💡 5 Viral Ideas", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Generated Results Box
        generatedResult?.let { resultText ->
            item {
                SleekCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    backgroundColor = Color(0xFF0F1420),
                    borderColor = BrandPrimary.copy(alpha = 0.4f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Generated Post Result", color = BrandAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            SleekPillBadge(text = "${resultText.length} chars")
                        }

                        Text(
                            text = resultText,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )

                        if (generatedTags.isNotEmpty()) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(generatedTags) { tag ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(100.dp))
                                            .background(BrandPrimary.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text("#$tag", color = BrandAccent, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        // Send to Content Studio Button
                        SleekButton(
                            text = "Open in Creator Studio ⚡",
                            onClick = {
                                viewModel.creatorTitle.value = topicPrompt
                                viewModel.creatorCaption.value = resultText
                                viewModel.creatorHashtags.value = generatedTags
                                viewModel.selectedPlatforms.value = listOf(selectedTargetPlatform)
                                viewModel.activePreviewPlatform.value = selectedTargetPlatform
                                viewModel.navigateTo("creator")
                                viewModel.showMessage("Transferred AI post to Creator Studio!")
                            }
                        )
                    }
                }
            }
        }

        // Generated Viral Ideas Box
        if (generatedIdeas.isNotEmpty()) {
            item {
                Text("Viral Concept Hooks", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            items(generatedIdeas) { idea ->
                SleekCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    backgroundColor = Color.White.copy(alpha = 0.03f),
                    borderColor = Color.White.copy(alpha = 0.06f),
                    onClick = {
                        topicPrompt = idea
                        viewModel.showMessage("Selected hook as topic prompt!")
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = BrandAccent, modifier = Modifier.size(18.dp))
                        Text(
                            text = idea,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.ArrowForward, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}
