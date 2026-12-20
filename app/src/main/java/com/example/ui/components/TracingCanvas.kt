package com.example.ui.components

import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.NormPoint
import com.example.model.toBanglaDigit
import com.example.ui.DrawnStroke
import com.example.ui.theme.AmberGold
import com.example.ui.theme.IndigoBorder
import com.example.ui.theme.OrangeAccent
import com.example.ui.theme.OrangeSurface
import com.example.ui.theme.RosePink
import com.example.ui.theme.RosePinkBright
import com.example.ui.theme.Slate300
import com.example.ui.theme.Slate500
import com.example.ui.theme.Slate600
import com.example.ui.theme.SurfaceWhite
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

@Composable
fun TracingCanvas(
    charText: String,
    guideStrokes: List<List<NormPoint>>,
    drawnStrokes: List<DrawnStroke>,
    brushColor: Color,
    brushSizeDp: Float,
    isEraser: Boolean,
    isEditMode: Boolean,
    demoTriggerId: Long,
    onStrokeCommitted: (DrawnStroke) -> Unit,
    onEditorStrokeCommitted: (List<NormPoint>) -> Unit,
    onDemoFinished: () -> Unit,
    onUserTouchStart: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val bengaliTypeface = remember(context) {
        try {
            ResourcesCompat.getFont(context, R.font.hind_siliguri_bold) ?: Typeface.DEFAULT_BOLD
        } catch (_: Throwable) {
            Typeface.DEFAULT_BOLD
        }
    }

    val activePoints = remember { mutableStateListOf<NormPoint>() }
    var activeCanvasWidth by remember { mutableStateOf(1f) }
    var activeCanvasHeight by remember { mutableStateOf(1f) }

    // Demo animation progress across all strokes or sweep (0f..1f)
    val demoProgress = remember { Animatable(0f) }
    var isDemoActive by remember { mutableStateOf(false) }

    LaunchedEffect(demoTriggerId) {
        if (demoTriggerId == 0L) {
            isDemoActive = false
            demoProgress.snapTo(0f)
            return@LaunchedEffect
        }
        isDemoActive = true
        demoProgress.snapTo(0f)
        val durationMs = if (guideStrokes.isNotEmpty()) {
            (guideStrokes.size * 1200).coerceIn(1400, 5200)
        } else {
            1600
        }
        demoProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = durationMs, easing = LinearEasing)
        )
        delay(650L)
        isDemoActive = false
        onDemoFinished()
    }

    val borderColor = if (isEditMode) OrangeAccent else IndigoBorder
    val bgColor = if (isEditMode) OrangeSurface else SurfaceWhite
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .border(
                width = if (isEditMode) 2.5.dp else 2.dp,
                color = borderColor,
                shape = shape
            )
            .testTag("tracing_canvas")
    ) {
        // Layer 1: Grid + Faint Character Silhouette + Dashed Outline + Direction Arrows
        Canvas(modifier = Modifier.fillMaxSize()) {
            activeCanvasWidth = size.width.coerceAtLeast(1f)
            activeCanvasHeight = size.height.coerceAtLeast(1f)

            drawNotebookGrid()
            drawCharacterGuide(charText, bengaliTypeface)

            guideStrokes.forEachIndexed { index, stroke ->
                drawArrowedStroke(
                    normPoints = stroke,
                    stepNumber = index + 1,
                    lineColor = if (isEditMode) Slate600 else Slate500,
                    typeface = bengaliTypeface
                )
            }

            // Live editor preview stroke while dragging
            if (isEditMode && activePoints.size >= 2) {
                drawArrowedStroke(
                    normPoints = activePoints.toList(),
                    stepNumber = guideStrokes.size + 1,
                    lineColor = OrangeAccent,
                    typeface = bengaliTypeface
                )
            }
        }

        // Layer 2: User Drawing Layer with Offscreen Compositing so Eraser ONLY clears ink
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                .pointerInput(isEditMode, brushColor, brushSizeDp, isEraser, charText) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        onUserTouchStart()
                        isDemoActive = false
                        activePoints.clear()

                        val w = size.width.coerceAtLeast(1).toFloat()
                        val h = size.height.coerceAtLeast(1).toFloat()
                        activePoints.add(
                            NormPoint(
                                (down.position.x / w).coerceIn(0f, 1f),
                                (down.position.y / h).coerceIn(0f, 1f)
                            )
                        )

                        do {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) {
                                change.consume()
                                break
                            }
                            change.consume()
                            val nx = (change.position.x / w).coerceIn(0f, 1f)
                            val ny = (change.position.y / h).coerceIn(0f, 1f)
                            val last = activePoints.lastOrNull()
                            val minDistPx = if (isEditMode) 10f else 3f
                            if (last == null || hypot((nx - last.x) * w, (ny - last.y) * h) >= minDistPx) {
                                activePoints.add(NormPoint(nx, ny))
                            }
                        } while (true)

                        if (activePoints.isNotEmpty()) {
                            val captured = activePoints.toList()
                            if (isEditMode) {
                                if (captured.size >= 2) {
                                    onEditorStrokeCommitted(captured)
                                }
                            } else {
                                onStrokeCommitted(
                                    DrawnStroke(
                                        points = captured,
                                        color = brushColor,
                                        strokeWidthDp = brushSizeDp,
                                        isEraser = isEraser
                                    )
                                )
                            }
                        }
                        activePoints.clear()
                    }
                }
        ) {
            if (!isEditMode) {
                drawnStrokes.forEach { stroke ->
                    drawUserStroke(stroke)
                }
                if (activePoints.isNotEmpty()) {
                    drawUserStroke(
                        DrawnStroke(
                            points = activePoints.toList(),
                            color = brushColor,
                            strokeWidthDp = brushSizeDp,
                            isEraser = isEraser
                        )
                    )
                }
            }
        }

        // Layer 3: Animated Direction Demo Overlay
        if (isDemoActive) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = demoProgress.value
                if (guideStrokes.isNotEmpty()) {
                    drawStrokePathDemo(guideStrokes, p)
                } else {
                    drawSweepRevealDemo(charText, bengaliTypeface, p)
                }
            }
        }
    }
}

