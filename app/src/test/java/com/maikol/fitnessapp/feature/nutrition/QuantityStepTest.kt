package com.maikol.fitnessapp.feature.nutrition

import com.maikol.fitnessapp.feature.nutrition.data.QtyUnit
import com.maikol.fitnessapp.feature.nutrition.data.steppedQuantity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** U1: botones −/+ de la hoja de cantidad. Ajustan al múltiplo del paso, nunca llegan a 0 ni pasan el límite. */
class QuantityStepTest {

    private fun step(q: Double?, unit: QtyUnit, up: Boolean) = steppedQuantity(q, unit, up)

    @Test
    fun plus_snapsUpToNextStep() {
        assertEquals(130.0, step(125.0, QtyUnit.G, up = true)!!, 0.0)
        assertEquals(140.0, step(130.0, QtyUnit.G, up = true)!!, 0.0)
        assertEquals(260.0, step(250.0, QtyUnit.ML, up = true)!!, 0.0)
        assertEquals(1.0, step(0.5, QtyUnit.SERVING, up = true)!!, 0.0)
        assertEquals(2.0, step(1.0, QtyUnit.SERVING, up = true)!!, 0.0)
    }

    @Test
    fun minus_snapsDown_andNeverReachesZero() {
        assertEquals(120.0, step(125.0, QtyUnit.G, up = false)!!, 0.0)
        assertEquals(120.0, step(130.0, QtyUnit.G, up = false)!!, 0.0)
        assertEquals(1.0, step(1.5, QtyUnit.SERVING, up = false)!!, 0.0)
        assertNull("10 g no baja a 0", step(10.0, QtyUnit.G, up = false))
        assertNull(step(5.0, QtyUnit.G, up = false))
        assertNull(step(1.0, QtyUnit.SERVING, up = false))
        assertNull(step(0.5, QtyUnit.SERVING, up = false))
    }

    @Test
    fun emptyOrInvalidText_plusProposesOneStep_minusDoesNothing() {
        assertEquals(10.0, step(null, QtyUnit.G, up = true)!!, 0.0)
        assertEquals(1.0, step(0.0, QtyUnit.SERVING, up = true)!!, 0.0)
        assertEquals(10.0, step(Double.NaN, QtyUnit.G, up = true)!!, 0.0)
        assertNull(step(null, QtyUnit.G, up = false))
    }

    @Test
    fun respectsTechnicalLimits() {
        assertEquals(10_000.0, step(9_995.0, QtyUnit.G, up = true)!!, 0.0)
        assertNull(step(10_000.0, QtyUnit.G, up = true))
        assertNull(step(100.0, QtyUnit.SERVING, up = true))
    }

    @Test
    fun decimalsWithoutDrift() {
        // 0,1 + 0,2 en coma flotante no debe saltarse un paso.
        assertEquals(10.0, step(0.1 + 0.2, QtyUnit.G, up = true)!!, 0.0)
        assertEquals(30.0, step(20.000000000000004, QtyUnit.G, up = true)!!, 0.0)
        assertEquals(20.0, step(30.000000000000004, QtyUnit.G, up = false)!!, 0.0)
    }
}
