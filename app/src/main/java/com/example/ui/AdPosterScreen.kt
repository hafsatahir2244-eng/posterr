package com.example.ui

import android.content.Context
import android.content.ClipboardManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import com.example.api.MarketingAnalysis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdPosterScreen(
    modifier: Modifier = Modifier,
    viewModel: AdPosterViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val selectedUri by viewModel.selectedUri.collectAsState()
    val selectedBitmap by viewModel.selectedBitmap.collectAsState()
    val originalBitmap by viewModel.originalBitmap.collectAsState()
    val analysisResult by viewModel.analysisResult.collectAsState()
    val backgroundStyle by viewModel.backgroundStyle.collectAsState()
    val frameStyle by viewModel.frameStyle.collectAsState()
    val saveStatusMessage by viewModel.saveStatusMessage.collectAsState()
    val generatedPoster by viewModel.generatedPoster.collectAsState()
    val draftPoster by viewModel.draftPoster.collectAsState()
    val isGeneratingHQ by viewModel.isGeneratingHQ.collectAsState()
    val selectedPreset by viewModel.selectedPreset.collectAsState()
    val selectedFontFamily by viewModel.selectedFontFamily.collectAsState()
    val hook1YFraction by viewModel.hook1YFraction.collectAsState()
    val hook2YFraction by viewModel.hook2YFraction.collectAsState()
    val hook3YFraction by viewModel.hook3YFraction.collectAsState()
    val ctaYFraction by viewModel.ctaYFraction.collectAsState()
    val selectedAspectRatio by viewModel.selectedAspectRatio.collectAsState()
    val selectedResolution by viewModel.selectedResolution.collectAsState()
    val customPrimaryColor by viewModel.customPrimaryColor.collectAsState()
    val customSecondaryColor by viewModel.customSecondaryColor.collectAsState()

    val userPrompt by viewModel.userPrompt.collectAsState()
    val productNameOrHeadline by viewModel.productNameOrHeadline.collectAsState()
    val selectedAdTheme by viewModel.selectedAdTheme.collectAsState()
    val savedConfigs by viewModel.savedConfigs.collectAsState()

    val cropLeft by viewModel.cropLeft.collectAsState()
    val cropRight by viewModel.cropRight.collectAsState()
    val cropTop by viewModel.cropTop.collectAsState()
    val cropBottom by viewModel.cropBottom.collectAsState()
    val scale by viewModel.scale.collectAsState()
    val brightness by viewModel.brightness.collectAsState()
    val contrast by viewModel.contrast.collectAsState()
    val removeBg by viewModel.removeBg.collectAsState()
    val bgThreshold by viewModel.bgThreshold.collectAsState()
    val selectedTemplate by viewModel.selectedTemplate.collectAsState()
    val useAiTexture by viewModel.useAiTexture.collectAsState()
    val useAiIcon by viewModel.useAiIcon.collectAsState()
    val isGeneratingAiAssets by viewModel.isGeneratingAiAssets.collectAsState()
    val aiAssetStatusMessage by viewModel.aiAssetStatusMessage.collectAsState()

    // Activity launcher for system file/document browser
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.selectImage(context, uri)
        }
    }

    // React to Save status changes
    LaunchedEffect(saveStatusMessage) {
        saveStatusMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearSaveStatus()
        }
    }

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFF0061A4), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Logo",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "AdGen Studio",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.SansSerif,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color(0xFFDCE3E9), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Profile",
                        tint = Color(0xFF43474E),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // STEP 1: Upload Container
            if (selectedUri == null) {
                UploadPlaceholderArea(
                    onClick = { imagePickerLauncher.launch(arrayOf("image/*")) },
                    onUrlSubmit = { url -> viewModel.selectImageFromUrl(context, url) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                AdHistorySection(
                    savedConfigs = savedConfigs,
                    onLoadConfig = { config -> viewModel.loadConfig(config, context) },
                    onDeleteConfig = { config -> viewModel.deleteConfig(config) }
                )
            } else {
                ImageSelectedContainer(
                    selectedUri = selectedUri,
                    selectedBitmap = selectedBitmap,
                    originalBitmap = originalBitmap,
                    cropLeft = cropLeft,
                    cropRight = cropRight,
                    cropTop = cropTop,
                    cropBottom = cropBottom,
                    scale = scale,
                    brightness = brightness,
                    contrast = contrast,
                    removeBg = removeBg,
                    bgThreshold = bgThreshold,
                    onChangeImage = { imagePickerLauncher.launch(arrayOf("image/*")) },
                    onResetImage = { viewModel.clearSelectedImage() },
                    onAnalyze = { viewModel.analyzeAndGeneratePoster() },
                    onEditsChanged = { cl, cr, ct, cb, sc, br, co, rb, th ->
                        viewModel.updateImageEdits(cl, cr, ct, cb, sc, br, co, rb, th)
                    },
                    isLoading = uiState is AdPosterUiState.Analyzing,
                    userPrompt = userPrompt,
                    onUserPromptChange = { viewModel.setUserPrompt(it) },
                    selectedAdTheme = selectedAdTheme,
                    onAdThemeChange = { viewModel.setSelectedAdTheme(it) },
                    productNameOrHeadline = productNameOrHeadline,
                    onProductNameOrHeadlineChange = { viewModel.setProductNameOrHeadline(it) }
                )
            }

            // STEP 2: Loading State Indicator
            AnimatedVisibility(
                visible = uiState is AdPosterUiState.Analyzing,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut()
            ) {
                AnalyzingShimmerCard()
            }

            // STEP 3: Controls and Output
            AnimatedVisibility(
                visible = analysisResult != null || uiState is AdPosterUiState.Analyzing,
                enter = fadeIn(animationSpec = tween(500)),
                exit = fadeOut()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Display Poster Result first as the main Bento Grid visual showcase
                    if (generatedPoster != null || draftPoster != null || uiState is AdPosterUiState.Analyzing) {
                        PosterDisplayCard(
                            poster = generatedPoster,
                            draftPoster = draftPoster,
                            isGeneratingHQ = isGeneratingHQ,
                            isGeneratingAiAssets = isGeneratingAiAssets,
                            onDownload = { viewModel.savePosterToGallery(context) },
                            template = selectedTemplate,
                            analysisResult = analysisResult,
                            hook1YFraction = hook1YFraction,
                            hook2YFraction = hook2YFraction,
                            hook3YFraction = hook3YFraction,
                            ctaYFraction = ctaYFraction,
                            onUpdatePositions = { h1, h2, h3, cta ->
                                viewModel.updateHookYFractions(h1, h2, h3, cta)
                            },
                            onResetPositions = { viewModel.resetHookYFractions() }
                        )
                    }

                    // Marketing Insights Bento Grid
                    analysisResult?.let { analysis ->
                        MarketingInsightsCard(
                            analysis = analysis,
                            onUpdateTexts = { productType, hooks, callToAction ->
                                viewModel.updateMarketingTexts(productType, hooks, callToAction)
                            },
                            onSaveConfig = {
                                viewModel.saveCurrentConfigManual()
                            }
                        )
                    }

                    if (analysisResult != null) {
                        // AI Creative Assets Generator Panel
                        AiCreativeAssetsPanel(
                            useAiTexture = useAiTexture,
                            onUseAiTextureChanged = { viewModel.setUseAiTexture(it) },
                            useAiIcon = useAiIcon,
                            onUseAiIconChanged = { viewModel.setUseAiIcon(it) },
                            isGenerating = isGeneratingAiAssets,
                            statusMessage = aiAssetStatusMessage,
                            onRegenerate = { viewModel.regenerateAiAssets() }
                        )

                        // Creative Control Panel
                        StyleConfigurationPanel(
                            selectedPreset = selectedPreset,
                            onPresetSelected = { viewModel.setDesignPreset(it) },
                            selectedBg = backgroundStyle,
                            onBgSelected = { viewModel.setBackgroundStyle(it) },
                            selectedFrame = frameStyle,
                            onFrameSelected = { viewModel.setFrameStyle(it) },
                            selectedTemplate = selectedTemplate,
                            onTemplateSelected = { viewModel.setSelectedTemplate(it) },
                            selectedAspectRatio = selectedAspectRatio,
                            onAspectRatioSelected = { viewModel.setAspectRatio(it) },
                            selectedResolution = selectedResolution,
                            onResolutionSelected = { viewModel.setResolution(it) },
                            customPrimaryColorHex = customPrimaryColor,
                            onCustomPrimaryColorChanged = { viewModel.setCustomPrimaryColor(it) },
                            customSecondaryColorHex = customSecondaryColor,
                            onCustomSecondaryColorChanged = { viewModel.setCustomSecondaryColor(it) },
                            selectedFont = selectedFontFamily,
                            onFontSelected = { viewModel.setFontFamily(it) }
                        )
                    }
                }
            }

            // Display raw error states beautifully
            if (uiState is AdPosterUiState.Error) {
                ErrorCard(
                    message = (uiState as AdPosterUiState.Error).message,
                    onRetry = { viewModel.analyzeAndGeneratePoster() }
                )
            }

            // Simple Security Warning at bottom
            SecurityWarningFooter()
        }
    }
}