private fun DrawScope.drawNotebookGrid() {
    val step = 28.dp.toPx()
    val gridColor = Slate300.copy(alpha = 0.42f)
    var x = step
    while (x < size.width) {
        drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
        x += step
    }
    var y = step
    while (y < size.height) {
        drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        y += step
    }
}

private fun DrawScope.drawCharacterGuide(charText: String, typeface: Typeface) {
    val isMulti = charText.length > 1
    val fontSizePx = min(size.width, size.height) * (if (isMulti) 0.62f else 0.78f)
    val cx = size.width / 2f
    val cy = size.height / 2f + fontSizePx * 0.05f

    val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textSize = fontSizePx
        textAlign = Paint.Align.CENTER
        style = Paint.Style.FILL
        color = android.graphics.Color.argb(135, 226, 232, 240)
    }

    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textSize = fontSizePx
        textAlign = Paint.Align.CENTER
        style = Paint.Style.STROKE
        strokeWidth = 3.2.dp.toPx()
        color = android.graphics.Color.rgb(148, 163, 184)
        pathEffect = DashPathEffect(floatArrayOf(9.dp.toPx(), 8.dp.toPx()), 0f)
    }

    val fm = fillPaint.fontMetrics
    val baselineY = cy - (fm.ascent + fm.descent) / 2f

    drawContext.canvas.nativeCanvas.drawText(charText, cx, baselineY, fillPaint)

    val outlinePath = android.graphics.Path()
    fillPaint.getTextPath(charText, 0, charText.length, cx, baselineY, outlinePath)
    if (!outlinePath.isEmpty) {
        drawContext.canvas.nativeCanvas.drawPath(outlinePath, strokePaint)
    } else {
        drawContext.canvas.nativeCanvas.drawText(charText, cx, baselineY, strokePaint)
    }
}

private fun DrawScope.drawArrowedStroke(
    normPoints: List<NormPoint>,
    stepNumber: Int,
    lineColor: Color,
    typeface: Typeface
) {
    if (normPoints.size < 2) return
    val pts = normPoints.map { Offset(it.x * size.width, it.y * size.height) }

    val path = Path().apply {
        moveTo(pts.first().x, pts.first().y)
        for (i in 1 until pts.size) {
            lineTo(pts[i].x, pts[i].y)
        }
    }

    drawPath(
        path = path,
        color = lineColor,
        style = Stroke(
            width = 2.8.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7.dp.toPx(), 6.dp.toPx()), 0f)
        )
    )

    val arrowSpacing = 54.dp.toPx()
    var distAccum = 0f
    for (i in 1 until pts.size) {
        val dx = pts[i].x - pts[i - 1].x
        val dy = pts[i].y - pts[i - 1].y
        val segLen = hypot(dx, dy)
        distAccum += segLen
        if ((distAccum >= arrowSpacing || i == pts.lastIndex) && segLen > 4f) {
            val angle = atan2(dy, dx)
            drawArrowHead(pts[i], angle, 8.dp.toPx(), lineColor)
            distAccum = 0f
        }
    }

    // Number badge at start of stroke
    val start = pts.first()
    val radius = 11.dp.toPx()
    drawCircle(color = Color.White, radius = radius + 2.dp.toPx(), center = start)
    drawCircle(color = Slate600, radius = radius, center = start)

    val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textSize = 11.5.dp.toPx()
        textAlign = Paint.Align.CENTER
        color = android.graphics.Color.WHITE
    }
    val fm = textPaint.fontMetrics
    val textY = start.y - (fm.ascent + fm.descent) / 2f
    drawContext.canvas.nativeCanvas.drawText(stepNumber.toBanglaDigit(), start.x, textY, textPaint)
}

