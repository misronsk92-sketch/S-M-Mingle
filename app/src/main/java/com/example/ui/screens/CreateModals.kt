package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.media.MediaHelper
import com.example.media.MingleMediaContent
import com.example.model.Post
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberNearby
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.CobaltSurfaceElevated
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceCyanContainer
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.MutedSteel
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSilver

enum class CreateActionOption {
    REELS,
    STORY,
    POST
}

private data class VisualPreset(
    val label: String,
    @DrawableRes val resId: Int
)

private val bundledVisualPresets = listOf(
    VisualPreset("Night City", R.drawable.img_post_night_city),
    VisualPreset("Cobalt Waves", R.drawable.img_post_mesh_waves),
    VisualPreset("Midnight Desk", R.drawable.img_story_midnight_cafe),
    VisualPreset("Mingle Logo", R.drawable.img_app_icon_fg)
)

@Composable
fun CreateChooserSheetContent(
    onSelectOption: (CreateActionOption) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 30.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_app_icon_fg),
                contentDescription = "S M Mingle Chat Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Column {
                Text(
                    text = "Create · ${stringResource(R.string.bengali_create_title)}",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = BengaliFontFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = IceWhite
                )
                Text(
                    text = "Choose Reels, Story, or Post",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSilver
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        CreateOptionRow(
            title = "Reels",
            bengaliTag = stringResource(R.string.bengali_create_reels),
            subtitle = "Select or record a video, add caption & publish",
            icon = Icons.Rounded.MovieCreation,
            iconTint = AmberNearby,
            iconBg = AmberContainer,
            onClick = { onSelectOption(CreateActionOption.REELS) },
            testTag = "create_option_reels"
        )

        CreateOptionRow(
            title = "Story",
            bengaliTag = stringResource(R.string.bengali_create_story),
            subtitle = "Select photo or video, add text · Expires in 24h",
            icon = Icons.Rounded.AutoStories,
            iconTint = LuminousCyan,
            iconBg = IceCyanContainer,
            onClick = { onSelectOption(CreateActionOption.STORY) },
            testTag = "create_option_story"
        )

        CreateOptionRow(
            title = "Post",
            bengaliTag = stringResource(R.string.bengali_create_post),
            subtitle = "Upload photo, write caption & publish to Feed",
            icon = Icons.Rounded.GridView,
            iconTint = ElectricBlue,
            iconBg = DeepCobaltContainer,
            onClick = { onSelectOption(CreateActionOption.POST) },
            testTag = "create_option_post"
        )
    }
}

@Composable
private fun CreateOptionRow(
    title: String,
    bengaliTag: String,
    subtitle: String,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        color = CobaltSurfaceElevated,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MidnightOutline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = IceWhite
                    )
                    Surface(
                        color = MidnightBase,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, MidnightOutline)
                    ) {
                        Text(
                            text = bengaliTag,
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = BengaliFontFamily),
                            color = LuminousCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateSilver
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = SlateSilver
            )
        }
    }
}