@Composable
fun UploadPlaceholderArea(
    onClick: () -> Unit,
    onUrlSubmit: (String) -> Unit
) {
    var urlText by remember { mutableStateOf("https://daikinacsolutionsplaza.com/blog/wp-content/uploads/2023/04/image-6.png") }
    val strokeColor = Color(0xFF0061A4).copy(alpha = 0.4f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .clip(RoundedCornerShape(32.dp))
            .background(Color(0xFFDCE3E9).copy(alpha = 0.3f))
            .border(
                width = 1.dp,
                color = Color(0xFFC1C7CE),
                shape = RoundedCornerShape(32.dp)
            )
            .drawBehind {
                drawRoundRect(
                    color = strokeColor,
                    style = Stroke(
                        width = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    ),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(32.dp.toPx(), 32.dp.toPx())
                )
            }
            .testTag("upload_area"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp)
        ) {
            // Elegant connection diagram: Laptop -> Photo Upload
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(Color(0xFF0061A4).copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Laptop,
                        contentDescription = "Laptop",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Upload direction",
                    tint = Color(0xFF43474E).copy(alpha = 0.5f),
                    modifier = Modifier.size(16.dp)
                )

                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .background(Color(0xFF0061A4).copy(alpha = 0.1f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AddPhotoAlternate,
                        contentDescription = "Upload Icon",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Select Product Image",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                    color = Color(0xFF001F3D)
                )
                Text(
                    text = "Upload a high-quality product photo from your laptop (drag & drop into the emulator or browse local files), or paste any image URL below!",
                    textAlign = TextAlign.Center,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    color = Color(0xFF1C1B1F),
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            // Option 1: File selector
            Button(
                onClick = onClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 12.dp)
                    .testTag("upload_laptop_button"),
                shape = RoundedCornerShape(27.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0061A4),
                    contentColor = Color.White
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Upload,
                    contentDescription = "Upload from laptop",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Browse Laptop / Device",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // Visual Divider
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF001F3D).copy(alpha = 0.25f))
                Text("OR", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF001F3D))
                HorizontalDivider(modifier = Modifier.weight(1f), color = Color(0xFF001F3D).copy(alpha = 0.25f))
            }

            // Option 2: Paste URL
            val context = LocalContext.current

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = urlText,
                    onValueChange = { newValue ->
                        urlText = newValue
                    },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 15.sp, color = Color.Black, fontWeight = FontWeight.Bold),
                    placeholder = { Text("Paste product image URL here...", fontSize = 14.sp, color = Color(0xFF43474E).copy(alpha = 0.7f)) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("url_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF0061A4),
                        unfocusedBorderColor = Color(0xFF43474E),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    trailingIcon = {
                        if (urlText.isNotEmpty()) {
                            IconButton(
                                onClick = { urlText = "" },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear text",
                                    tint = Color(0xFFBA1A1A),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                )

                // Paste and Load Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Paste from Clipboard Button
                    OutlinedButton(
                        onClick = {
                            try {
                                val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clipData = clipboardManager.primaryClip
                                if (clipData != null && clipData.itemCount > 0) {
                                    val text = clipData.getItemAt(0).text?.toString() ?: ""
                                    if (text.isNotBlank()) {
                                        urlText = text
                                        onUrlSubmit(extractImageUrl(text))
                                        Toast.makeText(context, "Pasted & loaded image!", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "Your emulator clipboard is empty.", Toast.LENGTH_LONG).show()
                                    }
                                } else {
                                    Toast.makeText(context, "Your emulator clipboard is empty.", Toast.LENGTH_LONG).show()
                                }
                            } catch (e: Exception) {
                                Toast.makeText(context, "Clipboard access error: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("paste_clipboard_button"),
                        shape = RoundedCornerShape(25.dp),
                        border = BorderStroke(1.5.dp, Color(0xFF0061A4)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0061A4))
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentPaste,
                            contentDescription = "Paste Clipboard",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Paste & Load", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    // Load URL Button
                    Button(
                        onClick = {
                            if (urlText.isNotBlank()) {
                                onUrlSubmit(extractImageUrl(urlText))
                            }
                        },
                        enabled = urlText.isNotBlank(),
                        modifier = Modifier
                            .weight(1.2f)
                            .height(50.dp)
                            .testTag("load_url_button"),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0061A4),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF0061A4).copy(alpha = 0.35f),
                            disabledContentColor = Color.White.copy(alpha = 0.6f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = "Load URL",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Load URL", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Text(
                    text = "💡 Clipboard paste can be blocked by browsers or emulator security. If the paste button says empty, simply long-press inside the input box and choose 'Paste', or use the quick preset chips below!",
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF43474E).copy(alpha = 0.8f),
                    modifier = Modifier.fillMaxWidth().padding(top = 2.dp)
                )

                // Quick Preset Chips list
                val presets = listOf(
                    Pair("❄️ Air Conditioner", "https://daikinacsolutionsplaza.com/blog/wp-content/uploads/2023/04/image-6.png"),
                    Pair("⌚ Smartwatch", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?q=80&w=600&auto=format&fit=crop"),
                    Pair("🎧 Headset", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?q=80&w=600&auto=format&fit=crop"),
                    Pair("👟 Sneakers", "https://images.unsplash.com/photo-1542291026-7eec264c27ff?q=80&w=600&auto=format&fit=crop"),
                    Pair("📱 Smartphone", "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?q=80&w=600&auto=format&fit=crop")
                )

                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "💡 Quick Presets (Tap to instantly load):",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0061A4)
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 2.dp)
                    ) {
                        items(presets) { preset ->
                            SuggestionChip(
                                onClick = {
                                    urlText = preset.second
                                    onUrlSubmit(preset.second)
                                    Toast.makeText(context, "Loaded ${preset.first}!", Toast.LENGTH_SHORT).show()
                                },
                                label = { Text(preset.first, fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                                colors = SuggestionChipDefaults.suggestionChipColors(
                                    containerColor = if (urlText == preset.second) Color(0xFF0061A4).copy(alpha = 0.15f) else Color.White,
                                    labelColor = if (urlText == preset.second) Color(0xFF0061A4) else Color(0xFF43474E)
                                ),
                                border = if (urlText == preset.second) BorderStroke(1.5.dp, Color(0xFF0061A4)) else BorderStroke(1.dp, Color(0xFFC1C7CE).copy(alpha = 0.7f))
                            )
                        }
                    }
                }
            }
        }
    }
}

fun extractImageUrl(input: String): String {
    val trimmed = input.trim()
    if (trimmed.contains("google.com/imgres") || (trimmed.contains("google.") && trimmed.contains("/imgres"))) {
        try {
            val imgUrlKey = "imgurl="
            val startIndex = trimmed.indexOf(imgUrlKey)
            if (startIndex != -1) {
                var endIndex = trimmed.indexOf("&", startIndex)
                if (endIndex == -1) {
                    endIndex = trimmed.length
                }
                val encodedUrl = trimmed.substring(startIndex + imgUrlKey.length, endIndex)
                return java.net.URLDecoder.decode(encodedUrl, "UTF-8")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    return trimmed
}

@Composable
fun ImageSelectedContainer(
    selectedUri: Any?,
    selectedBitmap: Bitmap?,
    originalBitmap: Bitmap?,
    cropLeft: Float,
    cropRight: Float,
    cropTop: Float,
    cropBottom: Float,
    scale: Float,
    brightness: Float,
    contrast: Float,
    removeBg: Boolean,
    bgThreshold: Int,
    onChangeImage: () -> Unit,
    onResetImage: () -> Unit,
    onAnalyze: () -> Unit,
    onEditsChanged: (cropLeft: Float, cropRight: Float, cropTop: Float, cropBottom: Float, scale: Float, brightness: Float, contrast: Float, removeBg: Boolean, bgThreshold: Int) -> Unit,
    isLoading: Boolean,
    userPrompt: String,
    onUserPromptChange: (String) -> Unit,
    selectedAdTheme: AdTheme,
    onAdThemeChange: (AdTheme) -> Unit,
    productNameOrHeadline: String,
    onProductNameOrHeadlineChange: (String) -> Unit
) {
    var activeEditTab by remember { mutableStateOf("adjust") } // "adjust", "crop", "bg_remove"

    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFDCE3E9).copy(alpha = 0.3f)),
        border = BorderStroke(1.dp, Color(0xFFC1C7CE)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Preview Area with Checkerboard Background for transparency visual indicator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFFE5E7EB))
                    .drawBehind {
                        val checkerSize = 16.dp.toPx()
                        val columns = (size.width / checkerSize).toInt() + 1
                        val rows = (size.height / checkerSize).toInt() + 1
                        for (c in 0 until columns) {
                            for (r in 0 until rows) {
                                if ((c + r) % 2 == 0) {
                                    drawRect(
                                        color = Color.LightGray.copy(alpha = 0.4f),
                                        topLeft = Offset(c * checkerSize, r * checkerSize),
                                        size = androidx.compose.ui.geometry.Size(checkerSize, checkerSize)
                                    )
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                if (selectedBitmap != null) {
                    Image(
                        bitmap = selectedBitmap.asImageBitmap(),
                        contentDescription = "Selected Product (Edited)",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    AsyncImage(
                        model = selectedUri,
                        contentDescription = "Selected Product",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Tabs for editing tools
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.6f), RoundedCornerShape(24.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val tabs = listOf(
                    "adjust" to Pair("Adjust", Icons.Default.Tune),
                    "crop" to Pair("Crop & Scale", Icons.Default.Crop),
                    "bg_remove" to Pair("Remove BG", Icons.Default.AutoFixHigh)
                )

                tabs.forEach { (tabId, pair) ->
                    val isSelected = activeEditTab == tabId
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) Color(0xFF0061A4) else Color.Transparent)
                            .clickable { activeEditTab = tabId }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = pair.second,
                            contentDescription = pair.first,
                            tint = if (isSelected) Color.White else Color(0xFF43474E),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = pair.first,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color(0xFF43474E)
                        )
                    }
                }
            }

            // Edit controls content area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeEditTab) {
                    "adjust" -> {
                        // Brightness slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Brightness", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                                Text("${brightness.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0061A4))
                            }
                            Slider(
                                value = brightness,
                                onValueChange = {
                                    onEditsChanged(cropLeft, cropRight, cropTop, cropBottom, scale, it, contrast, removeBg, bgThreshold)
                                },
                                valueRange = -100f..100f,
                                modifier = Modifier.testTag("brightness_slider")
                            )
                        }

                        // Contrast slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Contrast", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                                Text("${contrast.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0061A4))
                            }
                            Slider(
                                value = contrast,
                                onValueChange = {
                                    onEditsChanged(cropLeft, cropRight, cropTop, cropBottom, scale, brightness, it, removeBg, bgThreshold)
                                },
                                valueRange = -100f..100f,
                                modifier = Modifier.testTag("contrast_slider")
                            )
                        }
                    }

                    "crop" -> {
                        // Left Trim & Right Trim in a Row
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Crop Left: ${(cropLeft * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Slider(
                                    value = cropLeft,
                                    onValueChange = {
                                        onEditsChanged(it, cropRight, cropTop, cropBottom, scale, brightness, contrast, removeBg, bgThreshold)
                                    },
                                    valueRange = 0f..0.45f
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Crop Right: ${(cropRight * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Slider(
                                    value = cropRight,
                                    onValueChange = {
                                        onEditsChanged(cropLeft, it, cropTop, cropBottom, scale, brightness, contrast, removeBg, bgThreshold)
                                    },
                                    valueRange = 0f..0.45f
                                )
                            }
                        }

                        // Top Trim & Bottom Trim in a Row
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Crop Top: ${(cropTop * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Slider(
                                    value = cropTop,
                                    onValueChange = {
                                        onEditsChanged(cropLeft, cropRight, it, cropBottom, scale, brightness, contrast, removeBg, bgThreshold)
                                    },
                                    valueRange = 0f..0.45f
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Crop Bottom: ${(cropBottom * 100).toInt()}%", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Slider(
                                    value = cropBottom,
                                    onValueChange = {
                                        onEditsChanged(cropLeft, cropRight, cropTop, it, scale, brightness, contrast, removeBg, bgThreshold)
                                    },
                                    valueRange = 0f..0.45f
                                )
                            }
                        }

                        // Scale slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Product Scale Factor", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1A1C1E))
                                Text(String.format("%.2fx", scale), fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0061A4))
                            }
                            Slider(
                                value = scale,
                                onValueChange = {
                                    onEditsChanged(cropLeft, cropRight, cropTop, cropBottom, it, brightness, contrast, removeBg, bgThreshold)
                                },
                                valueRange = 0.5f..2.5f,
                                modifier = Modifier.testTag("scale_slider")
                            )
                        }
                    }

                    "bg_remove" -> {
                        // Background removal switch
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto background removal", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF001F3D))
                                Text("Erase solid studio backdrops automatically", fontSize = 12.sp, color = Color(0xFF1C1B1F))
                            }
                            Switch(
                                checked = removeBg,
                                onCheckedChange = {
                                    onEditsChanged(cropLeft, cropRight, cropTop, cropBottom, scale, brightness, contrast, it, bgThreshold)
                                },
                                modifier = Modifier.testTag("remove_bg_switch")
                            )
                        }

                        if (removeBg) {
                            HorizontalDivider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))
                            // Threshold slider
                            Column {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Erase Sensitivity Tolerance", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF001F3D))
                                    Text("$bgThreshold%", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0061A4))
                                }
                                Slider(
                                    value = bgThreshold.toFloat(),
                                    onValueChange = {
                                        onEditsChanged(cropLeft, cropRight, cropTop, cropBottom, scale, brightness, contrast, removeBg, it.toInt())
                                    },
                                    valueRange = 5f..60f,
                                    modifier = Modifier.testTag("bg_threshold_slider")
                                )
                                Text("Higher values erase wider matching color spectrums near corners.", fontSize = 11.sp, color = Color(0xFF1C1B1F))
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // ADVERTISEMENT THEME SELECTOR
            Text(
                text = "✨ CHOOSE ADVERTISEMENT THEME STYLE",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF001F3D),
                letterSpacing = 0.05.sp,
                modifier = Modifier.align(Alignment.Start)
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(AdTheme.values()) { theme ->
                    val isSelected = theme == selectedAdTheme
                    val icon = when (theme) {
                        AdTheme.MINIMALIST -> Icons.Default.Palette
                        AdTheme.BOLD -> Icons.Default.Whatshot
                        AdTheme.SEASONAL -> Icons.Default.FilterHdr
                        AdTheme.ELEGANT -> Icons.Default.AutoAwesome
                        AdTheme.RETRO -> Icons.Default.History
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFD1E4FF) else Color.White
                        ),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) Color(0xFF0061A4) else Color(0xFFC1C7CE).copy(alpha = 0.6f)
                        ),
                        modifier = Modifier
                            .clickable { onAdThemeChange(theme) }
                            .testTag("ad_theme_${theme.name.lowercase()}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = theme.displayName,
                                tint = if (isSelected) Color(0xFF001E30) else Color.Gray,
                                modifier = Modifier.size(16.dp)
                            )
                            Column {
                                Text(
                                    text = theme.displayName,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color(0xFF001F3D) else Color.DarkGray
                                )
                                Text(
                                    text = theme.description,
                                    fontSize = 9.sp,
                                    color = if (isSelected) Color(0xFF001F3D).copy(alpha = 0.7f) else Color.Gray,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 140.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // Product Name / Custom Headline Input
            Text(
                text = "🏷️ PRODUCT NAME / CUSTOM HEADLINE (OPTIONAL)",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF001F3D),
                letterSpacing = 0.05.sp,
                modifier = Modifier.align(Alignment.Start)
            )

            OutlinedTextField(
                value = productNameOrHeadline,
                onValueChange = onProductNameOrHeadlineChange,
                placeholder = {
                    Text(
                        "e.g., UltraSound Pro Headphones, Premium Hydrating Soap...",
                        fontSize = 12.sp,
                        color = Color.Gray.copy(alpha = 0.7f)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("product_name_headline_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0061A4),
                    unfocusedBorderColor = Color(0xFFC1C7CE),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                maxLines = 2,
                textStyle = TextStyle(fontSize = 13.sp)
            )

            HorizontalDivider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // User custom copywriting guidance / prompt
            Text(
                text = "💡 BRAND VOICE / COPYWRITING PROMPT (OPTIONAL)",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF001F3D),
                letterSpacing = 0.05.sp,
                modifier = Modifier.align(Alignment.Start)
            )

            OutlinedTextField(
                value = userPrompt,
                onValueChange = onUserPromptChange,
                placeholder = {
                    Text(
                        "e.g., Focus on luxury, mention 50% discount, energetic retro mood...",
                        fontSize = 12.sp,
                        color = Color.Gray.copy(alpha = 0.7f)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("user_prompt_input"),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0061A4),
                    unfocusedBorderColor = Color(0xFFC1C7CE),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                maxLines = 3,
                textStyle = TextStyle(fontSize = 13.sp)
            )

            HorizontalDivider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // Change image and AI generation CTA Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onResetImage,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("reset_image_button"),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, Color(0xFFC1C7CE)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFBA1A1A)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Clear",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Clear", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onChangeImage,
                    modifier = Modifier
                        .weight(1.1f)
                        .height(52.dp)
                        .testTag("change_image_button"),
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(1.dp, Color(0xFFC1C7CE)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFF0061A4)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Upload,
                        contentDescription = "Browse",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Browse", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                Button(
                    onClick = onAnalyze,
                    enabled = !isLoading && selectedBitmap != null,
                    modifier = Modifier
                        .weight(1.5f)
                        .height(52.dp)
                        .testTag("generate_poster_button"),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0061A4),
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Generate",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Generate", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun rememberShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "shimmer_transition")
    val translateAnim = transition.animateFloat(
        initialValue = -300f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1300, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_translate"
    )

    val shimmerColors = listOf(
        Color(0xFF334155).copy(alpha = 0.4f),
        Color(0xFF475569).copy(alpha = 0.8f),
        Color(0xFF334155).copy(alpha = 0.4f)
    )

    return Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(x = translateAnim.value, y = translateAnim.value),
        end = Offset(x = translateAnim.value + 300f, y = translateAnim.value + 300f)
    )
}

