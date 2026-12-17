package puech.moussat.netchess

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.RemoteViews
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import chess.engine.Color
import chess.engine.PieceType
import chess.engine.Position
import chess.engine.Sq
import puech.moussat.netchess.ui.BoardTheme
import puech.moussat.netchess.ui.Themes

/** Home-screen widget: today's puzzle position in the user's theme, the streak, and a tap to start. */
class DailyWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        TrAndroid.install(context)
        ids.forEach { update(context, manager, it) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, newOptions: android.os.Bundle) {
        update(context, manager, id)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED -> updateAll(context)
        }
    }

    companion object {
        /** Redraws every placed widget (called after solving, changing theme, or when the date changes). */
        fun updateAll(context: Context) {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, DailyWidgetProvider::class.java))
            ids.forEach { update(context, mgr, it) }
        }

        fun isPinSupported(context: Context): Boolean =
            AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported

        fun requestPin(context: Context) {
            AppWidgetManager.getInstance(context).requestPinAppWidget(ComponentName(context, DailyWidgetProvider::class.java), null, null)
        }

        private fun update(context: Context, mgr: AppWidgetManager, id: Int) {
            Str.init(context)
            val opts = mgr.getAppWidgetOptions(id)
            val d = context.resources.displayMetrics.density
            val wDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 160).coerceAtLeast(60)
            val hDp = opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 160).coerceAtLeast(60)
            var w = (wDp * d).toInt()
            var h = (hDp * d).toInt()
            val maxPixels = 520_000f
            val scale = kotlin.math.sqrt(maxPixels / (w.toFloat() * h)).coerceAtMost(1f)
            w = (w * scale).toInt().coerceAtLeast(120); h = (h * scale).toInt().coerceAtLeast(120)

            val prefs = context.getSharedPreferences("chess", Context.MODE_PRIVATE)
            val solved = Daily.today() in Daily.loadDays(prefs)
            val views = RemoteViews(context.packageName, R.layout.widget_daily)
            val result = WidgetRenderer.render(context, w, h)
            views.setImageViewBitmap(R.id.widget_image, result.bitmap)
            views.setContentDescription(R.id.widget_image, result.description)
            val intent = Intent(context, MainActivity::class.java)
                .putExtra("open", if (solved) "menu" else "daily")
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            views.setOnClickPendingIntent(
                R.id.widget_root,
                PendingIntent.getActivity(context, 7, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE),
            )
            mgr.updateAppWidget(id, views)
        }
    }
}

class WidgetImage(val bitmap: Bitmap, val description: String)

object WidgetRenderer {
    private val solidRes = mapOf(
        PieceType.PAWN to R.drawable.ic_black_pawn, PieceType.KNIGHT to R.drawable.ic_black_knight, PieceType.BISHOP to R.drawable.ic_black_bishop,
        PieceType.ROOK to R.drawable.ic_black_rook, PieceType.QUEEN to R.drawable.ic_black_queen, PieceType.KING to R.drawable.ic_black_king,
    )
    private val lineRes = mapOf(
        PieceType.PAWN to R.drawable.ic_white_pawn, PieceType.KNIGHT to R.drawable.ic_white_knight, PieceType.BISHOP to R.drawable.ic_white_bishop,
        PieceType.ROOK to R.drawable.ic_white_rook, PieceType.QUEEN to R.drawable.ic_white_queen, PieceType.KING to R.drawable.ic_white_king,
    )

