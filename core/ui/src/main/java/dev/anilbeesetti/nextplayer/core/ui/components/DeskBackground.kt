package dev.anilbeesetti.nextplayer.core.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import androidx.compose.foundation.layout.Spacer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlin.math.floor

/**
 * Full-screen wooden/felt desk background matching `design/views3.html` (#screen line 792).
 *
 * Renders all 5 layers once per `(size, density)` into a cached [ImageBitmap] and blits it
 * with zero per-frame allocations:
 * 1. Base radial gradient (140% x 90% at 50% 0%): #201910 -> #18130D (55%) -> #100D09 (100%).
 * 2. Warm center spotlight (75% x 50% at 50% 56%): rgba(255,190,110,.10) -> transparent (72%).
 * 3. Felt grain: 160x160 turbulence tile (baseFrequency .9, 2 octaves, seed 8, warm tint alpha .1).
 * 4. Wood planks: 384x512 tile starting at y=30dp (6x 64dp planks, grain .55/.011, seams & highlights).
 * 5. Top 30dp wooden strap with top/bottom lines and 6 brass rivets, repeating every 512dp vertically.
 */
@Composable
fun DeskBackground(
    modifier: Modifier = Modifier,
) {
    Spacer(
        modifier = modifier.drawWithCache {
            val wPx = size.width.toInt().coerceAtLeast(1)
            val hPx = size.height.toInt().coerceAtLeast(1)
            val d = density
            val deskBitmap = DeskTileCache.renderDesk(wPx, hPx, d)
            onDrawBehind {
                drawImage(deskBitmap)
            }
        },
    )
}

private object DeskTileCache {
    private var feltTile: Bitmap? = null
    private var woodGrainTile: Bitmap? = null
    private var cachedKey: Triple<Int, Int, Float>? = null
    private var cachedDesk: ImageBitmap? = null

    @Synchronized
    fun renderDesk(widthPx: Int, heightPx: Int, density: Float): ImageBitmap {
        val key = Triple(widthPx, heightPx, density)
        if (key == cachedKey) {
            cachedDesk?.let { return it }
        }
        val out = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(out)
        val w = widthPx.toFloat()
        val h = heightPx.toFloat()

        // 1. Base radial gradient: 140% x 90% at 50% 0%
        val baseGrad = RadialGradient(
            0f,
            0f,
            1f,
            intArrayOf(0xFF201910.toInt(), 0xFF18130D.toInt(), 0xFF100D09.toInt()),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
        baseGrad.setLocalMatrix(
            Matrix().apply {
                setScale(w * 1.40f, h * 0.90f)
                postTranslate(w * 0.50f, 0f)
            },
        )
        val basePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = baseGrad }
        canvas.drawRect(0f, 0f, w, h, basePaint)

        // 2. Warm spotlight radial: 75% x 50% at 50% 56%, rgba(255,190,110,.10) to transparent at 72%
        val spotGrad = RadialGradient(
            0f,
            0f,
            1f,
            intArrayOf(0x1AFFBE6E, 0x00FFBE6E, 0x00FFBE6E),
            floatArrayOf(0f, 0.72f, 1f),
            Shader.TileMode.CLAMP,
        )
        spotGrad.setLocalMatrix(
            Matrix().apply {
                setScale(w * 0.75f, h * 0.50f)
                postTranslate(w * 0.50f, h * 0.56f)
            },
        )
        val spotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = spotGrad }
        canvas.drawRect(0f, 0f, w, h, spotPaint)

        // 3. Felt grain: 160x160 tile, tiled across desk
        val felt = getOrCreateFeltTile()
        val feltShader = BitmapShader(felt, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
            setLocalMatrix(Matrix().apply { setScale(density, density) })
        }
        val feltPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply { shader = feltShader }
        canvas.drawRect(0f, 0f, w, h, feltPaint)

        // 4 & 5. Wood planks + strap + rivets: 384x512dp repeating tile
        val plankTile = createPlankAndStrapTile(density)
        val plankShader = BitmapShader(plankTile, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
        val plankPaint = Paint().apply { shader = plankShader }
        canvas.drawRect(0f, 0f, w, h, plankPaint)

        return out.asImageBitmap().also {
            cachedKey = key
            cachedDesk = it
        }
    }

