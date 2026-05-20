package com.example.abc.features.showcase.components

import android.graphics.BitmapFactory
import androidx.collection.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmapConfig
import androidx.compose.ui.layout.ContentScale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.net.URL
import kotlin.time.Duration.Companion.milliseconds

private val imageCache = object : LruCache<String, ImageBitmap>(80 * 1024 * 1024) {

    override fun sizeOf(key: String, value: ImageBitmap): Int {
        val bytesPerPixel = when (value.config) {
            ImageBitmapConfig.Rgb565 -> 2
            ImageBitmapConfig.Argb8888 -> 4
            ImageBitmapConfig.Alpha8 -> 1
            ImageBitmapConfig.F16 -> 8
            else -> 4
        }
        return value.width * value.height * bytesPerPixel
    }
}

private sealed class ImageResult<out T> {
    data class Success<out T>(val data: T) : ImageResult<T>()
    data class Error(val exception: Throwable?) : ImageResult<Nothing>()
    data object Loading : ImageResult<Nothing>()
}

@Composable
fun NetworkImage(
    url: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val imageState by produceState<ImageResult<ImageBitmap>>(ImageResult.Loading, key1 = url) {
        value = loadImage(url)
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        when (val state = imageState) {
            is ImageResult.Success -> {
                Image(
                    bitmap = state.data,
                    contentDescription = null,
                    contentScale = contentScale,
                    modifier = Modifier.fillMaxSize()
                )
            }

            is ImageResult.Error -> {
                Icon(
                    imageVector = Icons.Default.BrokenImage,
                    contentDescription = null,
                    tint = Color.Gray
                )
            }

            ImageResult.Loading -> {
                CircularProgressIndicator()
            }
        }
    }
}

private suspend fun loadImage(url: String): ImageResult<ImageBitmap> = withContext(Dispatchers.IO) {
    imageCache[url]?.let {
        return@withContext ImageResult.Success(it)
    }

    try {
        val bitmap = withTimeoutOrNull(15000.milliseconds) {
            URL(url).openStream().use { stream ->
                val options = BitmapFactory.Options().apply {
                    inPreferredConfig = android.graphics.Bitmap.Config.RGB_565
                }
                BitmapFactory.decodeStream(stream, null, options)
            }
        }?.asImageBitmap() ?: throw IllegalStateException("Failed to decode or timeout")

        imageCache.put(url, bitmap)
        ImageResult.Success(bitmap)
    } catch (e: Exception) {
        ImageResult.Error(e)
    }
}