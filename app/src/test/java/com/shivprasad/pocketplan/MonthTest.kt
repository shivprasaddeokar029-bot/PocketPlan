
package com.shivprasad.pocketplan

import com.shivprasad.pocketplan.data.formatRupees
import com.shivprasad.pocketplan.data.monthLabel
import com.shivprasad.pocketplan.data.shiftMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class MonthTest {

    @Test
    fun shiftAcrossYears() {
        assertEquals("2027-01", shiftMonth("2026-12", 1))
        assertEquals("2025-12", shiftMonth("2026-01", -1))
        assertEquals("2026-05", shiftMonth("2026-05", 0))
    }

    @Test
    fun label() {
        assertEquals(
            "December 2026",
            monthLabel("2026-12")
        )
    }

    @Test
    fun rupees() {
        assertEquals("₹120.50", formatRupees(12050L))
        assertEquals("₹0.00", formatRupees(0L))
        assertEquals("-₹50.00", formatRupees(-5000L))
    }
}