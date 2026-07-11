package com.example.ui

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiRepository
import com.example.api.MarketingAnalysis
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.db.AdPosterDatabase
import com.example.db.AdPosterRepository
import com.example.db.AdPosterConfig
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn

sealed interface AdPosterUiState {
    object Idle : AdPosterUiState
    object Analyzing : AdPosterUiState
    object AnalysisSuccess : AdPosterUiState
    object Rendering : AdPosterUiState
    object PosterGenerated : AdPosterUiState
    data class Error(val message: String) : AdPosterUiState
}

enum class PosterAspectRatio(val displayName: String, val width: Int, val height: Int) {
    PORTRAIT_4_5("4:5 Portrait", 1080, 1350),
    SQUARE_1_1("1:1 Square", 1080, 1080),
    STORY_9_16("9:16 Story", 1080, 1920),
    LINKEDIN_1_91("1.91:1 LinkedIn", 1200, 628)
}

enum class PosterResolution(val displayName: String, val scaleFactor: Float) {
    STANDARD("Standard HD (1080p)", 1.0f),
    SUPER_HQ("Super HQ (2K)", 0.5f)
}

enum class AdTheme(val displayName: String, val promptName: String, val description: String) {
    MINIMALIST("Minimalist", "Minimalist", "Clean, direct, minimal language, very short sentences, and elegant phrasing."),
    BOLD("Bold", "Bold", "Powerful action verbs, punchy words, high energy, and attention-grabbing copy."),
    SEASONAL("Seasonal", "Seasonal", "Festive elements, seasonal moods, or holiday warmth/vibe."),
    ELEGANT("Elegant Luxury", "Elegant", "Sophisticated and luxurious phrasing emphasizing premium quality."),
    RETRO("Vintage Retro", "Retro", "Nostalgic, classic retro storytelling and classic phrasing.")
}

class AdPosterViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: GeminiRepository = GeminiRepository()
) : AndroidViewModel(application) {

    private val database = AdPosterDatabase.getDatabase(application)
    private val dbRepository = AdPosterRepository(database.adPosterDao())

    val savedConfigs: StateFlow<List<AdPosterConfig>> = dbRepository.allConfigs
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _userPrompt = MutableStateFlow("")
    val userPrompt: StateFlow<String> = _userPrompt.asStateFlow()

    fun setUserPrompt(prompt: String) {
        _userPrompt.value = prompt
    }

    private val _productNameOrHeadline = MutableStateFlow("")
    val productNameOrHeadline: StateFlow<String> = _productNameOrHeadline.asStateFlow()

    fun setProductNameOrHeadline(value: String) {
        _productNameOrHeadline.value = value
    }

    private val _selectedAdTheme = MutableStateFlow(AdTheme.MINIMALIST)
    val selectedAdTheme: StateFlow<AdTheme> = _selectedAdTheme.asStateFlow()

    fun setSelectedAdTheme(theme: AdTheme) {
        _selectedAdTheme.value = theme
    }

    private val _uiState = MutableStateFlow<AdPosterUiState>(AdPosterUiState.Idle)
    val uiState: StateFlow<AdPosterUiState> = _uiState.asStateFlow()

    private val _selectedAspectRatio = MutableStateFlow(PosterAspectRatio.PORTRAIT_4_5)
    val selectedAspectRatio: StateFlow<PosterAspectRatio> = _selectedAspectRatio.asStateFlow()

    private val _selectedResolution = MutableStateFlow(PosterResolution.STANDARD)
    val selectedResolution: StateFlow<PosterResolution> = _selectedResolution.asStateFlow()

    private val _selectedUri = MutableStateFlow<Uri?>(null)
    val selectedUri: StateFlow<Uri?> = _selectedUri.asStateFlow()

    private val _originalBitmap = MutableStateFlow<Bitmap?>(null)
    val originalBitmap: StateFlow<Bitmap?> = _originalBitmap.asStateFlow()

    private val _selectedBitmap = MutableStateFlow<Bitmap?>(null)
    val selectedBitmap: StateFlow<Bitmap?> = _selectedBitmap.asStateFlow()

    private val _analysisResult = MutableStateFlow<MarketingAnalysis?>(null)
    val analysisResult: StateFlow<MarketingAnalysis?> = _analysisResult.asStateFlow()

    private val _backgroundStyle = MutableStateFlow(BackgroundStyle.STUDIO_ONYX)
    val backgroundStyle: StateFlow<BackgroundStyle> = _backgroundStyle.asStateFlow()

    private val _frameStyle = MutableStateFlow(FrameStyle.STUDIO_CARD)
    val frameStyle: StateFlow<FrameStyle> = _frameStyle.asStateFlow()

    private val _cropLeft = MutableStateFlow(0f)
    val cropLeft: StateFlow<Float> = _cropLeft.asStateFlow()

    private val _cropRight = MutableStateFlow(0f)
    val cropRight: StateFlow<Float> = _cropRight.asStateFlow()

    private val _cropTop = MutableStateFlow(0f)
    val cropTop: StateFlow<Float> = _cropTop.asStateFlow()

    private val _cropBottom = MutableStateFlow(0f)
    val cropBottom: StateFlow<Float> = _cropBottom.asStateFlow()

    private val _scale = MutableStateFlow(1f)
    val scale: StateFlow<Float> = _scale.asStateFlow()

    private val _brightness = MutableStateFlow(0f)
    val brightness: StateFlow<Float> = _brightness.asStateFlow()

    private val _contrast = MutableStateFlow(0f)
    val contrast: StateFlow<Float> = _contrast.asStateFlow()

    private val _removeBg = MutableStateFlow(false)
    val removeBg: StateFlow<Boolean> = _removeBg.asStateFlow()

    private val _bgThreshold = MutableStateFlow(15)
    val bgThreshold: StateFlow<Int> = _bgThreshold.asStateFlow()

    private val _selectedTemplate = MutableStateFlow(PosterTemplate.MINIMALIST)
    val selectedTemplate: StateFlow<PosterTemplate> = _selectedTemplate.asStateFlow()

    private val _selectedPreset = MutableStateFlow(DesignPreset.LUXURY_GOLD)
    val selectedPreset: StateFlow<DesignPreset> = _selectedPreset.asStateFlow()

    private val _selectedFontFamily = MutableStateFlow(GoogleFont.SYSTEM)
    val selectedFontFamily: StateFlow<GoogleFont> = _selectedFontFamily.asStateFlow()

    private val _hook1YFraction = MutableStateFlow<Float?>(null)
    val hook1YFraction: StateFlow<Float?> = _hook1YFraction.asStateFlow()

    private val _hook2YFraction = MutableStateFlow<Float?>(null)
    val hook2YFraction: StateFlow<Float?> = _hook2YFraction.asStateFlow()

    private val _hook3YFraction = MutableStateFlow<Float?>(null)
    val hook3YFraction: StateFlow<Float?> = _hook3YFraction.asStateFlow()

    private val _ctaYFraction = MutableStateFlow<Float?>(null)
    val ctaYFraction: StateFlow<Float?> = _ctaYFraction.asStateFlow()

    fun updateHookYFractions(hook1: Float?, hook2: Float?, hook3: Float?, cta: Float?) {
        _hook1YFraction.value = hook1
        _hook2YFraction.value = hook2
        _hook3YFraction.value = hook3
        _ctaYFraction.value = cta
        generatePoster()
    }

    fun resetHookYFractions() {
        _hook1YFraction.value = null
        _hook2YFraction.value = null
        _hook3YFraction.value = null
        _ctaYFraction.value = null
        generatePoster()
    }

    fun setFontFamily(font: GoogleFont) {
        _selectedFontFamily.value = font
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    private val _customPrimaryColor = MutableStateFlow<String?>(null)
    val customPrimaryColor: StateFlow<String?> = _customPrimaryColor.asStateFlow()

    private val _customSecondaryColor = MutableStateFlow<String?>(null)
    val customSecondaryColor: StateFlow<String?> = _customSecondaryColor.asStateFlow()

    fun setCustomPrimaryColor(colorHex: String?) {
        _customPrimaryColor.value = colorHex
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    fun setCustomSecondaryColor(colorHex: String?) {
        _customSecondaryColor.value = colorHex
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    private val _generatedPoster = MutableStateFlow<Bitmap?>(null)
    val generatedPoster: StateFlow<Bitmap?> = _generatedPoster.asStateFlow()

    private val _draftPoster = MutableStateFlow<Bitmap?>(null)
    val draftPoster: StateFlow<Bitmap?> = _draftPoster.asStateFlow()

    private val _isGeneratingHQ = MutableStateFlow(false)
    val isGeneratingHQ: StateFlow<Boolean> = _isGeneratingHQ.asStateFlow()

    private val _useAiTexture = MutableStateFlow(true)
    val useAiTexture: StateFlow<Boolean> = _useAiTexture.asStateFlow()

    private val _useAiIcon = MutableStateFlow(true)
    val useAiIcon: StateFlow<Boolean> = _useAiIcon.asStateFlow()

    private val _isGeneratingAiAssets = MutableStateFlow(false)
    val isGeneratingAiAssets: StateFlow<Boolean> = _isGeneratingAiAssets.asStateFlow()

    private val _aiAssetStatusMessage = MutableStateFlow<String?>(null)
    val aiAssetStatusMessage: StateFlow<String?> = _aiAssetStatusMessage.asStateFlow()

    private val _aiBgTexture = MutableStateFlow<Bitmap?>(null)
    val aiBgTexture: StateFlow<Bitmap?> = _aiBgTexture.asStateFlow()

    private val _aiProductIcon = MutableStateFlow<Bitmap?>(null)
    val aiProductIcon: StateFlow<Bitmap?> = _aiProductIcon.asStateFlow()

    fun setUseAiTexture(enabled: Boolean) {
        _useAiTexture.value = enabled
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    fun setUseAiIcon(enabled: Boolean) {
        _useAiIcon.value = enabled
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    fun setAspectRatio(ratio: PosterAspectRatio) {
        _selectedAspectRatio.value = ratio
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    fun setResolution(resolution: PosterResolution) {
        _selectedResolution.value = resolution
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    // Live tracking of saving status
    private val _saveStatusMessage = MutableStateFlow<String?>(null)
    val saveStatusMessage: StateFlow<String?> = _saveStatusMessage.asStateFlow()

    fun selectImage(context: Context, uri: Uri) {
        _selectedUri.value = uri
        _uiState.value = AdPosterUiState.Idle
        _analysisResult.value = null
        _generatedPoster.value = null
        _draftPoster.value = null
        _aiBgTexture.value = null
        _aiProductIcon.value = null
        _aiAssetStatusMessage.value = null
        _saveStatusMessage.value = null

        // Reset edits
        _cropLeft.value = 0f
        _cropRight.value = 0f
        _cropTop.value = 0f
        _cropBottom.value = 0f
        _scale.value = 1f
        _brightness.value = 0f
        _contrast.value = 0f
        _removeBg.value = false
        _bgThreshold.value = 15

        viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    decodeUriToBitmap(context, uri)
                }
                _originalBitmap.value = bitmap
                _selectedBitmap.value = bitmap
            } catch (e: Exception) {
                _uiState.value = AdPosterUiState.Error("Failed to decode image: ${e.localizedMessage}")
            }
        }
    }

    fun selectImageFromUrl(context: Context, urlString: String) {
        var finalUrl = urlString.trim()
        
        // Smart parse: Check if it's a Google Search / Image redirect URL
        try {
            val parsedUri = Uri.parse(finalUrl)
            val imgurlParam = parsedUri.getQueryParameter("imgurl")
            if (!imgurlParam.isNullOrBlank()) {
                finalUrl = imgurlParam
            }
        } catch (e: Exception) {
            // Fallback to original urlString
        }

        _selectedUri.value = Uri.parse(finalUrl)
        _uiState.value = AdPosterUiState.Idle
        _analysisResult.value = null
        _generatedPoster.value = null
        _draftPoster.value = null
        _aiBgTexture.value = null
        _aiProductIcon.value = null
        _aiAssetStatusMessage.value = null
        _saveStatusMessage.value = null

        // Reset edits
        _cropLeft.value = 0f
        _cropRight.value = 0f
        _cropTop.value = 0f
        _cropBottom.value = 0f
        _scale.value = 1f
        _brightness.value = 0f
        _contrast.value = 0f
        _removeBg.value = false
        _bgThreshold.value = 15

        viewModelScope.launch {
            try {
                _uiState.value = AdPosterUiState.Analyzing
                val bitmap = withContext(Dispatchers.IO) {
                    val url = java.net.URL(finalUrl)
                    val connection = url.openConnection() as java.net.HttpURLConnection
                    connection.doInput = true
                    connection.connectTimeout = 15000
                    connection.readTimeout = 15000
                    // Set a real browser User-Agent so we don't get 403 Forbidden from strict servers
                    connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/115.0.0.0 Safari/537.36")
                    connection.connect()
                    
                    val responseCode = connection.responseCode
                    if (responseCode in 300..399) {
                        // Handle standard HTTP redirects (301, 302, etc.)
                        val redirectUrl = connection.getHeaderField("Location")
                        if (!redirectUrl.isNullOrEmpty()) {
                            val redirUrlObj = java.net.URL(redirectUrl)
                            val redirConn = redirUrlObj.openConnection() as java.net.HttpURLConnection
                            redirConn.doInput = true
                            redirConn.connectTimeout = 15000
                            redirConn.readTimeout = 15000
                            redirConn.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/115.0.0.0 Safari/537.36")
                            redirConn.connect()
                            redirConn.inputStream.use { input ->
                                BitmapFactory.decodeStream(input)
                            }
                        } else {
                            null
                        }
                    } else {
                        connection.inputStream.use { input ->
                            BitmapFactory.decodeStream(input)
                        }
                    }
                }
                if (bitmap != null) {
                    _originalBitmap.value = bitmap
                    _selectedBitmap.value = bitmap
                    _uiState.value = AdPosterUiState.Idle
                } else {
                    _uiState.value = AdPosterUiState.Error("Downloaded image is invalid or empty. Try a direct image URL.")
                }
            } catch (e: Exception) {
                _uiState.value = AdPosterUiState.Error("Failed to download image: ${e.localizedMessage}")
            }
        }
    }

    fun clearSelectedImage() {
        _selectedUri.value = null
        _originalBitmap.value = null
        _selectedBitmap.value = null
        _uiState.value = AdPosterUiState.Idle
        _analysisResult.value = null
        _generatedPoster.value = null
        _draftPoster.value = null
        _aiBgTexture.value = null
        _aiProductIcon.value = null
        _aiAssetStatusMessage.value = null
        _saveStatusMessage.value = null
    }

    private var editJob: kotlinx.coroutines.Job? = null

    fun updateImageEdits(
        cropLeft: Float,
        cropRight: Float,
        cropTop: Float,
        cropBottom: Float,
        scale: Float,
        brightness: Float,
        contrast: Float,
        removeBg: Boolean,
        bgThreshold: Int
    ) {
        _cropLeft.value = cropLeft
        _cropRight.value = cropRight
        _cropTop.value = cropTop
        _cropBottom.value = cropBottom
        _scale.value = scale
        _brightness.value = brightness
        _contrast.value = contrast
        _removeBg.value = removeBg
        _bgThreshold.value = bgThreshold

        val original = _originalBitmap.value ?: return

        editJob?.cancel()
        editJob = viewModelScope.launch {
            kotlinx.coroutines.delay(100) // debounce sliders
            try {
                val processed = withContext(Dispatchers.Default) {
                    processBitmap(
                        original,
                        cropLeft, cropRight, cropTop, cropBottom,
                        scale, brightness, contrast,
                        removeBg, bgThreshold
                    )
                }
                _selectedBitmap.value = processed
                if (_analysisResult.value != null) {
                    generatePoster()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun processBitmap(
        original: Bitmap,
        cropLeft: Float,
        cropRight: Float,
        cropTop: Float,
        cropBottom: Float,
        scale: Float,
        brightness: Float,
        contrast: Float,
        removeBg: Boolean,
        bgThreshold: Int
    ): Bitmap {
        // 1. Crop
        val leftTrim = (original.width * cropLeft).toInt()
        val rightTrim = (original.width * cropRight).toInt()
        val topTrim = (original.height * cropTop).toInt()
        val bottomTrim = (original.height * cropBottom).toInt()

        val cropW = (original.width - leftTrim - rightTrim).coerceAtLeast(10)
        val cropH = (original.height - topTrim - bottomTrim).coerceAtLeast(10)

        var current = Bitmap.createBitmap(original, leftTrim, topTrim, cropW, cropH)

        // 2. Scale
        val scaleFactor = scale.coerceIn(0.1f, 3.0f)
        if (scaleFactor != 1f) {
            val sw = (current.width * scaleFactor).toInt().coerceAtLeast(10)
            val sh = (current.height * scaleFactor).toInt().coerceAtLeast(10)
            current = Bitmap.createScaledBitmap(current, sw, sh, true)
        }

        // 3. Brightness & Contrast
        val out = Bitmap.createBitmap(current.width, current.height, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(out)
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG or android.graphics.Paint.FILTER_BITMAP_FLAG)

        val cScale = (contrast + 100f) / 100f
        val bTranslate = brightness

        val colorMatrix = android.graphics.ColorMatrix(floatArrayOf(
            cScale, 0f, 0f, 0f, bTranslate,
            0f, cScale, 0f, 0f, bTranslate,
            0f, 0f, cScale, 0f, bTranslate,
            0f, 0f, 0f, 1f, 0f
        ))
        paint.colorFilter = android.graphics.ColorMatrixColorFilter(colorMatrix)
        canvas.drawBitmap(current, 0f, 0f, paint)
        current = out

        // 4. Automatic Background Removal
        if (removeBg) {
            current = removeBackgroundFromBitmap(current, bgThreshold)
        }

        return current
    }

    private fun removeBackgroundFromBitmap(src: Bitmap, threshold: Int): Bitmap {
        val w = src.width
        val h = src.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)

        // Corner pixels sampling
        val corners = intArrayOf(
            src.getPixel(0, 0),
            src.getPixel((w - 1).coerceAtLeast(0), 0),
            src.getPixel(0, (h - 1).coerceAtLeast(0)),
            src.getPixel((w - 1).coerceAtLeast(0), (h - 1).coerceAtLeast(0))
        )

        // Calculate average corner color as background
        var sumR = 0; var sumG = 0; var sumB = 0
        for (color in corners) {
            sumR += android.graphics.Color.red(color)
            sumG += android.graphics.Color.green(color)
            sumB += android.graphics.Color.blue(color)
        }
        val bgR = sumR / 4
        val bgG = sumG / 4
        val bgB = sumB / 4

        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        // Scale threshold (1-100) to max RGB distance
        val maxDist = threshold * 3.5f
        val maxDistSq = maxDist * maxDist
        val featherZone = 15f * 15f

        for (i in pixels.indices) {
            val color = pixels[i]
            val r = android.graphics.Color.red(color)
            val g = android.graphics.Color.green(color)
            val b = android.graphics.Color.blue(color)
            val a = android.graphics.Color.alpha(color)

            val dR = r - bgR
            val dG = g - bgG
            val dB = b - bgB
            val distSq = (dR * dR + dG * dG + dB * dB).toFloat()

            if (distSq < maxDistSq) {
                val diff = maxDistSq - distSq
                if (diff < featherZone && featherZone > 0) {
                    val ratio = diff / featherZone
                    val newAlpha = (a * ratio).toInt().coerceIn(0, 255)
                    pixels[i] = android.graphics.Color.argb(newAlpha, r, g, b)
                } else {
                    pixels[i] = android.graphics.Color.TRANSPARENT
                }
            }
        }
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    fun analyzeAndGeneratePoster() {
        val bitmap = _selectedBitmap.value ?: return
        _uiState.value = AdPosterUiState.Analyzing
        _saveStatusMessage.value = null

        viewModelScope.launch {
            try {
                // 1. Analyze with Gemini
                val result = withContext(Dispatchers.IO) {
                    repository.analyzeProductImage(
                        bitmap, 
                        _userPrompt.value, 
                        _selectedAdTheme.value.promptName,
                        _productNameOrHeadline.value
                    )
                }
                _analysisResult.value = result
                _uiState.value = AdPosterUiState.AnalysisSuccess

                // Auto-save this configuration in local DB history
                saveConfigToDb(result)

                // 2. Fetch background textures and icons based on product type
                fetchAiAssets(result.productType, _selectedPreset.value)

                // 3. Immediately trigger poster generation with current style
                generatePoster()
            } catch (e: Exception) {
                _uiState.value = AdPosterUiState.Error("AI Analysis failed: ${e.localizedMessage}")
            }
        }
    }

    fun updateMarketingTexts(productType: String, hooks: List<String>, callToAction: String) {
        _analysisResult.value = MarketingAnalysis(productType, hooks, callToAction)
        generatePoster()
    }

    fun saveConfigToDb(analysis: MarketingAnalysis) {
        viewModelScope.launch {
            try {
                val config = AdPosterConfig(
                    userPrompt = _userPrompt.value,
                    productType = analysis.productType,
                    hook1 = analysis.hooks.getOrNull(0) ?: "",
                    hook2 = analysis.hooks.getOrNull(1) ?: "",
                    hook3 = analysis.hooks.getOrNull(2) ?: "",
                    callToAction = analysis.callToAction,
                    imageUri = _selectedUri.value?.toString(),
                    backgroundStyle = _backgroundStyle.value.name,
                    frameStyle = _frameStyle.value.name,
                    template = _selectedTemplate.value.name,
                    preset = _selectedPreset.value.name,
                    brandPrimaryColor = _customPrimaryColor.value,
                    brandSecondaryColor = _customSecondaryColor.value,
                    selectedFontFamily = _selectedFontFamily.value.fontId,
                    hook1YFraction = _hook1YFraction.value,
                    hook2YFraction = _hook2YFraction.value,
                    hook3YFraction = _hook3YFraction.value,
                    ctaYFraction = _ctaYFraction.value
                )
                dbRepository.insert(config)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun saveCurrentConfigManual() {
        val analysis = _analysisResult.value ?: return
        saveConfigToDb(analysis)
        _saveStatusMessage.value = "Ad configuration saved to local storage!"
    }

    fun deleteConfig(config: AdPosterConfig) {
        viewModelScope.launch {
            try {
                dbRepository.delete(config)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadConfig(config: AdPosterConfig, context: Context) {
        _userPrompt.value = config.userPrompt
        _analysisResult.value = MarketingAnalysis(
            productType = config.productType,
            hooks = listOf(config.hook1, config.hook2, config.hook3),
            callToAction = config.callToAction
        )
        _customPrimaryColor.value = config.brandPrimaryColor
        _customSecondaryColor.value = config.brandSecondaryColor
        _hook1YFraction.value = config.hook1YFraction
        _hook2YFraction.value = config.hook2YFraction
        _hook3YFraction.value = config.hook3YFraction
        _ctaYFraction.value = config.ctaYFraction
        
        try {
            _backgroundStyle.value = BackgroundStyle.valueOf(config.backgroundStyle)
        } catch (e: Exception) {}
        try {
            _frameStyle.value = FrameStyle.valueOf(config.frameStyle)
        } catch (e: Exception) {}
        try {
            _selectedTemplate.value = PosterTemplate.valueOf(config.template)
        } catch (e: Exception) {}
        try {
            _selectedPreset.value = DesignPreset.valueOf(config.preset)
        } catch (e: Exception) {}
        try {
            _selectedFontFamily.value = GoogleFont.fromId(config.selectedFontFamily)
        } catch (e: Exception) {}

        config.imageUri?.let { uriStr ->
            try {
                val uri = Uri.parse(uriStr)
                _selectedUri.value = uri
                viewModelScope.launch {
                    try {
                        _uiState.value = AdPosterUiState.Analyzing
                        val bitmap = withContext(Dispatchers.IO) {
                            if (uriStr.startsWith("http://") || uriStr.startsWith("https://")) {
                                val url = java.net.URL(uriStr)
                                val connection = url.openConnection() as java.net.HttpURLConnection
                                connection.doInput = true
                                connection.connect()
                                val input = connection.inputStream
                                android.graphics.BitmapFactory.decodeStream(input)
                            } else {
                                decodeUriToBitmap(context, uri)
                            }
                        }
                        _originalBitmap.value = bitmap
                        _selectedBitmap.value = bitmap
                        _uiState.value = AdPosterUiState.AnalysisSuccess
                        
                        fetchAiAssets(config.productType, _selectedPreset.value)
                        generatePoster()
                    } catch (e: Exception) {
                        _uiState.value = AdPosterUiState.Error("Failed to load saved image: ${e.localizedMessage}")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun setDesignPreset(preset: DesignPreset) {
        _selectedPreset.value = preset
        _backgroundStyle.value = preset.backgroundStyle
        _frameStyle.value = preset.frameStyle
        _selectedTemplate.value = preset.template
        
        // Refresh custom AI textures / icons for the new preset style if product type is analyzed
        _analysisResult.value?.let { analysis ->
            fetchAiAssets(analysis.productType, preset)
        }

        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    fun setBackgroundStyle(style: BackgroundStyle) {
        _backgroundStyle.value = style
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    fun setFrameStyle(style: FrameStyle) {
        _frameStyle.value = style
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    fun setSelectedTemplate(template: PosterTemplate) {
        _selectedTemplate.value = template
        if (_analysisResult.value != null && _selectedBitmap.value != null) {
            generatePoster()
        }
    }

    fun regenerateAiAssets() {
        val analysis = _analysisResult.value ?: return
        fetchAiAssets(analysis.productType, _selectedPreset.value)
    }

    private fun fetchAiAssets(productType: String, preset: DesignPreset) {
        _isGeneratingAiAssets.value = true
        _aiAssetStatusMessage.value = "Generating AI background texture & custom icon..."
        viewModelScope.launch {
            try {
                val presetStyleName = when (preset) {
                    DesignPreset.LUXURY_GOLD -> "luxury gold premium abstract texture background, elegant gold dust and soft bokeh, dark studio, high resolution"
                    DesignPreset.TECH_MINIMAL -> "futuristic technical slate blueprint grid texture, glowing neon lines, clean cybersecurity abstract vector"
                    DesignPreset.NEON_POP -> "intense vibrant pop-art abstract liquid pattern, neon magenta and turquoise glow, high contrast bold texture"
                    DesignPreset.VIBRANT_RETRO -> "nostalgic retro 80s synthwave sunset gradients background texture, abstract warm geometric waves, soft noise"
                }
                val texturePrompt = "$presetStyleName designed for showcasing $productType"
                val iconPrompt = "minimalist simple clean white flat vector line-art icon of $productType, isolated on pure black background, 2d silhouette, sleek professional design logo"

                val bgDeferred = async(Dispatchers.IO) {
                    val encoded = Uri.encode(texturePrompt)
                    val url = "https://image.pollinations.ai/prompt/$encoded?width=540&height=675&nologo=true&seed=${preset.ordinal + 42}"
                    downloadBitmap(url)
                }

                val iconDeferred = async(Dispatchers.IO) {
                    val encoded = Uri.encode(iconPrompt)
                    val url = "https://image.pollinations.ai/prompt/$encoded?width=256&height=256&nologo=true&seed=101"
                    downloadBitmap(url)
                }

                val bgTexture = bgDeferred.await()
                val rawIcon = iconDeferred.await()

                if (bgTexture != null) {
                    _aiBgTexture.value = bgTexture
                }
                if (rawIcon != null) {
                    _aiProductIcon.value = makeSilhouette(rawIcon)
                }

                _aiAssetStatusMessage.value = "AI custom assets applied successfully!"
                generatePoster()
            } catch (e: Exception) {
                e.printStackTrace()
                _aiAssetStatusMessage.value = "Failed to load AI assets: ${e.localizedMessage}"
            } finally {
                _isGeneratingAiAssets.value = false
            }
        }
    }

    private suspend fun downloadBitmap(urlStr: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val client = okhttp3.OkHttpClient.Builder()
                .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .build()
            val request = okhttp3.Request.Builder()
                .url(urlStr)
                .build()
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val bodyBytes = response.body?.bytes()
                    if (bodyBytes != null) {
                        return@withContext BitmapFactory.decodeByteArray(bodyBytes, 0, bodyBytes.size)
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        null
    }

    private fun makeSilhouette(src: Bitmap): Bitmap {
        val w = src.width
        val h = src.height
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(w * h)
        src.getPixels(pixels, 0, w, 0, 0, w, h)
        for (i in pixels.indices) {
            val color = pixels[i]
            val r = android.graphics.Color.red(color)
            val g = android.graphics.Color.green(color)
            val b = android.graphics.Color.blue(color)
            
            // Calculate brightness/luminance
            val luma = 0.299f * r + 0.587f * g + 0.114f * b
            if (luma < 70) {
                // Dark background -> transparent
                pixels[i] = android.graphics.Color.TRANSPARENT
            } else {
                // Foreground -> white
                pixels[i] = android.graphics.Color.WHITE
            }
        }
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    private var hqRenderingJob: kotlinx.coroutines.Job? = null

    fun generatePoster() {
        val product = _selectedBitmap.value ?: return
        val analysis = _analysisResult.value ?: return

        // 1. Immediately render low-res draft poster to ensure real-time visual feedback
        viewModelScope.launch {
            try {
                val ratio = _selectedAspectRatio.value
                val context = getApplication<android.app.Application>()
                val font = _selectedFontFamily.value
                val regularTf = FontManager.getTypeface(context, font, false)
                val boldTf = FontManager.getTypeface(context, font, true)

                val draft = withContext(Dispatchers.Default) {
                    PosterRenderer.renderPoster(
                        productBitmap = product,
                        analysis = analysis,
                        backgroundStyle = _backgroundStyle.value,
                        frameStyle = _frameStyle.value,
                        template = _selectedTemplate.value,
                        preset = _selectedPreset.value,
                        scaleFactor = 3f, // 3x smaller -> 360x450 (extremely fast)
                        aiBackgroundTexture = _aiBgTexture.value,
                        aiProductIcon = _aiProductIcon.value,
                        useAiTexture = _useAiTexture.value,
                        useAiIcon = _useAiIcon.value,
                        baseWidth = ratio.width,
                        baseHeight = ratio.height,
                        customPrimaryColorHex = _customPrimaryColor.value,
                        customSecondaryColorHex = _customSecondaryColor.value,
                        regularTypeface = regularTf,
                        boldTypeface = boldTf,
                        hook1YFraction = _hook1YFraction.value,
                        hook2YFraction = _hook2YFraction.value,
                        hook3YFraction = _hook3YFraction.value,
                        ctaYFraction = _ctaYFraction.value
                    )
                }
                _draftPoster.value = draft
                // If we don't have a high-quality poster yet, transition UI state so there is always something shown
                if (_generatedPoster.value == null) {
                    _uiState.value = AdPosterUiState.PosterGenerated
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // 2. Cancel previous high-quality rendering job if still running
        hqRenderingJob?.cancel()

        // 3. Trigger High-Quality rendering with a slight delay (debounce) to avoid overhead during rapid clicks
        _isGeneratingHQ.value = true
        hqRenderingJob = viewModelScope.launch {
            try {
                // 250ms debounce
                kotlinx.coroutines.delay(250)
                
                _uiState.value = AdPosterUiState.Rendering
                val ratio = _selectedAspectRatio.value
                val resolution = _selectedResolution.value
                val context = getApplication<android.app.Application>()
                val font = _selectedFontFamily.value
                val regularTf = FontManager.getTypeface(context, font, false)
                val boldTf = FontManager.getTypeface(context, font, true)

                val poster = withContext(Dispatchers.Default) {
                    PosterRenderer.renderPoster(
                        productBitmap = product,
                        analysis = analysis,
                        backgroundStyle = _backgroundStyle.value,
                        frameStyle = _frameStyle.value,
                        template = _selectedTemplate.value,
                        preset = _selectedPreset.value,
                        scaleFactor = resolution.scaleFactor,
                        aiBackgroundTexture = _aiBgTexture.value,
                        aiProductIcon = _aiProductIcon.value,
                        useAiTexture = _useAiTexture.value,
                        useAiIcon = _useAiIcon.value,
                        baseWidth = ratio.width,
                        baseHeight = ratio.height,
                        customPrimaryColorHex = _customPrimaryColor.value,
                        customSecondaryColorHex = _customSecondaryColor.value,
                        regularTypeface = regularTf,
                        boldTypeface = boldTf,
                        hook1YFraction = _hook1YFraction.value,
                        hook2YFraction = _hook2YFraction.value,
                        hook3YFraction = _hook3YFraction.value,
                        ctaYFraction = _ctaYFraction.value
                    )
                }
                _generatedPoster.value = poster
                _uiState.value = AdPosterUiState.PosterGenerated
            } catch (e: kotlinx.coroutines.CancellationException) {
                // Ignore cancellation
            } catch (e: Exception) {
                _uiState.value = AdPosterUiState.Error("Failed to render poster: ${e.localizedMessage}")
            } finally {
                _isGeneratingHQ.value = false
            }
        }
    }

    fun savePosterToGallery(context: Context) {
        val poster = _generatedPoster.value ?: return
        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    saveBitmapToGallery(context, poster)
                }
                _saveStatusMessage.value = result
            } catch (e: Exception) {
                _saveStatusMessage.value = "Save failed: ${e.localizedMessage}"
            }
        }
    }

    fun clearSaveStatus() {
        _saveStatusMessage.value = null
    }

    private fun decodeUriToBitmap(context: Context, uri: Uri): Bitmap {
        val resolver = context.contentResolver
        var inputStream = resolver.openInputStream(uri) ?: throw IllegalArgumentException("Could not open stream for Uri")

        // First pass: inspect bounds to ensure we don't blow up memory
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeStream(inputStream, null, options)
        inputStream.close()

        val maxDimension = 1000
        var scale = 1
        if (options.outWidth > maxDimension || options.outHeight > maxDimension) {
            val maxSide = Math.max(options.outWidth, options.outHeight)
            scale = Math.pow(2.0, Math.ceil(Math.log(maxSide.toDouble() / maxDimension) / Math.log(2.0))).toInt()
        }

        // Second pass: decode actual scaled-down image
        val finalOptions = BitmapFactory.Options().apply {
            inSampleSize = scale
        }
        inputStream = resolver.openInputStream(uri) ?: throw IllegalArgumentException("Could not open stream for Uri")
        val decoded = BitmapFactory.decodeStream(inputStream, null, finalOptions)
        inputStream.close()

        return decoded ?: throw IllegalArgumentException("Decoded image is null")
    }

    private fun saveBitmapToGallery(context: Context, bitmap: Bitmap): String {
        val resolver = context.contentResolver
        val filename = "Ad_Poster_${System.currentTimeMillis()}.png"

        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
            put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/AdPosterGenerator")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
        }

        val imageUri: Uri? = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: throw IllegalStateException("Failed to create MediaStore entry.")

        return try {
            resolver.openOutputStream(imageUri!!).use { outStream ->
                if (outStream == null) throw IllegalStateException("Failed to open output stream.")
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, outStream)) {
                    throw IllegalStateException("Failed to compress and write bitmap.")
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(imageUri, contentValues, null, null)
            }

            "Successfully saved to Pictures/AdPosterGenerator"
        } catch (e: Exception) {
            resolver.delete(imageUri!!, null, null)
            throw e
        }
    }
}
