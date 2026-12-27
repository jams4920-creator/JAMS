package com.example.engine

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Shader
import com.example.model.SceneType
import com.example.model.WallpaperConfig
import com.example.model.WallpaperPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

private data class Star(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float,
    val layer: Int
)

private data class TouchRipple(
    var x: Float,
    var y: Float,
    var age: Float,
    val maxAge: Float,
    val color: Int
)

private data class Spark(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var age: Float,
    val maxAge: Float,
    val size: Float,
    val color: Int
)

private data class Node(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val phase: Float
)

private data class RainDrop(
    var x: Float,
    var y: Float,
    val speed: Float,
    val length: Float,
    val width: Float,
    val depth: Float,
    val colorIndex: Int
)

private data class Ember(
    var x: Float,
    var y: Float,
    val speed: Float,
    val drift: Float,
    val size: Float,
    val phase: Float,
    val isBokeh: Boolean
)

/**
 * High-performance procedural live wallpaper renderer shared by both Compose previews
 * and [com.example.wallpaper.AetherWallpaperService].
 */
class WallpaperRenderer {

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val addPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
    }
    private val addStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        xfermode = PorterDuffXfermode(PorterDuff.Mode.ADD)
    }
    private val ribbonPath = Path()
    private val polyPath = Path()

    private val rng = Random(42)
    private val stars = Array(90) { i ->
        Star(
            x = rng.nextFloat(),
            y = rng.nextFloat(),
            radius = 0.8f + rng.nextFloat() * 2.2f,
            speed = 0.4f + rng.nextFloat() * 1.4f,
            phase = rng.nextFloat() * (PI.toFloat() * 2f),
            layer = i % 3
        )
    }

    private val nodes = Array(38) {
        Node(
            x = rng.nextFloat(),
            y = rng.nextFloat(),
            vx = (rng.nextFloat() - 0.5f) * 0.032f,
            vy = (rng.nextFloat() - 0.5f) * 0.032f,
            phase = rng.nextFloat() * 6.28f
        )
    }

    private val rainDrops = Array(64) { i ->
        val depth = 0.3f + rng.nextFloat() * 0.7f
        RainDrop(
            x = rng.nextFloat(),
            y = rng.nextFloat(),
            speed = 0.16f + depth * 0.42f,
            length = 0.06f + depth * 0.14f,
            width = 1.4f + depth * 3.8f,
            depth = depth,
            colorIndex = i % 3
        )
    }

    private val embers = Array(65) { i ->
        val bokeh = i % 5 == 0
        Ember(
            x = rng.nextFloat(),
            y = rng.nextFloat(),
            speed = if (bokeh) 0.025f + rng.nextFloat() * 0.04f else 0.05f + rng.nextFloat() * 0.12f,
            drift = (rng.nextFloat() - 0.5f) * 0.06f,
            size = if (bokeh) 14f + rng.nextFloat() * 34f else 2f + rng.nextFloat() * 4.5f,
            phase = rng.nextFloat() * 6.28f,
            isBokeh = bokeh
        )
    }

    private val ripples = ArrayList<TouchRipple>(16)
    private val sparks = ArrayList<Spark>(80)

    private var lastTouchX = -1f
    private var lastTouchY = -1f
    private var touchActive = false
    private var simTime = 0f
    private var lastDragBurst = 0f

    // Cached background gradient to reduce allocations during static dimensions
    private var cachedBgWidth = 0f
    private var cachedBgHeight = 0f
    private var cachedBgTop = 0
    private var cachedBgBottom = 0
    private var cachedBgShader: LinearGradient? = null
    private var cachedVignetteShader: RadialGradient? = null

    fun onTouch(x: Float, y: Float, isDownOrMove: Boolean, isTap: Boolean, config: WallpaperConfig) {
        if (!config.touchEnabled) return
        touchActive = isDownOrMove
        lastTouchX = x
        lastTouchY = y
        val palette = config.palette
        if (isTap || (simTime - lastDragBurst > 0.08f && isDownOrMove)) {
            lastDragBurst = simTime
            if (ripples.size < 10) {
                val color = if (ripples.size % 2 == 0) palette.primary else palette.secondary
                ripples.add(TouchRipple(x, y, 0f, if (isTap) 1.35f else 0.9f, color))
            }
            if (config.particlesEnabled) {
                val count = if (isTap) 12 else 4
                repeat(count) {
                    if (sparks.size >= 70) return@repeat
                    val angle = rng.nextFloat() * 2f * PI.toFloat()
                    val spd = (45f + rng.nextFloat() * 140f) * if (isTap) 1.3f else 0.8f
                    val col = when (rng.nextInt(3)) {
                        0 -> palette.primary
                        1 -> palette.secondary
                        else -> palette.accent
                    }
                    sparks.add(
                        Spark(
                            x = x,
                            y = y,
                            vx = cos(angle) * spd,
                            vy = sin(angle) * spd,
                            age = 0f,
                            maxAge = 0.55f + rng.nextFloat() * 0.55f,
                            size = 2.5f + rng.nextFloat() * 4f,
                            color = col
                        )
                    )
                }
            }
        }
    }

    fun releaseTouch() {
        touchActive = false
    }

    /**
     * Renders a single frame into [canvas].
     * @param deltaSec elapsed seconds since last frame (clamped internally for stability)
     * @param tiltX normalized tilt in [-1, 1] for parallax X
     * @param tiltY normalized tilt in [-1, 1] for parallax Y
     */
    fun draw(
        canvas: Canvas,
        width: Float,
        height: Float,
        deltaSec: Float,
        config: WallpaperConfig,
        tiltX: Float = 0f,
        tiltY: Float = 0f,
        isThumbnail: Boolean = false
    ) {
        if (width <= 1f || height <= 1f) return
        val dt = deltaSec.coerceIn(0f, 0.05f)
        val scaledDt = dt * config.speed.coerceIn(0.15f, 2.8f)
        simTime += scaledDt

        val palette = config.palette
        val px = if (config.parallaxEnabled && !isThumbnail) tiltX.coerceIn(-1f, 1f) else 0f
        val py = if (config.parallaxEnabled && !isThumbnail) tiltY.coerceIn(-1f, 1f) else 0f

        drawBackground(canvas, width, height, palette)

        when (config.scene) {
            SceneType.AURORA -> drawAurora(canvas, width, height, palette, config, px, py, isThumbnail)
            SceneType.NEBULA -> drawNebula(canvas, width, height, palette, config, px, py, isThumbnail)
            SceneType.LIQUID -> drawLiquid(canvas, width, height, palette, config, px, py, isThumbnail)
            SceneType.SILK_WAVES -> drawSilkWaves(canvas, width, height, palette, config, px, py, isThumbnail)
            SceneType.QUANTUM_GRID -> drawQuantumGrid(canvas, width, height, scaledDt, palette, config, px, py, isThumbnail)
            SceneType.EMBER_RAIN -> drawEmberRain(canvas, width, height, scaledDt, palette, config, px, py, isThumbnail)
            SceneType.NEON_STORM -> drawNeonStorm(canvas, width, height, scaledDt, palette, config, px, py, isThumbnail)
            SceneType.PRISM_TUNNEL -> drawPrismTunnel(canvas, width, height, palette, config, px, py, isThumbnail)
        }

        if (config.touchEnabled && !isThumbnail) {
            updateAndDrawTouchEffects(canvas, dt, config.glow)
        }

        if (config.vignetteEnabled) {
            drawVignette(canvas, width, height)
        }
    }

    private fun drawBackground(canvas: Canvas, w: Float, h: Float, palette: WallpaperPalette) {
        if (cachedBgShader == null || cachedBgWidth != w || cachedBgHeight != h ||
            cachedBgTop != palette.bgTop || cachedBgBottom != palette.bgBottom
        ) {
            cachedBgWidth = w
            cachedBgHeight = h
            cachedBgTop = palette.bgTop
            cachedBgBottom = palette.bgBottom
            cachedBgShader = LinearGradient(
                0f, 0f, w * 0.45f, h,
                intArrayOf(palette.bgTop, blendColors(palette.bgTop, palette.bgBottom, 0.55f), palette.bgBottom),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            cachedVignetteShader = RadialGradient(
                w * 0.5f, h * 0.5f, hypot(w, h) * 0.62f,
                intArrayOf(Color.TRANSPARENT, Color.argb(65, 2, 4, 10), Color.argb(175, 2, 3, 8)),
                floatArrayOf(0.45f, 0.78f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        bgPaint.shader = cachedBgShader
        canvas.drawRect(0f, 0f, w, h, bgPaint)
    }

    private fun drawVignette(canvas: Canvas, w: Float, h: Float) {
        fillPaint.shader = cachedVignetteShader
        fillPaint.alpha = 255
        canvas.drawRect(0f, 0f, w, h, fillPaint)
        fillPaint.shader = null
    }

    private fun drawStarfield(
        canvas: Canvas,
        w: Float,
        h: Float,
        px: Float,
        py: Float,
        alphaScale: Float,
        count: Int
    ) {
        val safeCount = count.coerceAtMost(stars.size)
        for (i in 0 until safeCount) {
            val s = stars[i]
            val parallax = (s.layer + 1) * 14f
            val sx = ((s.x * w + px * parallax + w * 2f) % w)
            val sy = ((s.y * h + py * parallax + h * 2f) % h)
            val twinkle = 0.35f + 0.65f * (0.5f + 0.5f * sin(simTime * s.speed + s.phase))
            fillPaint.shader = null
            fillPaint.color = Color.argb(
                (twinkle * 210 * alphaScale).toInt().coerceIn(0, 255),
                235, 245, 255
            )
            canvas.drawCircle(sx, sy, s.radius, fillPaint)
        }
    }

    private fun drawGlowOrb(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        color: Int,
        alpha: Float
    ) {
        if (radius <= 2f || alpha <= 0.01f) return
        val a = (alpha * 255f).toInt().coerceIn(0, 255)
        addPaint.shader = RadialGradient(
            cx, cy, radius,
            intArrayOf(withAlpha(color, a), withAlpha(color, (a * 0.42f).toInt()), Color.TRANSPARENT),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx, cy, radius, addPaint)
        addPaint.shader = null
    }

    // 1. AURORA BOREAL
    private fun drawAurora(
        canvas: Canvas, w: Float, h: Float,
        palette: WallpaperPalette, config: WallpaperConfig,
        px: Float, py: Float, isThumb: Boolean
    ) {
        val starCount = if (config.particlesEnabled) (if (isThumb) 28 else 72) else 16
        drawStarfield(canvas, w, h, px, py, 0.85f, starCount)

        // Subtle horizon atmospheric glow
        val horizonY = h * 0.78f + py * 12f
        drawGlowOrb(canvas, w * 0.32f + px * 18f, h * 0.25f, max(w, h) * 0.55f, palette.primary, 0.24f * config.glow)
        drawGlowOrb(canvas, w * 0.74f - px * 14f, h * 0.38f, max(w, h) * 0.48f, palette.secondary, 0.22f * config.glow)

        val curtainCount = (3 + (config.intensity * 4f).toInt()).coerceIn(3, 6)
        val steps = if (isThumb) 22 else 36
        for (c in 0 until curtainCount) {
            val depth = c.toFloat() / max(1, curtainCount - 1)
            val baseY = h * (0.28f + depth * 0.34f) + py * (18f + c * 8f)
            val amp = h * (0.06f + config.intensity * 0.065f)
            val freq = 1.6f + c * 0.48f
            val speed = simTime * (0.55f + c * 0.14f)
            val color = when (c % 3) {
                0 -> palette.primary
                1 -> palette.accent
                else -> palette.secondary
            }

            ribbonPath.reset()
            ribbonPath.moveTo(-20f, horizonY + h * 0.12f)
            for (i in 0..steps) {
                val t = i.toFloat() / steps
                val x = t * (w + 40f) - 20f
                val wave = sin(t * PI.toFloat() * freq + speed + c * 1.3f) * amp +
                    cos(t * PI.toFloat() * (freq * 0.6f) - speed * 0.7f) * (amp * 0.45f)
                ribbonPath.lineTo(x, baseY + wave + px * 14f * (t - 0.5f))
            }
            ribbonPath.lineTo(w + 20f, horizonY + h * 0.12f)
            ribbonPath.close()

            val alphaTop = ((0.18f + config.glow * 0.34f) * (1f - depth * 0.35f) * 255f).toInt().coerceIn(0, 220)
            addPaint.shader = LinearGradient(
                0f, baseY - amp * 1.2f, 0f, baseY + h * 0.34f,
                intArrayOf(
                    withAlpha(color, (alphaTop * 0.15f).toInt()),
                    withAlpha(color, alphaTop),
                    withAlpha(blendColors(color, palette.secondary, 0.5f), (alphaTop * 0.45f).toInt()),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.25f, 0.62f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(ribbonPath, addPaint)
        }
        addPaint.shader = null

        // Soft glowing ridge silhouettes at bottom
        ribbonPath.reset()
        ribbonPath.moveTo(0f, h)
        for (i in 0..16) {
            val t = i / 16f
            val ridgeY = h * 0.87f + sin(t * 7f + 1.2f) * h * 0.032f + cos(t * 13f) * h * 0.012f + py * 8f
            ribbonPath.lineTo(t * w, ridgeY)
        }
        ribbonPath.lineTo(w, h)
        ribbonPath.close()
        fillPaint.shader = null
        fillPaint.color = withAlpha(palette.bgTop, 235)
        canvas.drawPath(ribbonPath, fillPaint)
    }

    // 2. NEBULOSA VIVA
    private fun drawNebula(
        canvas: Canvas, w: Float, h: Float,
        palette: WallpaperPalette, config: WallpaperConfig,
        px: Float, py: Float, isThumb: Boolean
    ) {
        val starCount = if (isThumb) 36 else (45 + (config.particlesEnabled.compareTo(false) * 45))
        drawStarfield(canvas, w, h, px * 1.3f, py * 1.3f, 0.95f, starCount)

        val cx = w * 0.5f + px * 26f
        val cy = h * 0.48f + py * 26f
        val minDim = min(w, h)
        val cloudCount = (4 + (config.intensity * 4f).toInt()).coerceIn(4, 7)

        for (i in 0 until cloudCount) {
            val angle = simTime * (0.22f + i * 0.07f) * (if (i % 2 == 0) 1f else -1f) + i * 1.1f
            val orbit = minDim * (0.08f + (i % 3) * 0.14f)
            val ox = cx + cos(angle) * orbit
            val oy = cy + sin(angle * 0.9f) * orbit * 0.85f
            val rad = minDim * (0.36f + 0.12f * sin(simTime * 0.6f + i)) * (0.85f + config.intensity * 0.35f)
            val col = when (i % 3) {
                0 -> palette.primary
                1 -> palette.secondary
                else -> palette.accent
            }
            drawGlowOrb(canvas, ox, oy, rad, col, 0.28f * config.glow)
        }

        // Luminous orbital dust rings
        val ringCount = if (isThumb) 2 else 3
        for (r in 0 until ringCount) {
            val rx = minDim * (0.28f + r * 0.13f)
            val ry = rx * 0.34f
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(-22f + r * 14f + simTime * (4f + r * 2f))
            addStrokePaint.strokeWidth = 2f + config.glow * 2.5f
            addStrokePaint.color = withAlpha(
                if (r % 2 == 0) palette.accent else palette.primary,
                ((0.18f + config.glow * 0.22f) * 255f).toInt()
            )
            canvas.drawOval(-rx, -ry, rx, ry, addStrokePaint)
            canvas.restore()
        }

        // Core star glow
        drawGlowOrb(canvas, cx, cy, minDim * 0.24f, palette.accent, 0.42f * config.glow)
        drawGlowOrb(canvas, cx, cy, minDim * 0.08f, Color.WHITE, 0.72f * config.glow)
    }

    // 3. FLUJO LÍQUIDO
    private fun drawLiquid(
        canvas: Canvas, w: Float, h: Float,
        palette: WallpaperPalette, config: WallpaperConfig,
        px: Float, py: Float, isThumb: Boolean
    ) {
        val minDim = min(w, h)
        val blobCount = (5 + (config.intensity * 5f).toInt()).coerceIn(5, 9)

        for (i in 0 until blobCount) {
            val phase = i * 1.47f
            var bx = w * (0.5f + 0.36f * sin(simTime * (0.34f + i * 0.05f) + phase)) + px * (10f + i * 4f)
            var by = h * (0.5f + 0.34f * cos(simTime * (0.28f + i * 0.06f) + phase * 1.3f)) + py * (10f + i * 4f)

            // Magnetic pull toward finger when dragging
            if (touchActive && config.touchEnabled && !isThumb && lastTouchX >= 0f) {
                val dx = lastTouchX - bx
                val dy = lastTouchY - by
                val dist = hypot(dx, dy)
                if (dist < minDim * 0.85f && dist > 1f) {
                    val pull = (1f - dist / (minDim * 0.85f)) * 0.28f
                    bx += dx * pull
                    by += dy * pull
                }
            }

            val rad = minDim * (0.22f + 0.11f * sin(simTime * 0.55f + phase)) * (0.85f + config.intensity * 0.35f)
            val color = when (i % 3) {
                0 -> palette.primary
                1 -> palette.secondary
                else -> palette.accent
            }
            drawGlowOrb(canvas, bx, by, rad * 1.35f, color, 0.32f * config.glow)

            // Crisp translucent liquid bubble interior
            fillPaint.shader = RadialGradient(
                bx - rad * 0.22f, by - rad * 0.22f, rad * 0.92f,
                intArrayOf(
                    withAlpha(blendColors(color, Color.WHITE, 0.35f), (0.58f * 255).toInt()),
                    withAlpha(color, (0.36f * 255).toInt()),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.58f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(bx, by, rad * 0.88f, fillPaint)
            fillPaint.shader = null
        }

        if (config.particlesEnabled) {
            drawStarfield(canvas, w, h, px * 0.6f, py * 0.6f, 0.45f, if (isThumb) 14 else 35)
        }
    }

    // 4. OLAS DE SEDA
    private fun drawSilkWaves(
        canvas: Canvas, w: Float, h: Float,
        palette: WallpaperPalette, config: WallpaperConfig,
        px: Float, py: Float, isThumb: Boolean
    ) {
        val waveCount = (5 + (config.intensity * 7f).toInt()).coerceIn(5, 11)
        val steps = if (isThumb) 24 else 48
        drawGlowOrb(canvas, w * 0.5f + px * 20f, h * 0.5f + py * 20f, max(w, h) * 0.55f, palette.secondary, 0.16f * config.glow)

        for (i in 0 until waveCount) {
            val f = i.toFloat() / max(1, waveCount - 1)
            val color = when {
                f < 0.5f -> blendColors(palette.primary, palette.secondary, f * 2f)
                else -> blendColors(palette.secondary, palette.accent, (f - 0.5f) * 2f)
            }
            val baseY = h * (0.20f + f * 0.62f) + py * (f - 0.5f) * 34f
            val amp = h * (0.045f + config.intensity * 0.055f) * (0.8f + 0.35f * sin(f * PI.toFloat()))
            val phase = simTime * (0.85f + f * 0.35f) + i * 0.48f

            ribbonPath.reset()
            for (s in 0..steps) {
                val t = s.toFloat() / steps
                val x = t * (w + 24f) - 12f
                val y = baseY +
                    sin(t * 2.4f * PI.toFloat() + phase) * amp +
                    cos(t * 4.2f * PI.toFloat() - phase * 0.65f) * (amp * 0.32f) +
                    px * 18f * (t - 0.5f)
                if (s == 0) ribbonPath.moveTo(x, y) else ribbonPath.lineTo(x, y)
            }

            // Soft glowing under-stroke
            addStrokePaint.strokeWidth = (10f + config.glow * 14f) * (0.65f + (1f - f) * 0.45f)
            addStrokePaint.color = withAlpha(color, ((0.10f + config.glow * 0.12f) * 255f).toInt())
            canvas.drawPath(ribbonPath, addStrokePaint)

            // Crisp luminous silk filament
            addStrokePaint.strokeWidth = 1.8f + config.glow * 2.0f
            addStrokePaint.color = withAlpha(blendColors(color, Color.WHITE, 0.28f), ((0.42f + config.glow * 0.36f) * 255f).toInt())
            canvas.drawPath(ribbonPath, addStrokePaint)
        }

        if (config.particlesEnabled) {
            drawStarfield(canvas, w, h, px, py, 0.42f, if (isThumb) 12 else 28)
        }
    }

    // 5. RED CUÁNTICA
    private fun drawQuantumGrid(
        canvas: Canvas, w: Float, h: Float, dt: Float,
        palette: WallpaperPalette, config: WallpaperConfig,
        px: Float, py: Float, isThumb: Boolean
    ) {
        val activeCount = if (isThumb) 16 else (18 + (config.intensity * 20f).toInt()).coerceIn(18, nodes.size)
        val linkDist = min(w, h) * (0.28f + config.intensity * 0.14f)

        for (i in 0 until activeCount) {
            val n = nodes[i]
            n.x += n.vx * dt * 2.2f
            n.y += n.vy * dt * 2.2f
            if (n.x < 0.02f || n.x > 0.98f) n.vx = -n.vx
            if (n.y < 0.02f || n.y > 0.98f) n.vy = -n.vy
            n.x = n.x.coerceIn(0.02f, 0.98f)
            n.y = n.y.coerceIn(0.02f, 0.98f)
        }

        drawGlowOrb(canvas, w * 0.5f + px * 16f, h * 0.5f + py * 16f, max(w, h) * 0.5f, palette.primary, 0.14f * config.glow)

        // Draw edges
        addStrokePaint.strokeWidth = 1.6f
        for (i in 0 until activeCount) {
            val a = nodes[i]
            val ax = a.x * w + px * 18f * (if (i % 2 == 0) 1f else 0.5f)
            val ay = a.y * h + py * 18f * (if (i % 2 == 0) 1f else 0.5f)

            for (j in i + 1 until activeCount) {
                val b = nodes[j]
                val bx = b.x * w + px * 18f * (if (j % 2 == 0) 1f else 0.5f)
                val by = b.y * h + py * 18f * (if (j % 2 == 0) 1f else 0.5f)
                val dist = hypot(bx - ax, by - ay)
                if (dist < linkDist) {
                    val strength = 1f - dist / linkDist
                    val col = blendColors(palette.primary, palette.secondary, strength)
                    addStrokePaint.color = withAlpha(col, (strength * (0.42f + config.glow * 0.35f) * 255f).toInt())
                    canvas.drawLine(ax, ay, bx, by, addStrokePaint)
                }
            }

            // Connect toward active finger
            if (touchActive && config.touchEnabled && !isThumb && lastTouchX >= 0f) {
                val td = hypot(lastTouchX - ax, lastTouchY - ay)
                val maxTouchDist = linkDist * 1.35f
                if (td < maxTouchDist) {
                    val strength = 1f - td / maxTouchDist
                    addStrokePaint.color = withAlpha(palette.accent, (strength * 0.8f * 255f).toInt())
                    canvas.drawLine(ax, ay, lastTouchX, lastTouchY, addStrokePaint)
                }
            }
        }

        // Draw glowing nodes
        for (i in 0 until activeCount) {
            val n = nodes[i]
            val nx = n.x * w + px * 18f * (if (i % 2 == 0) 1f else 0.5f)
            val ny = n.y * h + py * 18f * (if (i % 2 == 0) 1f else 0.5f)
            val pulse = 0.7f + 0.3f * sin(simTime * 2.6f + n.phase)
            val col = if (i % 3 == 0) palette.accent else if (i % 2 == 0) palette.primary else palette.secondary
            drawGlowOrb(canvas, nx, ny, (10f + config.glow * 14f) * pulse, col, 0.45f)
            fillPaint.shader = null
            fillPaint.color = withAlpha(Color.WHITE, 225)
            canvas.drawCircle(nx, ny, (2.2f + pulse * 1.5f), fillPaint)
        }
    }

    // 6. LLUVIA DE FUEGO
    private fun drawEmberRain(
        canvas: Canvas, w: Float, h: Float, dt: Float,
        palette: WallpaperPalette, config: WallpaperConfig,
        px: Float, py: Float, isThumb: Boolean
    ) {
        // Warm rising base haze
        addPaint.shader = LinearGradient(
            0f, h * 0.45f, 0f, h,
            intArrayOf(Color.TRANSPARENT, withAlpha(palette.secondary, (0.20f * config.glow * 255f).toInt()), withAlpha(palette.primary, (0.36f * config.glow * 255f).toInt())),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w, h, addPaint)
        addPaint.shader = null

        val count = if (isThumb) 26 else (28 + (config.intensity * 37f).toInt()).coerceIn(28, embers.size)
        for (i in 0 until count) {
            val e = embers[i]
            e.y -= e.speed * dt
            e.x += (sin(simTime * 1.3f + e.phase) * 0.025f + e.drift) * dt
            if (e.y < -0.08f) {
                e.y = 1.06f
                e.x = rng.nextFloat()
            }
            if (e.x < -0.08f) e.x = 1.06f
            if (e.x > 1.08f) e.x = -0.06f

            val ex = e.x * w + px * (if (e.isBokeh) 24f else 12f)
            val ey = e.y * h + py * (if (e.isBokeh) 24f else 12f)
            val fade = (1f - (1f - e.y).coerceIn(0f, 1f) * 0.65f)
            val col = when (i % 3) {
                0 -> palette.primary
                1 -> palette.secondary
                else -> palette.accent
            }
            if (e.isBokeh) {
                drawGlowOrb(canvas, ex, ey, e.size * (0.85f + config.glow * 0.4f), col, 0.24f * fade * config.glow)
            } else {
                val pulse = 0.65f + 0.35f * sin(simTime * 5f + e.phase)
                drawGlowOrb(canvas, ex, ey, e.size * (2.6f + config.glow * 2.2f), col, 0.48f * fade * pulse)
                fillPaint.shader = null
                fillPaint.color = withAlpha(blendColors(col, Color.WHITE, 0.55f), (235 * fade).toInt())
                canvas.drawCircle(ex, ey, e.size * 0.7f * pulse, fillPaint)
            }
        }
    }

    // 7. TORMENTA NEÓN
    private fun drawNeonStorm(
        canvas: Canvas, w: Float, h: Float, dt: Float,
        palette: WallpaperPalette, config: WallpaperConfig,
        px: Float, py: Float, isThumb: Boolean
    ) {
        drawGlowOrb(canvas, w * 0.5f + px * 20f, h * 0.16f + py * 10f, w * 0.7f, palette.primary, 0.16f * config.glow)
        val count = if (isThumb) 26 else (28 + (config.intensity * 36f).toInt()).coerceIn(28, rainDrops.size)

        for (i in 0 until count) {
            val d = rainDrops[i]
            d.y += d.speed * dt * (0.85f + config.intensity * 0.45f)
            if (d.y - d.length > 1.05f) {
                d.y = -0.02f - rng.nextFloat() * 0.2f
                d.x = rng.nextFloat()
            }
            val x = d.x * w + px * 26f * d.depth
            val tailY = (d.y - d.length) * h + py * 12f * d.depth
            val headY = d.y * h + py * 12f * d.depth
            val col = when (d.colorIndex) {
                0 -> palette.primary
                1 -> palette.secondary
                else -> palette.accent
            }
            val alpha = (0.35f + d.depth * 0.55f) * (0.7f + config.glow * 0.3f)

            addStrokePaint.strokeWidth = d.width * (if (isThumb) 0.7f else 1f)
            addStrokePaint.shader = LinearGradient(
                x, tailY, x, headY,
                intArrayOf(Color.TRANSPARENT, withAlpha(col, (alpha * 185f).toInt()), withAlpha(Color.WHITE, (alpha * 225f).toInt())),
                floatArrayOf(0f, 0.75f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawLine(x, tailY, x, headY, addStrokePaint)
            addStrokePaint.shader = null

            if (config.particlesEnabled) {
                drawGlowOrb(canvas, x, headY, d.width * (3.2f + config.glow * 2.5f), col, 0.38f * alpha)
            }
        }
    }

    // 8. TÚNEL PRISMÁTICO
    private fun drawPrismTunnel(
        canvas: Canvas, w: Float, h: Float,
        palette: WallpaperPalette, config: WallpaperConfig,
        px: Float, py: Float, isThumb: Boolean
    ) {
        val cx = w * 0.5f + px * 42f
        val cy = h * 0.5f + py * 42f
        val maxRad = hypot(w, h) * 0.65f
        val ringCount = if (isThumb) 10 else (10 + (config.intensity * 10f).toInt()).coerceIn(10, 20)
        val sides = 6

        drawGlowOrb(canvas, cx, cy, maxRad * 0.35f, palette.primary, 0.25f * config.glow)

        for (i in 0 until ringCount) {
            val raw = ((i.toFloat() / ringCount) + simTime * 0.24f) % 1f
            val perspective = raw * raw
            val rad = maxRad * perspective + 4f
            val rot = simTime * 0.38f + raw * 1.9f
            val alpha = (raw * (1f - raw * 0.18f)).coerceIn(0f, 1f)
            val col = when (i % 3) {
                0 -> palette.primary
                1 -> palette.secondary
                else -> palette.accent
            }

            polyPath.reset()
            for (s in 0 until sides) {
                val a = rot + s * (2f * PI.toFloat() / sides)
                val vx = cx + cos(a) * rad
                val vy = cy + sin(a) * rad
                if (s == 0) polyPath.moveTo(vx, vy) else polyPath.lineTo(vx, vy)
            }
            polyPath.close()

            addStrokePaint.strokeWidth = (1.5f + raw * 4.5f) * (0.75f + config.glow * 0.45f)
            addStrokePaint.color = withAlpha(col, (alpha * (0.55f + config.glow * 0.38f) * 255f).toInt())
            canvas.drawPath(polyPath, addStrokePaint)
        }

        if (config.particlesEnabled) {
            drawStarfield(canvas, w, h, px * 1.4f, py * 1.4f, 0.65f, if (isThumb) 16 else 42)
        }
    }

    private fun updateAndDrawTouchEffects(canvas: Canvas, dt: Float, glow: Float) {
        val rIter = ripples.iterator()
        while (rIter.hasNext()) {
            val r = rIter.next()
            r.age += dt
            if (r.age >= r.maxAge) {
                rIter.remove()
                continue
            }
            val p = r.age / r.maxAge
            val eased = 1f - (1f - p) * (1f - p)
            val radius = 14f + eased * 180f
            val alpha = (1f - p) * (0.55f + glow * 0.35f)
            addStrokePaint.strokeWidth = (6f * (1f - p) + 1.5f)
            addStrokePaint.color = withAlpha(r.color, (alpha * 255f).toInt().coerceIn(0, 255))
            canvas.drawCircle(r.x, r.y, radius, addStrokePaint)
            drawGlowOrb(canvas, r.x, r.y, radius * 0.55f, r.color, alpha * 0.28f)
        }

        val sIter = sparks.iterator()
        while (sIter.hasNext()) {
            val s = sIter.next()
            s.age += dt
            if (s.age >= s.maxAge) {
                sIter.remove()
                continue
            }
            s.x += s.vx * dt
            s.y += s.vy * dt
            s.vx *= 0.96f
            s.vy *= 0.96f
            val p = s.age / s.maxAge
            val alpha = 1f - p
            drawGlowOrb(canvas, s.x, s.y, s.size * 2.8f * alpha, s.color, alpha * 0.65f)
            fillPaint.shader = null
            fillPaint.color = withAlpha(Color.WHITE, (alpha * 235f).toInt().coerceIn(0, 255))
            canvas.drawCircle(s.x, s.y, s.size * 0.5f * alpha, fillPaint)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
    }

    private fun blendColors(c1: Int, c2: Int, ratio: Float): Int {
        val t = ratio.coerceIn(0f, 1f)
        val r = (Color.red(c1) + (Color.red(c2) - Color.red(c1)) * t).toInt()
        val g = (Color.green(c1) + (Color.green(c2) - Color.green(c1)) * t).toInt()
        val b = (Color.blue(c1) + (Color.blue(c2) - Color.blue(c1)) * t).toInt()
        return Color.rgb(r, g, b)
    }

    companion object {
        fun computeAspectPreviewRadius(w: Float, h: Float): Float = sqrt(w * h) * 0.5f
    }
}