@Composable
fun PosterSkeletonScreen(
    modifier: Modifier = Modifier
) {
    val shimmer = rememberShimmerBrush()
    
    // Rotating loading icon
    val infiniteTransition = rememberInfiniteTransition(label = "rotation_transition")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_anim"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                )
            )
            .padding(24.dp)
    ) {
        // Subtle ambient neon blob
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.Center)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0061A4).copy(alpha = 0.15f),
                            Color.Transparent
                        )
                    )
                )
        )

        // 1. Sidebar Brand Text Placeholder
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(16.dp)
                .fillMaxHeight(0.5f)
                .background(shimmer, RoundedCornerShape(4.dp))
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 2. Headline / Hook 1 Placeholder
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(28.dp)
                        .background(shimmer, RoundedCornerShape(8.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.5f)
                        .height(20.dp)
                        .background(shimmer, RoundedCornerShape(6.dp))
                )
            }

            // 3. Central Interactive Progress Spinner
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .background(Color(0xFF0061A4).copy(alpha = 0.12f), CircleShape)
                        .border(
                            BorderStroke(1.5.dp, Color(0xFF0061A4).copy(alpha = 0.4f)),
                            CircleShape
                        )
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF0061A4),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "AI Generating",
                        tint = Color(0xFF90CAF9),
                        modifier = Modifier
                            .size(20.dp)
                            .drawBehind {
                                this.drawContext.transform.rotate(rotation)
                            }
                    )
                }

                Text(
                    text = "Crafting AI Marketing Poster...",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF90CAF9),
                    letterSpacing = 0.1.sp,
                    textAlign = TextAlign.Center
                )
            }

            // 4. Copywriting Hook 2 & Hook 3 & CTA Button placeholders
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 30.dp)
            ) {
                // Hook 2 body lines
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(14.dp)
                        .background(shimmer, RoundedCornerShape(4.dp))
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.7f)
                        .height(14.dp)
                        .background(shimmer, RoundedCornerShape(4.dp))
                )
                
                Spacer(modifier = Modifier.height(8.dp))

                // Hook 3 Tagline
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.45f)
                        .height(10.dp)
                        .background(shimmer, RoundedCornerShape(3.dp))
                )

                Spacer(modifier = Modifier.height(12.dp))

                // CTA Button Pill
                Box(
                    modifier = Modifier
                        .width(150.dp)
                        .height(42.dp)
                        .background(shimmer, RoundedCornerShape(21.dp))
                )
            }
        }
    }
}

