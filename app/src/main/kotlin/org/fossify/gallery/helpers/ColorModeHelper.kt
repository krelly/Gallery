package org.fossify.gallery.helpers

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.os.Build
import androidx.annotation.RequiresApi
import org.fossify.commons.helpers.isUpsideDownCakePlus

/**
 * Helper class to manage color modes for HDR and wide color gamut images.
 */
object ColorModeHelper {

    fun isGainmapSupported() = isUpsideDownCakePlus()

    @RequiresApi(Build.VERSION_CODES.UPSIDE_DOWN_CAKE)
    fun hasHdrContent(bitmap: Bitmap?): Boolean {
        return bitmap?.hasGainmap() == true
    }

    fun hasWideColorGamut(bitmap: Bitmap?): Boolean {
        return bitmap?.colorSpace?.isWideGamut == true
    }

    fun setColorMode(activity: Activity, colorMode: Int) {
        activity.window.setColorMode(colorMode)
    }

    fun setColorModeForImage(activity: Activity, bitmap: Bitmap?) {
        setColorMode(
            activity = activity,
            colorMode = when {
                isGainmapSupported() && hasHdrContent(bitmap) -> ActivityInfo.COLOR_MODE_HDR
                hasWideColorGamut(bitmap) -> ActivityInfo.COLOR_MODE_WIDE_COLOR_GAMUT
                else -> ActivityInfo.COLOR_MODE_DEFAULT
            }
        )
    }

    /**
     * Set color mode specifically for JXL images.
     * JXL format supports wide color gamut by default, and many JXL files use
     * Display-P3 or other wide gamut color spaces. However, the decoder might
     * not properly set the colorSpace property on the Bitmap, causing Android
     * to display them as sRGB, which results in a yellow/warm tint.
     *
     * This function works around the issue by always using wide color gamut mode
     * for JXL files, which ensures proper color rendering.
     */
    fun setColorModeForJxl(activity: Activity, bitmap: Bitmap?) {
        setColorMode(
            activity = activity,
            colorMode = when {
                isGainmapSupported() && hasHdrContent(bitmap) -> ActivityInfo.COLOR_MODE_HDR
                // For JXL files, prefer wide color gamut mode even if not explicitly detected
                // This prevents the yellow/warm tint issue when Display-P3 images are displayed as sRGB
                else -> ActivityInfo.COLOR_MODE_WIDE_COLOR_GAMUT
            }
        )
    }

    fun resetColorMode(activity: Activity?) {
        activity?.window?.setColorMode(ActivityInfo.COLOR_MODE_DEFAULT)
    }
}
