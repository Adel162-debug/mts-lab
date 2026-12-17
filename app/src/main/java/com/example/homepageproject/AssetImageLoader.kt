package com.example.homepageproject.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import com.example.homepageproject.R
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

object AssetImageLoader {

    private val executor = Executors.newFixedThreadPool(3)
    private val mainHandler = Handler(Looper.getMainLooper())

    fun load(
        context: Context,
        imageView: ImageView,
        imageUrlOrKey: String?,
        modelName: String? = null,
        assetName: String? = null,
        placeholderRes: Int = R.drawable.ic_vehicle_mpv
    ) {
        val appContext = context.applicationContext
        val cleanUrlOrKey = imageUrlOrKey?.trim().orEmpty()
        val cleanModel = modelName?.trim().orEmpty()
        val rawAsset = assetName?.trim().orEmpty()

        val isBrio = cleanModel.contains("brio", ignoreCase = true) ||
                rawAsset.equals("brio", ignoreCase = true) ||
                rawAsset.equals("brio.jpg", ignoreCase = true) ||
                cleanUrlOrKey.contains("brio", ignoreCase = true)

        if (isBrio) {
            imageView.tag = null
            val brioBitmap = decodeAsset(appContext, "brio.jpg")
            if (brioBitmap != null) {
                imageView.setImageBitmap(brioBitmap)
            } else {
                imageView.setImageResource(placeholderRes)
            }
            return
        }

        val resolvedAsset = rawAsset.ifEmpty {
            if (!cleanUrlOrKey.startsWith("http", ignoreCase = true)) {
                cleanUrlOrKey
            } else {
                slugify(cleanModel)
            }
        }

        val immediateAsset = if (resolvedAsset.isNotEmpty()) decodeAsset(appContext, resolvedAsset) else null
        if (immediateAsset != null) {
            imageView.setImageBitmap(immediateAsset)
        } else {
            imageView.setImageResource(placeholderRes)
        }

        if (!cleanUrlOrKey.startsWith("http", ignoreCase = true)) {
            return
        }

        imageView.tag = cleanUrlOrKey
        executor.execute {
            val remoteBitmap = fetchUrlBitmap(cleanUrlOrKey)
            val fallbackBitmap = remoteBitmap ?: immediateAsset ?: if (resolvedAsset.isNotEmpty()) {
                decodeAsset(appContext, resolvedAsset)
            } else {
                null
            }

            mainHandler.post {
                if (imageView.tag == cleanUrlOrKey) {
                    if (fallbackBitmap != null) {
                        imageView.setImageBitmap(fallbackBitmap)
                    } else {
                        imageView.setImageResource(placeholderRes)
                    }
                }
            }
        }
    }

    private fun fetchUrlBitmap(urlStr: String): Bitmap? {
        return runCatching {
            val connection = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "Mozilla/5.0")
                instanceFollowRedirects = true
            }
            connection.inputStream.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
    }

    private fun decodeAsset(context: Context, name: String): Bitmap? {
        val candidates = buildList {
            add(name)
            if (!name.contains('/')) {
                add("vehicles/$name")
            }
            if (!name.substringAfterLast('/', name).contains('.')) {
                for (ext in listOf(".jpg", ".jpeg", ".png", ".webp")) {
                    add("$name$ext")
                    if (!name.contains('/')) {
                        add("vehicles/$name$ext")
                    }
                }
            }
        }

        for (path in candidates.distinct()) {
            try {
                context.assets.open(path).use { stream ->
                    val bmp = BitmapFactory.decodeStream(stream)
                    if (bmp != null) return bmp
                }
            } catch (_: IOException) {
            }
        }
        return null
    }

    private fun slugify(text: String): String {
        return text.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
    }
}