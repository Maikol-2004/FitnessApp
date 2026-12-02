package com.maikol.fitnessapp.feature.tracking

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DayStripTest {
    private val today = LocalDate.of(2026, 12, 2)

    @Test
    fun hoyEsElPrimeroYLuegoHaciaAtras() {
        assertEquals(today, DayStripDays.dateAt(0, today))
        assertEquals(LocalDate.of(2026, 12, 1), DayStripDays.dateAt(1, today))
        assertEquals(LocalDate.of(2026, 11, 30), DayStripDays.dateAt(2, today))
    }

    @Test
    fun cruzaMesYAnio() {
        val newYear = LocalDate.of(2027, 1, 1)
        assertEquals(LocalDate.of(2026, 12, 31), DayStripDays.dateAt(1, newYear))
        assertEquals(1, DayStripDays.indexOf(LocalDate.of(2026, 12, 31), newYear))
        // Año bisiesto: 1 de marzo de 2028 -> 29 de febrero.
        assertEquals(LocalDate.of(2028, 2, 29), DayStripDays.dateAt(1, LocalDate.of(2028, 3, 1)))
    }

    @Test
    fun indiceYFechaSonInversos() {
        for (i in listOf(0, 1, 31, 365, 729)) {
            assertEquals(i, DayStripDays.indexOf(DayStripDays.dateAt(i, today), today))
        }
    }

    @Test
    fun sinDiasFuturos() {
        assertEquals(0, DayStripDays.indexOf(today.plusDays(3), today))
        assertEquals(DayStripDays.MIN_DAYS, DayStripDays.count(today.plusDays(3), today))
    }

    @Test
    fun creceSiSeEligeUnaFechaMuyAntigua() {
        assertEquals(DayStripDays.MIN_DAYS, DayStripDays.count(today, today))
        val old = today.minusDays(1000)
        val count = DayStripDays.count(old, today)
        assertEquals(1001, count)
        assertTrue(DayStripDays.indexOf(old, today) < count)
    }

    @Test
    fun textosEnEspanol() {
        assertEquals("X", DayStripDays.weekdayInitial(today)) // miércoles
        assertEquals("L", DayStripDays.weekdayInitial(LocalDate.of(2026, 11, 30)))
        assertEquals("Diciembre 2026", DayStripDays.monthTitle(today))
        assertEquals("miércoles 2 de diciembre de 2026", DayStripDays.spoken(today))
    }
}