private fun DrawScope.drawArrowHead(tip: Offset, angleRad: Float, sizePx: Float, color: Color) {
    val backAngle = 0.62f
    val p1 = Offset(
        tip.x - sizePx * cos(angleRad - backAngle),
        tip.y - sizePx * sin(angleRad - backAngle)
    )
    val p2 = Offset(
        tip.x - sizePx * cos(angleRad + backAngle),
        tip.y - sizePx * sin(angleRad + backAngle)
    )
    val arrowPath = Path().apply {
        moveTo(p1.x, p1.y)
        lineTo(tip.x, tip.y)
        lineTo(p2.x, p2.y)
    }
    drawPath(
        path = arrowPath,
        color = color,
        style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawUserStroke(stroke: DrawnStroke) {
    val pts = stroke.points.map { Offset(it.x * size.width, it.y * size.height) }
    val widthPx = stroke.strokeWidthDp.dp.toPx()
    val blendMode = if (stroke.isEraser) BlendMode.Clear else BlendMode.SrcOver
    val drawColor = if (stroke.isEraser) Color.Transparent else stroke.color

    if (pts.size == 1) {
        drawCircle(
            color = drawColor,
            radius = widthPx / 2f,
            center = pts.first(),
            blendMode = blendMode
        )
        return
    }

    val path = Path().apply {
        moveTo(pts.first().x, pts.first().y)
        for (i in 1 until pts.size) {
            val prev = pts[i - 1]
            val curr = pts[i]
            val midX = (prev.x + curr.x) / 2f
            val midY = (prev.y + curr.y) / 2f
            quadraticTo(prev.x, prev.y, midX, midY)
        }
        lineTo(pts.last().x, pts.last().y)
    }

    drawPath(
        path = path,
        color = drawColor,
        style = Stroke(width = widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round),
        blendMode = blendMode
    )
}

private fun DrawScope.drawStrokePathDemo(strokes: List<List<NormPoint>>, progress: Float) {
    val totalStrokes = strokes.size
    val scaled = progress * totalStrokes
    val activeIdx = scaled.toInt().coerceIn(0, totalStrokes - 1)
    val subProgress = (scaled - activeIdx).coerceIn(0f, 1f)

    // Completed strokes trail
    for (i in 0 until activeIdx) {
        val pts = strokes[i].map { Offset(it.x * size.width, it.y * size.height) }
        if (pts.size >= 2) {
            val path = Path().apply {
                moveTo(pts.first().x, pts.first().y)
                for (j in 1 until pts.size) lineTo(pts[j].x, pts[j].y)
            }
            drawPath(
                path = path,
                color = RosePinkBright.copy(alpha = 0.35f),
                style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }

    val currPts = strokes[activeIdx].map { Offset(it.x * size.width, it.y * size.height) }
    if (currPts.size >= 2) {
        val floatIdx = subProgress * (currPts.size - 1)
        val segIdx = floatIdx.toInt().coerceIn(0, currPts.size - 2)
        val segFrac = (floatIdx - segIdx).coerceIn(0f, 1f)

        val head = Offset(
            currPts[segIdx].x + (currPts[segIdx + 1].x - currPts[segIdx].x) * segFrac,
            currPts[segIdx].y + (currPts[segIdx + 1].y - currPts[segIdx].y) * segFrac
        )

        val trailPath = Path().apply {
            moveTo(currPts.first().x, currPts.first().y)
            for (j in 1..segIdx) lineTo(currPts[j].x, currPts[j].y)
            lineTo(head.x, head.y)
        }
        drawPath(
            path = trailPath,
            color = RosePinkBright.copy(alpha = 0.4f),
            style = Stroke(width = 11.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Glowing tracer dot
        drawCircle(color = RosePink.copy(alpha = 0.25f), radius = 19.dp.toPx(), center = head)
        drawCircle(color = Color.White, radius = 12.5.dp.toPx(), center = head)
        drawCircle(color = RosePink, radius = 9.5.dp.toPx(), center = head)
    }
}

private fun DrawScope.drawSweepRevealDemo(
    charText: String,
    typeface: Typeface,
    progress: Float
) {
    val isMulti = charText.length > 1
    val fontSizePx = min(size.width, size.height) * (if (isMulti) 0.62f else 0.78f)
    val cx = size.width / 2f
    val cy = size.height / 2f + fontSizePx * 0.05f
    val revealTop = cy - fontSizePx * 0.56f
    val revealHeight = fontSizePx * 1.12f

    clipRect(
        left = 0f,
        top = revealTop,
        right = size.width,
        bottom = revealTop + revealHeight * progress
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = typeface
            textSize = fontSizePx
            textAlign = Paint.Align.CENTER
            style = Paint.Style.FILL
            color = android.graphics.Color.argb(195, 245, 158, 11)
        }
        val fm = paint.fontMetrics
        val baselineY = cy - (fm.ascent + fm.descent) / 2f
        drawContext.canvas.nativeCanvas.drawText(charText, cx, baselineY, paint)
    }
}
