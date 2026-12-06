package com.application.scamsense.ui.Ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.application.scamsense.model.RiskLevel
import com.application.scamsense.ui.Ui.theme.MonoSmall
import com.application.scamsense.ui.Ui.theme.ScoreStyle
import com.application.scamsense.ui.theme.Amber
import com.application.scamsense.ui.theme.Mint
import com.application.scamsense.ui.theme.Rose
import com.application.scamsense.ui.theme.color
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun ScreenHeader(title: String, subtitle: String? = null) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Small capital label that introduces a section. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
    )
}

@Composable
fun HairlineDivider(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outline))
}

/** Quick fade-in, one item after another. Layout does not move, only the opacity changes. */
@Composable
fun StaggeredEntrance(index: Int, modifier: Modifier = Modifier.fillMaxWidth(), content: @Composable () -> Unit) {
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 40L)
        shown = true
    }
    val a by animateFloatAsState(if (shown) 1f else 0f, tween(250), label = "enter")
    Box(modifier.alpha(a)) { content() }
}

/** Flat panel with a hairline border. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(12.dp)
    val base = modifier
        .clip(shape)
        .background(MaterialTheme.colorScheme.surface)
        .border(1.dp, MaterialTheme.colorScheme.outline, shape)
    Column(
        modifier = (if (onClick != null) base.clickable(onClick = onClick) else base).padding(16.dp),
        content = content
    )
}

/** A tappable row for lists: title, optional detail, optional count, and a chevron. */
@Composable
fun ListRow(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    detail: String? = null,
    trailing: String? = null
) {
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (detail != null) Text(detail, style = MaterialTheme.typography.bodyMedium, color = dim)
        }
        if (trailing != null) Text(trailing, style = MonoSmall, color = dim, modifier = Modifier.padding(start = 12.dp))
        Text("\u203A", style = MaterialTheme.typography.titleLarge, color = dim, modifier = Modifier.padding(start = 12.dp))
    }
}

@Composable
fun RiskBadge(level: RiskLevel, modifier: Modifier = Modifier) {
    val c = level.color()
    Text(
        text = level.label.uppercase(),
        color = c,
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .border(1.dp, c.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

/** The app mark: a ring split into low, medium and high, the same bands the risk meter uses. */
@Composable
fun LogoMark(modifier: Modifier = Modifier, logoSize: Dp = 28.dp) {
    Canvas(modifier.size(logoSize)) {
        val w = 3.dp.toPx()
        val arcSize = Size(this.size.width - w, this.size.height - w)
        val stroke = Stroke(width = w, cap = StrokeCap.Butt)
        val gap = 8f
        val available = 270f - 2 * gap
        var start = 135f
        listOf(0.5f to Mint, 0.3f to Amber, 0.2f to Rose).forEach { (share, c) ->
            val sweep = available * share
            drawArc(c, start, sweep, false, topLeft = Offset(w / 2, w / 2), size = arcSize, style = stroke)
            start += sweep + gap
        }
    }
}

/**
 * Risk meter: a big number and a bar split at the same thresholds the app uses
 * (low under 50, medium 50 to 80, high 80 and over), with a marker at the score.
 */
@Composable
fun RiskGauge(score: Int, level: RiskLevel, modifier: Modifier = Modifier.fillMaxWidth()) {
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(score) { target = score / 100f }
    val progress by animateFloatAsState(target, tween(700, easing = FastOutSlowInEasing), label = "meter")
    val color = level.color()
    val marker = MaterialTheme.colorScheme.onBackground
    val dim = MaterialTheme.colorScheme.onSurfaceVariant

    Column(modifier) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("${(progress * 100).roundToInt()}", style = ScoreStyle, color = color)
            Text(
                "%",
                style = MaterialTheme.typography.titleLarge,
                color = dim,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )
        }
        Text("model confidence", style = MonoSmall, color = dim)

        Canvas(Modifier.fillMaxWidth().padding(top = 14.dp).height(22.dp)) {
            val barH = 8.dp.toPx()
            val top = (size.height - barH) / 2
            val w = size.width
            val gap = 3.dp.toPx()
            val corner = CornerRadius(2.dp.toPx())
            val bands = listOf(Triple(0f, 0.5f, Mint), Triple(0.5f, 0.8f, Amber), Triple(0.8f, 1f, Rose))
            bands.forEachIndexed { i, (from, to, c) ->
                val x0 = from * w + if (i == 0) 0f else gap / 2
                val x1 = to * w - if (i == bands.lastIndex) 0f else gap / 2
                drawRoundRect(c.copy(alpha = 0.22f), Offset(x0, top), Size(x1 - x0, barH), corner)
                val fillEnd = (progress * w).coerceIn(x0, x1)
                if (fillEnd > x0) drawRoundRect(c, Offset(x0, top), Size(fillEnd - x0, barH), corner)
            }
            val mx = (progress * w).coerceIn(1.dp.toPx(), w - 1.dp.toPx())
            drawRect(marker, Offset(mx - 1.dp.toPx(), 0f), Size(2.dp.toPx(), size.height))
        }

        Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
            Text("LOW", Modifier.weight(0.5f), color = dim, style = MaterialTheme.typography.labelSmall)
            Text("MEDIUM", Modifier.weight(0.3f), color = dim, style = MaterialTheme.typography.labelSmall)
            Text(
                "HIGH", Modifier.weight(0.2f), color = dim,
                style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.End
            )
        }
    }
}