    fun render(ctx: Context, w: Int, h: Int): WidgetImage {
        val prefs = ctx.getSharedPreferences("chess", Context.MODE_PRIVATE)
        val theme = Themes.resolve(AppSettings.load(prefs))
        val today = Daily.today()
        val days = Daily.loadDays(prefs)
        val streak = Daily.streak(days, today)
        val solved = today in days
        val puzzle = Daily.puzzleOfDay(Daily.loadPuzzles(ctx), today)

        val night = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val cardColor = theme.bg?.toArgb() ?: if (night) 0xFF1E2327.toInt() else 0xFFF3F7FA.toInt()
        val dark = androidx.compose.ui.graphics.Color(cardColor).luminance() < 0.4f
        val fg = if (dark) 0xFFEDEDED.toInt() else 0xFF1A1A1A.toInt()
        val muted = if (dark) 0xB3EDEDED.toInt() else 0xB31A1A1A.toInt()

        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val s = minOf(w, h).toFloat()
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.color = cardColor
        c.drawRoundRect(RectF(0f, 0f, w.toFloat(), h.toFloat()), s * 0.14f, s * 0.14f, paint)

        val pad = s * 0.07f
        val landscape = w >= h * 1.25f
        val unitEstimate = if (landscape) s * 0.1f else s * 0.075f
        // in portrait leave enough height below the board for the title, one detail line and the streak line
        val boardSize = if (landscape) h - 2 * pad else minOf(w - 2 * pad, h - 2 * pad - unitEstimate * 4.6f - pad * 0.6f).coerceAtLeast(s * 0.3f)
        val bx = if (landscape) pad else (w - boardSize) / 2f
        val by = pad

        if (puzzle != null) drawBoard(ctx, c, puzzle.start, theme, bx, by, boardSize)

        val face = ResourcesCompat.getFont(ctx, R.font.nunito) ?: Typeface.DEFAULT
        val base = face
        val bold = face
        val tx: Float; val ty: Float; val tw: Float
        if (landscape) { tx = bx + boardSize + pad; ty = pad; tw = w - tx - pad }
        else { tx = pad; ty = by + boardSize + pad * 0.6f; tw = w - 2 * pad }
        val unit = if (landscape) s * 0.1f else s * 0.075f

        fun text(str: String, size: Float, color: Int, face: Typeface, y: Float, maxLines: Int = 1): Float {
            val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color; textSize = size; typeface = face
                fontVariationSettings = if (face === bold && color == fg) "'wght' 800" else "'wght' 500"
            }
            val layout = StaticLayout.Builder.obtain(str, 0, str.length, tp, tw.toInt().coerceAtLeast(10))
                .setMaxLines(maxLines).setEllipsize(android.text.TextUtils.TruncateAt.END).setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
            c.save(); c.translate(tx, y); layout.draw(c); c.restore()
            return layout.height.toFloat()
        }

        var y = ty
        y += text(Str.t(R.string.widget_daily_puzzle), unit * 1.15f, fg, bold, y) + unit * 0.3f
        if (puzzle != null) {
            val side = Str.t(if (puzzle.userColor == Color.WHITE) R.string.widget_white else R.string.widget_black)
            val line = if (landscape) Str.t(R.string.widget_side_to_move_rating, side, puzzle.rating) else Str.t(R.string.widget_side_rating, side, puzzle.rating)
            y += text(line, unit * 0.85f, muted, base, y, if (landscape) 2 else 1) + unit * 0.45f
        } else y += text(Str.t(R.string.widget_no_puzzle), unit * 0.85f, muted, base, y) + unit * 0.45f

