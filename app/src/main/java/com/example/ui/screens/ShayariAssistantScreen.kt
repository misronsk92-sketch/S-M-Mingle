package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.GlowingCard
import com.example.ui.theme.*

enum class ShayariCategory(val bengaliTitle: String, val sampleShayari: String) {
    LOVE(
        "প্রেমের শায়েরি (Love)",
        "চোখের পলকে মন হারিয়ে যায় তোমার হাসিতে,\nতুমি ছাড়া এই জীবন যেন অসম্পূর্ণ ভালোবাসাতে।"
    ),
    SAD(
        "কষ্টের শায়েরি (Sad)",
        "স্মৃতিগুলো আজও ভিড় করে মনের আঙ্গিনায়,\nকেউ আপন হয়েও অচেনা হয়ে দূরে চলে যায়।"
    ),
    FRIENDSHIP(
        "বন্ধুত্বের শায়েরি (Friendship)",
        "সুখের দিনে সবাই পাশে থাকে বন্ধু হয়ে,\nকষ্টের দিনে যে হাত ধরে সে-ই তো আসল বন্ধু হৃদয়ে।"
    ),
    MOTHER(
        "মায়ের জন্য শায়েরি (Mother)",
        "সারা পৃথিবীর ভালোবাসা এক করে যদি মাপা হয়,\nমায়ের এক ফোঁটা দোয়ার সমান কি তার ওজন হয়?"
    ),
    RELIGIOUS(
        "ধর্মীয় ও অনুপ্রেরণামূলক (Inspirational)",
        "ধৈর্য ধরো, প্রতিটি অন্ধকারের পরেই আসে আলোর প্রভাত,\nআল্লাহর ওপর ভরসা রাখো, তিনিই দেখাবেন সঠিক পথ।"
    )
}

@Composable
fun ShayariAssistantScreen(
    onPublishAsPost: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf(ShayariCategory.LOVE) }
    var generatedText by remember { mutableStateOf(selectedCategory.sampleShayari) }
    var publishedMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .navigationBarsPadding()
    ) {
        SettingsTopBar(
            title = "SS Shayari Assistant · শায়েরি অ্যাসিস্ট্যান্ট",
            subtitle = "AI & Official Shayari Generator",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "header_intro") {
                GlowingCard(
                    borderColor = LuminousCyan.copy(alpha = 0.5f),
                    backgroundColor = CobaltSurfaceElevated
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(LuminousCyan.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = Icons.Rounded.AutoAwesome, contentDescription = null, tint = LuminousCyan)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "আপনার পছন্দের ক্যাটাগরি বেছে নিন",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = IceWhite
                            )
                            Text(
                                text = "Choose a category to generate beautiful Bengali Shayari instantly.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SlateSilver
                            )
                        }
                    }
                }
            }

            items(ShayariCategory.values().size) { index ->
                val category = ShayariCategory.values()[index]
                val isSelected = selectedCategory == category
                GlowingCard(
                    borderColor = if (isSelected) LuminousCyan else MidnightOutline,
                    backgroundColor = if (isSelected) DeepCobaltContainer else CobaltSurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            selectedCategory = category
                            generatedText = category.sampleShayari
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = category.bengaliTitle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = BengaliFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (isSelected) LuminousCyan else IceWhite
                        )
                        RadioButton(
                            selected = isSelected,
                            onClick = {
                                selectedCategory = category
                                generatedText = category.sampleShayari
                            },
                            colors = RadioButtonDefaults.colors(selectedColor = LuminousCyan)
                        )
                    }
                }
            }

            item(key = "output_box") {
                GlowingCard(
                    borderColor = ElectricBlue,
                    backgroundColor = MidnightBase
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "জেনারেট করা শায়েরি (Generated Shayari):",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = BengaliFontFamily),
                            color = LuminousCyan
                        )
                        Surface(
                            color = ObsidianBlack,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MidnightOutline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = generatedText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = BengaliFontFamily,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = IceWhite,
                                modifier = Modifier.padding(16.dp)
                            )
                        }

                        if (publishedMessage != null) {
                            Text(
                                text = publishedMessage!!,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                                color = EmeraldOnline
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    clipboard.setPrimaryClip(ClipData.newPlainText("Shayari", generatedText))
                                    publishedMessage = "ক্লিপবোর্ডে কপি করা হয়েছে!"
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, LuminousCyan),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(imageVector = Icons.Rounded.ContentCopy, contentDescription = null, tint = LuminousCyan, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("কপি করুন", color = IceWhite)
                            }

                            Button(
                                onClick = {
                                    onPublishAsPost(generatedText)
                                    publishedMessage = "সফলভাবে পোস্ট হিসেবে প্রকাশিত হয়েছে!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("publish_shayari_post_button")
                            ) {
                                Icon(imageVector = Icons.Rounded.Publish, contentDescription = null, tint = IceWhite, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "পোস্ট করুন",
                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = BengaliFontFamily),
                                    color = IceWhite
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