    @Synchronized
    private fun getOrCreateFeltTile(): Bitmap {
        feltTile?.let { return it }
        val size = 160
        val pixels = IntArray(size * size)
        // baseFrequency = 0.9, numOctaves = 2, seed = 8
        // ColorMatrix: RGB = (0.6, 0.5, 0.35), A = 0.1 * noiseAlpha
        val rByte = (0.6f * 255f).toInt()
        val gByte = (0.5f * 255f).toInt()
        val bByte = (0.35f * 255f).toInt()
        for (y in 0 until size) {
            for (x in 0 until size) {
                val n = fbmTileable(x, y, size, size, freqX = 0.9f, freqY = 0.9f, octaves = 2, seed = 8)
                val a = (n * 0.10f * 255f).toInt().coerceIn(0, 255)
                pixels[y * size + x] = (a shl 24) or (rByte shl 16) or (gByte shl 8) or bByte
            }
        }
        return Bitmap.createBitmap(pixels, size, size, Bitmap.Config.ARGB_8888).also { feltTile = it }
    }

    @Synchronized
    private fun getOrCreateWoodGrainTile(): Bitmap {
        woodGrainTile?.let { return it }
        val w = 384
        val h = 482 // y=30..512
        val pixels = IntArray(w * h)
        // baseFrequency = (0.55, 0.011), numOctaves = 3, seed = 4, opacity = 0.55
        // ColorMatrix: RGB = (0.05, 0.03, 0.01), A = clamp(1.2 * n - 0.36, 0, 1) * 0.55
        val rByte = (0.05f * 255f).toInt()
        val gByte = (0.03f * 255f).toInt()
        val bByte = (0.01f * 255f).toInt()
        for (y in 0 until h) {
            for (x in 0 until w) {
                val n = fbmTileable(x, y, w, h, freqX = 0.55f, freqY = 0.011f, octaves = 3, seed = 4)
                val aVal = (1.2f * n - 0.36f).coerceIn(0f, 1f) * 0.55f
                val a = (aVal * 255f).toInt().coerceIn(0, 255)
                pixels[y * w + x] = (a shl 24) or (rByte shl 16) or (gByte shl 8) or bByte
            }
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888).also { woodGrainTile = it }
    }

