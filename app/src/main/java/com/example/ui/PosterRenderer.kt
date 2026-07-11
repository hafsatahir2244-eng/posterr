package com.example.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import com.example.api.MarketingAnalysis

enum class BackgroundStyle(
    val displayName: String,
    val bgColors: IntArray, // Center/spotlight -> Mid -> Outer
    val accentColor: Int,
    val isDark: Boolean
) {
    STUDIO_ONYX(
        displayName = "Studio Onyx (Premium Dark)",
        bgColors = intArrayOf(
            Color.parseColor("#443A26"), // Warm spotlight
            Color.parseColor("#1F2022"), // Mid charcoal
            Color.parseColor("#090A0C")  // Dark outer
        ),
        accentColor = Color.parseColor("#F59E0B"), // Amber Gold
        isDark = true
    ),
    OCEAN_BREEZE(
        displayName = "Ocean Breeze (Electric Blue)",
        bgColors = intArrayOf(
            Color.parseColor("#1D4ED8"), // Bright blue spotlight
            Color.parseColor("#1E3A8A"), // Royal blue
            Color.parseColor("#0B132B")  // Deep navy/black
        ),
        accentColor = Color.parseColor("#06B6D4"), // Electric Cyan
        isDark = true
    ),
    SUNSET_GLOW(
        displayName = "Sunset Glow (Warm Amber)",
        bgColors = intArrayOf(
            Color.parseColor("#F97316"), // Warm orange spotlight
            Color.parseColor("#BE185D"), // Mid rose
            Color.parseColor("#371A30")  // Deep dark plum
        ),
        accentColor = Color.parseColor("#FDE047"), // Sun Yellow
        isDark = true
    ),
    MINIMAL_SLATE(
        displayName = "Minimal Slate (Clean Gray)",
        bgColors = intArrayOf(
            Color.parseColor("#FFFFFF"), // Pure white spotlight
            Color.parseColor("#F3F4F6"), // Light gray
            Color.parseColor("#D1D5DB")  // Slate border
        ),
        accentColor = Color.parseColor("#1E3A8A"), // Dark Royal Navy
        isDark = false
    ),
    VIBRANT_EMERALD(
        displayName = "Emerald Glow (Deep Green)",
        bgColors = intArrayOf(
            Color.parseColor("#10B981"), // Emerald highlight
            Color.parseColor("#065F46"), // Deep emerald
            Color.parseColor("#022C22")  // Dark forest/black
        ),
        accentColor = Color.parseColor("#34D399"), // Mint
        isDark = true
    )
}

enum class FrameStyle(val displayName: String) {
    SEAMLESS("Seamless (Borderless)"),
    STUDIO_CARD("Elegant Gallery Card"),
    NEON_GLOW("Neon Accent Border"),
    CIRCULAR("Floating Circular")
}

enum class PosterTemplate(val displayName: String, val description: String) {
    MINIMALIST("Minimalist", "Elegant spacing, thin clean borders, and timeless serif layout"),
    BOLD("Bold & Impactful", "Heavy uppercase display typography, high contrast, and neon highlights"),
    PLAYFUL("Playful & Creative", "Organic floating bubble background, bouncier rotated fonts, and double ring details")
}

enum class DesignPreset(
    val displayName: String,
    val description: String,
    val backgroundStyle: BackgroundStyle,
    val frameStyle: FrameStyle,
    val template: PosterTemplate,
    val customAccentColor: Int? = null,
    val customBgColors: IntArray? = null
) {
    LUXURY_GOLD(
        displayName = "Luxury Gold",
        description = "Warm obsidian lighting, gold borders, and elegant serif typography",
        backgroundStyle = BackgroundStyle.STUDIO_ONYX,
        frameStyle = FrameStyle.STUDIO_CARD,
        template = PosterTemplate.MINIMALIST,
        customAccentColor = 0xFFD4AF37.toInt(), // Genuine Metallic Gold
        customBgColors = intArrayOf(
            0xFF3D331D.toInt(), // Rich gold-toned warm spotlight
            0xFF171715.toInt(), // Luxury charcoal mid
            0xFF090908.toInt()  // Pure obsidian outer
        )
    ),
    TECH_MINIMAL(
        displayName = "Tech Minimal",
        description = "Futuristic dark slate, seamless technical grids, and clean monospace layout",
        backgroundStyle = BackgroundStyle.MINIMAL_SLATE,
        frameStyle = FrameStyle.SEAMLESS,
        template = PosterTemplate.BOLD,
        customAccentColor = 0xFF06B6D4.toInt(), // Tech Cyan
        customBgColors = intArrayOf(
            0xFF1E293B.toInt(), // Slate highlight
            0xFF0F172A.toInt(), // Deep slate mid
            0xFF020617.toInt()  // Darkest tech void outer
        )
    ),
    NEON_POP(
        displayName = "Neon Pop",
        description = "High-energy magenta spotlight, dual neon glowing borders, and italic display typography",
        backgroundStyle = BackgroundStyle.OCEAN_BREEZE,
        frameStyle = FrameStyle.NEON_GLOW,
        template = PosterTemplate.PLAYFUL,
        customAccentColor = 0xFF00F5D4.toInt(), // Electric Cyan
        customBgColors = intArrayOf(
            0xFFD946EF.toInt(), // Vibrant Magenta center spotlight
            0xFF4C1D95.toInt(), // Deep cyberpunk violet mid
            0xFF0C0418.toInt()  // Cyber outer void
        )
    ),
    VIBRANT_RETRO(
        displayName = "Vibrant Retro",
        description = "Sun-kissed orange and rose hues, floating bubble details, and bold headers",
        backgroundStyle = BackgroundStyle.SUNSET_GLOW,
        frameStyle = FrameStyle.CIRCULAR,
        template = PosterTemplate.PLAYFUL,
        customAccentColor = 0xFFFDE047.toInt(), // Solar Yellow
        customBgColors = intArrayOf(
            0xFFF97316.toInt(), // Sunset warm orange
            0xFFBE185D.toInt(), // Mid rose magenta
            0xFF2F0A1D.toInt()  // Midnight burgundy outer
        )
    );

    companion object {
        fun fromName(name: String): DesignPreset {
            return values().firstOrNull { it.name.equals(name, ignoreCase = true) } ?: LUXURY_GOLD
        }
    }
}

