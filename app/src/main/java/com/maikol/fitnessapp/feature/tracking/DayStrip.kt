package com.maikol.fitnessapp.feature.tracking

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.maikol.fitnessapp.R
import com.maikol.fitnessapp.core.designsystem.motion.LocalMotionEnabled
import com.maikol.fitnessapp.core.designsystem.theme.MinTouchTarget
import com.maikol.fitnessapp.core.designsystem.theme.Spacing
import com.maikol.fitnessapp.feature.training.data.AppLocale
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit

/**
 * Cuentas de la tira de días (puras, probadas en `DayStripTest`). Índice 0 = hoy; 1 = ayer… La tira muestra
 * al menos [MIN_DAYS] días hacia atrás y crece si la fecha elegida (p. ej. desde el calendario) es anterior.
 * Nunca hay días futuros: no se registra en el futuro.
 */
object DayStripDays {
    const val MIN_DAYS = 730

    fun count(selected: LocalDate, today: LocalDate): Int = maxOf(MIN_DAYS, indexOf(selected, today) + 1)

    fun indexOf(date: LocalDate, today: LocalDate): Int = ChronoUnit.DAYS.between(date, today).toInt().coerceAtLeast(0)

    fun dateAt(index: Int, today: LocalDate): LocalDate = today.minusDays(index.toLong())

    /** «L M X J V S D». */
    fun weekdayInitial(date: LocalDate): String = date.dayOfWeek.getDisplayName(TextStyle.NARROW, AppLocale).uppercase(AppLocale)

    /** Cabecera: mes y año de la fecha elegida («Diciembre 2026»). */
    fun monthTitle(date: LocalDate): String =
        DateTimeFormatter.ofPattern("LLLL yyyy", AppLocale).format(date).replaceFirstChar { it.titlecase(AppLocale) }

    /** Lectura completa para TalkBack («miércoles 2 de diciembre de 2026»). */
    fun spoken(date: LocalDate): String = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM 'de' yyyy", AppLocale).format(date)
}

/**
 * Calendario visual en tira (petición del usuario, `quality/U0_UX_AUDIT.md` §6.0): sustituye las flechas día a día.
 * Hoy a la derecha; se desliza hacia atrás con el dedo y un toque elige el día. La cabecera muestra mes y año, «Hoy»
 * para volver y el calendario mensual para saltos largos. Si [onOpenCalendar] es null, abre su propio calendario.
 */
@Composable
fun DayStrip(
    date: LocalDate,
    today: LocalDate,
    onChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    onOpenCalendar: (() -> Unit)? = null,
) {
    var picking by rememberSaveable { mutableStateOf(false) }
    val count = DayStripDays.count(date, today)
    val selectedIndex = DayStripDays.indexOf(date, today)
    // El elegido queda con dos días más recientes a su derecha, para ver dónde se está.
    val list = rememberLazyListState(initialFirstVisibleItemIndex = (selectedIndex - 2).coerceAtLeast(0))
    val motion = LocalMotionEnabled.current
    LaunchedEffect(selectedIndex, count) {
        val visible = list.layoutInfo.visibleItemsInfo
        val comfortable = visible.size > 2 && selectedIndex in (visible.first().index + 1)..(visible.last().index - 1)
        if (!comfortable) {
            val target = (selectedIndex - 2).coerceAtLeast(0)
            if (motion) list.animateScrollToItem(target) else list.scrollToItem(target)
        }
    }
    val spoken = DayStripDays.spoken(date)
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().heightIn(min = MinTouchTarget)) {
            Text(
                DayStripDays.monthTitle(date),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        contentDescription = spoken
                        liveRegion = LiveRegionMode.Polite
                    },
            )
            if (date != today) {
                TextButton(onClick = { onChange(today) }, modifier = Modifier.heightIn(min = MinTouchTarget)) {
                    Text(stringResource(R.string.day_today), style = MaterialTheme.typography.labelLarge)
                }
            }
            IconButton(onClick = { onOpenCalendar?.invoke() ?: run { picking = true } }) {
                Icon(painterResource(R.drawable.ic_calendar), stringResource(R.string.day_open_calendar), tint = MaterialTheme.colorScheme.primary)
            }
        }
        LazyRow(
            state = list,
            reverseLayout = true,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(count, key = { it }) { i ->
                val d = DayStripDays.dateAt(i, today)
                DayCell(d, selected = d == date, isToday = d == today, onClick = { if (d != date) onChange(d) })
            }
        }
    }
    if (picking) DatePickerSheet(date, today, onPick = { onChange(it); picking = false }, onDismiss = { picking = false })
}

@Composable
private fun DayCell(day: LocalDate, selected: Boolean, isToday: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val spec = if (LocalMotionEnabled.current) tween<Color>(150) else snap()
    val background by animateColorAsState(if (selected) colors.primary else Color.Transparent, spec, label = "dayBg")
    val number by animateColorAsState(if (selected) colors.onPrimary else colors.onSurface, spec, label = "dayFg")
    val todayText = stringResource(R.string.day_today).lowercase(AppLocale)
    val description = DayStripDays.spoken(day) + if (isToday) ", $todayText" else ""
    val shape = RoundedCornerShape(16.dp)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .widthIn(min = 48.dp)
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(background)
            .then(if (isToday && !selected) Modifier.border(1.dp, colors.primary, shape) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = Spacing.s, vertical = Spacing.s)
            .clearAndSetSemantics {
                contentDescription = description
                this.selected = selected
                role = Role.Tab
            },
    ) {
        Text(
            DayStripDays.weekdayInitial(day),
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(day.dayOfMonth.toString(), style = MaterialTheme.typography.titleLarge, color = number, textAlign = TextAlign.Center)
    }
}
