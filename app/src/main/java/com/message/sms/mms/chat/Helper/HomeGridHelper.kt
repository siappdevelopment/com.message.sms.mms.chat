package com.message.sms.mms.chat.Helper

import android.content.Context
import android.util.DisplayMetrics

/** [gridHeightPx] > 0: the real height of the grid area (home page with the native ad on top), else from the screen. */
class HomeGridHelper(private val context: Context, gridHeightPx: Int = 0) {

    companion object {
        const val GRID_COLUMNS = 4
        const val GRID_ROWS = 6
    }

    private val displayMetrics: DisplayMetrics = context.resources.displayMetrics
    private val screenWidth = displayMetrics.widthPixels
    private val screenHeight = displayMetrics.heightPixels

    // Total height of the widget_container (screen minus approximate dock height + status bar/nav bar)
    // Dock is 90dp + 10dp margin = 100dp.
    // We'll subtract ~120dp to be safe and ensure Row 5 is fully visible.
    private val dockAreaPx = dpToPx(130)
    val availableHeight = if (gridHeightPx > 0) gridHeightPx else screenHeight - dockAreaPx

    val cellWidth = screenWidth / GRID_COLUMNS
    val cellHeight = availableHeight / GRID_ROWS

    fun pxToDp(px: Int): Int = (px / (displayMetrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)).toInt()
    fun dpToPx(dp: Int): Int = (dp * (displayMetrics.densityDpi.toFloat() / DisplayMetrics.DENSITY_DEFAULT)).toInt()

    fun getPixelX(cellX: Int): Float = (cellX * cellWidth).toFloat()
    fun getPixelY(cellY: Int): Float = (cellY * cellHeight).toFloat()

    fun getCellX(pixelX: Float): Int {
        // Use proper rounding to get the nearest cell
        val cell = Math.round(pixelX / cellWidth).toInt()
        return cell.coerceIn(0, GRID_COLUMNS - 1)
    }

    fun getCellY(pixelY: Float): Int {
//        val cell = (pixelY / cellHeight).toInt()
        val cell = Math.round(pixelY / cellHeight).toInt()
        return cell.coerceIn(0, GRID_ROWS - 1)
    }

    /**
     * Standard Android Formula for calculating span from size in DP:
     * Cells = (Size + 30) / 70
     */
    fun getSpanFromDp(sizeDp: Int): Int = ((sizeDp + 30) / 70).coerceAtLeast(1)

    /**
     * Snap a pixel coordinate to the nearest cell's top-left pixel
     */
    fun snapX(pixelX: Float): Float = (getCellX(pixelX + cellWidth / 2) * cellWidth).toFloat()
    fun snapY(pixelY: Float): Float = (getCellY(pixelY + cellHeight / 2) * cellHeight).toFloat()

    /**
     * Get dimensions in pixels for a given span
     */
    fun getSpanWidth(spanX: Int): Int = spanX * cellWidth
    fun getSpanHeight(spanY: Int): Int = spanY * cellHeight

    /**
     * Map raw pixels to the number of grid cells they should occupy.
     * Uses a 0.5 threshold for rounding to the nearest cell.
     */
    fun getSpanFromPixelsX(pixels: Int): Int =
        Math.round(pixels.toFloat() / cellWidth).toInt().coerceIn(1, GRID_COLUMNS)

    fun getSpanFromPixelsY(pixels: Int): Int =
        Math.round(pixels.toFloat() / cellHeight).toInt().coerceIn(1, GRID_ROWS)

    /**
     * Get span (cells) needed to fit the given size in dp.
     * Uses pixel size so widget gets same physical size as system launcher.
     */
    fun getSpanFromDpSize(widthDp: Int, heightDp: Int): Pair<Int, Int> {
        val widthPx = dpToPx(widthDp)
        val heightPx = dpToPx(heightDp)
        val spanX = getSpanFromPixelsX(widthPx)
        val spanY = getSpanFromPixelsY(heightPx)
        return spanX to spanY
    }

    /** Max width/height in pixels a widget can have (fits on screen). */
    fun getMaxWidgetWidthPx(): Int = getSpanWidth(GRID_COLUMNS)
    fun getMaxWidgetHeightPx(): Int = getSpanHeight(GRID_ROWS)

    /**
     * Clamp requested widget size to fit on screen so widget never overflows.
     * Returns (clampedPixelWidth, clampedPixelHeight); use pxToDp for options passed to widget.
     */
    fun clampWidgetSizeToScreen(pixelWidth: Int, pixelHeight: Int): Pair<Int, Int> {
        val maxW = getMaxWidgetWidthPx()
        val maxH = getMaxWidgetHeightPx()
        return (pixelWidth.coerceIn(1, maxW) to pixelHeight.coerceIn(1, maxH))
    }
}