enum class SmartAlign {
    LEFT, CENTER, RIGHT, JUSTIFY
}

object PosterRenderer {

    /**
     * Renders a professional poster from product image and marketing analysis.
     * Dimensions: 1080 x 1350 pixels (Standard 4:5 portrait)
     */
    fun renderPoster(
        productBitmap: Bitmap,
        analysis: MarketingAnalysis,
        backgroundStyle: BackgroundStyle,
        frameStyle: FrameStyle,
        template: PosterTemplate = PosterTemplate.MINIMALIST,
        preset: DesignPreset = DesignPreset.LUXURY_GOLD,
        scaleFactor: Float = 1f,
        aiBackgroundTexture: Bitmap? = null,
        aiProductIcon: Bitmap? = null,
        useAiTexture: Boolean = false,
        useAiIcon: Boolean = false,
        baseWidth: Int = 1080,
        baseHeight: Int = 1350,
        customPrimaryColorHex: String? = null,
        customSecondaryColorHex: String? = null,
        regularTypeface: Typeface? = null,
        boldTypeface: Typeface? = null,
        hook1YFraction: Float? = null,
        hook2YFraction: Float? = null,
        hook3YFraction: Float? = null,
        ctaYFraction: Float? = null
    ): Bitmap {
        val width = (baseWidth / scaleFactor).toInt()
        val height = (baseHeight / scaleFactor).toInt()
        val poster = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(poster)

        if (scaleFactor != 1f) {
            val scaleVal = 1f / scaleFactor
            canvas.scale(scaleVal, scaleVal)
        }

        // 1. Render Background
        drawBackground(
            canvas, baseWidth, baseHeight, backgroundStyle, template, preset, 
            aiBackgroundTexture, useAiTexture, customPrimaryColorHex, customSecondaryColorHex
        )

        // 2. Render Product Image with selected FrameStyle & Template constraints
        drawProduct(
            canvas, productBitmap, frameStyle, backgroundStyle, template, preset, 
            baseWidth, baseHeight, customPrimaryColorHex, customSecondaryColorHex
        )

        // 3. Render Marketing Text Content with Template styling
        drawCopywriting(
            canvas, baseWidth, baseHeight, analysis, backgroundStyle, template, preset, 
            aiProductIcon, useAiIcon, customPrimaryColorHex, customSecondaryColorHex,
            regularTypeface, boldTypeface,
            hook1YFraction, hook2YFraction, hook3YFraction, ctaYFraction
        )

        // 4. Draw Subtle Footer Watermark
        drawFooter(
            canvas, baseWidth, baseHeight, backgroundStyle, template, preset, 
            customPrimaryColorHex, customSecondaryColorHex, regularTypeface
        )

        return poster
    }

    private fun drawBackground(
        canvas: Canvas,
        w: Int,
        h: Int,
        bgStyle: BackgroundStyle,
        template: PosterTemplate,
        preset: DesignPreset,
        aiBackgroundTexture: Bitmap? = null,
        useAiTexture: Boolean = false,
        customPrimaryColorHex: String? = null,
        customSecondaryColorHex: String? = null
    ) {
        val baseAccentColor = preset.customAccentColor ?: bgStyle.accentColor
        val accentColor = if (customPrimaryColorHex != null) Color.parseColor(customPrimaryColorHex) else baseAccentColor
        
        var bgColors = preset.customBgColors ?: bgStyle.bgColors
        // If secondary brand color is specified, dynamically blend or replace center spotlight for personalized ambient background
        if (customSecondaryColorHex != null) {
            try {
                val secColor = Color.parseColor(customSecondaryColorHex)
                bgColors = bgColors.clone()
                bgColors[0] = secColor // set center of radial gradient as secondary brand color!
            } catch (e: Exception) {}
        }
        val isDark = if (preset.customBgColors != null) true else bgStyle.isDark

        // We create a beautiful radial gradient to create a three-dimensional "Studio Spotlight" effect
        // The center of the spotlight is focused right behind the product
        val spotlightX = w / 2f
        val spotlightY = h * 0.43f
        val radius = Math.min(w, h) * 0.74f

        val gradient = RadialGradient(
            spotlightX,
            spotlightY,
            radius,
            bgColors,
            floatArrayOf(0.0f, 0.5f, 1.0f),
            Shader.TileMode.CLAMP
        )

        val paint = Paint().apply {
            isAntiAlias = true
            shader = gradient
        }

        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)