@Composable
fun NewReelSheetContent(
    isPublishing: Boolean,
    publishError: String?,
    onClearError: () -> Unit,
    onPublishReel: (caption: String, audioLabel: String, coverResId: Int, videoUri: String?, durationLabel: String) -> Unit
) {
    val context = LocalContext.current
    var caption by remember { mutableStateOf("") }
    var audioTrack by remember { mutableStateOf("Midnight Cobalt Synth · Mix") }
    var selectedCoverResId by remember { mutableIntStateOf(R.drawable.img_post_night_city) }
    var selectedVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCaptureUri by remember { mutableStateOf<Uri?>(null) }
    var videoDuration by remember { mutableStateOf("0:15") }
    var isProcessingMedia by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedVideoUri = uri
            localError = null
            onClearError()
        }
    }

    val videoCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val captured = pendingCaptureUri
        if (success && captured != null) {
            selectedVideoUri = captured
            localError = null
            onClearError()
        } else if (!success) {
            localError = "Video recording was cancelled or unavailable on this device."
        }
        pendingCaptureUri = null
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val tempUri = MediaHelper.createTempVideoUri(context)
            if (tempUri != null) {
                pendingCaptureUri = tempUri
                runCatching { videoCaptureLauncher.launch(tempUri) }
                    .onFailure { localError = "No camera recorder app found on this device." }
            } else {
                localError = "Unable to prepare storage URI for video recording."
            }
        } else {
            localError = "Camera permission is required to record a Reel video. You can still select a video from Gallery."
        }
    }

    LaunchedEffect(selectedVideoUri) {
        val uri = selectedVideoUri ?: return@LaunchedEffect
        isProcessingMedia = true
        val meta = MediaHelper.extractVideoMetadata(context, uri)
        videoDuration = meta.durationLabel
        isProcessingMedia = false
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Create Reel · রিলস",
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = BengaliFontFamily),
            color = IceWhite
        )
        Text(
            text = "Select a video or record one, write a caption, and publish to Feed & Reels.",
            style = MaterialTheme.typography.bodySmall,
            color = AmberNearby
        )

        ErrorBanner(message = localError ?: publishError)

        // Video Selection & Recording Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    localError = null
                    onClearError()
                    videoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                },
                border = BorderStroke(1.dp, LuminousCyan),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("reel_pick_video_button")
            ) {
                Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = LuminousCyan, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Select Video", color = IceWhite)
            }

            OutlinedButton(
                onClick = {
                    localError = null
                    onClearError()
                    val hasCam = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasCam) {
                        val tempUri = MediaHelper.createTempVideoUri(context)
                        if (tempUri != null) {
                            pendingCaptureUri = tempUri
                            runCatching { videoCaptureLauncher.launch(tempUri) }
                                .onFailure { localError = "No camera recorder app found on this device." }
                        } else {
                            localError = "Could not create temporary video file."
                        }
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                border = BorderStroke(1.dp, AmberNearby),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("reel_record_video_button")
            ) {
                Icon(Icons.Rounded.Videocam, contentDescription = null, tint = AmberNearby, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Record Video", color = IceWhite)
            }
        }

        // Video Preview or Bundled Backdrop Fallback
        if (selectedVideoUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, AmberNearby, RoundedCornerShape(16.dp))
            ) {
                MingleMediaContent(
                    mediaUri = selectedVideoUri.toString(),
                    fallbackResId = null,
                    isVideo = true,
                    contentDescription = "Selected reel video preview",
                    modifier = Modifier.matchParentSize()
                )
                if (isProcessingMedia) {
                    CircularProgressIndicator(
                        color = LuminousCyan,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                Surface(
                    color = ObsidianBlack.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "Video Ready · $videoDuration",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberNearby,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = { selectedVideoUri = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(ObsidianBlack.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove video", tint = IceWhite)
                }
            }
        } else {
            Text(
                text = "Or preview with bundled Reel backdrop:",
                style = MaterialTheme.typography.labelMedium,
                color = SlateSilver
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(bundledVisualPresets) { preset ->
                    val isSelected = selectedCoverResId == preset.resId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedCoverResId = preset.resId }
                    ) {
                        Image(
                            painter = painterResource(id = preset.resId),
                            contentDescription = preset.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 64.dp, height = 84.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) AmberNearby else MidnightOutline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) AmberNearby else SlateSilver
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = audioTrack,
            onValueChange = { audioTrack = it },
            leadingIcon = { Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = LuminousCyan) },
            label = { Text("Reel Audio / Music") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LuminousCyan,
                unfocusedBorderColor = MidnightOutline,
                focusedTextColor = IceWhite,
                unfocusedTextColor = IceWhite,
                focusedContainerColor = MidnightBase,
                unfocusedContainerColor = MidnightBase
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = caption,
            onValueChange = {
                caption = it
                localError = null
                onClearError()
            },
            placeholder = { Text("Write your Reel caption...", color = SlateSilver) },
            minLines = 2,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = MidnightOutline,
                focusedTextColor = IceWhite,
                unfocusedTextColor = IceWhite,
                focusedContainerColor = MidnightBase,
                unfocusedContainerColor = MidnightBase
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("new_reel_input")
        )

        Button(
            onClick = {
                if (caption.isBlank() && selectedVideoUri == null) {
                    localError = "Please select/record a video or write a Reel caption."
                } else {
                    onPublishReel(
                        caption,
                        audioTrack,
                        selectedCoverResId,
                        selectedVideoUri?.toString(),
                        videoDuration
                    )
                }
            },
            enabled = !isPublishing && !isProcessingMedia,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("publish_reel_button")
        ) {
            if (isPublishing) {
                CircularProgressIndicator(color = IceWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publishing Reel...", style = MaterialTheme.typography.labelLarge, color = IceWhite)
            } else {
                Text("Publish Reel · রিলস", style = MaterialTheme.typography.labelLarge.copy(fontFamily = BengaliFontFamily), color = IceWhite)
            }
        }
    }
}

@Composable
fun NewStorySheetContent(
    isPublishing: Boolean,
    publishError: String?,
    onClearError: () -> Unit,
    onPublishStory: (caption: String, mediaResId: Int, mediaUri: String?, isVideo: Boolean) -> Unit
) {
    val context = LocalContext.current
    var caption by remember { mutableStateOf("") }
    var selectedMediaUri by remember { mutableStateOf<Uri?>(null) }
    var isSelectedVideo by remember { mutableStateOf(false) }
    var selectedPresetResId by remember { mutableIntStateOf(R.drawable.img_story_midnight_cafe) }
    var localError by remember { mutableStateOf<String?>(null) }

    val storyMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedMediaUri = uri
            isSelectedVideo = MediaHelper.isVideoUri(context, uri)
            localError = null
            onClearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Create Story · স্টোরি",
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = BengaliFontFamily),
            color = IceWhite
        )
        Text(
            text = "Select a photo or video and add text. Stories automatically expire after 24 hours.",
            style = MaterialTheme.typography.bodySmall,
            color = LuminousCyan
        )

        ErrorBanner(message = localError ?: publishError)

        OutlinedButton(
            onClick = {
                localError = null
                onClearError()
                storyMediaPicker.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                )
            },
            border = BorderStroke(1.dp, LuminousCyan),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("story_pick_media_button")
        ) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = LuminousCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Select Photo or Video", color = IceWhite)
        }

        if (selectedMediaUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, LuminousCyan, RoundedCornerShape(16.dp))
            ) {
                MingleMediaContent(
                    mediaUri = selectedMediaUri.toString(),
                    fallbackResId = null,
                    isVideo = isSelectedVideo,
                    contentDescription = "Selected story media",
                    modifier = Modifier.matchParentSize()
                )
                Surface(
                    color = ObsidianBlack.copy(alpha = 0.78f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (isSelectedVideo) "Video Story · 24h TTL" else "Photo Story · 24h TTL",
                        style = MaterialTheme.typography.labelSmall,
                        color = LuminousCyan,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                IconButton(
                    onClick = {
                        selectedMediaUri = null
                        isSelectedVideo = false
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(ObsidianBlack.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove story media", tint = IceWhite)
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(bundledVisualPresets) { preset ->
                    val isSelected = selectedPresetResId == preset.resId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedPresetResId = preset.resId }
                    ) {
                        Image(
                            painter = painterResource(id = preset.resId),
                            contentDescription = preset.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) LuminousCyan else MidnightOutline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = caption,
            onValueChange = {
                caption = it
                localError = null
                onClearError()
            },
            placeholder = { Text("Add story text...", color = SlateSilver) },
            minLines = 2,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LuminousCyan,
                unfocusedBorderColor = MidnightOutline,
                focusedTextColor = IceWhite,
                unfocusedTextColor = IceWhite,
                focusedContainerColor = MidnightBase,
                unfocusedContainerColor = MidnightBase
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("new_story_input")
        )

        Button(
            onClick = {
                if (caption.isBlank() && selectedMediaUri == null) {
                    localError = "Please add story text or select a photo/video."
                } else {
                    onPublishStory(
                        caption,
                        selectedPresetResId,
                        selectedMediaUri?.toString(),
                        isSelectedVideo
                    )
                }
            },
            enabled = !isPublishing,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("publish_story_button")
        ) {
            if (isPublishing) {
                CircularProgressIndicator(color = IceWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publishing Story...", style = MaterialTheme.typography.labelLarge, color = IceWhite)
            } else {
                Text("Publish Story (24h TTL)", style = MaterialTheme.typography.labelLarge, color = IceWhite)
            }
        }
    }
}

@Composable
fun NewPostSheetContent(
    isPublishing: Boolean,
    publishError: String?,
    onClearError: () -> Unit,
    onPublish: (content: String, includeSampleArt: Boolean, imageResId: Int?, mediaUri: String?) -> Unit
) {
    var content by remember { mutableStateOf("") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var selectedResId by remember { mutableStateOf<Int?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            selectedResId = null
            localError = null
            onClearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Create Post · পোস্ট",
            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = BengaliFontFamily),
            color = IceWhite
        )

        ErrorBanner(message = localError ?: publishError)

        OutlinedTextField(
            value = content,
            onValueChange = {
                content = it
                localError = null
                onClearError()
            },
            placeholder = { Text("Write a caption for your post...", color = SlateSilver) },
            minLines = 3,
            maxLines = 6,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ElectricBlue,
                unfocusedBorderColor = MidnightOutline,
                focusedTextColor = IceWhite,
                unfocusedTextColor = IceWhite,
                focusedContainerColor = MidnightBase,
                unfocusedContainerColor = MidnightBase
            ),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("new_post_input")
        )

        OutlinedButton(
            onClick = {
                localError = null
                onClearError()
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            border = BorderStroke(1.dp, ElectricBlue),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("post_upload_photo_button")
        ) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = LuminousCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Upload Photo from Device", color = IceWhite)
        }

        if (selectedPhotoUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, ElectricBlue, RoundedCornerShape(16.dp))
            ) {
                MingleMediaContent(
                    mediaUri = selectedPhotoUri.toString(),
                    fallbackResId = null,
                    isVideo = false,
                    contentDescription = "Selected post photo",
                    modifier = Modifier.matchParentSize()
                )
                IconButton(
                    onClick = { selectedPhotoUri = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .background(ObsidianBlack.copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove photo", tint = IceWhite)
                }
            }
        } else {
            Text(
                text = "Or pick a sample visual (optional):",
                style = MaterialTheme.typography.labelMedium,
                color = SlateSilver
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(bundledVisualPresets) { preset ->
                    val isSelected = selectedResId == preset.resId
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                selectedResId = if (isSelected) null else preset.resId
                            }
                    ) {
                        Image(
                            painter = painterResource(id = preset.resId),
                            contentDescription = preset.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) LuminousCyan else MidnightOutline,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = preset.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isSelected) LuminousCyan else SlateSilver
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                if (content.isBlank() && selectedPhotoUri == null && selectedResId == null) {
                    localError = "Please write a caption or upload a photo before publishing."
                } else {
                    onPublish(
                        content,
                        selectedResId != null,
                        selectedResId,
                        selectedPhotoUri?.toString()
                    )
                }
            },
            enabled = !isPublishing,
            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("publish_post_button")
        ) {
            if (isPublishing) {
                CircularProgressIndicator(color = IceWhite, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Publishing Post...", style = MaterialTheme.typography.labelLarge, color = IceWhite)
            } else {
                Text("Publish Post", style = MaterialTheme.typography.labelLarge, color = IceWhite)
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String?) {
    if (message.isNullOrBlank()) return
    Surface(
        color = CrimsonContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Error",
                tint = CrimsonAlert,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = IceWhite
            )
        }
    }
}

@Composable
fun CommentsSheetContent(
    post: Post,
    onSubmitComment: (String) -> Unit
) {
    var draftComment by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp)
    ) {
        Text(
            text = "Comments (${post.comments.size})",
            style = MaterialTheme.typography.headlineSmall,
            color = IceWhite
        )
        Text(
            text = "Post by ${post.authorName}",
            style = MaterialTheme.typography.bodySmall,
            color = SlateSilver
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (post.comments.isEmpty()) {
            Surface(
                color = MidnightBase,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No comments yet. Start the conversation below!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateSilver,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(post.comments, key = { it.id }) { comment ->
                    Surface(
                        color = CobaltSurfaceElevated,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MidnightOutline)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = comment.authorName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LuminousCyan
                                )
                                Text(
                                    text = comment.timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSteel
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = comment.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IceWhite
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = draftComment,
                onValueChange = { draftComment = it },
                placeholder = { Text("Write a comment...", color = SlateSilver) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = MidnightOutline,
                    focusedTextColor = IceWhite,
                    unfocusedTextColor = IceWhite,
                    focusedContainerColor = MidnightBase,
                    unfocusedContainerColor = MidnightBase
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("comment_input_field")
            )
            Surface(
                color = ElectricBlue,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .size(52.dp)
                    .testTag("send_comment_button")
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        if (draftComment.isNotBlank()) {
                            onSubmitComment(draftComment)
                            draftComment = ""
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Send,
                        contentDescription = "Send comment",
                        tint = IceWhite
                    )
                }
            }
        }
    }
}