@Composable
fun AnalyzingShimmerCard() {
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val translationX by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing)
        ),
        label = "shimmer_anim"
    )

    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFDCE3E9).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = Color(0xFF0061A4),
                strokeWidth = 3.dp,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "Gemini AI is analyzing product features...",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF1A1C1E)
            )
            Text(
                text = "Synthesizing marketing copy & writing Hooks & Call-To-Action...",
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF43474E)
            )

            // Dotted visual indicator line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF0061A4),
                                Color(0xFFD1E4FF),
                                Color(0xFF0061A4)
                            ),
                            start = Offset(translationX - 300f, 0f),
                            end = Offset(translationX, 0f)
                        )
                    )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StyleConfigurationPanel(
    selectedPreset: DesignPreset,
    onPresetSelected: (DesignPreset) -> Unit,
    selectedBg: BackgroundStyle,
    onBgSelected: (BackgroundStyle) -> Unit,
    selectedFrame: FrameStyle,
    onFrameSelected: (FrameStyle) -> Unit,
    selectedTemplate: PosterTemplate,
    onTemplateSelected: (PosterTemplate) -> Unit,
    selectedAspectRatio: PosterAspectRatio,
    onAspectRatioSelected: (PosterAspectRatio) -> Unit,
    selectedResolution: PosterResolution,
    onResolutionSelected: (PosterResolution) -> Unit,
    customPrimaryColorHex: String?,
    onCustomPrimaryColorChanged: (String?) -> Unit,
    customSecondaryColorHex: String?,
    onCustomSecondaryColorChanged: (String?) -> Unit,
    selectedFont: GoogleFont,
    onFontSelected: (GoogleFont) -> Unit
) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFC1C7CE)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .background(Color(0xFF0061A4).copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Palette",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "Poster Art Customization",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = Color(0xFF001F3D)
                )
            }

            Divider(color = Color(0xFFC1C7CE).copy(alpha = 0.6f))

            // Curated design preset section
            Text(
                text = "CURATED ART PRESETS",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF001F3D),
                letterSpacing = 0.05.sp
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(DesignPreset.values()) { preset ->
                    val isSelected = preset == selectedPreset
                    Card(
                        modifier = Modifier
                            .width(220.dp)
                            .clickable { onPresetSelected(preset) }
                            .testTag("preset_${preset.name}"),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF0061A4) else Color(0xFFC1C7CE)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFD1E4FF) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = preset.displayName,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp,
                                    color = if (isSelected) Color(0xFF001D36) else Color(0xFF1A1C1E)
                                )
                                // Render small preview indicator circle with preset's accent color
                                val accentColor = preset.customAccentColor ?: preset.backgroundStyle.accentColor
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(Color(accentColor), CircleShape)
                                        .border(1.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                                )
                            }
                            Text(
                                text = preset.description,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = if (isSelected) Color(0xFF001D36).copy(alpha = 0.85f) else Color(0xFF43474E),
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Divider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // Brand Design Identity Colors Customizer Section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(Color(0xFF0061A4).copy(alpha = 0.1f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ColorLens,
                        contentDescription = "Brand Colors",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "DYNAMIC BRAND COLORS",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF001F3D),
                    letterSpacing = 0.05.sp
                )
            }

            Text(
                text = "Apply custom corporate branding directly onto the template's overlays, typography accents, borders, and footer elements dynamically.",
                fontSize = 12.sp,
                lineHeight = 15.sp,
                color = Color(0xFF43474E).copy(alpha = 0.8f)
            )

            // Primary Brand Color Row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "PRIMARY BRAND COLOR (ACCENTS & CTAS)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF43474E)
                    )
                    if (customPrimaryColorHex != null) {
                        Text(
                            text = "Reset",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBA1A1A),
                            modifier = Modifier
                                .clickable { onCustomPrimaryColorChanged(null) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Current primary color indicator dot
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color(0xFFC1C7CE), CircleShape)
                            .background(
                                if (customPrimaryColorHex != null) Color(android.graphics.Color.parseColor(customPrimaryColorHex))
                                else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (customPrimaryColorHex == null) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = "None",
                                tint = Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Predefined swatches row
                    val primarySwatches = listOf("#D4AF37", "#00F5D4", "#F97316", "#1D4ED8", "#10B981", "#8B5CF6", "#EC4899", "#FDE047")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(primarySwatches) { hex ->
                            val swatchColor = Color(android.graphics.Color.parseColor(hex))
                            val isSelected = customPrimaryColorHex?.equals(hex, ignoreCase = true) == true
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) Color(0xFF0061A4) else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onCustomPrimaryColorChanged(hex) }
                                    .testTag("swatch_primary_$hex")
                            )
                        }
                    }

                    // Hex value manual override input
                    var hexInputTextPrimary by remember(customPrimaryColorHex) {
                        mutableStateOf(customPrimaryColorHex ?: "")
                    }
                    OutlinedTextField(
                        value = hexInputTextPrimary,
                        onValueChange = { input ->
                            val cleanInput = input.trim()
                            hexInputTextPrimary = cleanInput
                            if (cleanInput.length == 7 && cleanInput.startsWith("#")) {
                                try {
                                    android.graphics.Color.parseColor(cleanInput)
                                    onCustomPrimaryColorChanged(cleanInput)
                                } catch (e: Exception) {}
                            } else if (cleanInput.length == 6 && !cleanInput.startsWith("#")) {
                                try {
                                    android.graphics.Color.parseColor("#$cleanInput")
                                    onCustomPrimaryColorChanged("#$cleanInput")
                                } catch (e: Exception) {}
                            } else if (cleanInput.isEmpty()) {
                                onCustomPrimaryColorChanged(null)
                            }
                        },
                        placeholder = { Text("#HEX", fontSize = 11.sp) },
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(85.dp).height(38.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF0061A4),
                            unfocusedBorderColor = Color(0xFFC1C7CE),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }
            }

            // Secondary Brand Color Row
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "SECONDARY BRAND COLOR (SUBTITLES & BORDERS)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF43474E)
                    )
                    if (customSecondaryColorHex != null) {
                        Text(
                            text = "Reset",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFBA1A1A),
                            modifier = Modifier
                                .clickable { onCustomSecondaryColorChanged(null) }
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Current secondary color indicator dot
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .border(1.5.dp, Color(0xFFC1C7CE), CircleShape)
                            .background(
                                if (customSecondaryColorHex != null) Color(android.graphics.Color.parseColor(customSecondaryColorHex))
                                else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (customSecondaryColorHex == null) {
                            Icon(
                                imageVector = Icons.Default.Block,
                                contentDescription = "None",
                                tint = Color.Gray,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Predefined swatches row
                    val secondarySwatches = listOf("#FFFFFF", "#1E293B", "#4A5568", "#2B6CB0", "#2F855A", "#443A26", "#BE185D", "#4B5563")
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(secondarySwatches) { hex ->
                            val swatchColor = Color(android.graphics.Color.parseColor(hex))
                            val isSelected = customSecondaryColorHex?.equals(hex, ignoreCase = true) == true
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) Color(0xFF0061A4) else Color.Transparent,
                                        shape = CircleShape
                                    )
                                    .clickable { onCustomSecondaryColorChanged(hex) }
                                    .testTag("swatch_secondary_$hex")
                            )
                        }
                    }

                    // Hex value manual override input
                    var hexInputTextSecondary by remember(customSecondaryColorHex) {
                        mutableStateOf(customSecondaryColorHex ?: "")
                    }
                    OutlinedTextField(
                        value = hexInputTextSecondary,
                        onValueChange = { input ->
                            val cleanInput = input.trim()
                            hexInputTextSecondary = cleanInput
                            if (cleanInput.length == 7 && cleanInput.startsWith("#")) {
                                try {
                                    android.graphics.Color.parseColor(cleanInput)
                                    onCustomSecondaryColorChanged(cleanInput)
                                } catch (e: Exception) {}
                            } else if (cleanInput.length == 6 && !cleanInput.startsWith("#")) {
                                try {
                                    android.graphics.Color.parseColor("#$cleanInput")
                                    onCustomSecondaryColorChanged("#$cleanInput")
                                } catch (e: Exception) {}
                            } else if (cleanInput.isEmpty()) {
                                onCustomSecondaryColorChanged(null)
                            }
                        },
                        placeholder = { Text("#HEX", fontSize = 11.sp) },
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Black),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(85.dp).height(38.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF0061A4),
                            unfocusedBorderColor = Color(0xFFC1C7CE),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        )
                    )
                }
            }

            Divider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // 1. Poster Template Layout Selection
            Text(
                text = "POSTER LAYOUT TEMPLATE",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF001F3D),
                letterSpacing = 0.05.sp
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(PosterTemplate.values()) { template ->
                    val isSelected = template == selectedTemplate
                    Card(
                        modifier = Modifier
                            .width(180.dp)
                            .clickable { onTemplateSelected(template) }
                            .testTag("template_${template.name}"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF0061A4) else Color(0xFFC1C7CE)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFD1E4FF) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = template.displayName,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = if (isSelected) Color(0xFF001D36) else Color(0xFF1A1C1E)
                            )
                            Text(
                                text = template.description,
                                fontSize = 12.sp,
                                lineHeight = 15.sp,
                                color = if (isSelected) Color(0xFF001D36).copy(alpha = 0.85f) else Color(0xFF1C1B1F),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 2. Background Style Selection
            Text(
                text = "BACKGROUND PALETTE",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF001F3D),
                letterSpacing = 0.05.sp
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(BackgroundStyle.values()) { style ->
                    val isSelected = style == selectedBg
                    Card(
                        modifier = Modifier
                            .width(135.dp)
                            .clickable { onBgSelected(style) }
                            .testTag("bg_style_${style.name}"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF0061A4) else Color(0xFFC1C7CE)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFD1E4FF) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Visual preview gradient box
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(
                                        Brush.radialGradient(
                                            colors = style.bgColors.map { Color(it) }
                                        )
                                    )
                             )
                            Text(
                                text = style.displayName.substringBefore(" ("),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = if (isSelected) Color(0xFF001D36) else Color(0xFF1A1C1E)
                            )
                        }
                    }
                }
            }

            // 3. Frame Style Selection
            Text(
                text = "PRODUCT FRAME BORDER",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF001F3D),
                letterSpacing = 0.05.sp
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(FrameStyle.values()) { frame ->
                    val isSelected = frame == selectedFrame
                    FilterChip(
                        selected = isSelected,
                        onClick = { onFrameSelected(frame) },
                        label = { Text(frame.displayName, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("frame_style_${frame.name}"),
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFD1E4FF),
                            selectedLabelColor = Color(0xFF001D36)
                        )
                    )
                }
            }

            Divider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // 3.5. Google Font Typography Selection
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(Color(0xFF0061A4).copy(alpha = 0.1f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FontDownload,
                        contentDescription = "Typography Font",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = "POSTER TYPOGRAPHY FONT",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF001F3D),
                    letterSpacing = 0.05.sp
                )
            }

            var fontDropdownExpanded by remember { mutableStateOf(false) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("font_dropdown_container")
            ) {
                ExposedDropdownMenuBox(
                    expanded = fontDropdownExpanded,
                    onExpandedChange = { fontDropdownExpanded = !fontDropdownExpanded }
                ) {
                    OutlinedTextField(
                        readOnly = true,
                        value = selectedFont.displayName,
                        onValueChange = {},
                        label = { Text("Select Headline & Copywriting Font") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fontDropdownExpanded) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF0061A4),
                            unfocusedBorderColor = Color(0xFFC1C7CE),
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                            .testTag("font_dropdown_textfield")
                    )
                    ExposedDropdownMenu(
                        expanded = fontDropdownExpanded,
                        onDismissRequest = { fontDropdownExpanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        GoogleFont.values().forEach { font ->
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = font.displayName,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF001F3D)
                                        )
                                        Text(
                                            text = if (font == GoogleFont.SYSTEM) "Standard system typography" else "Elegant premium Google Font",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                },
                                onClick = {
                                    onFontSelected(font)
                                    fontDropdownExpanded = false
                                },
                                modifier = Modifier.testTag("font_item_${font.name}")
                            )
                        }
                    }
                }
            }

            Divider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // 4. Output Aspect Ratio Selection
            Text(
                text = "OUTPUT ASPECT RATIO",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF001F3D),
                letterSpacing = 0.05.sp
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PosterAspectRatio.values().forEach { ratio ->
                    val isSelected = ratio == selectedAspectRatio
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onAspectRatioSelected(ratio) }
                            .testTag("aspect_ratio_${ratio.name}"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF0061A4) else Color(0xFFC1C7CE)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFD1E4FF) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Mini dynamic ratio outline representation
                            val outlineWidth = 24.dp
                            val outlineHeight = when (ratio) {
                                PosterAspectRatio.PORTRAIT_4_5 -> 30.dp
                                PosterAspectRatio.SQUARE_1_1 -> 24.dp
                                PosterAspectRatio.STORY_9_16 -> 42.dp
                                PosterAspectRatio.LINKEDIN_1_91 -> 13.dp
                            }
                            Box(
                                modifier = Modifier
                                    .size(width = outlineWidth, height = outlineHeight)
                                    .border(
                                        width = 2.dp,
                                        color = if (isSelected) Color(0xFF0061A4) else Color(0xFF43474E).copy(alpha = 0.6f),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    .background(
                                        if (isSelected) Color(0xFF0061A4).copy(alpha = 0.1f) else Color.Transparent
                                    )
                            )
                            
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = ratio.displayName,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) Color(0xFF001D36) else Color(0xFF1A1C1E)
                                )
                                Text(
                                    text = "${ratio.width}x${ratio.height}",
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color(0xFF001D36).copy(alpha = 0.75f) else Color(0xFF43474E)
                                )
                            }
                        }
                    }
                }
            }

            Divider(color = Color(0xFFC1C7CE).copy(alpha = 0.3f), modifier = Modifier.padding(vertical = 4.dp))

            // 5. Resolution Quality Selection
            Text(
                text = "RESOLUTION QUALITY",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF001F3D),
                letterSpacing = 0.05.sp
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                PosterResolution.values().forEach { res ->
                    val isSelected = res == selectedResolution
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onResolutionSelected(res) }
                            .testTag("resolution_${res.name}"),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.dp,
                            color = if (isSelected) Color(0xFF0061A4) else Color(0xFFC1C7CE)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) Color(0xFFD1E4FF) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(
                                        if (isSelected) Color(0xFF0061A4).copy(alpha = 0.2f) else Color(0xFFF1F5F9),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (res == PosterResolution.STANDARD) Icons.Default.Hd else Icons.Default.HighQuality,
                                    contentDescription = res.displayName,
                                    tint = if (isSelected) Color(0xFF0061A4) else Color(0xFF43474E),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = res.displayName,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = if (isSelected) Color(0xFF001D36) else Color(0xFF1A1C1E)
                                )
                                Text(
                                    text = if (res == PosterResolution.STANDARD) "Fast, sharp & safe" else "Ultra-crisp 2K resolution",
                                    fontSize = 11.sp,
                                    color = if (isSelected) Color(0xFF001D36).copy(alpha = 0.75f) else Color(0xFF43474E)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

fun getDefaultHook1YFraction(template: com.example.ui.PosterTemplate): Float {
    return when (template) {
        com.example.ui.PosterTemplate.MINIMALIST -> 160f / 1350f
        com.example.ui.PosterTemplate.BOLD -> 125f / 1350f
        com.example.ui.PosterTemplate.PLAYFUL -> 140f / 1350f
    }
}

@Composable
fun DraggableTextOverlay(
    label: String,
    text: String,
    yFraction: Float,
    containerHeightPx: Float,
    isDraggingAny: Boolean,
    onDragStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val density = LocalDensity.current
    val yDp = with(density) { (yFraction * containerHeightPx).toDp() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = yDp - 20.dp) // center the overlay on the line
            .padding(horizontal = 8.dp)
    ) {
        // Horizontal guide line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center)
                .height(1.dp)
                .background(
                    color = Color(0xFF0061A4).copy(alpha = if (isDraggingAny) 0.8f else 0.35f)
                )
        )

        // Translucent capsule
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.Center)
                .background(
                    color = Color(0xFF001F3D).copy(alpha = 0.82f),
                    shape = RoundedCornerShape(20.dp)
                )
                .border(
                    width = 1.2.dp,
                    color = Color(0xFF0061A4).copy(alpha = 0.7f),
                    shape = RoundedCornerShape(20.dp)
                )
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { onDragStart() },
                        onDragEnd = { onDragEnd() },
                        onDragCancel = { onDragEnd() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val deltaFraction = dragAmount.y / containerHeightPx
                            onDrag(deltaFraction)
                        }
                    )
                }
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .widthIn(max = 280.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = "Drag $label",
                tint = Color(0xFFD1E4FF),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = label,
                    fontSize = 8.sp,
                    color = Color(0xFFD1E4FF).copy(alpha = 0.7f),
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.05.sp
                )
                Text(
                    text = text,
                    fontSize = 11.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PosterDisplayCard(
    poster: Bitmap?,
    draftPoster: Bitmap?,
    isGeneratingHQ: Boolean,
    isGeneratingAiAssets: Boolean = false,
    onDownload: () -> Unit,
    template: com.example.ui.PosterTemplate,
    analysisResult: MarketingAnalysis?,
    hook1YFraction: Float?,
    hook2YFraction: Float?,
    hook3YFraction: Float?,
    ctaYFraction: Float?,
    onUpdatePositions: (Float?, Float?, Float?, Float?) -> Unit,
    onResetPositions: () -> Unit
) {
    val activeBitmap = poster ?: draftPoster
    var showDragHandles by remember { mutableStateOf(true) }
    var isDraggingAny by remember { mutableStateOf(false) }

    val currentHook1 = hook1YFraction ?: getDefaultHook1YFraction(template)
    val currentHook2 = hook2YFraction ?: 0.70f
    val currentHook3 = hook3YFraction ?: 0.774f
    val currentCta = ctaYFraction ?: 0.86f

    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF1A1C1E), Color(0xFF43474E))
                ),
                shape = RoundedCornerShape(32.dp)
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = 0.15f),
                shape = RoundedCornerShape(32.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isGeneratingHQ) "RENDERING LIVE DRAFT" else "PREMIUM CREATIVE",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.15.sp
                    )
                    Text(
                        text = if (isGeneratingHQ) {
                            "Applying Styles..."
                        } else if (poster != null) {
                            "High-Res Success"
                        } else {
                            "Instant Preview"
                        },
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Reset positions button (visible when any fraction is custom)
                    if (hook1YFraction != null || hook2YFraction != null || hook3YFraction != null || ctaYFraction != null) {
                        IconButton(
                            onClick = onResetPositions,
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.White.copy(alpha = 0.1f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Positions",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    if (analysisResult != null) {
                        IconButton(
                            onClick = { showDragHandles = !showDragHandles },
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    if (showDragHandles) Color(0xFF0061A4).copy(alpha = 0.4f) else Color.White.copy(alpha = 0.1f),
                                    CircleShape
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (showDragHandles) Color(0xFF0061A4) else Color.Transparent,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.OpenWith,
                                contentDescription = "Toggle Repositioning Overlays",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Badge with loading spinner or status
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isGeneratingHQ) Color(0xFF0061A4).copy(alpha = 0.4f) else Color.White.copy(alpha = 0.15f),
                                shape = CircleShape
                            )
                            .border(
                                width = 1.dp,
                                color = if (isGeneratingHQ) Color(0xFF0061A4) else Color.Transparent,
                                shape = CircleShape
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isGeneratingHQ) {
                                CircularProgressIndicator(
                                    color = Color(0xFFD1E4FF),
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            Text(
                                text = if (isGeneratingHQ) "HQ Processing" else "Studio Q",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }

            // Render high quality preview
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 5f)
            ) {
                var containerHeightPx by remember { mutableStateOf(1f) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { containerHeightPx = it.height.toFloat() }
                ) {
                    if (activeBitmap != null) {
                        Image(
                            bitmap = activeBitmap.asImageBitmap(),
                            contentDescription = "Finished Ad Poster",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                        
                        // Glassmorphic loading overlay for active background regeneration
                        if (isGeneratingAiAssets) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    CircularProgressIndicator(
                                        color = Color(0xFF90CAF9),
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "AI is generating new background texture...",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        PosterSkeletonScreen()
                    }

                    // Render Draggable Overlays if enabled
                    if (showDragHandles && analysisResult != null && containerHeightPx > 1f) {
                        // Hook 1
                        DraggableTextOverlay(
                            label = "HEADLINE / HOOK 1",
                            text = analysisResult.hooks.firstOrNull() ?: "REDEFINE PREMIUM STYLE",
                            yFraction = currentHook1,
                            containerHeightPx = containerHeightPx,
                            isDraggingAny = isDraggingAny,
                            onDragStart = { isDraggingAny = true },
                            onDragEnd = { isDraggingAny = false },
                            onDrag = { delta ->
                                val updated = (currentHook1 + delta).coerceIn(0.05f, 0.95f)
                                onUpdatePositions(updated, hook2YFraction, hook3YFraction, ctaYFraction)
                            }
                        )

                        // Hook 2
                        DraggableTextOverlay(
                            label = "BODY TEXT / HOOK 2",
                            text = analysisResult.hooks.getOrNull(1) ?: "Engineered with precision for the modern lifestyle.",
                            yFraction = currentHook2,
                            containerHeightPx = containerHeightPx,
                            isDraggingAny = isDraggingAny,
                            onDragStart = { isDraggingAny = true },
                            onDragEnd = { isDraggingAny = false },
                            onDrag = { delta ->
                                val updated = (currentHook2 + delta).coerceIn(0.05f, 0.95f)
                                onUpdatePositions(hook1YFraction, updated, hook3YFraction, ctaYFraction)
                            }
                        )

                        // Hook 3
                        DraggableTextOverlay(
                            label = "TAGLINE / HOOK 3",
                            text = analysisResult.hooks.getOrNull(2) ?: "• EXPERIENCE THE EXTRAORDINARY •",
                            yFraction = currentHook3,
                            containerHeightPx = containerHeightPx,
                            isDraggingAny = isDraggingAny,
                            onDragStart = { isDraggingAny = true },
                            onDragEnd = { isDraggingAny = false },
                            onDrag = { delta ->
                                val updated = (currentHook3 + delta).coerceIn(0.05f, 0.95f)
                                onUpdatePositions(hook1YFraction, hook2YFraction, updated, ctaYFraction)
                            }
                        )

                        // CTA Button
                        DraggableTextOverlay(
                            label = "CTA BUTTON / PILL",
                            text = analysisResult.callToAction ?: "SHOP NOW",
                            yFraction = currentCta,
                            containerHeightPx = containerHeightPx,
                            isDraggingAny = isDraggingAny,
                            onDragStart = { isDraggingAny = true },
                            onDragEnd = { isDraggingAny = false },
                            onDrag = { delta ->
                                val updated = (currentCta + delta).coerceIn(0.05f, 0.95f)
                                onUpdatePositions(hook1YFraction, hook2YFraction, hook3YFraction, updated)
                            }
                        )
                    }

                    // Bottom or corner glassmorphic banner for live preview information
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(vertical = 10.dp, horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(
                                            color = if (isGeneratingHQ) Color(0xFFFFB4AB) else Color(0xFFB4E09E),
                                            shape = CircleShape
                                        )
                                )
                                Text(
                                    text = if (isGeneratingHQ) "Low-Res Live Preview" else "High-Res Render (1080x1350)",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (isGeneratingHQ) {
                                Text(
                                    text = "Enhancing in background...",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 10.sp,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            } else {
                                Text(
                                    text = if (showDragHandles && analysisResult != null) "Drag capsules to layout" else "Ready to download",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDownload,
                enabled = poster != null, // Only let the user download the high-resolution final version!
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("download_poster_button"),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0061A4),
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFF0061A4).copy(alpha = 0.35f),
                    disabledContentColor = Color.White.copy(alpha = 0.5f)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.FileDownload,
                    contentDescription = "Download",
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (poster != null) "Download Poster" else "Preparing High-Res...",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun MarketingInsightsCard(
    analysis: MarketingAnalysis,
    onUpdateTexts: (productType: String, hooks: List<String>, callToAction: String) -> Unit,
    onSaveConfig: () -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }

    var editableProductType by remember(analysis) { mutableStateOf(analysis.productType) }
    var editableHook1 by remember(analysis) { mutableStateOf(analysis.hooks.getOrNull(0) ?: "") }
    var editableHook2 by remember(analysis) { mutableStateOf(analysis.hooks.getOrNull(1) ?: "") }
    var editableHook3 by remember(analysis) { mutableStateOf(analysis.hooks.getOrNull(2) ?: "") }
    var editableCTA by remember(analysis) { mutableStateOf(analysis.callToAction) }

    if (isEditing) {
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.5.dp, Color(0xFF0061A4)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "✍️ REFINE MARKETING COPY",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF001F3D)
                    )
                    IconButton(onClick = { isEditing = false }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Cancel Editing")
                    }
                }

                OutlinedTextField(
                    value = editableProductType,
                    onValueChange = { editableProductType = it },
                    label = { Text("Product Classification") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_product_type"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = editableHook1,
                    onValueChange = { editableHook1 = it },
                    label = { Text("Marketing Hook Line 1") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_hook_1"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = editableHook2,
                    onValueChange = { editableHook2 = it },
                    label = { Text("Marketing Hook Line 2") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_hook_2"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = editableHook3,
                    onValueChange = { editableHook3 = it },
                    label = { Text("Marketing Hook Line 3") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_hook_3"),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = editableCTA,
                    onValueChange = { editableCTA = it },
                    label = { Text("Call To Action (CTA)") },
                    modifier = Modifier.fillMaxWidth().testTag("edit_cta"),
                    shape = RoundedCornerShape(12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { isEditing = false },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            onUpdateTexts(
                                editableProductType,
                                listOf(editableHook1, editableHook2, editableHook3).filter { it.isNotBlank() },
                                editableCTA
                            )
                            isEditing = false
                        },
                        modifier = Modifier.weight(1.5f).height(48.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0061A4))
                    ) {
                        Icon(imageVector = Icons.Default.Done, contentDescription = "Apply")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Apply & Redraw", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Two-column grid for Analysis and Hooks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left Bento Card: Analysis
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFD1E4FF)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "ANALYSIS",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF001D36),
                                letterSpacing = 0.05.sp
                            )
                            Text(
                                text = analysis.productType,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF004475),
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis,
                                lineHeight = 21.sp
                            )
                        }

                        // Pulsing / Synced Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Tiny pulsing dot
                            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                            val alpha by infiniteTransition.animateFloat(
                                initialValue = 0.3f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1000, easing = FastOutSlowInEasing),
                                    repeatMode = androidx.compose.animation.core.RepeatMode.Reverse
                                ),
                                label = "dot_alpha"
                            )
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .drawBehind {
                                        drawCircle(
                                            color = Color(0xFF0061A4),
                                            alpha = alpha
                                        )
                                    }
                            )
                            Text(
                                text = "AI Vision Synced",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF001D36)
                            )
                        }
                    }
                }

                // Right Bento Card: Copywriting Hooks
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFDCE3E9)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(180.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "HOOKS",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF001F3D),
                            letterSpacing = 0.05.sp
                        )

                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.verticalScroll(rememberScrollState())
                        ) {
                            analysis.hooks.take(3).forEach { hook ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Text(
                                        text = "•",
                                        color = Color(0xFF0061A4),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = hook,
                                        fontSize = 13.sp,
                                        lineHeight = 17.sp,
                                        color = Color(0xFF1C1B1F),
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Full-width Bento Card: Call to Action
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, Color(0xFFC1C7CE)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // ads_click icon container
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = Color(0xFFE1E2E5),
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdsClick,
                                contentDescription = "CTA Icon",
                                tint = Color(0xFF43474E),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "CALL TO ACTION",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF001F3D),
                                letterSpacing = 0.05.sp
                            )
                            Text(
                                text = "\"${analysis.callToAction}\"",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF001F3D),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Action Buttons to edit or save current ad setup
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { isEditing = true },
                    modifier = Modifier.weight(1f).height(46.dp).testTag("refine_copy_button"),
                    shape = RoundedCornerShape(23.dp),
                    border = BorderStroke(1.dp, Color(0xFF0061A4)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0061A4))
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit texts", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Refine Copywriting", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = onSaveConfig,
                    modifier = Modifier.weight(1f).height(46.dp).testTag("save_config_button"),
                    shape = RoundedCornerShape(23.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0061A4))
                ) {
                    Icon(imageVector = Icons.Default.BookmarkBorder, contentDescription = "Save Configuration", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Configuration", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun AdHistorySection(
    savedConfigs: List<com.example.db.AdPosterConfig>,
    onLoadConfig: (com.example.db.AdPosterConfig) -> Unit,
    onDeleteConfig: (com.example.db.AdPosterConfig) -> Unit
) {
    if (savedConfigs.isEmpty()) return

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFDCE3E9).copy(alpha = 0.2f)),
        border = BorderStroke(1.dp, Color(0xFFC1C7CE).copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = "History",
                        tint = Color(0xFF0061A4),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "SAVED ADS & HISTORY",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF001F3D),
                        letterSpacing = 0.05.sp
                    )
                }

                Text(
                    text = "${savedConfigs.size} saved",
                    fontSize = 12.sp,
                    color = Color(0xFF43474E).copy(alpha = 0.7f),
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                savedConfigs.take(5).forEach { config ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFC1C7CE).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onLoadConfig(config) }
                            .testTag("history_item_${config.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = config.productType.ifBlank { "Unclassified Product" },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1A1C1E),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                if (config.userPrompt.isNotBlank()) {
                                    Text(
                                        text = "Prompt: \"${config.userPrompt}\"",
                                        fontSize = 12.sp,
                                        color = Color(0xFF0061A4),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.Medium
                                    )
                                }

                                Text(
                                    text = "Hook: \"${config.hook1}\"",
                                    fontSize = 11.sp,
                                    color = Color(0xFF43474E),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Button(
                                    onClick = { onLoadConfig(config) },
                                    contentPadding = PaddingValues(horizontal = 12.dp),
                                    modifier = Modifier.height(32.dp).testTag("load_config_${config.id}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD1E4FF), contentColor = Color(0xFF001D36))
                                ) {
                                    Text("Restore", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                IconButton(
                                    onClick = { onDeleteConfig(config) },
                                    modifier = Modifier.size(32.dp).testTag("delete_config_${config.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete config",
                                        tint = Color(0xFFBA1A1A).copy(alpha = 0.8f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorCard(message: String, onRetry: () -> Unit) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = "Error",
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "Something went wrong",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 19.sp,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Text(
                text = message,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("Retry Analysis", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SecurityWarningFooter() {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFDCE3E9).copy(alpha = 0.2f)),
        border = BorderStroke(1.dp, Color(0xFFC1C7CE).copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp, bottom = 24.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = "Security Info",
                tint = Color(0xFF0061A4),
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = "Security Notice & Sandbox Status",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Color(0xFF001F3D)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "This prototype accesses the Gemini API locally via BuildConfig for secure sandbox executions. When transferring to production, ensure calls route via a secure backend proxy.",
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    color = Color(0xFF1C1B1F)
                )
            }
        }
    }
}

@Composable
fun AiCreativeAssetsPanel(
    useAiTexture: Boolean,
    onUseAiTextureChanged: (Boolean) -> Unit,
    useAiIcon: Boolean,
    onUseAiIconChanged: (Boolean) -> Unit,
    isGenerating: Boolean,
    statusMessage: String?,
    onRegenerate: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFC1C7CE)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_creative_assets_panel")
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(Color(0xFF0061A4).copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Assets",
                            tint = Color(0xFF0061A4),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "AI Creative Assets",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Color(0xFF001F3D)
                    )
                }

                // Small badge to show if assets are present
                if (statusMessage != null && !isGenerating) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFE8F5E9), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Applied",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Active",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }
                    }
                }
            }

            Divider(color = Color(0xFFC1C7CE).copy(alpha = 0.6f))

            Text(
                text = "Gemini analyzed your product type and generated custom creative backgrounds and product branding icons dynamically tailored for this item.",
                fontSize = 13.sp,
                lineHeight = 17.sp,
                color = Color(0xFF43474E)
            )

            // Status Section
            statusMessage?.let { msg ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isGenerating) Color(0xFFF0F4F8) else Color(0xFFE8F5E9)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF0061A4)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.CloudDone,
                                contentDescription = "Done",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = msg,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isGenerating) Color(0xFF43474E) else Color(0xFF2E7D32),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Toggle 1: Background Texture
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                        .clickable { onUseAiTextureChanged(!useAiTexture) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFF1F5F9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Texture,
                                contentDescription = "Texture",
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Apply AI Background Texture",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Blend custom ambient texture",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                    Switch(
                        checked = useAiTexture,
                        onCheckedChange = onUseAiTextureChanged,
                        modifier = Modifier.testTag("ai_texture_switch")
                    )
                }

                // Toggle 2: Branding Icon
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFC), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                        .clickable { onUseAiIconChanged(!useAiIcon) }
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(0xFFF1F5F9), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FilterVintage,
                                contentDescription = "Icon",
                                tint = Color(0xFF475569),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Apply AI Custom Accent Icon",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Embed vector-style product logo",
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                    Switch(
                        checked = useAiIcon,
                        onCheckedChange = onUseAiIconChanged,
                        modifier = Modifier.testTag("ai_icon_switch")
                    )
                }
            }

            // Regenerate button
            Button(
                onClick = onRegenerate,
                enabled = !isGenerating,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("regenerate_ai_assets_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0061A4),
                    contentColor = Color.White
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        modifier = Modifier.size(16.dp)
                    )
                    Text("Regenerate AI Assets", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
