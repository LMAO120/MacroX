package com.macrox.app

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityService.ScreenshotResult
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Point
import android.graphics.Rect
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Display
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import org.opencv.android.OpenCVLoader
import org.opencv.android.Utils
import org.opencv.core.Core
import org.opencv.core.CvType
import org.opencv.core.Mat
import org.opencv.core.Point as CvPoint
import org.opencv.imgproc.Imgproc
import kotlin.math.max

class MacroAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var running = false
    private var busy = false
    private var lastClickAt = 0L
    private val intervalMs = 1200L
    private val threshold = 0.88
    companion object {
        var instance: MacroAccessibilityService? = null
        var templateUri: Uri? = null
    }

    override fun onServiceConnected() { super.onServiceConnected(); instance = this; OpenCVLoader.initLocal() }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { stopLoop() }
    override fun onDestroy() { stopLoop(); if (instance === this) instance = null; super.onDestroy() }

    fun startImageLoop() {
        if (Build.VERSION.SDK_INT < 30) return
        if (templateUri == null || running) return
        running = true
        scan()
    }
    fun stopLoop() { running = false; handler.removeCallbacksAndMessages(null); busy = false }

    private fun scan() {
        if (!running || busy) return
        if (Build.VERSION.SDK_INT >= 30) {
            busy = true
            takeScreenshot(Display.DEFAULT_DISPLAY, mainExecutor, object : TakeScreenshotCallback {
                override fun onSuccess(result: ScreenshotResult) {
                    val buffer = result.hardwareBuffer
                    val bitmap = Bitmap.wrapHardwareBuffer(buffer, result.colorSpace)
                    buffer.close()
                    if (bitmap != null) {
                        try { findAndTap(bitmap) } catch (_: Exception) {}
                        bitmap.recycle()
                    }
                    busy = false
                    if (running) handler.postDelayed({ scan() }, 500)
                }
                override fun onFailure(errorCode: Int) {
                    busy = false
                    if (running) handler.postDelayed({ scan() }, 1500)
                }
            })
        }
    }

    private fun findAndTap(screen: Bitmap) {
        val uri = templateUri ?: return
        val input = contentResolver.openInputStream(uri) ?: return
        val template = BitmapFactory.decodeStream(input); input.close()
        if (template == null) return
        val sw=screen.width; val sh=screen.height
        if (template.width > sw || template.height > sh) { template.recycle(); return }
        val src=Mat(); val needle=Mat(); val result=Mat()
        try {
            Utils.bitmapToMat(screen, src); Utils.bitmapToMat(template, needle)
            Imgproc.cvtColor(src, src, Imgproc.COLOR_RGBA2GRAY)
            Imgproc.cvtColor(needle, needle, Imgproc.COLOR_RGBA2GRAY)
            Imgproc.matchTemplate(src, needle, result, Imgproc.TM_CCOEFF_NORMED)
            val mm=Core.minMaxLoc(result)
            val now=System.currentTimeMillis()
            if (mm.maxVal >= threshold && now-lastClickAt >= intervalMs) {
                val x=(mm.maxLoc.x + template.width/2.0).toFloat()
                val y=(mm.maxLoc.y + template.height/2.0).toFloat()
                tap(x,y); lastClickAt=now
            }
        } finally { src.release(); needle.release(); result.release(); template.recycle() }
    }

    private fun tap(x:Float,y:Float) {
        val path=Path().apply { moveTo(x,y) }
        val gesture=GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path,0,80))
            .build()
        dispatchGesture(gesture,null,null)
    }
}