    private fun createPlankAndStrapTile(density: Float): Bitmap {
        val tileW = (384f * density).toInt().coerceAtLeast(1)
        val tileH = (512f * density).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(tileW, tileH, Bitmap.Config.ARGB_8888)
        val c = AndroidCanvas(bmp)
        val dp = { v: Float -> v * density }

        val strapH = dp(30f)
        val plankAlphas = floatArrayOf(0.012f, 0.032f, 0.006f, 0.026f, 0.016f, 0.038f)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // 6 vertical planks 64dp wide starting at y=30dp
        for (i in 0 until 6) {
            paint.style = Paint.Style.FILL
            paint.color = ((plankAlphas[i] * 255f).toInt() shl 24) or 0xFFD9A0
            val x0 = dp(i * 64f)
            val x1 = dp((i + 1) * 64f)
            c.drawRect(x0, strapH, x1, tileH.toFloat(), paint)
        }

        // Wood grain turbulence over y=30..512dp
        val grain = getOrCreateWoodGrainTile()
        val grainShader = BitmapShader(grain, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT).apply {
            setLocalMatrix(
                Matrix().apply {
                    setScale(density, density)
                    postTranslate(0f, strapH)
                },
            )
        }
        val grainPaint = Paint(Paint.FILTER_BITMAP_FLAG).apply { shader = grainShader }
        c.drawRect(0f, strapH, tileW.toFloat(), tileH.toFloat(), grainPaint)

        // Plank vertical seams (2dp black 0.55) + 1dp #FFE2B0 0.05 highlight
        val seamPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2f)
            color = (0x8C shl 24) // 0.55 * 255 ≈ 140 (0x8C)
        }
        val hlPaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1f)
            color = (0x0D shl 24) or 0xFFE2B0 // 0.05 * 255 ≈ 13 (0x0D)
        }
        for (i in 0..6) {
            val sx = dp(i * 64f)
            c.drawLine(sx, strapH, sx, tileH.toFloat(), seamPaint)
            val hx = dp(i * 64f + 2f)
            c.drawLine(hx, strapH, hx, tileH.toFloat(), hlPaint)
        }

        // Top 30dp strap: black 0.26
        paint.style = Paint.Style.FILL
        paint.color = (0x42 shl 24) // 0.26 * 255 ≈ 66 (0x42)
        c.drawRect(0f, 0f, tileW.toFloat(), strapH, paint)

        // Strap top highlight line (y=0.5dp, #FFE2B0 0.07) and bottom line (y=31dp, 2dp black 0.55)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = dp(1f)
        paint.color = (0x12 shl 24) or 0xFFE2B0 // 0.07 * 255 ≈ 18 (0x12)
        c.drawLine(0f, dp(0.5f), tileW.toFloat(), dp(0.5f), paint)
        c.drawLine(0f, dp(31f), tileW.toFloat(), dp(31f), seamPaint)

        // 6 brass rivets at cx = 32 + 64*i
        paint.style = Paint.Style.FILL
        val rivetShadow = (0x73 shl 24) // 0.45 * 255 ≈ 115 (0x73)
        val rivetBrass = (0x99 shl 24) or 0x8D7F58 // 0.60 * 255 = 153 (0x99)
        val rivetHi = (0x66 shl 24) or 0xFFE9B8 // 0.40 * 255 = 102 (0x66)
        for (i in 0 until 6) {
            val cx = dp(32f + i * 64f)
            paint.color = rivetShadow
            c.drawCircle(cx, dp(17f), dp(3.4f), paint)
            paint.color = rivetBrass
            c.drawCircle(cx, dp(15f), dp(2.6f), paint)
            paint.color = rivetHi
            c.drawCircle(cx - dp(1f), dp(14.2f), dp(0.9f), paint)
        }

        return bmp
    }

    private fun fbmTileable(
        px: Int,
        py: Int,
        periodX: Int,
        periodY: Int,
        freqX: Float,
        freqY: Float,
        octaves: Int,
        seed: Int,
    ): Float {
        var sum = 0f
        var amp = 0.5f
        var norm = 0f
        var fx = freqX
        var fy = freqY
        for (o in 0 until octaves) {
            val pxPeriod = (periodX * fx).toInt().coerceAtLeast(1)
            val pyPeriod = (periodY * fy).toInt().coerceAtLeast(1)
            val x = px * fx
            val y = py * fy
            val x0 = floor(x).toInt()
            val y0 = floor(y).toInt()
            val tx = x - x0
            val ty = y - y0
            val sx = tx * tx * (3f - 2f * tx)
            val sy = ty * ty * (3f - 2f * ty)
            val ix0 = ((x0 % pxPeriod) + pxPeriod) % pxPeriod
            val ix1 = (ix0 + 1) % pxPeriod
            val iy0 = ((y0 % pyPeriod) + pyPeriod) % pyPeriod
            val iy1 = (iy0 + 1) % pyPeriod
            val n00 = hash2(ix0, iy0, seed + o * 131)
            val n10 = hash2(ix1, iy0, seed + o * 131)
            val n01 = hash2(ix0, iy1, seed + o * 131)
            val n11 = hash2(ix1, iy1, seed + o * 131)
            val nx0 = n00 + (n10 - n00) * sx
            val nx1 = n01 + (n11 - n01) * sx
            sum += (nx0 + (nx1 - nx0) * sy) * amp
            norm += amp
            amp *= 0.5f
            fx *= 2f
            fy *= 2f
        }
        return if (norm > 0f) (sum / norm).coerceIn(0f, 1f) else 0f
    }

    private fun hash2(x: Int, y: Int, seed: Int): Float {
        var h = x * 374761393 + y * 668265263 + seed * 1442695041
        h = (h xor (h ushr 13)) * 1274126177
        h = h xor (h ushr 16)
        return (h and 0x7FFFFFFF).toFloat() / 0x7FFFFFFF.toFloat()
    }
}