        // Add a very subtle overlay texture/vignette to make the edges darker
        if (isDark) {
            val vignetteGradient = RadialGradient(
                spotlightX,
                spotlightY,
                950f,
                intArrayOf(Color.TRANSPARENT, Color.parseColor("#CC000000")),
                floatArrayOf(0.4f, 1.0f),
                Shader.TileMode.CLAMP
            )
            val vignettePaint = Paint().apply {
                isAntiAlias = true
                shader = vignetteGradient
            }
            canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), vignettePaint)
        }

        // 1.25. If custom AI background texture is enabled, blend it elegantly
        if (useAiTexture && aiBackgroundTexture != null) {
            val texturePaint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
                alpha = if (isDark) 55 else 40 // Soft opacity (approx 15-20%)
            }
            val destRect = RectF(0f, 0f, w.toFloat(), h.toFloat())
            canvas.drawBitmap(aiBackgroundTexture, null, destRect, texturePaint)
        }

        // 1.5. Render Professional Design Layout Grid
        drawLayoutGrid(canvas, w, h, bgStyle, preset)

        // Template specific background details
        if (template == PosterTemplate.PLAYFUL) {
            // Draw floating playful bubbles behind the product
            val bubblePaint = Paint().apply {
                isAntiAlias = true
                color = accentColor
                alpha = 45
                style = Paint.Style.FILL
            }
            canvas.drawCircle(w * 0.20f, h * 0.28f, 120f, bubblePaint)
            canvas.drawCircle(w * 0.78f, h * 0.55f, 160f, bubblePaint)

            val secondBubblePaint = Paint().apply {
                isAntiAlias = true
                color = if (isDark) Color.WHITE else Color.BLACK
                alpha = 25
                style = Paint.Style.FILL
            }
            canvas.drawCircle(w * 0.74f, h * 0.23f, 80f, secondBubblePaint)
            canvas.drawCircle(w * 0.26f, h * 0.60f, 110f, secondBubblePaint)

            // Draw floating stars/crosses
            drawPlayfulCross(canvas, w * 0.14f, h * 0.15f, 30f, accentColor)
            drawPlayfulCross(canvas, w * 0.85f, h * 0.35f, 40f, accentColor)
        } else if (template == PosterTemplate.MINIMALIST) {
            // Draw a timeless inner rectangular thin frame border
            val borderPaint = Paint().apply {
                color = if (isDark) Color.WHITE else Color.BLACK
                alpha = 40
                style = Paint.Style.STROKE
                strokeWidth = 2f
                isAntiAlias = true
            }
            canvas.drawRect(40f, 40f, w.toFloat() - 40f, h.toFloat() - 40f, borderPaint)
        }
    }

    private fun drawLayoutGrid(canvas: Canvas, w: Int, h: Int, bgStyle: BackgroundStyle, preset: DesignPreset) {
        val accentColor = preset.customAccentColor ?: bgStyle.accentColor
        val isDark = if (preset.customBgColors != null) true else bgStyle.isDark

        val gridPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = if (isDark) Color.WHITE else Color.BLACK
            alpha = 12 // extremely subtle and professional grid lines (approx 5% opacity)
        }

        // Drawing alignment lines (rule of thirds & 10% grids)
        val gridDivisions = 10
        for (i in 1 until gridDivisions) {
            val x = (w * i) / gridDivisions.toFloat()
            canvas.drawLine(x, 0f, x, h.toFloat(), gridPaint)
            val y = (h * i) / gridDivisions.toFloat()
            canvas.drawLine(0f, y, w.toFloat(), y, gridPaint)
        }

        // Draw viewfinder corner notches/brackets in margins
        val cornerPaint = Paint().apply {
            isAntiAlias = true
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = accentColor
            alpha = 110
        }
        val m = 50f // Margin
        val l = 40f // Bracket length

        // Top-Left corner bracket
        canvas.drawLine(m, m, m + l, m, cornerPaint)
        canvas.drawLine(m, m, m, m + l, cornerPaint)

        // Top-Right corner bracket
        canvas.drawLine(w - m, m, w - m - l, m, cornerPaint)
        canvas.drawLine(w - m, m, w - m, m + l, cornerPaint)

        // Bottom-Left corner bracket
        canvas.drawLine(m, h - m, m + l, h - m, cornerPaint)
        canvas.drawLine(m, h - m, m, h - m - l, cornerPaint)

        // Bottom-Right corner bracket
        canvas.drawLine(w - m, h - m, w - m - l, h - m, cornerPaint)
        canvas.drawLine(w - m, h - m, w - m, h - m - l, cornerPaint)

        // Microscopic editorial layout specifications in corners (Studio Blueprint Look)
        val labelPaint = Paint().apply {
            isAntiAlias = true
            color = if (isDark) Color.WHITE else Color.BLACK
            alpha = 80
            textSize = 14f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
        }

        canvas.drawText("GRID-SYSTEM: 10x10", m + 10f, m + 22f, labelPaint)
        canvas.drawText("SPOTLIGHT: (540, 580)", m + 10f, m + 40f, labelPaint)
        canvas.drawText("CANVAS: 1080x1350 px", w - m - 205f, m + 22f, labelPaint)
        canvas.drawText("PROFILE: COLOR_P3_HDR", w - m - 205f, m + 40f, labelPaint)
    }

    private fun drawPlayfulCross(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int) {
        val paint = Paint().apply {
            this.color = color
            isAntiAlias = true
            strokeWidth = 6f
            style = Paint.Style.STROKE
        }
        canvas.drawLine(cx - size / 2, cy, cx + size / 2, cy, paint)
        canvas.drawLine(cx, cy - size / 2, cx, cy + size / 2, paint)
    }

    /**
     * Helper to render custom multi-pass soft shadows for rounded rectangles.
     */
    private fun drawSoftShadowRect(canvas: Canvas, rect: RectF, rx: Float, ry: Float, baseAlpha: Int, isDarkBg: Boolean) {
        val shadowColor = if (isDarkBg) Color.BLACK else Color.parseColor("#1F2937")
        val paint = Paint().apply {
            isAntiAlias = true
            color = shadowColor
            style = Paint.Style.FILL
        }

        // 5 overlayed rounds of shadow offset and spread to simulate realistic physical soft-diffusion
        val passes = 5
        for (i in 1..passes) {
            val factor = i.toFloat() / passes
            val offset = factor * 18f
            val spread = factor * 11f
            paint.alpha = ((1f - factor) * baseAlpha).toInt()

            val shadowRect = RectF(
                rect.left - spread + 4f,
                rect.top + offset,
                rect.right + spread + 4f,
                rect.bottom + offset + spread
            )
            canvas.drawRoundRect(shadowRect, rx + spread, ry + spread, paint)
        }
    }

    /**
     * Helper to render custom multi-pass soft shadows for circles.
     */
    private fun drawSoftShadowCircle(canvas: Canvas, cx: Float, cy: Float, r: Float, baseAlpha: Int, isDarkBg: Boolean) {
        val shadowColor = if (isDarkBg) Color.BLACK else Color.parseColor("#1F2937")
        val paint = Paint().apply {
            isAntiAlias = true
            color = shadowColor
            style = Paint.Style.FILL
        }

        val passes = 5
        for (i in 1..passes) {
            val factor = i.toFloat() / passes
            val offset = factor * 18f
            val spread = factor * 9f
            paint.alpha = ((1f - factor) * baseAlpha).toInt()

            canvas.drawCircle(cx, cy + offset, r + spread, paint)
        }
    }

    private fun drawProduct(
        canvas: Canvas,
        src: Bitmap,
        frameStyle: FrameStyle,
        bgStyle: BackgroundStyle,
        template: PosterTemplate,
        preset: DesignPreset,
        w: Int,
        h: Int,
        customPrimaryColorHex: String? = null,
        customSecondaryColorHex: String? = null
    ) {
        val baseAccentColor = preset.customAccentColor ?: bgStyle.accentColor
        val accentColor = if (customPrimaryColorHex != null) Color.parseColor(customPrimaryColorHex) else baseAccentColor
        val isDark = if (preset.customBgColors != null) true else bgStyle.isDark

        val centerX = w / 2f
        val centerY = h * 0.43f
        
        val hFactor = (h.toFloat() / 1350f).coerceIn(0.75f, 1.2f)

        // Template dictates product max box constraints
        val maxBoxSize = (when (template) {
            PosterTemplate.MINIMALIST -> 510f
            PosterTemplate.BOLD -> 640f
            PosterTemplate.PLAYFUL -> 560f
        }) * hFactor

        // Calculate aspect ratio scale factors to fit maxBoxSize
        val scale = Math.min(maxBoxSize / src.width, maxBoxSize / src.height)
        val sw = (src.width * scale).toInt()
        val sh = (src.height * scale).toInt()

        // Scaled product bitmap
        val scaledProduct = Bitmap.createScaledBitmap(src, sw, sh, true)

        val destRect = RectF(
            centerX - (sw / 2f),
            centerY - (sh / 2f),
            centerX + (sw / 2f),
            centerY + (sh / 2f)
        )

        canvas.save()
        if (template == PosterTemplate.PLAYFUL) {
            // Playful rotation: tilt product slightly
            canvas.rotate(-4f, centerX, centerY)
        }

        when (frameStyle) {
            FrameStyle.SEAMLESS -> {
                // Draw a beautiful soft floating platform/reflection shadow underneath the product for rich depth
                val shadowWidth = destRect.width() * 0.92f
                val shadowHeight = 26f
                val shadowRect = RectF(
                    centerX - (shadowWidth / 2f),
                    destRect.bottom - 4f,
                    centerX + (shadowWidth / 2f),
                    destRect.bottom + 18f
                )
                
                val pedShadowPaint = Paint().apply {
                    color = if (isDark) Color.parseColor("#E5000000") else Color.parseColor("#4B5563")
                    isAntiAlias = true
                    style = Paint.Style.FILL
                }
                
                val shadowPasses = 5
                for (i in 1..shadowPasses) {
                    val factor = i.toFloat() / shadowPasses
                    pedShadowPaint.alpha = ((1f - factor) * 160).toInt()
                    val insetX = factor * 22f
                    val insetY = (1f - factor) * 5f
                    val tempRect = RectF(
                        shadowRect.left + insetX,
                        shadowRect.top + insetY,
                        shadowRect.right - insetX,
                        shadowRect.bottom + insetY
                    )
                    canvas.drawOval(tempRect, pedShadowPaint)
                }

                // Draw technical crop corner ticks around the seamless image bounds
                val cornerBracketPaint = Paint().apply {
                    color = accentColor
                    alpha = 110
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    isAntiAlias = true
                }
                val bracketLen = 18f
                val offset = 10f
                
                // Top-Left crop mark
                canvas.drawLine(destRect.left - offset, destRect.top - offset, destRect.left - offset + bracketLen, destRect.top - offset, cornerBracketPaint)
                canvas.drawLine(destRect.left - offset, destRect.top - offset, destRect.left - offset, destRect.top - offset + bracketLen, cornerBracketPaint)
                
                // Bottom-Right crop mark
                canvas.drawLine(destRect.right + offset, destRect.bottom + offset, destRect.right + offset - bracketLen, destRect.bottom + offset, cornerBracketPaint)
                canvas.drawLine(destRect.right + offset, destRect.bottom + offset, destRect.right + offset, destRect.bottom + offset - bracketLen, cornerBracketPaint)

                // Draws the seamless product bitmap
                canvas.drawBitmap(scaledProduct, destRect.left, destRect.top, Paint(Paint.FILTER_BITMAP_FLAG))
            }

            FrameStyle.STUDIO_CARD -> {
                // Inflate the bounding box for the background card
                val padding = 44f
                val cardRect = RectF(
                    destRect.left - padding,
                    destRect.top - padding,
                    destRect.right + padding,
                    destRect.bottom + padding
                )

                // 1. Draw professional multi-pass ambient shadow under the card
                drawSoftShadowRect(canvas, cardRect, 32f, 32f, 100, isDark)

                // 2. Draw the pure white / light-cream gallery card
                val cardColor = if (isDark) Color.parseColor("#FAFAFA") else Color.parseColor("#FFFFFF")
                val cardPaint = Paint().apply {
                    color = cardColor
                    isAntiAlias = true
                    style = Paint.Style.FILL
                }
                canvas.drawRoundRect(cardRect, 32f, 32f, cardPaint)

                // 3. Draw elegant thin grey inner border
                val borderPaint = Paint().apply {
                    color = Color.parseColor("#E5E7EB")
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    isAntiAlias = true
                }
                canvas.drawRoundRect(cardRect, 32f, 32f, borderPaint)

                // 4. Draw sophisticated thin accent double inset line
                val inset = 12f
                val insetRect = RectF(
                    cardRect.left + inset,
                    cardRect.top + inset,
                    cardRect.right - inset,
                    cardRect.bottom - inset
                )
                val accentBorderPaint = Paint().apply {
                    color = accentColor
                    alpha = 150
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f
                    isAntiAlias = true
                }
                canvas.drawRoundRect(insetRect, 24f, 24f, accentBorderPaint)

                // 5. Microtechnical layout printing specs inside card bottom margin
                val microPaint = Paint().apply {
                    color = Color.parseColor("#9CA3AF")
                    textSize = 11f
                    isAntiAlias = true
                    typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                }
                canvas.drawText("STUDIO COLLECTION 2026", cardRect.left + 24f, cardRect.bottom - 18f, microPaint)
                canvas.drawText("PRODUCT NO. #9481-C", cardRect.right - 165f, cardRect.bottom - 18f, microPaint)

                // Draw product bitmap inside card
                canvas.drawBitmap(scaledProduct, destRect.left, destRect.top, Paint(Paint.FILTER_BITMAP_FLAG))
            }

            FrameStyle.NEON_GLOW -> {
                // Inflate bounding box slightly
                val padding = 20f
                val borderRect = RectF(
                    destRect.left - padding,
                    destRect.top - padding,
                    destRect.right + padding,
                    destRect.bottom + padding
                )

                // Multi-layered light diffusion neon glow effect (high intensity -> wide spread)
                val neonPaint = Paint().apply {
                    color = accentColor
                    style = Paint.Style.STROKE
                    isAntiAlias = true
                }

                val glows = listOf(26f to 30, 16f to 60, 6f to 150)
                for ((widthVal, alphaVal) in glows) {
                    neonPaint.strokeWidth = widthVal
                    neonPaint.alpha = alphaVal
                    canvas.drawRoundRect(borderRect, 28f, 28f, neonPaint)
                }

                // Sharp Neon Inner line (high-intensity white core)
                val neonInnerPaint = Paint().apply {
                    color = Color.WHITE
                    style = Paint.Style.STROKE
                    strokeWidth = 3f
                    isAntiAlias = true
                }
                canvas.drawRoundRect(borderRect, 28f, 28f, neonInnerPaint)

                // Corner bracket neon accent overlays (makes corners pop)
                val accentHighlightPaint = Paint().apply {
                    color = accentColor
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                    isAntiAlias = true
                    strokeCap = Paint.Cap.ROUND
                }
                val cornerLen = 30f
                // Top-Left neon highlights
                canvas.drawLine(borderRect.left, borderRect.top + cornerLen, borderRect.left, borderRect.top, accentHighlightPaint)
                canvas.drawLine(borderRect.left, borderRect.top, borderRect.left + cornerLen, borderRect.top, accentHighlightPaint)
                // Bottom-Right neon highlights
                canvas.drawLine(borderRect.right, borderRect.bottom - cornerLen, borderRect.right, borderRect.bottom, accentHighlightPaint)
                canvas.drawLine(borderRect.right, borderRect.bottom, borderRect.right - cornerLen, borderRect.bottom, accentHighlightPaint)

                // Draw Product
                canvas.drawBitmap(scaledProduct, destRect.left, destRect.top, Paint(Paint.FILTER_BITMAP_FLAG))
            }

            FrameStyle.CIRCULAR -> {
                val radius = Math.min(sw, sh) / 2f
                val cropWidth = (radius * 2).toInt()
                val cropHeight = (radius * 2).toInt()

                // Create a circular cropped bitmap
                val circularBitmap = Bitmap.createBitmap(cropWidth, cropHeight, Bitmap.Config.ARGB_8888)
                val circularCanvas = Canvas(circularBitmap)
                val paint = Paint().apply { isAntiAlias = true }

                circularCanvas.drawARGB(0, 0, 0, 0)
                circularCanvas.drawCircle(radius, radius, radius, paint)
                paint.xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN)

                // Draw cropped center of the source image
                val srcRect = android.graphics.Rect(
                    (scaledProduct.width / 2) - radius.toInt(),
                    (scaledProduct.height / 2) - radius.toInt(),
                    (scaledProduct.width / 2) + radius.toInt(),
                    (scaledProduct.height / 2) + radius.toInt()
                )
                val dstRect = android.graphics.Rect(0, 0, cropWidth, cropHeight)
                circularCanvas.drawBitmap(scaledProduct, srcRect, dstRect, paint)

                // 1. Draw multi-layered soft drop shadow on poster canvas
                drawSoftShadowCircle(canvas, centerX, centerY, radius + 14f, 105, isDark)

                // 2. Draw solid background container ring
                val cardColor = if (isDark) Color.parseColor("#FFFFFF") else Color.parseColor("#F3F4F6")
                val ringBgPaint = Paint().apply {
                    color = cardColor
                    isAntiAlias = true
                    style = Paint.Style.FILL
                }
                canvas.drawCircle(centerX, centerY, radius + 14f, ringBgPaint)

                // 3. Draw dual outer decorative rings
                val ringBorderPaint = Paint().apply {
                    color = accentColor
                    style = Paint.Style.STROKE
                    strokeWidth = 6f
                    isAntiAlias = true
                }
                canvas.drawCircle(centerX, centerY, radius + 14f, ringBorderPaint)

                val ringOuterAccentPaint = Paint().apply {
                    color = if (isDark) Color.WHITE else Color.BLACK
                    alpha = 65
                    style = Paint.Style.STROKE
                    strokeWidth = 2f
                    isAntiAlias = true
                }
                canvas.drawCircle(centerX, centerY, radius + 22f, ringOuterAccentPaint)

                // 4. Draw luxury watch-bezel dial tick marks every 15 degrees
                val tickPaint = Paint().apply {
                    color = accentColor
                    strokeWidth = 3f
                    isAntiAlias = true
                }
                canvas.save()
                for (angle in 0 until 360 step 15) {
                    val angleRad = Math.toRadians(angle.toDouble())
                    val innerR = radius + 14f
                    val outerR = radius + 22f
                    val startX = (centerX + Math.cos(angleRad) * innerR).toFloat()
                    val startY = (centerY + Math.sin(angleRad) * innerR).toFloat()
                    val endX = (centerX + Math.cos(angleRad) * outerR).toFloat()
                    val endY = (centerY + Math.sin(angleRad) * outerR).toFloat()
                    
                    // Emphasize principal axes
                    if (angle % 90 == 0) {
                        tickPaint.strokeWidth = 5f
                        tickPaint.alpha = 255
                    } else {
                        tickPaint.strokeWidth = 2f
                        tickPaint.alpha = 140
                    }
                    canvas.drawLine(startX, startY, endX, endY, tickPaint)
                }
                canvas.restore()

                // Draw the circular image in the center
                canvas.drawBitmap(circularBitmap, centerX - radius, centerY - radius, Paint(Paint.FILTER_BITMAP_FLAG))
            }
        }

        canvas.restore()
    }

    private fun drawCopywriting(
        canvas: Canvas,
        w: Int,
        h: Int,
        analysis: MarketingAnalysis,
        bgStyle: BackgroundStyle,
        template: PosterTemplate,
        preset: DesignPreset,
        aiProductIcon: Bitmap? = null,
        useAiIcon: Boolean = false,
        customPrimaryColorHex: String? = null,
        customSecondaryColorHex: String? = null,
        regularTypeface: Typeface? = null,
        boldTypeface: Typeface? = null,
        hook1YFraction: Float? = null,
        hook2YFraction: Float? = null,
        hook3YFraction: Float? = null,
        ctaYFraction: Float? = null
    ) {
        val baseAccentColor = preset.customAccentColor ?: bgStyle.accentColor
        val accentColor = if (customPrimaryColorHex != null) Color.parseColor(customPrimaryColorHex) else baseAccentColor
        val isDark = if (preset.customBgColors != null) true else bgStyle.isDark

        val textColor = if (isDark) Color.WHITE else Color.parseColor("#111827")
        val baseSecondaryTextColor = if (isDark) Color.parseColor("#D1D5DB") else Color.parseColor("#4B5563")
        val secondaryTextColor = if (customSecondaryColorHex != null) Color.parseColor(customSecondaryColorHex) else baseSecondaryTextColor

        val headlineY = if (hook1YFraction != null) {
            hook1YFraction * h
        } else {
            when (template) {
                PosterTemplate.MINIMALIST -> 160f
                PosterTemplate.BOLD -> 125f
                PosterTemplate.PLAYFUL -> 140f
            }
        }

        // 0. Render Rotate-Transformed Vertical Side Brand Text (Editorial Feature)
        val sideTextPaint = Paint().apply {
            color = if (customSecondaryColorHex != null) Color.parseColor(customSecondaryColorHex) else (if (isDark) Color.WHITE else Color.BLACK)
            alpha = if (customSecondaryColorHex != null) 90 else 35
            textSize = 15f
            typeface = if (regularTypeface != null) Typeface.create(regularTypeface, Typeface.BOLD) else Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            isAntiAlias = true
            letterSpacing = 0.25f
        }
        
        canvas.save()
        // Pivot around the left margin area to present beautiful brand guidelines
        canvas.rotate(-90f, 35f, h / 2f)
        canvas.drawText("ADGEN DESIGN STUDIO EDITION // ALL RIGHTS RESERVED", h * 0.08f, h / 2f, sideTextPaint)
        canvas.restore()

        // 0.5. Render Top Category Badge Pill (Anchoring Title)
        val tagText = "NEW ARRIVAL • LIMITED RELEASE"
        val tagPaint = Paint().apply {
            color = if (customSecondaryColorHex != null) Color.parseColor(customSecondaryColorHex) else (if (isDark) Color.WHITE else Color.BLACK)
            alpha = if (customSecondaryColorHex != null) 45 else 25
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val tagTextPaint = Paint().apply {
            color = accentColor
            textSize = 13f
            typeface = if (boldTypeface != null) boldTypeface else Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            isAntiAlias = true
            letterSpacing = 0.22f
        }
        
        val tagWidth = tagTextPaint.measureText(tagText)
        val tagX = w / 2f
        val tagY = headlineY - 72f
        
        val tagRect = RectF(tagX - (tagWidth / 2f) - 18f, tagY - 26f, tagX + (tagWidth / 2f) + 18f, tagY + 10f)
        canvas.drawRoundRect(tagRect, 18f, 18f, tagPaint)
        
        val tagBorderPaint = Paint().apply {
            color = accentColor
            alpha = 110
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
            isAntiAlias = true
        }
        canvas.drawRoundRect(tagRect, 18f, 18f, tagBorderPaint)
        canvas.drawText(tagText, tagX - (tagWidth / 2f), tagY - 2f, tagTextPaint)

        // 0.75. Render Custom AI Brand Icon Silhouette above the Top Category Badge
        if (useAiIcon && aiProductIcon != null) {
            val iconSize = 64f
            val iconLeft = (w / 2f) - (iconSize / 2f)
            val iconTop = tagY - 80f // Positioned beautifully above the badge pill
            val destIconRect = RectF(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize)
            
            // Draw a tiny subtle drop shadow behind the brand emblem for extra 3D pop
            val shadowPaint = Paint().apply {
                color = Color.BLACK
                alpha = if (isDark) 40 else 20
                isAntiAlias = true
            }
            canvas.drawCircle(w / 2f, iconTop + iconSize / 2f + 2f, iconSize / 2f, shadowPaint)
            
            // Draw the actual line-art icon silhouette, color-filtered to theme text color (White on dark, Black on light)
            val filterColor = if (isDark) Color.WHITE else Color.BLACK
            val iconPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
                colorFilter = android.graphics.PorterDuffColorFilter(filterColor, android.graphics.PorterDuff.Mode.SRC_IN)
            }
            canvas.drawBitmap(aiProductIcon, null, destIconRect, iconPaint)
        }

        // 1. Headline (Hook 1) - Positioned at the TOP
        val headlinePaint = Paint().apply {
            color = textColor
            isAntiAlias = true
            textSize = when (template) {
                PosterTemplate.MINIMALIST -> 46f
                PosterTemplate.BOLD -> 72f
                PosterTemplate.PLAYFUL -> 54f
            }
            typeface = if (boldTypeface != null) {
                if (preset == DesignPreset.NEON_POP) Typeface.create(boldTypeface, Typeface.BOLD_ITALIC)
                else boldTypeface
            } else {
                when (preset) {
                    DesignPreset.LUXURY_GOLD -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
                    DesignPreset.TECH_MINIMAL -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    DesignPreset.NEON_POP -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                    DesignPreset.VIBRANT_RETRO -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
            }
            if (preset == DesignPreset.LUXURY_GOLD) {
                letterSpacing = 0.18f
            } else if (preset == DesignPreset.TECH_MINIMAL) {
                letterSpacing = 0.10f
            }
        }

        // Add a gentle, high-end drop shadow to the headline for premium contrast
        if (isDark) {
            headlinePaint.setShadowLayer(8f, 2f, 4f, Color.parseColor("#BB000000"))
        } else {
            headlinePaint.setShadowLayer(4f, 1f, 2f, Color.parseColor("#44000000"))
        }

        val headlineMaxHeight = when (template) {
            PosterTemplate.BOLD -> 130f
            PosterTemplate.MINIMALIST -> 160f
            PosterTemplate.PLAYFUL -> 150f
        }
        val headlineAlign = when (template) {
            PosterTemplate.BOLD -> SmartAlign.JUSTIFY
            else -> SmartAlign.CENTER
        }
        drawSmartText(
            canvas = canvas,
            text = analysis.hooks.firstOrNull()?.uppercase() ?: "REDEFINE PREMIUM STYLE",
            centerX = w / 2f,
            y = headlineY,
            paint = headlinePaint,
            maxWidth = 920f,
            maxHeight = headlineMaxHeight,
            alignment = headlineAlign
        )

        // 2. Secondary Descriptive Hook (Hook 2) - Positioned below the product card
        val hook2Paint = Paint().apply {
            color = secondaryTextColor
            isAntiAlias = true
            textSize = when (template) {
                PosterTemplate.MINIMALIST -> 28f
                PosterTemplate.BOLD -> 34f
                PosterTemplate.PLAYFUL -> 31f
            }
            typeface = if (regularTypeface != null) {
                if (preset == DesignPreset.LUXURY_GOLD) Typeface.create(regularTypeface, Typeface.ITALIC)
                else if (preset == DesignPreset.VIBRANT_RETRO) Typeface.create(regularTypeface, Typeface.BOLD_ITALIC)
                else regularTypeface
            } else {
                when (preset) {
                    DesignPreset.LUXURY_GOLD -> Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                    DesignPreset.TECH_MINIMAL -> Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                    DesignPreset.NEON_POP -> Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                    DesignPreset.VIBRANT_RETRO -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                }
            }
        }

        val hook2Align = when (template) {
            PosterTemplate.BOLD -> SmartAlign.JUSTIFY
            else -> SmartAlign.CENTER
        }
        drawSmartText(
            canvas = canvas,
            text = analysis.hooks.getOrNull(1) ?: "Engineered with precision for the modern lifestyle.",
            centerX = w / 2f,
            y = if (hook2YFraction != null) hook2YFraction * h else h * 0.70f,
            paint = hook2Paint,
            maxWidth = 900f,
            maxHeight = 95f,
            alignment = hook2Align
        )

        // 3. Punchy Tagline / Selling Highlight (Hook 3) - Positioned below Hook 2
        val hook3Paint = Paint().apply {
            color = accentColor
            isAntiAlias = true
            textSize = when (template) {
                PosterTemplate.MINIMALIST -> 24f
                PosterTemplate.BOLD -> 30f
                PosterTemplate.PLAYFUL -> 27f
            }
            typeface = if (boldTypeface != null) {
                if (preset == DesignPreset.LUXURY_GOLD) Typeface.create(regularTypeface ?: boldTypeface, Typeface.NORMAL)
                else if (preset == DesignPreset.NEON_POP) Typeface.create(boldTypeface, Typeface.BOLD_ITALIC)
                else boldTypeface
            } else {
                when (preset) {
                    DesignPreset.LUXURY_GOLD -> Typeface.create(Typeface.SERIF, Typeface.NORMAL)
                    DesignPreset.TECH_MINIMAL -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    DesignPreset.NEON_POP -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
                    DesignPreset.VIBRANT_RETRO -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
            }
            letterSpacing = 0.2f
        }

        val finalTagline = analysis.hooks.getOrNull(2)?.uppercase() ?: "• EXPERIENCE THE EXTRAORDINARY •"
        drawSmartText(
            canvas = canvas,
            text = finalTagline,
            centerX = w / 2f,
            y = if (hook3YFraction != null) hook3YFraction * h else h * 0.774f,
            paint = hook3Paint,
            maxWidth = 920f,
            maxHeight = 65f,
            alignment = SmartAlign.CENTER
        )

        // 4. Render CTA (Call To Action) Pill Button - Positioned at the bottom center
        val ctaText = analysis.callToAction.uppercase()
        val ctaBtnPaint = Paint().apply {
            color = accentColor
            isAntiAlias = true
            style = Paint.Style.FILL
        }

        // Button Coordinates derived by Template
        val btnWidth = when (template) {
            PosterTemplate.MINIMALIST -> 400f
            PosterTemplate.BOLD -> 480f
            PosterTemplate.PLAYFUL -> 430f
        }
        val btnHeight = when (template) {
            PosterTemplate.MINIMALIST -> 80f
            PosterTemplate.BOLD -> 96f
            PosterTemplate.PLAYFUL -> 90f
        }
        val btnLeft = (w / 2f) - (btnWidth / 2f)
        val btnTop = if (ctaYFraction != null) ctaYFraction * h else h * 0.826f
        val btnRight = (w / 2f) + (btnWidth / 2f)
        val btnBottom = btnTop + btnHeight

        val btnRect = RectF(btnLeft, btnTop, btnRight, btnBottom)

        // Button drop soft shadow simulation
        val btnRx = when (template) {
            PosterTemplate.MINIMALIST -> 10f
            PosterTemplate.BOLD -> 16f
            PosterTemplate.PLAYFUL -> 45f
        }
        drawSoftShadowRect(canvas, btnRect, btnRx, btnRx, 85, isDark)

        // Draw the CTA button
        canvas.drawRoundRect(btnRect, btnRx, btnRx, ctaBtnPaint)

        // Draw CTA Text centered inside the pill
        val ctaTextPaint = Paint().apply {
            color = if (accentColor == Color.parseColor("#FDE047") || accentColor == Color.parseColor("#F59E0B") || accentColor == 0xFFD4AF37.toInt()) {
                Color.BLACK
            } else {
                Color.WHITE
            }
            isAntiAlias = true
            textSize = when (template) {
                PosterTemplate.MINIMALIST -> 24f
                PosterTemplate.BOLD -> 30f
                PosterTemplate.PLAYFUL -> 27f
            }
            typeface = if (boldTypeface != null) boldTypeface else {
                when (preset) {
                    DesignPreset.LUXURY_GOLD -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
                    DesignPreset.TECH_MINIMAL -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    DesignPreset.NEON_POP -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                    DesignPreset.VIBRANT_RETRO -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
            }
            letterSpacing = 0.08f
        }

        val textWidth = ctaTextPaint.measureText(ctaText)
        val fontMetrics = ctaTextPaint.fontMetrics
        // Center text vertically
        val textY = btnTop + (btnHeight / 2f) - ((fontMetrics.ascent + fontMetrics.descent) / 2f)
        val textX = (w / 2f) - (textWidth / 2f)

        canvas.drawText(ctaText, textX, textY, ctaTextPaint)
    }

    private fun drawFooter(
        canvas: Canvas,
        w: Int,
        h: Int,
        bgStyle: BackgroundStyle,
        template: PosterTemplate,
        preset: DesignPreset,
        customPrimaryColorHex: String? = null,
        customSecondaryColorHex: String? = null,
        regularTypeface: Typeface? = null
    ) {
        val isDark = if (preset.customBgColors != null) true else bgStyle.isDark
        val footerPaint = Paint().apply {
            color = if (customSecondaryColorHex != null) Color.parseColor(customSecondaryColorHex) else (if (isDark) Color.parseColor("#55FFFFFF") else Color.parseColor("#774B5563"))
            alpha = if (customSecondaryColorHex != null) 140 else 255
            isAntiAlias = true
            textSize = 18f
            typeface = if (regularTypeface != null) regularTypeface else {
                when (preset) {
                    DesignPreset.LUXURY_GOLD -> Typeface.create(Typeface.SERIF, Typeface.NORMAL)
                    DesignPreset.TECH_MINIMAL -> Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
                    else -> Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
            }
            letterSpacing = 0.25f
        }

        val footerText = when (preset) {
            DesignPreset.LUXURY_GOLD -> "• LUXURY GOLD PREMIUM EDITION // ADGEN STUDIO •"
            DesignPreset.TECH_MINIMAL -> "TECH_MINIMAL_SPEC_DRAFT_2026"
            DesignPreset.NEON_POP -> "★ CYBERPUNK LAB // NEON POP UP ★"
            DesignPreset.VIBRANT_RETRO -> "★ ADGEN STUDIO VIBRANT RETRO ★"
        }
        val textWidth = footerPaint.measureText(footerText)
        canvas.drawText(footerText, (w / 2f) - (textWidth / 2f), h - 60f, footerPaint)
    }

    /**
     * Draws text that is centered horizontally, wraps dynamically if it exceeds maxWidth,
     * and returns the final y position after rendering.
     */
    private fun drawCenteredText(
        canvas: Canvas,
        text: String,
        centerX: Float,
        y: Float,
        paint: Paint,
        maxWidth: Float,
        lineHeightMultiplier: Float = 1.25f
    ): Float {
        return drawSmartText(
            canvas = canvas,
            text = text,
            centerX = centerX,
            y = y,
            paint = paint,
            maxWidth = maxWidth,
            maxHeight = Float.MAX_VALUE,
            alignment = SmartAlign.CENTER,
            lineHeightMultiplier = lineHeightMultiplier
        )
    }

    /**
     * Advanced text layout engine with dynamic auto-fitting, smart wrapping, 
     * and horizontal alignment options (left, center, right, and fully justified).
     */
    private fun drawSmartText(
        canvas: Canvas,
        text: String,
        centerX: Float,
        y: Float,
        paint: Paint,
        maxWidth: Float,
        maxHeight: Float,
        alignment: SmartAlign,
        lineHeightMultiplier: Float = 1.25f,
        minTextSize: Float = 14f
    ): Float {
        val originalTextSize = paint.textSize

        // 1. Iterative Auto-fitting (Shrinking) Loop
        var lines = getWrappedLines(text, paint, maxWidth)
        var fontMetrics = paint.fontMetrics
        var textHeight = fontMetrics.descent - fontMetrics.ascent
        var verticalSpacing = textHeight * lineHeightMultiplier
        var totalHeight = if (lines.isEmpty()) 0f else textHeight + (lines.size - 1) * verticalSpacing

        var fits = totalHeight <= maxHeight
        if (fits) {
            for (line in lines) {
                if (paint.measureText(line) > maxWidth) {
                    fits = false
                    break
                }
            }
        }

        while (!fits && paint.textSize > minTextSize) {
            paint.textSize = (paint.textSize - 1f).coerceAtLeast(minTextSize)
            lines = getWrappedLines(text, paint, maxWidth)
            val fm = paint.fontMetrics
            textHeight = fm.descent - fm.ascent
            verticalSpacing = textHeight * lineHeightMultiplier
            totalHeight = if (lines.isEmpty()) 0f else textHeight + (lines.size - 1) * verticalSpacing

            fits = totalHeight <= maxHeight
            if (fits) {
                for (line in lines) {
                    if (paint.measureText(line) > maxWidth) {
                        fits = false
                        break
                    }
                }
            }
        }

        // 2. Render Wrapped Lines with Exact Alignment Logic
        var currentY = y
        val size = lines.size
        for (index in 0 until size) {
            val line = lines[index]
            when (alignment) {
                SmartAlign.LEFT -> {
                    val lineX = centerX - (maxWidth / 2f)
                    canvas.drawText(line, lineX, currentY, paint)
                }
                SmartAlign.CENTER -> {
                    val lineWidth = paint.measureText(line)
                    val lineX = centerX - (lineWidth / 2f)
                    canvas.drawText(line, lineX, currentY, paint)
                }
                SmartAlign.RIGHT -> {
                    val lineWidth = paint.measureText(line)
                    val lineX = centerX + (maxWidth / 2f) - lineWidth
                    canvas.drawText(line, lineX, currentY, paint)
                }
                SmartAlign.JUSTIFY -> {
                    val words = line.split("\\s+".toRegex()).filter { it.isNotEmpty() }
                    // Fall back to elegant Center-alignment for single words or the final line of a block
                    if (index == size - 1 || words.size <= 1) {
                        val lineWidth = paint.measureText(line)
                        val lineX = centerX - (lineWidth / 2f)
                        canvas.drawText(line, lineX, currentY, paint)
                    } else {
                        // Distribute spacing perfectly to fit the exact maxWidth bounding box
                        var totalWordsWidth = 0f
                        for (word in words) {
                            totalWordsWidth += paint.measureText(word)
                        }
                        val remainingSpace = maxWidth - totalWordsWidth
                        val gap = remainingSpace / (words.size - 1)

                        var currentX = centerX - (maxWidth / 2f)
                        for (word in words) {
                            canvas.drawText(word, currentX, currentY, paint)
                            currentX += paint.measureText(word) + gap
                        }
                    }
                }
            }
            currentY += verticalSpacing
        }

        // 3. Restore Paint context to avoid leaking modified text size state
        paint.textSize = originalTextSize
        return currentY
    }

    private fun getWrappedLines(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split("\\s+".toRegex()).filter { it.isNotEmpty() }
        val lines = mutableListOf<String>()
        var currentLine = StringBuilder()

        for (word in words) {
            val testLine = if (currentLine.isEmpty()) word else "$currentLine $word"
            val width = paint.measureText(testLine)
            if (width > maxWidth) {
                if (currentLine.isNotEmpty()) {
                    lines.add(currentLine.toString())
                    currentLine = StringBuilder(word)
                } else {
                    lines.add(word) // Force long word to wrap
                }
            } else {
                currentLine = StringBuilder(testLine)
            }
        }
        if (currentLine.isNotEmpty()) {
            lines.add(currentLine.toString())
        }
        return lines
    }
}
