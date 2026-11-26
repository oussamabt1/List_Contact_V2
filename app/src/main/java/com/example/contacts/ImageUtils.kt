package com.example.contacts

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.widget.ImageView
import java.io.File

object ImageUtils {

    /** Charge une image redimensionnée (évite les OutOfMemory avec les photos d'appareil). */
    fun decodeScaled(path: String, targetPx: Int): Bitmap? {
        if (!File(path).exists()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= targetPx && bounds.outHeight / (sample * 2) >= targetPx) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return BitmapFactory.decodeFile(path, opts)
    }

    fun show(view: ImageView, path: String?, targetPx: Int) {
        val bmp = path?.let { decodeScaled(it, targetPx) }
        if (bmp != null) view.setImageBitmap(bmp) else view.setImageResource(R.drawable.ic_person)
    }
}
