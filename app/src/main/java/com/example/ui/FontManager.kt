package com.example.ui

import android.content.Context
import android.graphics.Typeface
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

enum class GoogleFont(
    val displayName: String,
    val fontId: String,
    val regularUrl: String,
    val boldUrl: String,
    val fallbackTypeface: Typeface
) {
    SYSTEM(
        "System Default",
        "SYSTEM",
        "",
        "",
        Typeface.DEFAULT
    ),
    MONTSERRAT(
        "Montserrat (Modern)",
        "MONTSERRAT",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/montserrat/static/Montserrat-Regular.ttf",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/montserrat/static/Montserrat-Bold.ttf",
        Typeface.SANS_SERIF
    ),
    PLAYFAIR_DISPLAY(
        "Playfair Display (Luxury Serif)",
        "PLAYFAIR_DISPLAY",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/playfairdisplay/static/PlayfairDisplay-Regular.ttf",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/playfairdisplay/static/PlayfairDisplay-Bold.ttf",
        Typeface.SERIF
    ),
    SPACE_GROTESK(
        "Space Grotesk (Tech Geometric)",
        "SPACE_GROTESK",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/spacegrotesk/static/SpaceGrotesk-Regular.ttf",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/spacegrotesk/static/SpaceGrotesk-Bold.ttf",
        Typeface.SANS_SERIF
    ),
    CINZEL(
        "Cinzel (Classical Elegant)",
        "CINZEL",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/cinzel/static/Cinzel-Regular.ttf",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/cinzel/static/Cinzel-Bold.ttf",
        Typeface.SERIF
    ),
    SYNE(
        "Syne (Avant-Garde Artsy)",
        "SYNE",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/syne/static/Syne-Regular.ttf",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/syne/static/Syne-Bold.ttf",
        Typeface.SANS_SERIF
    ),
    JETBRAINS_MONO(
        "JetBrains Mono (Technical)",
        "JETBRAINS_MONO",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/jetbrainsmono/static/JetBrainsMono-Regular.ttf",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/jetbrainsmono/static/JetBrainsMono-Bold.ttf",
        Typeface.MONOSPACE
    ),
    FREDOKA(
        "Fredoka (Playful Round)",
        "FREDOKA",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/fredoka/static/Fredoka-Regular.ttf",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/fredoka/static/Fredoka-Bold.ttf",
        Typeface.SANS_SERIF
    ),
    OSWALD(
        "Oswald (Condensed Bold)",
        "OSWALD",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/oswald/static/Oswald-Regular.ttf",
        "https://raw.githubusercontent.com/google/fonts/main/ofl/oswald/static/Oswald-Bold.ttf",
        Typeface.SANS_SERIF
    );

    companion object {
        fun fromId(id: String): GoogleFont {
            return values().find { it.fontId.equals(id, ignoreCase = true) } ?: SYSTEM
        }
    }
}

object FontManager {
    private const val TAG = "FontManager"
    private const val FONT_DIR_NAME = "google_fonts"

    /**
     * Gets a Typeface for a GoogleFont, downloading it in the background if it's not cached.
     * Must be called from a background thread / coroutine context.
     */
    suspend fun getTypeface(context: Context, font: GoogleFont, isBold: Boolean): Typeface = withContext(Dispatchers.IO) {
        if (font == GoogleFont.SYSTEM) {
            return@withContext if (isBold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        }

        val fontDir = File(context.filesDir, FONT_DIR_NAME).apply { if (!exists()) mkdirs() }
        val fileName = "${font.fontId}_${if (isBold) "Bold" else "Regular"}.ttf"
        val fontFile = File(fontDir, fileName)

        if (fontFile.exists() && fontFile.length() > 0) {
            try {
                return@withContext Typeface.createFromFile(fontFile)
            } catch (e: Exception) {
                Log.e(TAG, "Failed to load cached font: ${font.displayName}, deleting corrupted file", e)
                fontFile.delete()
            }
        }

        val downloadUrl = if (isBold) font.boldUrl else font.regularUrl
        if (downloadUrl.isEmpty()) {
            return@withContext font.fallbackTypeface
        }

        try {
            Log.d(TAG, "Downloading font: ${font.displayName} from $downloadUrl")
            val url = URL(downloadUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.requestMethod = "GET"
            connection.connect()

            if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                connection.inputStream.use { input ->
                    FileOutputStream(fontFile).use { output ->
                        input.copyTo(output)
                    }
                }
                Log.d(TAG, "Successfully downloaded and cached font: ${font.displayName}")
                return@withContext Typeface.createFromFile(fontFile)
            } else {
                Log.w(TAG, "Failed to download font: response code ${connection.responseCode}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error downloading font: ${font.displayName}", e)
        }

        // Fallback to system font if download failed
        return@withContext if (isBold) {
            Typeface.create(font.fallbackTypeface, Typeface.BOLD)
        } else {
            Typeface.create(font.fallbackTypeface, Typeface.NORMAL)
        }
    }
}