        // streak line with a drawn flame (or a tick when today's puzzle is done)
        val iconSize = unit * 1.05f
        val accent = if (solved) 0xFF43A047.toInt() else 0xFFFF7043.toInt()
        paint.color = accent
        if (solved) {
            paint.style = Paint.Style.STROKE; paint.strokeWidth = iconSize * 0.14f; paint.strokeCap = Paint.Cap.ROUND; paint.strokeJoin = Paint.Join.ROUND
            val p = Path().apply {
                moveTo(tx + iconSize * 0.15f, y + iconSize * 0.55f); lineTo(tx + iconSize * 0.4f, y + iconSize * 0.8f); lineTo(tx + iconSize * 0.9f, y + iconSize * 0.25f)
            }
            c.drawPath(p, paint)
            paint.style = Paint.Style.FILL
        } else {
            val k = iconSize
            val p = Path().apply {
                moveTo(tx + 0.5f * k, y + 0.04f * k)
                cubicTo(tx + 0.82f * k, y + 0.34f * k, tx + 0.84f * k, y + 0.54f * k, tx + 0.74f * k, y + 0.7f * k)
                cubicTo(tx + 0.64f * k, y + 0.9f * k, tx + 0.36f * k, y + 0.9f * k, tx + 0.26f * k, y + 0.7f * k)
                cubicTo(tx + 0.18f * k, y + 0.56f * k, tx + 0.28f * k, y + 0.42f * k, tx + 0.38f * k, y + 0.34f * k)
                cubicTo(tx + 0.38f * k, y + 0.48f * k, tx + 0.44f * k, y + 0.54f * k, tx + 0.48f * k, y + 0.54f * k)
                cubicTo(tx + 0.54f * k, y + 0.38f * k, tx + 0.46f * k, y + 0.22f * k, tx + 0.5f * k, y + 0.04f * k)
                close()
            }
            c.drawPath(p, paint)
        }
        val label = when {
            solved -> if (streak > 0) Str.plural(R.plurals.widget_solved_streak, streak) else Str.t(R.string.widget_solved_today)
            streak > 0 -> Str.plural(R.plurals.widget_keep_streak, streak)
            else -> Str.t(R.string.widget_start_streak)
        }
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; textSize = unit * 0.7f; typeface = bold; fontVariationSettings = "'wght' 800" }
        val ellipsized = android.text.TextUtils.ellipsize(label, tp, (tw - iconSize * 1.3f).coerceAtLeast(10f), android.text.TextUtils.TruncateAt.END).toString()
        c.drawText(ellipsized, tx + iconSize * 1.3f, y + iconSize * 0.78f, tp)

        val desc = buildString {
            append(Str.t(R.string.widget_daily_puzzle))
            puzzle?.let { append(Str.t(R.string.widget_desc_to_move_rating, Str.t(if (it.userColor == Color.WHITE) R.string.widget_white_lower else R.string.widget_black_lower), it.rating)) }
            append(". ").append(label)
        }
        return WidgetImage(bmp, desc)
    }

    private fun drawBoard(ctx: Context, c: Canvas, pos: Position, theme: BoardTheme, x: Float, y: Float, size: Float) {
        val cell = size / 8f
        val flip = pos.turn == Color.BLACK
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        c.save()
        val clip = Path().apply { addRoundRect(RectF(x, y, x + size, y + size), size * 0.04f, size * 0.04f, Path.Direction.CW) }
        c.clipPath(clip)
        for (sq in 0 until 64) {
            val col = if (flip) 7 - Sq.file(sq) else Sq.file(sq)
            val row = if (flip) Sq.rank(sq) else 7 - Sq.rank(sq)
            val light = (Sq.file(sq) + Sq.rank(sq)) % 2 == 1
            p.color = (if (light) theme.light else theme.dark).toArgb()
            val l = x + col * cell
            val t = y + row * cell
            c.drawRect(l, t, l + cell, t + cell, p)
            val piece = pos[sq] ?: continue
            val pad = cell * 0.04f
            drawPiece(ctx, c, piece.type, piece.color == Color.WHITE, theme, l + pad, t + pad, cell - 2 * pad)
        }
        c.restore()
    }

    private fun drawPiece(ctx: Context, c: Canvas, type: PieceType, white: Boolean, theme: BoardTheme, l: Float, t: Float, side: Float) {
        fun draw(res: Int, color: Int, dx: Float = 0f, dy: Float = 0f, alpha: Int = 255) {
            val d = ContextCompat.getDrawable(ctx, res)?.mutate() ?: return
            d.setTint(color)
            d.alpha = alpha
            d.setBounds((l + dx).toInt(), (t + dy).toInt(), (l + dx + side).toInt(), (t + dy + side).toInt())
            d.draw(c)
        }
        val solid = solidRes.getValue(type)
        val line = lineRes.getValue(type)
        draw(solid, 0xFF000000.toInt(), side * 0.03f, side * 0.05f, 90) // soft shadow
        if (white) {
            draw(solid, theme.whiteFill.toArgb())
            draw(line, theme.whiteLine.toArgb())
        } else {
            draw(solid, theme.blackFill.toArgb())
            theme.blackLine?.let { draw(line, it.toArgb()) }
        }
    }
}
