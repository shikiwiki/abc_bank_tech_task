package com.example.abc.utils

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.view.View
import android.widget.ImageView
import androidx.collection.LruCache
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.example.abc.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.URL

object NetworkImageLoader {
    private val cache = object : LruCache<String, Bitmap>(100 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return value.byteCount
        }
    }
    private data class ImageLoadingKey(val url: String)

    fun load(
        imageView: ImageView,
        url: String,
        placeholder: Int? = null,
        error: Int? = null
    ) {
        (imageView.getTag(R.id.image_loading_job) as? Job)?.cancel()

        if (placeholder != null) imageView.setImageResource(placeholder)

        cache[url]?.let {
            imageView.setImageBitmap(it)
            return
        }
        (imageView.context as? LifecycleOwner)?.lifecycleScope?.launch {
            val loadingKey = ImageLoadingKey(url)

            imageView.setTag(R.id.image_loading_key, loadingKey)
            imageView.setTag(R.id.image_loading_job, this)

            val bitmap = loadBitmap(url)

            if (imageView.getTag(R.id.image_loading_key) == loadingKey) {
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                    cache.put(url, bitmap)
                } else if (error != null) {
                    imageView.setImageResource(error)
                }
            }

            imageView.addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
                override fun onViewAttachedToWindow(v: View) {}
                override fun onViewDetachedFromWindow(v: View) {
                    (v.getTag(R.id.image_loading_job) as? Job)?.cancel()
                    v.removeOnAttachStateChangeListener(this)
                }
            })
        }
    }

    private suspend fun loadBitmap(url: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val connection = URL(url).openConnection().apply {
                connectTimeout = 10000
                readTimeout = 15000
            }
            connection.getInputStream().use { input ->
                BitmapFactory.decodeStream(input)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}